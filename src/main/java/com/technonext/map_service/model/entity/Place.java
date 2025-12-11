package com.technonext.map_service.model.entity;

import com.technonext.map_service.common.constant.GoogleConstants;
import com.technonext.map_service.model.enums.PlaceCategory;
import com.technonext.map_service.model.enums.PlaceSource;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.time.LocalDateTime;
import java.util.List;

@SuperBuilder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "places", createIndex = false)
public class Place {

    @Id
    private String id;

    @Field(type =  FieldType.Date, format = {DateFormat.date_hour_minute_second})
    private LocalDateTime createdAt;

    @Field(type =  FieldType.Date, format = {DateFormat.date_hour_minute_second})
    private LocalDateTime updatedAt;

    @Field(type = FieldType.Text)
    private String placeId;

    @Field(type = FieldType.Text, analyzer = "lowercase_analyzer", searchAnalyzer = "lowercase_analyzer")
    private String name;

    @Field(type = FieldType.Text, analyzer = "lowercase_analyzer", searchAnalyzer = "lowercase_analyzer")
    private String address;

    @Field(type = FieldType.Search_As_You_Type, analyzer = "lowercase_analyzer")
    private String suggest;

    @Field(type = FieldType.Keyword)
    private String language = "en";

    @Field(type = FieldType.Keyword)
    private List<PlaceCategory> categories;

    @Field(type = FieldType.Keyword)
    private PlaceSource source;

    @GeoPointField
    private GeoPoint location;

    @Field(type = FieldType.Integer)
    private Integer popularity;
}
