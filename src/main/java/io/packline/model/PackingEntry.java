package io.packline.model;

import io.packline.enums.GearCategory;
import io.packline.interfaces.Summarizable;

public class PackingEntry implements Summarizable {
    private String gearItemId;
    private int quantity;
    private boolean packed;
    private String gearName;
    private GearCategory gearCategory;
    private int weightGrams;
    private boolean isConsumable;

    public PackingEntry() {
        //No argument constructor
    }

    public PackingEntry(String gearItemId, int quantity, boolean packed, String gearName, GearCategory gearCategory,
            int weightGrams, boolean isConsumable) {
        this.gearItemId = gearItemId;
        this.quantity = quantity;
        this.packed = packed;
        this.gearName = gearName;
        this.gearCategory = gearCategory;
        this.weightGrams = weightGrams;
        this.isConsumable = isConsumable;
    }

    public String gearItemId() {
        return gearItemId;
    }

    public int quantity() {
        return quantity;
    }

    public boolean packed() {
        return packed;
    }

    public String gearName() {
        return gearName;
    }

    public GearCategory gearCategory() {
        return gearCategory;
    }

    public int weightGrams() {
        return weightGrams;
    }

    public boolean isConsumable() {
        return isConsumable;
    }

    public int getLineWeightGrams() {
        return weightGrams * quantity;
    }

    @Override
    public String getLabel() {
        return gearName + " (" + gearCategory + ")";
    }

    @Override
    public String getDetails() {
        return null;
    }
}
