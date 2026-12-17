package com.christmastycoon.model;

public final class AchievementDef {
    public final String id;
    public final String name;
    public final String icon;
    public final String description;
    public final String conditionType;
    public final double threshold;
    public final int spiritReward;

    public AchievementDef(
            String id,
            String name,
            String icon,
            String description,
            String conditionType,
            double threshold,
            int spiritReward) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.description = description;
        this.conditionType = conditionType;
        this.threshold = threshold;
        this.spiritReward = spiritReward;
    }
}
