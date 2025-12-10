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
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PlaceRepositoryImpl implements PlaceRepositoryCustom {
    private final ElasticsearchClient elasticsearchClient;

    @Override
    public List<Place> searchPlaces(PlaceSearchParams searchParams) {
        List<Query> filterQueries = getGeoFilterQuery(searchParams.getLatitude(), searchParams.getLongitude());

        Query query = BoolQuery.of(b -> b.should(getShouldQuery(searchParams.getTerm()))
                .filter(filterQueries)
                .minimumShouldMatch("1"))._toQuery();
        Query scoreQuery = FunctionScoreQuery.of(fsq -> fsq.boostMode(FunctionBoostMode.Multiply)
                .query(query)
                .functions(FunctionScore.of(fs -> fs.fieldValueFactor(
                        fvfsf -> fvfsf.field("popularity")
                                .factor(0.5)
                                .modifier(FieldValueFactorModifier.Sqrt)
                                .missing(1.0)
                ))))._toQuery();

        try {
            return elasticsearchClient.search(s -> s.index("places").query(scoreQuery), Place.class)
                    .hits()
                    .hits()
                    .stream()
                    .map(Hit::source)
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Query> getShouldQuery(String term) {
        List<Query> queries = new ArrayList<>();
        queries.add(MultiMatchQuery.of(t -> t.fields("suggest^2")
                .query(term)
                .type(TextQueryType.BoolPrefix))._toQuery());

        queries.add(MultiMatchQuery.of(t -> t.fields("name^0.5", "address^0.3")
                        .query(term)
                        .fuzziness("AUTO"))
                ._toQuery());
        return queries;
    }

    private List<Query> getGeoFilterQuery(double lat, double lon) {
        List<Query> queries = new ArrayList<>();

        queries.add(GeoDistanceQuery.of(gdq -> gdq.location(
                                GeoLocation.of(gl -> gl.latlon(ll -> ll.lat(lat).lon(lon)))
                        )
                        .distanceType(GeoDistanceType.Arc)
                        .distance(ApplicationConstants.GEOCODE_SEARCH_DEFAULT_RADIUS)
        )._toQuery());

        return queries;
    }
}
