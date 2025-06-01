package com.technonext.map_service.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.cassandra.core.mapping.*;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("geo_coding") // Cassandra tables should be snake_case
public class GeoCoding {

    @PrimaryKey
    private UUID id; // No auto-generation — must set manually

    @Column("place_id")
    private String placeId;

    private String name;
    private Double latitude;
    private Double longitude;
    private String normalizedLatLon;

    @Column("zone_id")
    private String zoneId;

    @Column("search_score")
    private int searchScore;

    // Flattened list of strings (enums stored as strings)
    @Column("category")
    private List<String> category;


    @Column("source")
    private String source; // Store enum as String
}
