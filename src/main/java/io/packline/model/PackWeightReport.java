package io.packline.model;

import io.packline.enums.GearCategory;

import java.util.List;
import java.util.Map;

public record PackWeightReport(int baseWeightGrams, int consumableWeightGrams, int totalWeightGrams, Map<GearCategory, Integer> weightByCategory, List<HeaviestEntry> heaviestEntries) {}
