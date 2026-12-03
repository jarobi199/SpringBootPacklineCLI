package io.packline.interfaces;

import io.packline.alert.AlertResult;
import io.packline.model.Trip;

import java.util.Optional;

public interface AlertStrategy {
    boolean supports(Trip trip);
    Optional<AlertResult> evaluate(Trip trip);
}