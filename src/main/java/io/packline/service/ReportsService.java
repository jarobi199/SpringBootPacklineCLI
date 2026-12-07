package io.packline.service;

import io.packline.authentication.SessionContext;
import io.packline.enums.GearCategory;
import io.packline.model.HeaviestEntry;
import io.packline.model.PackWeightReport;
import io.packline.model.PackingEntry;
import io.packline.model.Trip;
import io.packline.repository.GearItemRepository;
import io.packline.repository.TripRepository;
import io.packline.util.BarChartUtil;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportsService {
    private final GearItemRepository gearItemRepository;
    private final TripRepository tripRepository;

    public ReportsService(GearItemRepository gearItemRepository, TripRepository tripRepository) {
        this.gearItemRepository = gearItemRepository;
        this.tripRepository = tripRepository;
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
}
