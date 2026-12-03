package io.packline.alert;

import io.packline.authentication.SessionContext;
import io.packline.enums.AlertType;
import io.packline.enums.TripType;
import io.packline.interfaces.AlertStrategy;
import io.packline.model.Trip;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PackWeightStrategy implements AlertStrategy {

    @Override
    public boolean supports(Trip trip) {
        return TripType.BACKPACKING.equals(trip.getTripType()) && trip.isUpcoming();
    }

    @Override
    public Optional<AlertResult> evaluate(Trip trip) {
        Optional<AlertResult> alertResultOptional = Optional.empty();
        int limit = SessionContext.getUser().getBaseWeightLimitGrams();
        int base  = trip.getTotalBaseWeightGrams();

        if (base > limit) {
            alertResultOptional = Optional.of(new AlertResult(trip, AlertType.PACK_WEIGHT,
                    String.format("Base weight %,d g exceeds limit of %,d g by %,d g", base, limit, base - limit)));
        }

        return alertResultOptional;
    }
}