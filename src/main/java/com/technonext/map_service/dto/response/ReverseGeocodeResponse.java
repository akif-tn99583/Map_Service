package com.technonext.map_service.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReverseGeocodeResponse {
    private String formattedAddress;
    private String street;
    private String city;
    private String state;
    private String country;
    private String postalCode;
}
