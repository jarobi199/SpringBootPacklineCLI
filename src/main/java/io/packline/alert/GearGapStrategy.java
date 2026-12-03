package io.packline.alert;

import io.packline.enums.AlertType;
import io.packline.enums.GearCategory;
import io.packline.interfaces.AlertStrategy;
import io.packline.model.Trip;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

@Component
public class GearGapStrategy implements AlertStrategy {

    @Override
    public boolean supports(Trip trip) {
        return trip.isUpcoming();
    }

    @Override
    public Optional<AlertResult> evaluate(Trip trip) {
        Set<GearCategory> missing = EnumSet.noneOf(GearCategory.class);
        missing.addAll(trip.getRequiredGearCategories());
        missing.removeAll(trip.getPackingListCategories());

        if (missing.isEmpty()) return Optional.empty();
        return Optional.of(new AlertResult(trip, AlertType.GEAR_GAP, "Missing: " + missing));
    }
}