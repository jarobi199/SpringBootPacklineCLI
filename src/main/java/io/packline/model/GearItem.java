package io.packline.model;

import io.packline.enums.GearCategory;
import io.packline.interfaces.Summarizable;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "gear_items")
public class GearItem implements Summarizable {
    @Id
    private String id;
    private String userId;
    private String name;
    private String brand;
    private GearCategory category;
    private int weightGrams;
    private boolean consumable;
    private boolean retired;
    private String notes;

    public GearItem(String userId, String name, String brand, GearCategory category, int weightGrams, boolean consumable, boolean retired, String notes) {
        this.userId = userId;
        this.name = name;
        this.brand = brand;
        this.category = category;
        this.weightGrams = weightGrams;
        this.consumable = consumable;
        this.retired = retired;
        this.notes = notes;
    }

    public GearItem() {
        //No argument constructor
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public GearCategory getCategory() {
        return category;
    }

    public void setCategory(GearCategory category) {
        this.category = category;
    }

    public int getWeightGrams() {
        return weightGrams;
    }

    public void setWeightGrams(int weightGrams) {
        this.weightGrams = weightGrams;
    }

    public boolean isConsumable() {
        return consumable;
    }

    public void setConsumable(boolean consumable) {
        this.consumable = consumable;
    }

    public boolean isRetired() {
        return retired;
    }

    public void setRetired(boolean retired) {
        this.retired = retired;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String getLabel() {
        return name + " (" + category + ")";
    }

    @Override
    public String getDetails() {
        return "Name: " + name + "\n" +
                "Brand: " + brand + "\n" +
                "Category: " + category + "\n" +
                "Weight (g): " + weightGrams + "\n" +
                "Consumable: " + consumable + "\n" +
                "Retired: " + retired + "\n" +
                "Notes: " + notes;
    }

}
