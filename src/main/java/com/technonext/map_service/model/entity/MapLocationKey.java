//package com.technonext.map_service.model.entity;
//
//import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
//import org.springframework.data.cassandra.core.mapping.PrimaryKeyClass;
//import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
//
//@PrimaryKeyClass
//public class MapLocationKey {
//    @PrimaryKeyColumn(name = "week_of_year", type = PrimaryKeyType.PARTITIONED)
//    private int weekOfYear;
//
//    @PrimaryKeyColumn(name = "h3_cell_index", ordinal = 0, type = PrimaryKeyType.CLUSTERED)
//    private String h3CellIndex;
//
//    @PrimaryKeyColumn(name = "place_id", ordinal = 1, type = PrimaryKeyType.CLUSTERED)
//    private String placeId;
//}
