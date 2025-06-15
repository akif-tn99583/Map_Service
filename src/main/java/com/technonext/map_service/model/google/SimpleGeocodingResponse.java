package com.technonext.map_service.model.google;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
public class SimpleGeocodingResponse {
    public String status;
    public List<SimpleGeocodingResult> results;
    public String error_message;
}