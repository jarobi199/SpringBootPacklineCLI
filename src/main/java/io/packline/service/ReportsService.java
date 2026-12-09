package io.packline.service;

import io.github.kusoroadeolu.clique.Clique;
import io.github.kusoroadeolu.clique.components.Table;
import io.github.kusoroadeolu.clique.configuration.TableType;
import io.packline.authentication.SessionContext;
import io.packline.enums.GearCategory;
import io.packline.enums.TripStatus;
import io.packline.enums.TripType;
import io.packline.model.*;
import io.packline.repository.GearItemRepository;
import io.packline.repository.TripRepository;
import io.packline.util.BarChartUtil;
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

        System.out.println("| PACK WEIGHT REPORT |");
        Table packingWeightTable = Clique.table(TableType.BOX_DRAW)
                .headers(
                        "[*blue, bold]BASE WEIGHT[/]",
                        "[*blue, bold]CONSUMABLE WEIGHT[/]",
                        "[*blue, bold]TOTAL WEIGHT (GRAMS)[/]",
                        "[*blue, bold]BASE WEIGHT LIMIT[/]"
                );
        packingWeightTable.row(String.valueOf(packWeightReport.baseWeightGrams()), String.valueOf(packWeightReport.consumableWeightGrams()), String.valueOf(packWeightReport.totalWeightGrams()), String.valueOf(SessionContext.getUser().getBaseWeightLimitGrams()));
        packingWeightTable.render();

        BarChartUtil.Builder barChart = BarChartUtil.builder().title("Weight By Gear Category");
        for (Map.Entry<GearCategory, Integer> entry : packWeightReport.weightByCategory().entrySet()) {
            barChart.bar(entry.getKey().name(), Double.valueOf(entry.getValue()), entry.getValue() + " grams");
        }
        barChart.render();

        System.out.println("| TOP 5 HEAVIEST ENTRIES |");
        Table heaviestEntriesTable = Clique.table(TableType.BOX_DRAW)
                .headers(
                        "[*blue, bold]GEAR NAME[/]",
                        "[*blue, bold]GEAR CATEGORY[/]",
                        "[*blue, bold]QUANTITY[/]",
                        "[*blue, bold]LINE WEIGHT (GRAMS)[/]",
                        "[*blue, bold]CONSUMABLE?[/]"
                );
        for(HeaviestEntry heaviestEntry : packWeightReport.heaviestEntries()){
            heaviestEntriesTable.row(heaviestEntry.gearName(), heaviestEntry.category().name(), String.valueOf(heaviestEntry.quantity()), String.valueOf(heaviestEntry.lineWeightGrams()), String.valueOf(heaviestEntry.consumable()));
        }
        heaviestEntriesTable.render();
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

    public void mostUsedGear() {
        List<Trip> completed = tripRepository.findByUserIdAndStatus(SessionContext.getUser().getId(), TripStatus.COMPLETED).stream()
                .sorted(Comparator.comparing(Trip::getTripDate))   // oldest first, so the newest snapshot name wins
                .toList();

        Map<String, Integer> tripCounts = new HashMap<>();
        Map<String, String> latestNames = new HashMap<>();

        for (Trip trip : completed) {
            Set<String> countedThisTrip = new HashSet<>();
            for (PackingEntry entry : trip.getPackingList()) {
                String id = entry.getGearItemId();
                if (countedThisTrip.add(id)) {
                    tripCounts.merge(id, 1, Integer::sum);
                }
                latestNames.put(id, entry.getGearName());
            }
        }

        List<GearUsageLine> usage = tripCounts.entrySet().stream()
                .map(e -> new GearUsageLine(latestNames.get(e.getKey()), e.getValue()))
                .sorted(Comparator.comparingInt(GearUsageLine::tripCount).reversed()
                        .thenComparing(GearUsageLine::gearName))
                .limit(GEAR_ITEM_LIMIT)
                .toList();

        if (usage.isEmpty()) {
            System.out.println("No there are no gear items available.");
        }
        else
        {
            System.out.println("| TOP 10 MOST USED GEAR ITEMS |");
            Table usedGearTable = Clique.table(TableType.BOX_DRAW)
                    .headers(
                            "[*blue, bold]GEAR NAME[/]",
                            "[*blue, bold]TRIP COUNT[/]"
                    );
            usage.forEach(gearUsageLine -> {
                usedGearTable.row(gearUsageLine.gearName(), String.valueOf(gearUsageLine.tripCount()));
            });
            usedGearTable.render();
        }
    }

    public void tripSummaryByType() {
        List<TripTypeSummary> tripTypeSummaries = new ArrayList<>();
        List<Trip> completedTrips = tripRepository.findByUserIdAndStatus(SessionContext.getUser().getId(), TripStatus.COMPLETED);

        System.out.println("| TRIP SUMMARIES |");
        Table tripSummaryTable = Clique.table(TableType.BOX_DRAW)
                .headers(
                        "[*blue, bold]TRIP TYPE[/]",
                        "[*blue, bold]TRIP COUNT[/]",
                        "[*blue, bold]TOTAL DISTANCE (KM)[/]",
                        "[*blue, bold]TOTAL ELEVATION GAIN (M)[/]",
                        "[*blue, bold]TOTAL NIGHTS[/]"
                );

        for(TripType tripType : Arrays.stream(TripType.values()).filter(t -> !TripType.NONE.equals(t)).toList()) {
            long tripCount = completedTrips.stream().filter(t -> tripType.equals(t.getTripType())).count();
            double totalDistanceKm = completedTrips.stream().filter(t -> tripType.equals(t.getTripType())).mapToDouble(Trip::getDistanceKm).sum();
            int totalElevationGainM =  completedTrips.stream().filter(t -> tripType.equals(t.getTripType())).mapToInt(Trip::getElevationGainM).sum();
            int totalNights = 0;
            if(tripType.equals(TripType.BACKPACKING)) {
                totalNights =  completedTrips.stream().filter(t -> tripType.equals(t.getTripType())).map(BackpackingTrip.class::cast).mapToInt(BackpackingTrip::getNights).sum();
            }
            tripTypeSummaries.add(new TripTypeSummary(tripType, Math.toIntExact(tripCount), totalDistanceKm, totalElevationGainM, totalNights));
        }

        for (TripTypeSummary tripTypeSummary : tripTypeSummaries) {
            tripSummaryTable.row(tripTypeSummary.type().name(), String.valueOf(tripTypeSummary.tripCount()), String.valueOf(tripTypeSummary.totalDistanceKm()), String.valueOf(tripTypeSummary.totalElevationGainM()), String.valueOf(tripTypeSummary.totalNights()));
        }
        tripSummaryTable.render();

    }
}
