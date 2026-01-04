package com.technonext.map_service.repository;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.technonext.map_service.model.entity.PlacePopularity;
import com.technonext.map_service.model.entity.QPlacePopularity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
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


    @Override
    public Page<PlacePopularity> search(
            String query,
            Pageable pageable
    ) {
        QPlacePopularity p = QPlacePopularity.placePopularity;

        BooleanBuilder where = new BooleanBuilder();

        if (query != null && !query.isBlank()) {
            where.and(
                    p.name.containsIgnoreCase(query)
                            .or(p.placeId.containsIgnoreCase(query))
            );
        }

        List<PlacePopularity> content = jpaQueryFactory
                .selectFrom(p)
                .where(where)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = jpaQueryFactory
                .select(p.count())
                .from(p)
                .where(where)
                .fetchOne();

        long safeTotal = total != null ? total : 0L;

        return new PageImpl<>(content, pageable, safeTotal);
    }
}
