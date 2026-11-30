package io.packline.model;

import io.packline.enums.TripType;

public record TripTypeSummary(TripType type, int tripCount, int totalDistanceKm, int totalElevationGainM, int totalNights) {}
