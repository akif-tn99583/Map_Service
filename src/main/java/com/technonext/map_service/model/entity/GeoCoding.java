package com.technonext.map_service.model.entity;

import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.enums.PlaceSource;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "geo-coding")
public class GeoCoding {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private Double latitude;
    private Double longitude;
    private String address;
    private String placeId;
    private int searchScore;
    @ElementCollection
    @Enumerated(EnumType.STRING)
    private List<PlaceCategory> category;
    @Enumerated(EnumType.STRING)
    private PlaceSource source;
}
