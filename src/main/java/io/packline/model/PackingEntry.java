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

    public String getGearItemId() {
        return gearItemId;
    }

    public void setGearItemId(String gearItemId) {
        this.gearItemId = gearItemId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public boolean isPacked() {
        return packed;
    }

    public void setPacked(boolean packed) {
        this.packed = packed;
    }

    public String getGearName() {
        return gearName;
    }

    public void setGearName(String gearName) {
        this.gearName = gearName;
    }

    public GearCategory getGearCategory() {
        return gearCategory;
    }

    public void setGearCategory(GearCategory gearCategory) {
        this.gearCategory = gearCategory;
    }

    public int getWeightGrams() {
        return weightGrams;
    }

    public void setWeightGrams(int weightGrams) {
        this.weightGrams = weightGrams;
    }

    public boolean isConsumable() {
        return isConsumable;
    }

    public void setConsumable(boolean consumable) {
        isConsumable = consumable;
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
