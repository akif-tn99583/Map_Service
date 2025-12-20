package com.technonext.map_service.model.entity;

import lombok.*;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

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
    private String name;
    private String language;

    @PrimaryKeyColumn(name = "created_at", ordinal = 2, type = PrimaryKeyType.CLUSTERED)
    private Instant createdAt;

    @PrimaryKeyColumn(name = "week_of_year", ordinal = 1, type = PrimaryKeyType.PARTITIONED)
    private long weekOfYear;

    /**
     * this column is to prevent hot partitioning problem
     * For now, the value should be 0-4
     */
    @PrimaryKeyColumn(name = "shard", ordinal = 2, type = PrimaryKeyType.PARTITIONED)
    private int shard;

    @PrimaryKeyColumn(name = "h3_cell_index", ordinal = 3, type = PrimaryKeyType.CLUSTERED)
    private String h3CellIndex;

    @Column("given_place_id")
    private String givenPlaceId;

//    @Column("place_id")
//    private String placeId;

    private String source;

    private List<String> categories;

    @Column("normalized_lat_long")
    private String normalizedLatLong;

    @Column("updated_at")
    private Instant updatedAt;

}
