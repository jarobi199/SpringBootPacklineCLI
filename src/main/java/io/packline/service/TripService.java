package io.packline.service;

import io.github.kusoroadeolu.clique.Clique;
import io.github.kusoroadeolu.clique.components.Table;
import io.github.kusoroadeolu.clique.configuration.TableType;
import io.packline.alert.AlertManager;
import io.packline.authentication.SessionContext;
import io.packline.enums.TrailDifficulty;
import io.packline.enums.TripStatus;
import io.packline.enums.TripType;
import io.packline.model.*;
import io.packline.repository.GearItemRepository;
import io.packline.repository.TripRepository;
import io.packline.util.InputHandler;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class TripService {

    private final TripRepository tripRepository;
    private final GearItemRepository gearItemRepository;

    public TripService(TripRepository tripRepository, GearItemRepository gearItemRepository) {
        this.tripRepository = tripRepository;
        this.gearItemRepository = gearItemRepository;
    }

    public List<Trip> findByUserIdAndStatus(String userId, TripStatus status) {
        return tripRepository.findByUserIdAndStatus(userId, status);
    }

    public void listUpcomingTrips() {
        List<Trip> trips = tripRepository.findByUserId(SessionContext.getUser().getId()).stream().filter(Trip::isUpcoming)
                .sorted(Comparator.comparing(Trip::getTripDate)).toList();
        if (trips.isEmpty()) {
            System.out.println("No trips found");
        }
        else
        {
            System.out.println("| UPCOMING TRIPS |");
            Table tripTable = Clique.table(TableType.BOX_DRAW)
                    .headers(
                            "[*blue, bold]NAME[/]",
                            "[*blue, bold]TRAILHEAD[/]",
                            "[*blue, bold]TYPE[/]",
                            "[*blue, bold]DATE[/]",
                            "[*blue, bold]DISTANCE (KM)[/]",
                            "[*blue, bold]STATUS[/]",
                            "[*blue, bold]DAYS UNTIL TRIP[/]",
                            "[*blue, bold]PACKING PROGRESS[/]"
                    );
            trips.forEach(trip -> {
                long daysUntilTrip = ChronoUnit.DAYS.between(LocalDate.now(), trip.getTripDate());
                tripTable.row(trip.getName(), trip.getTrailhead(), trip.getTripType().name(), trip.getTripDate().toString(), String.valueOf(trip.getDistanceKm()), trip.getStatus().name(), String.valueOf(daysUntilTrip), trip.getPackingProgressMessage());
            });
            tripTable.render();
        }
    }

    public void displayAllTrips(int filter, String value) {
        List<Trip> trips = new ArrayList<>();

        switch (filter) {
            case 1 -> trips = tripRepository.findByUserId(SessionContext.getUser().getId()).stream().sorted(Comparator.comparing(Trip::getTripDate).reversed()).toList();
            case 2 -> trips = tripRepository.findByUserId(SessionContext.getUser().getId()).stream().filter(t -> t.getTripType().equals(TripType.valueOf(value))).sorted(Comparator.comparing(Trip::getTripDate).reversed()).toList();
            case 3 -> trips = tripRepository.findByUserId(SessionContext.getUser().getId()).stream().filter(t -> t.getStatus().equals(TripStatus.valueOf(value))).sorted(Comparator.comparing(Trip::getTripDate).reversed()).toList();
        }

      if (trips.isEmpty()) {
          System.out.println("No trips found");
      }
      else
      {
          displayTrips(trips);
      }
    }

    public void displayTrips(List<Trip> trips) {
        System.out.println("| LIST OF TRIPS |");
        Table tripTable = Clique.table(TableType.BOX_DRAW)
                .headers(
                        "[*blue, bold]NAME[/]",
                        "[*blue, bold]TRAILHEAD[/]",
                        "[*blue, bold]TYPE[/]",
                        "[*blue, bold]DATE[/]",
                        "[*blue, bold]DISTANCE (KM)[/]",
                        "[*blue, bold]STATUS[/]",
                        "[*blue, bold]ALERT[/]"
                );
        trips.forEach(trip -> {
            String alertMessage = LocalDate.now().isAfter(trip.getTripDate()) && (TripStatus.PLANNED.equals(trip.getStatus()))
                    ? AlertManager.showWarning("The planned hiking date has already passed! Mark this trip as complete or canceled.") : "";
            tripTable.row(trip.getName(), trip.getTrailhead(), trip.getTripType().name(), trip.getTripDate().toString(), String.valueOf(trip.getDistanceKm()), trip.getStatus().name(), alertMessage);
        });
        tripTable.render();
    }

    public void addDayHike(String name, String trailhead, LocalDate tripDate, double distance, int elevation, String notes,  int estimatedHours, TrailDifficulty trailDifficulty) {
        if(validateTrip(tripDate, distance, 1)) {
            DayHike dayHike = new DayHike(SessionContext.getUser().getId(), name, trailhead, tripDate, distance, elevation, TripStatus.PLANNED, notes, estimatedHours, trailDifficulty);
            tripRepository.save(dayHike);
            System.out.println("The daily hike trip has been added successfully!");
        }
        else
        {
            System.out.println("The daily hike trip is invalid and could not be added.");
        }
    }

    public void addBackpacking(String name, String trailhead, LocalDate tripDate, double distance, int elevation, String notes, int nights) {
        if(validateTrip(tripDate, distance, nights)) {
            BackpackingTrip backpackingTrip = new BackpackingTrip(SessionContext.getUser().getId(), name, trailhead, tripDate, distance, elevation, TripStatus.PLANNED, notes, nights);
            tripRepository.save(backpackingTrip);
            System.out.println("The backpacking trip has been added successfully!");
        }
        else
        {
            System.out.println("The backpacking trip is invalid and could not be added.");
        }
    }

    public Trip listAllTripsAndSelect() {
        Trip trip = null;
        List<Trip> trips = tripRepository.findByUserId(SessionContext.getUser().getId());

        if (trips.isEmpty()) {
            System.out.println("There are no trips available.");
        }
        else
        {
            trip = InputHandler.selectFromList(trips, "Select a trip:");
        }

        return trip;
    }

    public Trip listPlannedTripsAndSelect(TripType tripType) {
        Trip trip = null;
        List<Trip> trips;

        if(TripType.NONE.equals(tripType)) {
            trips = tripRepository.findByUserIdAndStatus(SessionContext.getUser().getId(), TripStatus.PLANNED);
        }
        else
        {
            trips = tripRepository.findByUserIdAndStatus(SessionContext.getUser().getId(), TripStatus.PLANNED)
                    .stream().filter(t -> t.getTripType().equals(tripType)).toList();
        }

        if (trips.isEmpty()) {
            System.out.println("There are no trips available.");
        }
        else
        {
            trip = InputHandler.selectFromList(trips, "Select a trip:");
        }

        return trip;
    }

    private boolean validateTrip(LocalDate date, double distance, int nights) {
        return (date.isAfter(LocalDate.now().minusDays(1))) && (distance > 0) && (nights >= 1);
    }

    public void completeOrCancel(Trip trip, TripStatus tripStatus) {
        trip.setStatus(tripStatus);
        tripRepository.save(trip);
    }

    public void displayDetails(Trip trip) {
        System.out.println("| TRIP DETAILS |");
        System.out.println(trip.getDetails());
        displayPackingLists(trip.getPackingList());
    }

    public void addResupplyPoint(BackpackingTrip backpackingTrip, String name, double distance, String notes) {
        ResupplyPoint resupplyPoint = new ResupplyPoint(name, distance, notes);
        backpackingTrip.getResupplyPoints().add(resupplyPoint);
        backpackingTrip.setResupplyPoints(
                backpackingTrip.getResupplyPoints().stream().sorted(Comparator.comparing(ResupplyPoint::kmFromTrailhead)).toList());
        tripRepository.save(backpackingTrip);
    }

    public PackingEntry listPackingEntryAndSelect(Trip trip) {
        PackingEntry packingEntry = null;
        List<PackingEntry> packingList = trip.getPackingList();
        if (packingList.isEmpty()) {
            System.out.println("The packing list is empty.");
        }
        else
        {
            packingEntry = InputHandler.selectFromList(packingList, "Select a packing entry:");
        }

        return packingEntry;
    }

    public ResupplyPoint listResupplyPointsAndSelect(BackpackingTrip backpackingTrip) {
        ResupplyPoint resupplyPoint = null;
        List<ResupplyPoint> resupplyPoints =backpackingTrip.getResupplyPoints();
        if (resupplyPoints.isEmpty()) {
            System.out.println("There are no resupply points available.");
        }
        else
        {
            resupplyPoint = InputHandler.selectFromList(resupplyPoints, "Select a resupply point:");
        }

        return resupplyPoint;
    }

    public void removeResupplyPoint(BackpackingTrip backpackingTrip,  ResupplyPoint resupplyPoint) {
        backpackingTrip.getResupplyPoints().remove(resupplyPoint);
        tripRepository.save(backpackingTrip);
    }

    public void editDayHike(DayHike dayHike, String name, String trailhead, LocalDate tripDate, double distance, int elevation, String notes, int estimatedHours, TrailDifficulty trailDifficulty) {
        dayHike.setName(name);
        dayHike.setTrailhead(trailhead);
        dayHike.setTripDate(tripDate);
        dayHike.setDistanceKm(distance);
        dayHike.setElevationGainM(elevation);
        dayHike.setNotes(notes);
        dayHike.setEstimatedHours(estimatedHours);
        dayHike.setTrailDifficulty(trailDifficulty);

        tripRepository.save(dayHike);
    }

    public void editBackpacking(BackpackingTrip backpackingTrip, String name, String trailhead, LocalDate tripDate, double distance, int elevation, String notes, int nights) {
        backpackingTrip.setName(name);
        backpackingTrip.setTrailhead(trailhead);
        backpackingTrip.setTripDate(tripDate);
        backpackingTrip.setDistanceKm(distance);
        backpackingTrip.setElevationGainM(elevation);
        backpackingTrip.setNotes(notes);
        backpackingTrip.setNights(nights);

        tripRepository.save(backpackingTrip);
    }

    public void addGear(Trip trip, GearItem gearItem, int quantity) {
        PackingEntry packingEntry = trip.getPackingList().stream().filter(p -> gearItem.getId().equals(p.getGearItemId())).findFirst().orElse(null);
        if (packingEntry == null) {
            packingEntry = new PackingEntry(gearItem.getId(), quantity, false, gearItem.getName(), gearItem.getCategory(), gearItem.getWeightGrams(), gearItem.isConsumable());
            trip.getPackingList().add(packingEntry);
        }
        else
        {
            packingEntry.setQuantity(packingEntry.getQuantity() + quantity);
        }

        tripRepository.save(trip);
    }

    public void displayPackingLists(List<PackingEntry> packingEntries) {
        if (packingEntries.isEmpty()) {
            System.out.println("There are no packings lists in this trip.");
        }
        else
        {
            System.out.println("| PACKING LIST |");
            Table packingListTable = Clique.table(TableType.BOX_DRAW)
                    .headers(
                            "[*blue, bold]GEAR NAME[/]",
                            "[*blue, bold]GEAR CATEGORY[/]",
                            "[*blue, bold]QUANTITY[/]",
                            "[*blue, bold]WEIGHT (GRAMS)[/]",
                            "[*blue, bold]CONSUMABLE?[/]",
                            "[*blue, bold]PACKED[/]"
                    );
            packingEntries.forEach(packingEntry -> {
                String packed = packingEntry.isPacked() ? "✓" : "";
                packingListTable.row(packingEntry.getGearName(), packingEntry.getGearCategory().name(), String.valueOf(packingEntry.getQuantity()), String.valueOf(packingEntry.getWeightGrams()), String.valueOf(packingEntry.isConsumable()), packed);
            });
            packingListTable.render();
        }
    }

    public void viewPackingList(Trip trip) {
        displayPackingLists(trip.getPackingList());
        System.out.println("TOTAL BASE WEIGHT: " + trip.getTotalBaseWeightGrams() + "g");
        System.out.println("TOTAL  WEIGHT: " + trip.getTotalWeightGrams() + "g");
        System.out.println("TOTAL CONSUMABLE WEIGHT: " + trip.getConsumableWeightGrams() + "g");
        System.out.println("PACKING PROGRESS: " + trip.getPackingProgressMessage());
    }

    public void markPackedUnpacked(Trip trip, PackingEntry packingEntry, int choice, String newStatus) {
        if (choice == 1) {
            packingEntry.setPacked(!packingEntry.isPacked());
            System.out.println("The packing entry has been marked as " + newStatus + "!");
        }
        else if (choice == 2) {
            trip.getPackingList().forEach(p -> p.setPacked(true));
            System.out.println("The packing entries have been marked as packed!");
        }

        tripRepository.save(trip);
    }

    public void removeGearFromTrip(Trip trip, PackingEntry packingEntry) {
        trip.getPackingList().remove(packingEntry);
        tripRepository.save(trip);
    }

    public void copyPackingList(Trip sourceTrip, Trip targetTrip) {
        List<PackingEntry> targetPackingEntries = targetTrip.getPackingList();
        List<GearItem> retiredGear = new ArrayList<>();

        for (PackingEntry packingEntry : sourceTrip.getPackingList()) {
            GearItem gearItem = gearItemRepository.findById(packingEntry.getGearItemId()).orElse(null);
            if (gearItem != null) {
                Optional<PackingEntry> existingPackingEntryOptional;
                if(gearItem.isRetired()) {
                    retiredGear.add(gearItem);
                }
                else if((existingPackingEntryOptional = targetPackingEntries.stream().filter(pe -> pe.getGearItemId().equals(gearItem.getId())).findFirst()).isPresent()) {
                    PackingEntry existingPackingEntry = existingPackingEntryOptional.get();
                    existingPackingEntry.setQuantity(existingPackingEntry.getQuantity() + packingEntry.getQuantity());
                    existingPackingEntry.setGearName(gearItem.getName());
                    existingPackingEntry.setGearCategory(gearItem.getCategory());
                    existingPackingEntry.setWeightGrams(gearItem.getWeightGrams());
                    existingPackingEntry.setConsumable(gearItem.isConsumable());
                }
                else
                {
                    packingEntry.setGearName(gearItem.getName());
                    packingEntry.setGearCategory(gearItem.getCategory());
                    packingEntry.setWeightGrams(gearItem.getWeightGrams());
                    packingEntry.setConsumable(gearItem.isConsumable());
                    packingEntry.setPacked(false);
                    targetPackingEntries.add(packingEntry);
                }
            }
        }

        tripRepository.save(targetTrip);

        if(!retiredGear.isEmpty())
        {
            System.out.println("| RETIRED GEAR |");
            System.out.println("| PACKING LIST |");
            Table retiredGearTable = Clique.table(TableType.BOX_DRAW)
                    .headers(
                            "[*blue, bold]GEAR NAME[/]",
                            "[*blue, bold]GEAR CATEGORY[/]"
                    );
            retiredGear.forEach(g -> retiredGearTable.row(g.getName(), g.getCategory().name()));
            retiredGearTable.render();

        }
    }

}
