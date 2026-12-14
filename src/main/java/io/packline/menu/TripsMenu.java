package io.packline.menu;

import io.packline.enums.TrailDifficulty;
import io.packline.enums.TripStatus;
import io.packline.enums.TripType;
import io.packline.interfaces.IMenu;
import io.packline.model.BackpackingTrip;
import io.packline.model.DayHike;
import io.packline.model.ResupplyPoint;
import io.packline.model.Trip;
import io.packline.service.TripService;
import io.packline.util.InputHandler;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class TripsMenu implements IMenu {

    private final TripService tripService;

    public TripsMenu(TripService tripService) {
        this.tripService = tripService;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {
                case 1 -> listAllTrips();
                case 2 -> listUpcomingTrips();
                case 3 -> planTrip();
                case 4 -> viewTripDetail();
                case 5 -> editTripDetail();
                case 6 -> addResupplyPoint();
                case 7 -> removeResupplyPoint();
                case 8 -> completeCancelTrip();
            }
        }
        while (choice != 0);
    }

    public void editTripDetail() {
        Trip trip = tripService.listPlannedTripsAndSelect(TripType.NONE);
        if (trip != null) {
            System.out.println("Please enter the trip name:");
            String name = InputHandler.getStringInput();
            System.out.println("Please enter the trailhead name:");
            String trailhead = InputHandler.getStringInput();
            System.out.println("Please enter the date of the trip (YYYY-MM-DD):");
            LocalDate tripDate = InputHandler.getDateInput();
            System.out.println("Please enter the trip distance in kilometers:");
            double distance = InputHandler.getDoubleInput();
            System.out.println("Please enter the elevation gain in meters:");
            int elevation = InputHandler.getIntegerInput();
            System.out.println("Please enter the notes:");
            String notes = InputHandler.getStringInput();

            switch(trip.getTripType()) {
                case DAY_HIKE -> {
                    System.out.println("Please enter the estimated number of hours:");
                    int estimatedHours = InputHandler.getIntegerInput();
                    System.out.println("Please enter the trail difficulty (EASY, MODERATE, HARD, STRENUOUS):");
                    TrailDifficulty trailDifficulty = TrailDifficulty.valueOf(InputHandler.getStringInput().toUpperCase());
                    DayHike dayHike = (DayHike) trip;

                    tripService.editDayHike(dayHike, name, trailhead, tripDate, distance, elevation, notes, estimatedHours, trailDifficulty);
                }
                case BACKPACKING -> {
                    System.out.println("Please enter the  number of nights:");
                    int nights = InputHandler.getIntegerInput();
                    BackpackingTrip backpackingTrip = (BackpackingTrip) trip;

                    tripService.editBackpacking(backpackingTrip, name, trailhead, tripDate, distance, elevation, notes, nights);
                }
            }
        }
    }

    public void removeResupplyPoint() {
        Trip trip = tripService.listPlannedTripsAndSelect(TripType.BACKPACKING);
        if (trip != null) {
            BackpackingTrip backpackingTrip = (BackpackingTrip) trip;
            ResupplyPoint resupplyPoint = tripService.listResupplyPointsAndSelect(backpackingTrip);
            if (resupplyPoint != null) {
                System.out.println("Are you sure you want to delete this resupply point? (Y/N):");
                boolean answer = InputHandler.getBooleanInput();
                if(answer) {
                    tripService.removeResupplyPoint(backpackingTrip, resupplyPoint);
                    System.out.println("The resupply point has been removed successfully!");
                }
            }
        }
    }

    public void addResupplyPoint() {
        Trip trip = tripService.listPlannedTripsAndSelect(TripType.BACKPACKING);
        if (trip != null) {
            System.out.println("Please enter the resupply point name:");
            String name = InputHandler.getStringInput();
            System.out.println("Please enter the trip distance in kilometers from the trailhead:");
            double distance = InputHandler.getDoubleInput();
            System.out.println("Please enter the notes:");
            String notes = InputHandler.getStringInput();

            BackpackingTrip backpackingTrip = (BackpackingTrip) trip;
            tripService.addResupplyPoint(backpackingTrip, name, distance, notes);
            System.out.println("The resupply point has been added!");
        }
    }

    public void viewTripDetail() {
        Trip trip = tripService.listAllTripsAndSelect();
        if (trip != null) {
            tripService.displayDetails(trip);
        }
    }

    public void completeCancelTrip() {
        Trip trip = tripService.listPlannedTripsAndSelect(TripType.NONE);
        TripStatus tripStatus = null;
        if (trip != null) {
            System.out.println("[1] Complete trip");
            System.out.println("[2] Cancel trip");
            int choice = InputHandler.getIntegerInput();

            if (choice != 1 && choice != 2) {
                System.out.println("Invalid selection.");
                return;
            }

            System.out.println("Are you sure you want to execute this action? (Y/N):");
            boolean answer = InputHandler.getBooleanInput();
            if (answer) {
                if (choice == 1) {
                    tripStatus = TripStatus.COMPLETED;
                }
                else if (choice == 2) {
                    tripStatus = TripStatus.CANCELLED;
                }

                tripService.completeOrCancel(trip, tripStatus);
                System.out.println("The trip status has been changed to " + tripStatus + ".");
            }
        }
    }

    public void planTrip() {
        System.out.println("Please enter the type of trip (DAY_HIKE, BACKPACKING):");
        TripType tripType = TripType.valueOf(InputHandler.getStringInput().toUpperCase());
        System.out.println("Please enter the trip name:");
        String name = InputHandler.getStringInput();
        System.out.println("Please enter the trailhead name:");
        String trailhead = InputHandler.getStringInput();
        System.out.println("Please enter the date of the trip (YYYY-MM-DD):");
        LocalDate tripDate = InputHandler.getDateInput();
        System.out.println("Please enter the trip distance in kilometers:");
        double distance = InputHandler.getDoubleInput();
        System.out.println("Please enter the elevation gain in meters:");
        int elevation = InputHandler.getIntegerInput();
        System.out.println("Please enter the notes:");
        String notes = InputHandler.getStringInput();

        switch(tripType) {
            case DAY_HIKE -> {
                System.out.println("Please enter the estimated number of hours:");
                int estimatedHours = InputHandler.getIntegerInput();
                System.out.println("Please enter the trail difficulty (EASY, MODERATE, HARD, STRENUOUS):");
                TrailDifficulty trailDifficulty = TrailDifficulty.valueOf(InputHandler.getStringInput().toUpperCase());

                tripService.addDayHike(name, trailhead, tripDate, distance, elevation, notes, estimatedHours, trailDifficulty);
            }
            case BACKPACKING -> {
                System.out.println("Please enter the  number of nights:");
                int nights = InputHandler.getIntegerInput();

                tripService.addBackpacking(name, trailhead, tripDate, distance, elevation, notes, nights);
            }
        }
    }

    public void listUpcomingTrips() {
        tripService.listUpcomingTrips();
    }

    public void listAllTrips() {
        String value = null;
        System.out.println("Please select a filter:");
        System.out.println("[1] No filter");
        System.out.println("[2] Filter by type");
        System.out.println("[3] Filter by status");
        int filter = InputHandler.getIntegerInput();
        if (filter == 2) {
            System.out.println("Please enter the type of trip that you would like to filter by (DAY_HIKE , BACKPACKING):");
            value = InputHandler.getStringInput();
        }
        else if (filter == 3) {
            System.out.println("Please enter the type of status that you would like to filter by (PLANNED, COMPLETED, CANCELLED):");
            value = InputHandler.getStringInput();
        }

        tripService.displayAllTrips(filter, value);
    }

    public void printOptions() {
        System.out.println("[1] List all trips");
        System.out.println("[2] List upcoming trips");
        System.out.println("[3] Plan trip");
        System.out.println("[4] View trip detail");
        System.out.println("[5] Edit trip");
        System.out.println("[6] Add resupply point");
        System.out.println("[7] Remove resupply point");
        System.out.println("[8] Complete / cancel trip");
        System.out.println("[0] Back");
        System.out.println("Please make a selection:");
    }

}
