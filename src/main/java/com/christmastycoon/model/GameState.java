package com.christmastycoon.model;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Estado completo de la partida de Christmas Tycoon.
 */
public final class GameState {
    public double gifts;
    public double totalGifts;
    public int spirit;
    public long totalClicks;
    public double elapsedSeconds;
    public int prestigeCount;
    public boolean victoryShown;

    public final Map<String, Integer> producerCounts = new HashMap<>();
    public final Set<String> boughtUpgrades = new HashSet<>();
    public final Set<String> unlockedAchievements = new HashSet<>();

    // Evento navideño activo
    public EventDef activeEvent;
    public double activeEventRemaining;

    // Evento pendiente de activar por el jugador (notificación interactiva)
    public EventDef pendingEvent;
    public double pendingEventRemaining;
    public double nextEventCooldown = 28.0;

    public GameState() {
        resetRun(false);
    }

    public void resetRun(boolean keepPrestige) {
        this.gifts = 0.0;
        this.totalGifts = 0.0;
        this.totalClicks = 0;
        this.elapsedSeconds = 0.0;
        this.victoryShown = false;
        this.activeEvent = null;
        this.activeEventRemaining = 0.0;
        this.pendingEvent = null;
        this.pendingEventRemaining = 0.0;
        this.nextEventCooldown = 25.0;

        this.producerCounts.clear();
        for (ProducerDef p : GameCatalog.PRODUCERS) {
            this.producerCounts.put(p.id, 0);
        }
        this.boughtUpgrades.clear();

        if (!keepPrestige) {
            this.spirit = 0;
            this.prestigeCount = 0;
            this.unlockedAchievements.clear();
        }
    }

    public int getOwnedCount(String producerId) {
        Integer count = producerCounts.get(producerId);
        return count != null ? count : 0;
    }

    public int getTotalProducersOwned() {
        int total = 0;
        for (Integer c : producerCounts.values()) {
            total += c;
        }
        return total;
    }

    public int getCurrentDay() {
        int day = (int) (elapsedSeconds / GameCatalog.SECONDS_PER_DAY) + 1;
        return Math.min(GameCatalog.DAYS_UNTIL_CHRISTMAS, Math.max(1, day));
    }

    public double getPrestigeMultiplier() {
        return 1.0 + (prestigeCount * 0.5);
    }
}
