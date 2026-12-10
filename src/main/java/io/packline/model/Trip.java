package io.packline.model;

import io.packline.enums.GearCategory;
import io.packline.enums.TripStatus;
import io.packline.enums.TripType;
import io.packline.interfaces.Summarizable;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Document(collection = "trips")
public abstract class Trip implements Summarizable {
    @Id
    protected String id;
    protected String userId;
    protected String name;
    protected String trailhead;
    protected LocalDate tripDate;
    protected double distanceKm;
    protected int elevationGainM;
    protected TripStatus status;
    protected String notes;
    protected List<PackingEntry> packingList = new ArrayList<>();

    public Trip() {
        //No argument constructor
    }

    public Trip(String userId, String name, String trailhead, LocalDate tripDate, double distanceKm, int elevationGainM, TripStatus status, String notes) {
        this.userId = userId;
        this.name = name;
        this.trailhead = trailhead;
        this.tripDate = tripDate;
        this.distanceKm = distanceKm;
        this.elevationGainM = elevationGainM;
        this.status = status;
        this.notes = notes;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTrailhead() {
        return trailhead;
    }

    public void setTrailhead(String trailhead) {
        this.trailhead = trailhead;
    }

    public LocalDate getTripDate() {
        return tripDate;
    }

    public void setTripDate(LocalDate tripDate) {
        this.tripDate = tripDate;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public int getElevationGainM() {
        return elevationGainM;
    }

    public void setElevationGainM(int elevationGainM) {
        this.elevationGainM = elevationGainM;
    }

    public TripStatus getStatus() {
        return status;
    }

    public void setStatus(TripStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<PackingEntry> getPackingList() {
        return packingList;
    }

    public void setPackingList(List<PackingEntry> packingList) {
        this.packingList = packingList;
    }

    public boolean isUpcoming() {
        return TripStatus.PLANNED.equals(getStatus()) && !getTripDate().isBefore(LocalDate.now());
    }

    public Set<GearCategory> getPackingListCategories() {
        Set<GearCategory> categories = EnumSet.noneOf(GearCategory.class);
        packingList.forEach(e -> categories.add(e.getGearCategory()));
        return categories;
    }

    public int getTotalPackedWeightGrams() {
        return packingList.stream()
                .mapToInt(PackingEntry::getLineWeightGrams)
                .sum();
    }

    //Total base weight excludes consumables (food, fuel, water)
    public int getTotalBaseWeightGrams() {
        return packingList.stream()
                .filter(e -> !e.isConsumable())
                .mapToInt(PackingEntry::getLineWeightGrams)
                .sum();
    }

    public int getConsumableWeightGrams() {
        return packingList.stream()
                .filter(PackingEntry::isConsumable)
                .mapToInt(PackingEntry::getLineWeightGrams)
                .sum();
    }

    public String getDetails() {
        return "Name: " + name + "\n" +
                "Trailhead: " + trailhead + "\n" +
                "Trip Date: " + tripDate + "\n" +
                "Distance (km): " + distanceKm + "\n" +
                "Elevation Gain (m): " + elevationGainM + "\n" +
                "Status: " + status + "\n" +
                "Notes: " + notes + "\n";
    }

    public String getPackingProgressMessage() {
        return getNumberOfPackedGearItems()+ " of " + getRequiredGearCategories().size() + " gear items packed.";
    }

    public long getNumberOfPackedGearItems() {
        return packingList.stream().filter(PackingEntry::isPacked).count();
    }

    @Override
    public String getLabel() {
        return name + " - " + getTripType() + " (" + tripDate + ")";
    }

    public abstract Set<GearCategory> getRequiredGearCategories();

    public abstract TripType getTripType();

}
