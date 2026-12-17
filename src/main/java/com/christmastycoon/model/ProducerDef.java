package com.christmastycoon.model;

public final class ProducerDef {
    public final String id;
    public final String name;
    public final String icon;
    public final String description;
    public final double baseCost;
    public final double costMultiplier;
    public final double baseGps;

    public ProducerDef(
            String id,
            String name,
            String icon,
            String description,
            double baseCost,
            double costMultiplier,
            double baseGps) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.description = description;
        this.baseCost = baseCost;
        this.costMultiplier = costMultiplier;
        this.baseGps = baseGps;
    }

    public double getCost(int owned) {
        return Math.floor(baseCost * Math.pow(costMultiplier, owned));
    }
}
