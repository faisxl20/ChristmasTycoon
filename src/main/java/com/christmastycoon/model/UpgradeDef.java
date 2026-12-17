package com.christmastycoon.model;

public final class UpgradeDef {
    public final String id;
    public final String name;
    public final String icon;
    public final String description;
    public final double cost;
    public final int spiritCost;
    public final String effectType;
    public final String targetId;
    public final double multiplier;

    public UpgradeDef(
            String id,
            String name,
            String icon,
            String description,
            double cost,
            int spiritCost,
            String effectType,
            String targetId,
            double multiplier) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.description = description;
        this.cost = cost;
        this.spiritCost = spiritCost;
        this.effectType = effectType;
        this.targetId = targetId;
        this.multiplier = multiplier;
    }
}
