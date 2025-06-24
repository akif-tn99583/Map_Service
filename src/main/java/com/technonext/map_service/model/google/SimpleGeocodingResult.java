package com.technonext.map_service.model.google;

import com.google.maps.model.AddressComponent;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
public class SimpleGeocodingResult {
    public String place_id;
    public String name;
    public String formatted_address;
    public List<SimpleAddressComponent> address_components;
    public SimpleGeometry geometry;
    public List<String> types; // Just strings - no enum issues!
}