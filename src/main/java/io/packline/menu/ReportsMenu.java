package io.packline.menu;

import io.packline.interfaces.IMenu;

import io.packline.model.Trip;
import io.packline.repository.TripRepository;
import io.packline.service.ReportsService;
import io.packline.service.TripService;
import io.packline.util.InputHandler;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ReportsMenu implements IMenu {

    private final TripService tripService;
    private final ReportsService reportsService;
    private final TripRepository tripRepository;

    public ReportsMenu(TripService tripService, ReportsService reportsService, TripRepository tripRepository) {
        this.tripService = tripService;
        this.reportsService = reportsService;
        this.tripRepository = tripRepository;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {
                case 1 -> packWeightBreakdown();
                case 2 -> mostUsedGear();
                case 3 -> showHeaviestItems();
                case 4 -> tripSummaryByType();
            }
        }
        while (choice != 0);
    }

    private void tripSummaryByType() {
        reportsService.tripSummaryByType();
    }

    public void mostUsedGear() {
      reportsService.mostUsedGear();
    }

    public void showHeaviestItems() {
        reportsService.showHeaviestItems();
    }

    public void packWeightBreakdown() {
        Trip trip = tripService.listAllTripsAndSelect();
        if (trip != null) {
            reportsService.packWeightBreakdown(trip);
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

