package io.packline.menu;

import io.packline.interfaces.IMenu;
import io.packline.service.TripService;
import io.packline.util.InputHandler;
import org.springframework.stereotype.Component;

@Component
public class PackingListsMenu implements IMenu {

    private final TripService tripService;

    public PackingListsMenu(TripService tripService) {
        this.tripService = tripService;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {

            }
        }
        while (choice != 0);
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
