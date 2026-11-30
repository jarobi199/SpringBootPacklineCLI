package io.packline.enums;

public enum AlertType {

    GEAR_GAP("Gear Gap"),
    PACK_WEIGHT("Pack Weight"),
    RESUPPLY_GAP("Resupply Gap");

    private final String displayName;

    AlertType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

}