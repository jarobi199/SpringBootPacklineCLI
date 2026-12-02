package io.packline.model;

import io.packline.interfaces.ListDisplay;

public record ResupplyPoint(String name, double kmFromTrailhead, String notes) implements ListDisplay {
    @Override
    public String getLabel() {
        return name;
    }
}
