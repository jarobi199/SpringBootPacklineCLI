package io.packline.model;

import io.github.kusoroadeolu.clique.Clique;
import io.github.kusoroadeolu.clique.components.Table;
import io.github.kusoroadeolu.clique.configuration.TableType;
import io.packline.enums.GearCategory;
import io.packline.enums.TripStatus;
import io.packline.enums.TripType;

import java.time.LocalDate;
import java.util.*;

public class BackpackingTrip extends Trip {
    private int nights;
    private List<ResupplyPoint> resupplyPoints = new ArrayList<>();

    public BackpackingTrip() {
        //No argument constructor
    }

    public BackpackingTrip(String userId, String name, String trailhead, LocalDate tripDate, double distanceKm, int elevationGainM, TripStatus status, String notes,  int nights) {
        super(userId, name, trailhead, tripDate, distanceKm, elevationGainM, status, notes);
        this.nights = nights;
    }

    private static final Set<GearCategory> REQUIRED = Collections.unmodifiableSet(
        EnumSet.of(GearCategory.PACK, GearCategory.SHELTER, GearCategory.SLEEP_SYSTEM,
                   GearCategory.HYDRATION, GearCategory.WATER_TREATMENT, GearCategory.COOKING,
                   GearCategory.FOOD, GearCategory.NAVIGATION, GearCategory.LIGHTING,
                   GearCategory.FIRST_AID, GearCategory.EMERGENCY));

    public int getNights() {
        return nights;
    }

    public void setNights(int nights) {
        this.nights = nights;
    }

    public List<ResupplyPoint> getResupplyPoints() {
        return resupplyPoints;
    }

    public void setResupplyPoints(List<ResupplyPoint> resupplyPoints) {
        this.resupplyPoints = resupplyPoints;
    }

    @Override
    public Set<GearCategory> getRequiredGearCategories() {
        return REQUIRED;
    }

    @Override
    public TripType getTripType() {
        return TripType.BACKPACKING;
    }

    @Override
    public String getDetails() {
        return super.getDetails() +
                "Number of nights: " + nights + "\n" +
                ((resupplyPoints.isEmpty()) ? "" :  "\nRESUPPLY POINTS: " + "\n" + displayResupplyPoints());
    }

    private String displayResupplyPoints() {
        Table resupplyTable = Clique.table(TableType.BOX_DRAW)
                .headers(
                        "[*blue, bold]NAME[/]",
                        "[*blue, bold]KM FROM TRAILHEAD[/]",
                        "[*blue, bold]NOTES[/]"
                );
        resupplyPoints.forEach(r -> resupplyTable.row(r.name(), String.valueOf(r.kmFromTrailhead()), r.notes()));

        return resupplyTable.get();
    }

}