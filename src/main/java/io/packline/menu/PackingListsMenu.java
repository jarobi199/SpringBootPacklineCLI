package io.packline.menu;

import io.packline.enums.TripType;
import io.packline.interfaces.IMenu;
import io.packline.model.GearItem;
import io.packline.model.PackingEntry;
import io.packline.model.Trip;
import io.packline.service.GearItemService;
import io.packline.service.TripService;
import io.packline.util.InputHandler;
import org.springframework.stereotype.Component;

@Component
public class PackingListsMenu implements IMenu {

    private final TripService tripService;
    private final GearItemService gearItemService;

    public PackingListsMenu(TripService tripService, GearItemService gearItemService) {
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
                case 1 -> viewPackingLists();
                case 2 -> addGearToTrip();
                case 3 -> removeGearFromTrip();
                case 4 -> markPackedUnpacked();
                case 5 -> copyListFromAnotherTrip();
            }
        }
        while (choice != 0);
    }

    public void copyListFromAnotherTrip(){
        System.out.println("SOURCE TRIP:");
        Trip sourceTrip = tripService.listAllTripsAndSelect();
        System.out.println("TARGET TRIP:");
        Trip targeTrip = tripService.listPlannedTripsAndSelect(TripType.NONE);
        tripService.copyPackingList(sourceTrip, targeTrip);
    }

    public void removeGearFromTrip() {
        Trip trip = tripService.listPlannedTripsAndSelect(TripType.NONE);
        if (trip != null) {
            PackingEntry packingEntry = tripService.listPackingEntryAndSelect(trip);
            if (packingEntry != null) {
                System.out.println("Are you sure you want to remove this packing entry? (Y/N):");
                boolean answer = InputHandler.getBooleanInput();
                if (answer) {
                    tripService.removeGearFromTrip(trip, packingEntry);
                    System.out.println("The  packing entry has been successfully removed from the trip!");
                }
            }
        }
    }

    public void markPackedUnpacked() {
        Trip trip = tripService.listPlannedTripsAndSelect(TripType.NONE);
        if (trip != null) {
            PackingEntry packingEntry = tripService.listPackingEntryAndSelect(trip);
            if (packingEntry != null) {
                String newStatus = packingEntry.isPacked() ? "unpacked" : "packed";
                System.out.println("[1] Mark as " +  newStatus);
                System.out.println("[2] Mark all packed");
                System.out.println("Please make a selection:");
                int choice  = InputHandler.getIntegerInput();

                tripService.markPackedUnpacked(trip, packingEntry, choice, newStatus);
            }
        }
    }

    public void viewPackingLists() {
        //TODO: List only upcoming trips
        Trip trip = tripService.listPlannedTripsAndSelect(TripType.NONE);
        if (trip != null) {
            tripService.viewPackingList(trip);
        }
    }

    public void addGearToTrip() {
        Trip trip = tripService.listPlannedTripsAndSelect(TripType.NONE);
        if (trip != null) {
            GearItem gearItem = gearItemService.listGearItemsAndSelect();
            if (gearItem != null) {
                System.out.println("Enter the quantity of the gear item that you would like to add to the trip:");
                int quantity = InputHandler.getIntegerInput();
                tripService.addGear(trip, gearItem, quantity);
                System.out.println("The gear item has been added successfully to the trip!");
            }
        }
    }

    public void printOptions() {
        System.out.println("[1] View packing list");
        System.out.println("[2] Add gear to trip");
        System.out.println("[3] Remove gear from trip");
        System.out.println("[4] Mark packed / unpacked");
        System.out.println("[5] Copy list from another trip");
        System.out.println("[0] Back");
        System.out.println("Please make a selection:");
    }

}
