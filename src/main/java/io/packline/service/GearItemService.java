package io.packline.service;

import io.packline.repository.GearItemRepository;
import org.springframework.stereotype.Service;

@Service
public class GearItemService {
    private final GearItemRepository gearItemRepository;

    public GearItemService(GearItemRepository gearItemRepository) {
        this.gearItemRepository = gearItemRepository;
    }

}
