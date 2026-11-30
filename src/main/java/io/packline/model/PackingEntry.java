package io.packline.model;

import io.packline.enums.GearCategory;

public record PackingEntry(String gearItemId, int quantity, boolean packed, String gearName, GearCategory gearCategory, int weightGrams, boolean isConsumable) {

    public int getLineWeightGrams() {
        return weightGrams * quantity;
    }

}
