package com.technonext.map_service.repository.elastic;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.GeoDistanceType;
import co.elastic.clients.elasticsearch._types.GeoLocation;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.technonext.map_service.common.constant.ApplicationConstants;
import com.technonext.map_service.model.entity.Place;
import com.technonext.map_service.model.params.PlaceSearchParams;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PlaceRepositoryImpl implements PlaceRepositoryCustom {
    private final ElasticsearchClient elasticsearchClient;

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
                            s -> s.index("places")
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
            return elasticsearchClient.search(s -> s.index("places").query(query)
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
}
