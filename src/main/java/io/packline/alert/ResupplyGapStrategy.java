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
        Optional<AlertResult> optionalAlertResult = Optional.empty();
        Map<Double, String> distanceMap = new LinkedHashMap<>();

        distanceMap.put(0.0, "the start");
        backpackingTrip.getResupplyPoints().stream().sorted(Comparator.comparing(ResupplyPoint::kmFromTrailhead)).forEach(
                resupplyPoint -> {
                    distanceMap.put(resupplyPoint.kmFromTrailhead(), resupplyPoint.name());
                });
        distanceMap.put(backpackingTrip.getDistanceKm(), "the end");

        List<Map.Entry<Double, String>> entryList = new ArrayList<>(distanceMap.entrySet());
        int index = 0;
        int maxSupplyGap = SessionContext.getUser().getMaxResupplyGapKm();
        while (index < (entryList.size() - 1)) {
            double start = entryList.get(index).getKey();
            double end = entryList.get(index + 1).getKey();
            if ((end - start) > maxSupplyGap) {
                String message = "You have exceeded the maximum resupply gap between " + entryList.get(index).getValue() + " and " + entryList.get(index + 1).getValue() + ".";
                optionalAlertResult = Optional.of(new AlertResult(trip, AlertType.RESUPPLY_GAP, message));
                break;
            }
            index++;
        }

        return optionalAlertResult;
    }

}
