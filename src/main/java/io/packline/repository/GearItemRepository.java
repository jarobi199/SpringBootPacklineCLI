package io.packline.repository;

import io.packline.model.GearItem;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GearItemRepository extends MongoRepository<GearItem, String> {
    List<GearItem> findByUserId(String userId);
    List<GearItem> findByUserIdAndRetiredFalse(String userId);
}
