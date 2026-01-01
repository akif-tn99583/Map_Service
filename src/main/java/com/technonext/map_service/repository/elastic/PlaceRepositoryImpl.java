package com.technonext.map_service.repository.elastic;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.GeoDistanceType;
import co.elastic.clients.elasticsearch._types.GeoLocation;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import com.technonext.map_service.common.constant.ApplicationConstants;
import com.technonext.map_service.model.entity.Place;
import com.technonext.map_service.model.params.PlaceSearchParams;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;

@Component
@RequiredArgsConstructor
public class PlaceRepositoryImpl implements PlaceRepositoryCustom {
    private final ElasticsearchClient elasticsearchClient;

    private final String indexName = "places";

    @Override
    public List<Place> searchPlaces(PlaceSearchParams searchParams) {
        List<Query> filterQueries = getGeoFilterQuery(searchParams.getLatitude(), searchParams.getLongitude());

        Query query = BoolQuery.of(
                b -> b.should(getShouldQuery(searchParams.getTerm(), searchParams.getLanguage()))
                        .filter(filterQueries)
                        .minimumShouldMatch("1")
        )._toQuery();
        Query scoreQuery = FunctionScoreQuery.of(fsq -> fsq.boostMode(FunctionBoostMode.Multiply)
                .query(query)
                .functions(FunctionScore.of(fs -> fs.fieldValueFactor(
                        fvfsf -> fvfsf.field("popularity")
                                .factor(0.5)
                                .modifier(FieldValueFactorModifier.Sqrt)
                                .missing(1.0)
                ))))._toQuery();

        try {
            return elasticsearchClient.search(
                            s -> s.index(indexName)
                                    .query(scoreQuery)
                                    .size(searchParams.getLimit()),
                            Place.class)
                    .hits()
                    .hits()
                    .stream()
                    .map(Hit::source)
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Query> getShouldQuery(String term, String language) {
        if (StringUtils.isBlank(term)) {
            return Collections.emptyList();
        }
        List<Query> queries = new ArrayList<>();
        queries.add(MultiMatchQuery.of(t -> t.fields("suggest^2")
                .query(term)
                .type(TextQueryType.BoolPrefix))._toQuery());

        queries.add(MultiMatchQuery.of(t -> t.fields("name^0.5", "address^0.3")
                .query(term)
                .fuzziness("AUTO")
        )._toQuery());

        queries.add(MultiMatchQuery.of(mq -> mq.fields("name." + language + "^0.2", "address." + language + "^0.1")
                .query(term)
                .fuzziness("AUTO")
                .type(TextQueryType.BoolPrefix)
        )._toQuery());
        return queries;
    }

    private List<Query> getGeoFilterQuery(double lat, double lon) {
        List<Query> queries = new ArrayList<>();

        queries.add(GeoDistanceQuery.of(gdq -> gdq.location(
                                GeoLocation.of(gl -> gl.latlon(ll -> ll.lat(lat).lon(lon)))
                        )
                        .distanceType(GeoDistanceType.Arc)
                        .distance(ApplicationConstants.GEOCODE_SEARCH_DEFAULT_RADIUS)
                        .field("location")
        )._toQuery());

        return queries;
    }

    @Override
    public Optional<Place> findPlaceByLocation(GeoPoint location, double radiusInKm) {
        GeoLocation geoLocation = GeoLocation.of(gl -> gl.latlon(
                ll -> ll.lat(location.getLat())
                        .lon(location.getLon())
        ));

        Query geoDistanceQuery = GeoDistanceQuery.of(gdq -> gdq.distance(radiusInKm + "km")
                .location(geoLocation)
                .field("location")
        )._toQuery();

        DecayFunction decayFunction = DecayFunction.of(df -> df.geo(
                gdf -> gdf.field("location")
                        .placement(p -> p.origin(geoLocation)
                                .decay(ApplicationConstants.DECAY_RATE)
                                .scale(ApplicationConstants.SCALE_RADIUS_IN_KM)
                                .offset(ApplicationConstants.DECAY_OFFSET))
        ));

        Query query = FunctionScoreQuery.of(fsq -> fsq.query(geoDistanceQuery)
                .functions(f -> f.gauss(decayFunction))
                .scoreMode(FunctionScoreMode.Multiply)
                .boostMode(FunctionBoostMode.Multiply))._toQuery();

        try {
            return elasticsearchClient.search(s -> s.index(indexName).query(query)
                            .size(1), Place.class)
                    .hits()
                    .hits()
                    .stream()
                    .findFirst()
                    .map(Hit::source);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void bulkUpdatePopularity(List<PopularityUpdate> placeUpdates) {
        if (placeUpdates == null || placeUpdates.isEmpty()) {
            return;
        }

        try {
            elasticsearchClient.bulk(b -> {
                placeUpdates.forEach(update ->
                                b.operations(op -> op.update(u -> u
                                                .index(indexName)
                                                .id(update.placeEsId())
//                                .action(a -> a
//                                        .script(s -> s
//                                                .source("ctx._source.popularity = params.popularity")
//                                                .lang("painless")
//                                                .params("popularity",
//                                                        JsonData.of(update.popularity()))
//                                        )
//                                )
                                                .action(a -> a.doc(Map.of("popularity", update.popularity())))
                                ))
                );
                return b;
            });
        } catch (IOException e) {
            throw new RuntimeException("Bulk popularity update failed", e);
        }
    }

    @Override
    public void updatePopularity(String id, Integer popularity) {

        if (StringUtils.isBlank(id)) {
            throw new IllegalArgumentException("id cannot be null or empty");
        }

        if (popularity == null || popularity < 0) {
            throw new IllegalArgumentException("popularity must be a non-negative integer");
        }


        try {
            elasticsearchClient.update(u -> u.index(indexName).id(id).doc(Map.of("popularity", popularity)), Void.class);

        } catch (Exception e) {
            throw new RuntimeException(
                    String.format("Failed to update popularity for placeId: %s", id), e);
        }
    }


    @Override
    public List<String> findExistingPlaceIds(Collection<String> placeIds) {
        if (placeIds == null || placeIds.isEmpty()) {
            return List.of();
        }

        try {
            SearchResponse<Place> response = elasticsearchClient.search(s -> s
                            .index(indexName)
                            .size(placeIds.size())
                            .source(src -> src
                                    .filter(f -> f
                                            .includes("placeId")
                                    )
                            )
                            .query(q -> q
                                    .terms(t -> t
                                            .field("placeId")
                                            .terms(TermsQueryField.of(tf ->
                                                    tf.value(placeIds.stream().map(FieldValue::of).toList())
                                            ))
                                    )
                            ),
                    Place.class
            );

            return response.hits()
                    .hits()
                    .stream()
                    .filter(hit -> hit.source() != null)
                    .map(hit -> hit.source().getPlaceId())
                    .toList();

        } catch (IOException e) {
            throw new RuntimeException("Failed to fetch existing placeIds from ES", e);
        }
    }

    @Override
    public String findEsIdByPlaceId(String placeId) {
        try {
            SearchResponse<Void> response = elasticsearchClient.search(s -> s
                            .index(indexName)   // your index
                            .size(1)
                            .query(q -> q.term(t -> t.field("placeId").value(placeId))),
                    Void.class
            );

            if (response.hits().hits().isEmpty()) {
                return null;
            }

            return response.hits().hits().getFirst().id();
        } catch (IOException ex) {
            throw new RuntimeException("Failed to fetch ES id for placeId: " + placeId, ex);
        }

    }


    @Override
    public Map<String, String> findEsIdByPlaceIds(Collection<String> placeIds) {
        if (placeIds == null || placeIds.isEmpty()) {
            return Map.of();
        }

        try {
            SearchResponse<Void> response = elasticsearchClient.search(s -> s
                            .index(indexName)
                            .size(placeIds.size())
                            .source(src -> src.fetch(false))
                            .fields(fields -> fields.field("placeId"))
                            .query(q -> q.terms(t -> t
                                    .field("placeId")
                                    .terms(TermsQueryField.of(tf ->
                                            tf.value(placeIds.stream().map(FieldValue::of).toList())
                                    ))
                            )),
                    Void.class
            );

            Map<String, String> result = new HashMap<>();
            for (Hit<Void> hit : response.hits().hits()) {
                String esId = hit.id();
                JsonData placeIdData = hit.fields().get("placeId");
                if (placeIdData == null) {
                    continue;
                }

                String placeId = placeIdData.to(String.class);
                result.put(placeId, esId);
            }
            return result;

        } catch (IOException e) {
            throw new RuntimeException("Failed to fetch ES ids by placeIds", e);
        }
    }


}
