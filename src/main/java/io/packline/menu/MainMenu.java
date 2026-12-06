package io.packline.menu;

import io.packline.interfaces.IMenu;
import io.packline.util.InputHandler;
import org.springframework.stereotype.Component;

@Component
public class MainMenu implements IMenu {

    private final AuthenticateMenu authenticateMenu;
    private final SettingsMenu settingsMenu;
    private final AlertsMenu alertsMenu;
    private final TripsMenu tripsMenu;
    private final GearLibraryMenu gearLibraryMenu;
    private final PackingListsMenu packingListsMenu;
    private final ReportsMenu reportsMenu;
    private final GoodbyeMenu goodbyeMenu;

    public MainMenu(AuthenticateMenu authenticateMenu,
                    SettingsMenu settingsMenu,
                    AlertsMenu alertsMenu,
                    TripsMenu tripsMenu,
                    GearLibraryMenu gearLibraryMenu,
                    PackingListsMenu packingListsMenu,
                    ReportsMenu reportsMenu,
                    GoodbyeMenu goodbyeMenu) {
        this.authenticateMenu = authenticateMenu;
        this.settingsMenu = settingsMenu;
        this.goodbyeMenu = goodbyeMenu;
        this.alertsMenu = alertsMenu;
        this.tripsMenu = tripsMenu;
        this.gearLibraryMenu = gearLibraryMenu;
        this.packingListsMenu = packingListsMenu;
        this.reportsMenu = reportsMenu;
    }

    public void show() {
        int choice;
        IMenu menu;

        System.out.println();
        displayTitle();
        authenticateMenu.automaticLogin();
        System.out.println();

        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            menu = switch (choice) {
                case 1 -> tripsMenu;
                case 2 -> gearLibraryMenu;
                case 3 -> packingListsMenu;
                case 4 -> reportsMenu;
                case 5 -> alertsMenu;
                case 6 -> settingsMenu;
                case 0 -> goodbyeMenu;
               default -> throw new IllegalStateException("Unexpected value: " + choice);
            };
            menu.show();
        }
        while (choice != 0);

        InputHandler.closeInput();
    }

    public void printOptions() {
        System.out.println("[1] Trips");
        System.out.println("[2] Gear Library");
        System.out.println("[3] Packing Lists");
        System.out.println("[4] Reports");
        System.out.println("[5] Alerts");
        System.out.println("[6] Settings");
        System.out.println("[0] Exit");
        System.out.println("Please make a selection:");
    }

    public void displayTitle() {
        System.out.println("=================================================================");
        System.out.println("    Welcome to the Packline Trail And Backpacking Application!");
        System.out.println("=================================================================");
    }

}

