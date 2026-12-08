package io.packline.model;

import io.packline.enums.TripType;

public record TripTypeSummary(TripType type, int tripCount, double totalDistanceKm, int totalElevationGainM, int totalNights) {}
