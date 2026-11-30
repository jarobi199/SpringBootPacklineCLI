package io.packline.repository;

import io.packline.enums.TripStatus;
import io.packline.model.Trip;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripRepository extends MongoRepository<Trip, String> {
    List<Trip> findByUserId(String userId);
    List<Trip> findByUserIdAndStatus(String userId, TripStatus status);
    List<Trip> findByUserIdAndPackingListGearItemId(String userId, String gearItemId);
}

