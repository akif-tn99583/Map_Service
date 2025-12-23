package com.technonext.map_service.repository.projections;

public interface MapLocationPartitionProjection {
    Long getWeekOfYear();
    Integer getShard();
}
