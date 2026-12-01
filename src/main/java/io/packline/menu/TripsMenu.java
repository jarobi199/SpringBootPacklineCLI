package io.packline.menu;

import io.packline.enums.TrailDifficulty;
import io.packline.enums.TripType;
import io.packline.interfaces.IMenu;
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
            }
        }
        while (choice != 0);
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
        tripService.displayAllTrips();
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
