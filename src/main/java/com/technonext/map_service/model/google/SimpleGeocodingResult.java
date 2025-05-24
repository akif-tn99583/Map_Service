package com.technonext.map_service.model.google;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
public class SimpleGeocodingResult {
    public String formatted_address;
    public SimpleGeometry geometry;
    public List<String> types; // Just strings - no enum issues!
}