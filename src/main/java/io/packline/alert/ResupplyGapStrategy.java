package io.packline.alert;

import io.packline.authentication.SessionContext;
import io.packline.enums.AlertType;
import io.packline.enums.TripType;
import io.packline.interfaces.AlertStrategy;
import io.packline.model.BackpackingTrip;
import io.packline.model.ResupplyPoint;
import io.packline.model.Trip;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ResupplyGapStrategy implements AlertStrategy {
    @Override
    public boolean supports(Trip trip) {
        return TripType.BACKPACKING.equals(trip.getTripType()) && trip.isUpcoming();
    }

    @Override
    public Optional<AlertResult> evaluate(Trip trip) {
        BackpackingTrip backpackingTrip = (BackpackingTrip) trip;
        int maxGap = SessionContext.getUser().getMaxResupplyGapKm();

        List<Stop> stops = new ArrayList<>();
        stops.add(new Stop(0.0, "the start"));
        backpackingTrip.getResupplyPoints().stream()
                .sorted(Comparator.comparingDouble(ResupplyPoint::kmFromTrailhead))
                .forEach(p -> stops.add(new Stop(p.kmFromTrailhead(), p.name())));
        stops.add(new Stop(backpackingTrip.getDistanceKm(), "the end"));

        double longestGap = 0;
        Stop from = null, to = null;
        for (int i = 0; i < stops.size() - 1; i++) {
            double gap = stops.get(i + 1).km() - stops.get(i).km();
            if (gap > maxGap && gap > longestGap) {
                longestGap = gap;
                from = stops.get(i);
                to = stops.get(i + 1);
            }
        }
        if (from == null) return Optional.empty();

        return Optional.of(new AlertResult(trip, AlertType.RESUPPLY_GAP,
                "You have exceeded the maximum resupply gap! The longest gap is between "
                        + from.name() + " and " + to.name() + " with a length of " + longestGap + " km."));
    }

    private record Stop(double km, String name) {}

}
