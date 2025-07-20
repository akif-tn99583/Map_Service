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
@Table
public class MapLocations {

    @PrimaryKeyColumn(name = "location_id", ordinal = 0, type = PrimaryKeyType.PARTITIONED)
    private UUID locationId;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String address;

    @PrimaryKeyColumn(name = "created_at", ordinal = 1, type = PrimaryKeyType.CLUSTERED)
    private Instant createdAt;

    @Column("zone_id")
    private String zoneId;

    @Column("place_id")
    private String placeId;

    private String source;

    private List<String> categories;

    @Column("normalized_lat_long")
    private String normalizedLatLong;

    @Column("updated_at")
    private Instant updatedAt;
}
