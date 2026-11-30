package io.packline.alert;

import io.packline.enums.AlertType;
import io.packline.model.Trip;

public record AlertResult(Trip trip, AlertType alertType, String message) {
}
