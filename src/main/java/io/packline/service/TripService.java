package io.packline.service;

import io.packline.authentication.SessionContext;
import io.packline.enums.TripStatus;
import io.packline.model.Trip;
import io.packline.repository.TripRepository;
import io.packline.util.InputHandler;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TripService {

    private final TripRepository tripRepository;

    public TripService(TripRepository tripRepository) {
        this.tripRepository = tripRepository;
    }

    public List<Trip> findByUserIdAndStatus(String userId, TripStatus status) {
        return tripRepository.findByUserIdAndStatus(userId, status);
    }

    public Trip listTripsAndSelect() {
        Trip trip = null;
        List<Trip> trips = tripRepository.findByUserIdAndStatus(SessionContext.getUser().getId(), TripStatus.PLANNED);
        if (trips.isEmpty()) {
            System.out.println("There are no trips available.");
        }
        else
        {
            trip = InputHandler.selectFromList(trips, "Select a trip:");
        }

        return trip;
    }

}
