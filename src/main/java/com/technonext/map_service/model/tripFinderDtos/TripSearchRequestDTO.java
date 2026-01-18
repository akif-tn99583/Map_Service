package com.technonext.map_service.model.tripFinderDtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;


@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TripSearchRequestDTO {

    @JsonProperty("trip_search_id")
    private UUID tripSearchId;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("source_location")
    private LocationDTO sourceLocation;

    @JsonProperty("pickup")
    private LocationDTO pickup;

    @JsonProperty("drop")
    private LocationDTO drop;

    @JsonProperty("destination")
    private LocationDTO destination;

    @JsonProperty("stoppages")
    private List<LocationDTO> stoppages;

    @JsonProperty("description")
    private String description;

    @JsonProperty("trip_details")
    private TripDetails tripDetails;

//    @JsonProperty("city")
//    private CityResponseDTO city;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TripDetails {

        @JsonProperty("passenger_type")
        private PassengerType passengerType;

        @JsonProperty("pickup_time")
        private Instant pickupTime;

        @JsonProperty("trip_type")
        private TripType tripType;

        @JsonProperty("suggested_service_id")
        private String suggestedServiceId;

        @JsonProperty("service_type_id")
        private Long serviceTypeId;

        @JsonProperty("service_type")
        private ServiceType serviceType;

        @JsonProperty("service_category")
        private ServiceCategory serviceCategory;

        @JsonProperty("schedule_type")
        private ScheduleType scheduleType;

        @JsonProperty("booking_type")
        @Schema(defaultValue = "one_way")
        private BookingType bookingType;

    }

}
