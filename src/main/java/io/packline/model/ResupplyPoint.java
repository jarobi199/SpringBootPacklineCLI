package io.packline.model;

import io.packline.interfaces.Summarizable;

public record ResupplyPoint(String name, double kmFromTrailhead, String notes) implements Summarizable {
    @Override
    public String getLabel() {
        return name;
    }

    @Override
    public String getDetails() {
        return null;
    }
}
