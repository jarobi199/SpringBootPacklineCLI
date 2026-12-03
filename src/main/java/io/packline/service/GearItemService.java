package io.packline.service;

import io.packline.authentication.SessionContext;
import io.packline.enums.GearCategory;
import io.packline.model.GearItem;
import io.packline.repository.GearItemRepository;
import org.springframework.stereotype.Service;

@Service
public class GearItemService {
    private final GearItemRepository gearItemRepository;

    public GearItemService(GearItemRepository gearItemRepository) {
        this.gearItemRepository = gearItemRepository;
    }

    public void addGearItem(String name, String brand, GearCategory gearCategory, int weightInGrams, boolean consumable, String notes) {
        GearItem gearItem = new GearItem(SessionContext.getUser().getId(), name, brand, gearCategory, weightInGrams, consumable, false, notes);
        gearItemRepository.save(gearItem);
    }
}
