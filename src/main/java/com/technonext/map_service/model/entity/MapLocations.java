package com.technonext.map_service.model.entity;

import lombok.*;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table("maplocations")
public class MapLocations {

    private BigDecimal longitude;
    private BigDecimal latitude;
    private String address;

    @Column("created_at")
    private Instant createdAt;

    @PrimaryKeyColumn(name = "week_of_year", ordinal = 1, type = PrimaryKeyType.PARTITIONED)
    private long weekOfYear;

    @PrimaryKeyColumn(name = "h3_cell_index", ordinal = 2, type = PrimaryKeyType.CLUSTERED)
    private String h3CellIndex;

    @Column("given_place_id")
    private String givenPlaceId;

    @PrimaryKeyColumn(name = "place_id", ordinal = 3, type = PrimaryKeyType.CLUSTERED)
    private String placeId;

    private String source;

    private List<String> categories;

    @Column("normalized_lat_long")
    private String normalizedLatLong;

    @Column("updated_at")
    private Instant updatedAt;

}
