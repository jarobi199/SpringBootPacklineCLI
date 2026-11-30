package io.packline.model;

import io.packline.enums.GearCategory;

public record HeaviestEntry(String gearName, GearCategory category, int quantity, int lineWeightGrams, boolean consumable) {}
