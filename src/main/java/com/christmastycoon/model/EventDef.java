package com.christmastycoon.model;

public final class EventDef {
    public final String id;
    public final String title;
    public final String icon;
    public final String description;
    public final double durationSeconds;
    public final double productionMultiplier;
    public final double clickMultiplier;
    public final int spiritReward;

    public EventDef(
            String id,
            String title,
            String icon,
            String description,
            double durationSeconds,
            double productionMultiplier,
            double clickMultiplier,
            int spiritReward) {
        this.id = id;
        this.title = title;
        this.icon = icon;
        this.description = description;
        this.durationSeconds = durationSeconds;
        this.productionMultiplier = productionMultiplier;
        this.clickMultiplier = clickMultiplier;
        this.spiritReward = spiritReward;
    }
}
