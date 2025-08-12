package com.technonext.map_service.validation;

import com.technonext.map_service.model.dto.request.RouteCalculationRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RouteRequestValidator implements ConstraintValidator<ValidRouteRequest, RouteCalculationRequest> {

    @Override
    public void initialize(ValidRouteRequest constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(RouteCalculationRequest request, ConstraintValidatorContext context) {
        if (request == null || request.getFromLat() == null || request.getFromLon() == null ||
                request.getToLat() == null || request.getToLon() == null) {
            return true; // Let @NotNull handle null validation
        }

        // Check if start and destination are the same (within 10 meters approximately)
        double latDiff = Math.abs(request.getFromLat() - request.getToLat());
        double lonDiff = Math.abs(request.getFromLon() - request.getToLon());

        boolean isSameLocation = latDiff < 0.0001 && lonDiff < 0.0001;

        if (isSameLocation) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "Start and destination coordinates are too close (less than 10 meters apart)"
            ).addConstraintViolation();
            return false;
        }

        return true;
    }
}
