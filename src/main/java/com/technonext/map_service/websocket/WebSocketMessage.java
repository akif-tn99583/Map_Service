package com.technonext.map_service.websocket;

import com.technonext.map_service.common.constant.enums.WebSocketMessageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessage {
    private WebSocketMessageType type;       // e.g., "ROUTE_UPDATE", "ALERT"
    private String content;    // e.g., route data or notification message
}
