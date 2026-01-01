package com.technonext.map_service.repository;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.technonext.map_service.model.entity.PlacePopularity;
import com.technonext.map_service.model.entity.QPlacePopularity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class PlacePopularityRepositoryImpl implements PlacePopularityRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<PlacePopularity> findPlacesWithUnsyncedPopularity() {
        QPlacePopularity qPlacePopularity = QPlacePopularity.placePopularity;
        return jpaQueryFactory.selectFrom(qPlacePopularity)
                .where(qPlacePopularity.popularitySyncedAt.isNull()
                        .or(qPlacePopularity.popularitySyncedAt.lt(qPlacePopularity.updatedAt)))
                .fetch();
    }
}
