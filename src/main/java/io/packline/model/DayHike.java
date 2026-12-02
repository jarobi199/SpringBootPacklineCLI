package io.packline.model;

import io.packline.enums.GearCategory;
import io.packline.enums.TrailDifficulty;
import io.packline.enums.TripStatus;
import io.packline.enums.TripType;

import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class DayHike extends Trip {
    private int estimatedHours;
    private TrailDifficulty trailDifficulty;

    public DayHike() {
        //No argument constructor
    }

    public DayHike(String userId, String name, String trailhead, LocalDate tripDate, double distanceKm, int elevationGainM, TripStatus status, String notes, int estimatedHours, TrailDifficulty trailDifficulty) {
        super(userId, name, trailhead, tripDate, distanceKm, elevationGainM, status, notes);
        this.estimatedHours = estimatedHours;
        this.trailDifficulty = trailDifficulty;
    }

    private static final Set<GearCategory> REQUIRED = Collections.unmodifiableSet(
            EnumSet.of(GearCategory.HYDRATION, GearCategory.NAVIGATION, GearCategory.FIRST_AID, GearCategory.SUN_PROTECTION, GearCategory.FOOD));

    public int getEstimatedHours() {
        return estimatedHours;
    }

    public void setEstimatedHours(int estimatedHours) {
        this.estimatedHours = estimatedHours;
    }

    public TrailDifficulty getTrailDifficulty() {
        return trailDifficulty;
    }

    public void setTrailDifficulty(TrailDifficulty trailDifficulty) {
        this.trailDifficulty = trailDifficulty;
    }

    @Override
    public Set<GearCategory> getRequiredGearCategories() {
        return REQUIRED;
    }

    @Override
    public TripType getTripType() {
        return TripType.DAY_HIKE;
    }

    @Override
    public String getLabel() {
        return name + " (" + tripDate + ")";
    }

    @Override
    public String getDetails() {
        return super.getDetails() +
                "Estimated Hours: " + estimatedHours + "\n" +
                "Trail Difficulty: " + trailDifficulty + "\n";
    }
}
