//package com.technonext.map_service.model.entity;
//
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//import org.springframework.data.cassandra.core.mapping.PrimaryKey;
//import org.springframework.data.cassandra.core.mapping.Table;
//
//import java.util.List;
//
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//@Table("map_locations_raw")
//public class MapLocation {
//
//    @PrimaryKey
//    private MapLocationKey key;
//
//    private String name;
//    private Double latitude;
//    private Double longitude;
//    private String normalizedLatLon;
//    private int searchScore;
//    private List<String> category;
//    private String source;
//}
