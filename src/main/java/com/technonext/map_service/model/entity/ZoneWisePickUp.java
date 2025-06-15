package com.technonext.map_service.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("pick_up_map")
public class ZoneWisePickUp {

    @PrimaryKey
    private UUID id;

    @Column("zone_id")
    private String zoneId;

    @Column("pickup_latitude")
    private Double pickupLatitude;

    @Column("pickup_longitude")
    private Double pickupLongitude;
}
