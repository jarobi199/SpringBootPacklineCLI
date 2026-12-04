package io.packline.menu;

import io.packline.enums.GearCategory;
import io.packline.interfaces.IMenu;
import io.packline.model.GearItem;
import io.packline.service.GearItemService;
import io.packline.util.InputHandler;
import org.springframework.stereotype.Component;

@Component
public class GearLibraryMenu implements IMenu {

    private final GearItemService gearItemService;

    public GearLibraryMenu(GearItemService gearItemService) {
        this.gearItemService = gearItemService;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {
                case 1 -> listAllGear();
                case 2 -> addEditGearItem(choice);
                case 3 -> viewGearDetail();
                case 4 -> addEditGearItem(choice);
                case 5 -> retireGearItem();
            }
        }
        while (choice != 0);
    }

    public void editGearItem() {
        GearItem gearItem = gearItemService.listGearItemsAndSelect();
        if(gearItem != null)  {
            //TODO: Add code here
        }
    }

    public void addEditGearItem(int choice) {
        GearItem gearItem = null;
        if(choice == 4) {
            gearItem = gearItemService.listGearItemsAndSelect();
        }

        System.out.println("Please enter the name:");
        String name = InputHandler.getStringInput();
        System.out.println("Please enter the brand:");
        String brand = InputHandler.getStringInput();
        System.out.println("""
                Please enter the gear category (PACK, SHELTER, SLEEP_SYSTEM, HYDRATION, WATER_TREATMENT, COOKING,
                    FOOD, NAVIGATION, LIGHTING, FIRST_AID, SUN_PROTECTION, EMERGENCY, CLOTHING,
                    TOOLS , OTHER):""");
        GearCategory gearCategory = GearCategory.valueOf(InputHandler.getStringInput().toUpperCase());
        System.out.println("Please enter the weight in grams:");
        int weightInGrams = InputHandler.getIntegerInput();
        boolean consumable = GearCategory.FOOD.equals(gearCategory);
        System.out.println("Please enter the notes:");
        String notes = InputHandler.getStringInput();

        gearItemService.addEditGearItem(gearItem, name, brand, gearCategory, weightInGrams, consumable, notes);
    }

    public void viewGearDetail() {
        GearItem gearItem = gearItemService.listGearItemsAndSelect();
        if(gearItem != null)  {
            gearItemService.viewGearDetail(gearItem);
        }
    }

    public void listAllGear() {
        gearItemService.listAllGear();
    }

    public void retireGearItem() {
        GearItem gearItem = gearItemService.listGearItemsAndSelect();
        if(gearItem != null)  {
            gearItemService.retireGearItem(gearItem);
            System.out.println("The gear item has been retired successfully!");
        }
    }

    public void printOptions() {
        System.out.println("[1] List all gear");
        System.out.println("[2] Add gear item");
        System.out.println("[3] View gear detail");
        System.out.println("[4] Edit gear item");
        System.out.println("[5] Retire gear item");
        System.out.println("[0] Back");
        System.out.println("Please make a selection:");
    }

}
