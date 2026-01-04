package com.technonext.map_service.model.entity;

import com.technonext.map_service.model.enums.TravelMode;
import lombok.*;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table("routes")
public class Route {

    @PrimaryKeyColumn(type = PrimaryKeyType.PARTITIONED, ordinal = 0)
    private String routeId;

    @PrimaryKeyColumn(ordinal = 1, type = PrimaryKeyType.CLUSTERED)
    private String sourceH3IndexRes9;
    @PrimaryKeyColumn(ordinal = 2, type = PrimaryKeyType.CLUSTERED)
    private String destinationH3IndexRes9;
    @PrimaryKeyColumn(ordinal = 3, type = PrimaryKeyType.CLUSTERED)
    private TravelMode travelMode;
    @PrimaryKeyColumn(ordinal = 4, type = PrimaryKeyType.CLUSTERED)
    private Instant journeyDate;

    private double sourceLat;
    private double sourceLon;
    private double destinationLat;
    private double destinationLon;

    private Integer durationInSeconds;
    private Integer idealDurationInSeconds;
    private String polyline;
    private Integer distanceInMeters;

}
