package io.packline.menu;

import io.packline.interfaces.IMenu;
import io.packline.model.Trip;
import io.packline.service.GearItemService;
import io.packline.service.TripService;
import io.packline.util.InputHandler;
import org.springframework.stereotype.Component;

@Component
public class ReportsMenu implements IMenu {

    private final TripService tripService;
    private final GearItemService gearItemService;

    public ReportsMenu(TripService tripService, GearItemService gearItemService) {
        this.tripService = tripService;
        this.gearItemService = gearItemService;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {
                case 1 -> packWeightBreakdown();
            }
        }
        while (choice != 0);
    }

    public void packWeightBreakdown() {
        Trip trip = tripService.listAllTripsAndSelect();
        if (trip != null) {
            tripService.packWeightBreakdown(trip);
        }
    }

    public void printOptions() {
        System.out.println("[1] Pack weight breakdown");
        System.out.println("[2] Most-used gear");
        System.out.println("[3] Heaviest items");
        System.out.println("[4] Trip summary by type");
        System.out.println("[0] Back");
        System.out.println("Please make a selection:");
    }

}

