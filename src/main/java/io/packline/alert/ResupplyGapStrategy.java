package io.packline.alert;

import io.packline.enums.TripType;
import io.packline.model.Trip;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ResupplyGapStrategy implements AlertStrategy {
    @Override
    public boolean supports(Trip trip) {
        return TripType.BACKPACKING.equals(trip.getTripType()) && trip.isUpcoming();
    }

    @Override
    public Optional<AlertResult> evaluate(Trip trip) {
        return Optional.empty();
    }
}
