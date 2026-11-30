package io.packline.service;

import io.github.kusoroadeolu.clique.Clique;
import io.github.kusoroadeolu.clique.components.Table;
import io.github.kusoroadeolu.clique.configuration.TableType;
import io.packline.alert.AlertManager;
import io.packline.alert.AlertResult;
import io.packline.authentication.SessionContext;
import io.packline.enums.AlertType;
import io.packline.enums.TripStatus;
import io.packline.model.Trip;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertService {
    private final AlertManager alertManager;
    private final TripService tripService;

    public AlertService(AlertManager alertManager, TripService tripService) {
        this.alertManager = alertManager;
        this.tripService = tripService;
    }

    public void displayAlerts(AlertType alertType) {
        List<Trip> trips = tripService.findByUserIdAndStatus(SessionContext.getUser().getId(), TripStatus.PLANNED);
        List<AlertResult> results = alertManager.evaluate(trips);
        if(alertType != null) {
            results = results.stream().filter(result -> result.alertType().equals(alertType)).toList();
        }
        displayAlertResults(results);
    }

    public void displayAlerts(List<Trip> trips, AlertType alertType) {
        List<AlertResult> results = alertManager.evaluate(trips);
        if(alertType != null) {
            results = results.stream().filter(result -> result.alertType().equals(alertType)).toList();
        }
        displayAlertResults(results);
    }

    private void displayAlertResults(List<AlertResult> alertResults) {
        if(alertResults.isEmpty()) {
            System.out.println("No alerts found.\n");
        }
        else
        {
            System.out.println("| ALERTS |");
            Table table = Clique.table(TableType.BOX_DRAW)
                    .headers(
                            "[*blue, bold]TRIP NAME[/]",
                            "[*blue, bold]ALERT TYPE[/]",
                            "[*blue, bold]MESSAGE[/]"
                    );
            for (AlertResult alertResult : alertResults) {
                table.row(alertResult.trip().getName(), alertResult.alertType().getDisplayName(), alertResult.message());
            }

            table.render();
        }
    }
}
