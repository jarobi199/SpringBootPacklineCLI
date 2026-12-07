package io.packline.service;

import io.github.kusoroadeolu.clique.Clique;
import io.github.kusoroadeolu.clique.components.Table;
import io.github.kusoroadeolu.clique.configuration.TableType;
import io.packline.authentication.SessionContext;
import io.packline.enums.GearCategory;
import io.packline.model.GearItem;
import io.packline.model.Trip;
import io.packline.repository.GearItemRepository;
import io.packline.repository.TripRepository;
import io.packline.util.InputHandler;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GearItemService {
    private final GearItemRepository gearItemRepository;
    private final TripRepository tripRepository;
    private final TripService tripService;

    public GearItemService(GearItemRepository gearItemRepository,  TripRepository tripRepository, TripService tripService) {
        this.gearItemRepository = gearItemRepository;
        this.tripRepository = tripRepository;
        this.tripService = tripService;
    }

    public void addEditGearItem(GearItem gearItem, String name, String brand, GearCategory gearCategory, int weightInGrams, boolean consumable, String notes) {
        if(gearItem != null) {
            gearItem.setName(name);
            gearItem.setBrand(brand);
            gearItem.setCategory(gearCategory);
            gearItem.setWeightGrams(weightInGrams);
            gearItem.setConsumable(consumable);
            gearItem.setNotes(notes);
            gearItemRepository.save(gearItem);
            System.out.println("The gear item has been successfully edited!");
        }
        else
        {
            GearItem newGearItem = new GearItem(SessionContext.getUser().getId(), name, brand, gearCategory, weightInGrams, consumable, false, notes);
            gearItemRepository.save(newGearItem);
            System.out.println("The gear item has been successfully added!");
        }
    }

    public GearItem listGearItemsAndSelect() {
        GearItem gearItem = null;
        List<GearItem> gearItems = gearItemRepository.findByUserIdAndRetiredFalse(SessionContext.getUser().getId());

        if (gearItems.isEmpty()) {
            System.out.println("There are no gear items available.");
        }
        else
        {
            gearItem = InputHandler.selectFromList(gearItems, "Select a gear item:");
        }

        return gearItem;
    }

    public void retireGearItem(GearItem gearItem) {
        gearItem.setRetired(true);
        gearItemRepository.save(gearItem);
    }


    public void displayGearItems(List<GearItem> gearItems) {
        Table gearTable = Clique.table(TableType.BOX_DRAW)
                .headers(
                        "[*blue, bold]NAME[/]",
                        "[*blue, bold]BRAND[/]",
                        "[*blue, bold]CATEGORY[/]",
                        "[*blue, bold]WEIGHT (GRAMS)[/]",
                        "[*blue, bold]CONSUMABLE[/]",
                        "[*blue, bold]RETIRED[/]",
                        "[*blue, bold]NOTES[/]"
                );
        gearItems.forEach(gearItem -> gearTable.row(gearItem.getName(), gearItem.getBrand(), gearItem.getCategory().name(), String.valueOf(gearItem.getWeightGrams()),
                String.valueOf(gearItem.isConsumable()), String.valueOf(gearItem.isRetired()), gearItem.getNotes()));
        gearTable.render();
    }

    public void listAllGear() {
        List<GearItem> gearItems = gearItemRepository.findByUserId(SessionContext.getUser().getId());

        if (gearItems.isEmpty()) {
            System.out.println("There are no gear items available.");
        }
        else
        {
            displayGearItems(gearItems);
        }
    }

    public void viewGearDetail(GearItem gearItem) {
        System.out.println(" | GEAR DETAIL |");
        System.out.println(gearItem.getDetails());
        System.out.println();

        List<Trip> trips = tripRepository. findByUserIdAndPackingListGearItemId(SessionContext.getUser().getId(), gearItem.getId());
        if (!trips.isEmpty()) {
            System.out.println("| TRIPS |");
            tripService.displayTrips(trips);
        }
    }

}
