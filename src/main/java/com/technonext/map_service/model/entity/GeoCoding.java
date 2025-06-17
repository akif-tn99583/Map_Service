package com.technonext.map_service.model.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class GeoCoding {

//    @PrimaryKey
//    private UUID id; // No auto-generation — must set manually
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    @Column("place_id")
    private String placeId;

    private String name;
    private Double latitude;
    private Double longitude;
    private String normalizedLatLon;

//    @Column("h3_cell_index")
    private String h3CellIndex;

//    @Column("search_score")
    private int searchScore;

    // Flattened list of strings (enums stored as strings)
//    @Column("category")
    private List<String> category;


//    @Column("source")
    private String source; // Store enum as String
}
