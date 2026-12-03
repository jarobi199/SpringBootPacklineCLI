package io.packline.alert;

import io.packline.interfaces.AlertStrategy;
import io.packline.model.Trip;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class AlertManager {
    private final List<AlertStrategy> strategies;

    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_RESET = "\u001B[0m";

    public AlertManager(List<AlertStrategy> strategies) {
        this.strategies = strategies;
    }

    public List<AlertResult> evaluate(List<Trip> trips) {
        return trips.stream()
            .flatMap(t -> strategies.stream()
                .filter(s -> s.supports(t))
                .map(s -> s.evaluate(t))
                .flatMap(Optional::stream))
            .collect(Collectors.toList());
    }

    public static String showWarning(String message) {
        return ANSI_RED + message + ANSI_RESET;
    }

}