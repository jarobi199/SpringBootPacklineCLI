package io.packline.menu;

import io.packline.enums.AlertType;
import io.packline.enums.TripType;
import io.packline.interfaces.IMenu;
import io.packline.model.Trip;
import io.packline.service.AlertService;
import io.packline.service.TripService;
import io.packline.util.InputHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AlertsMenu implements IMenu {

    private final AlertService alertService;
    private final TripService tripService;

    public AlertsMenu(AlertService alertService,  TripService tripService) {
        this.alertService = alertService;
        this.tripService = tripService;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {
                case 1 -> viewAllAlerts();
                case 2 -> filterByAlertType(AlertType.GEAR_GAP);
                case 3 -> filterByAlertType(AlertType.PACK_WEIGHT);
                case 4 -> filterByAlertType(AlertType.RESUPPLY_GAP);
                case 5 -> checkSingleTrip();
            }
        }
        while (choice != 0);
    }

    public void checkSingleTrip() {
        Trip trip = tripService.listPlannedTripsAndSelect(TripType.NONE);
        if (trip != null) {
            alertService.displayAlerts(List.of(trip), null);
        }
    }

    public void filterByAlertType(AlertType alertType) {
        alertService.displayAlerts(alertType);
    }

    public void viewAllAlerts() {
        alertService.displayAlerts(null);
    }

    public void printOptions() {
        System.out.println();
        System.out.println("[1] View all alerts");
        System.out.println("[2] Gear gap alerts");
        System.out.println("[3] Pack weight alerts");
        System.out.println("[4] Resupply gap alerts");
        System.out.println("[5] Check single trip");
        System.out.println("[0] Back");
        System.out.println("Please make a selection:");
    }

}
