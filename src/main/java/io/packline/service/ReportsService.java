package io.packline.service;

import io.packline.authentication.SessionContext;
import io.packline.enums.GearCategory;
import io.packline.model.*;
import io.packline.repository.GearItemRepository;
import io.packline.repository.TripRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportsService {
    private final GearItemRepository gearItemRepository;
    private final GearItemService gearItemService;
    private final TripRepository tripRepository;

    private static final int GEAR_ITEM_LIMIT = 10;

    public ReportsService(GearItemRepository gearItemRepository, TripRepository tripRepository, GearItemService gearItemService) {
        this.gearItemRepository = gearItemRepository;
        this.tripRepository = tripRepository;
        this.gearItemService = gearItemService;
    }

    public void packWeightBreakdown(Trip trip) {

        Map<GearCategory, Integer> weightByCategory = trip.getPackingList().stream()
                .collect(Collectors.groupingBy(PackingEntry::getGearCategory,
                        Collectors.summingInt(PackingEntry::getLineWeightGrams)))
                .entrySet().stream()
                .sorted(Map.Entry.<GearCategory, Integer>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));

        List<HeaviestEntry> heaviest = trip.getPackingList().stream()
                .map(e -> new HeaviestEntry(
                        e.getGearName(), e.getGearCategory(), e.getQuantity(),
                        e.getWeightGrams() * e.getQuantity(), e.isConsumable()))
                .sorted(Comparator.comparingInt(HeaviestEntry::lineWeightGrams).reversed()
                        .thenComparing(HeaviestEntry::gearName))
                .limit(5)
                .toList();

        PackWeightReport packWeightReport = new PackWeightReport(trip.getTotalBaseWeightGrams(), trip.getConsumableWeightGrams(), trip.getTotalPackedWeightGrams(), weightByCategory, heaviest);

    }

    public void showHeaviestItems() {
       List<GearItem> heaviestGearItems = gearItemRepository.findByUserIdAndRetiredFalse(SessionContext.getUser().getId()).stream()
                .filter(item -> !item.isConsumable())
                .sorted(Comparator.comparingInt(GearItem::getWeightGrams).reversed()
                        .thenComparing(GearItem::getName))
                .limit(GEAR_ITEM_LIMIT)
                .toList();

       if (heaviestGearItems.isEmpty()) {
           System.out.println("No there are no gear items available.");
       }
       else
       {
           System.out.println("| TOP 10 HEAVIEST GEAR ITEMS |");
           gearItemService.displayGearItems(heaviestGearItems);
       }
    }
}
