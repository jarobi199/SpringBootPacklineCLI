package io.packline.alert;

import io.packline.model.Trip;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class AlertManager {
    private final List<AlertStrategy> strategies;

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

}