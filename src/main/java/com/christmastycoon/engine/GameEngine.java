package com.christmastycoon.engine;

import com.christmastycoon.model.AchievementDef;
import com.christmastycoon.model.EventDef;
import com.christmastycoon.model.GameCatalog;
import com.christmastycoon.model.GameState;
import com.christmastycoon.model.ProducerDef;
import com.christmastycoon.model.UpgradeDef;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Motor principal de Christmas Tycoon.
 * Contiene toda la lógica económica, eventos aleatorios, logros y prestigio.
 */
public final class GameEngine {

    private final GameState state;
    private final Random random = new Random();
    private final List<String> notifications = new ArrayList<>();

    public GameEngine(GameState state) {
        this.state = state;
    }

    public GameState getState() {
        return state;
    }

    public List<String> drainNotifications() {
        List<String> copy = new ArrayList<>(notifications);
        notifications.clear();
        return copy;
    }

    public double getProducerMultiplier(String producerId) {
        double mult = 1.0;
        for (UpgradeDef u : GameCatalog.UPGRADES) {
            if (state.boughtUpgrades.contains(u.id)
                    && "PRODUCER_MULT".equals(u.effectType)
                    && producerId.equals(u.targetId)) {
                mult *= u.multiplier;
            }
        }
        return mult;
    }

    public double getGlobalProductionMultiplier() {
        double mult = state.getPrestigeMultiplier();
        for (UpgradeDef u : GameCatalog.UPGRADES) {
            if (state.boughtUpgrades.contains(u.id) && "GLOBAL_MULT".equals(u.effectType)) {
                mult *= u.multiplier;
            }
        }
        if (state.activeEvent != null && state.activeEventRemaining > 0.0) {
            mult *= state.activeEvent.productionMultiplier;
        }
        return mult;
    }

    public double getClickMultiplier() {
        double mult = state.getPrestigeMultiplier();
        for (UpgradeDef u : GameCatalog.UPGRADES) {
            if (state.boughtUpgrades.contains(u.id) && "CLICK_MULT".equals(u.effectType)) {
                mult *= u.multiplier;
            }
        }
        if (state.activeEvent != null && state.activeEventRemaining > 0.0) {
            mult *= state.activeEvent.clickMultiplier;
        }
        return mult;
    }

    public double getGiftsPerSecond() {
        double base = 0.0;
        for (ProducerDef p : GameCatalog.PRODUCERS) {
            int owned = state.getOwnedCount(p.id);
            if (owned > 0) {
                base += owned * p.baseGps * getProducerMultiplier(p.id);
            }
        }
        return base * getGlobalProductionMultiplier();
    }

    public double getGiftsPerClick() {
        double gpsBonus = getGiftsPerSecond() * 0.02;
        return (1.0 + gpsBonus) * getClickMultiplier();
    }

    public double clickWorkshop() {
        double gain = getGiftsPerClick();
        state.gifts += gain;
        state.totalGifts += gain;
        state.totalClicks++;
        checkAchievements();
        checkVictory();
        return gain;
    }

    public boolean buyProducer(String producerId) {
        ProducerDef def = findProducer(producerId);
        if (def == null) {
            return false;
        }
        int owned = state.getOwnedCount(producerId);
        double cost = def.getCost(owned);
        if (state.gifts < cost) {
            return false;
        }
        state.gifts -= cost;
        state.producerCounts.put(producerId, owned + 1);
        checkAchievements();
        return true;
    }

    public boolean buyUpgrade(String upgradeId) {
        UpgradeDef def = findUpgrade(upgradeId);
        if (def == null || state.boughtUpgrades.contains(upgradeId)) {
            return false;
        }
        if (state.gifts < def.cost || state.spirit < def.spiritCost) {
            return false;
        }
        state.gifts -= def.cost;
        state.spirit -= def.spiritCost;
        state.boughtUpgrades.add(upgradeId);
        notifications.add(def.icon + " Mejora comprada: " + def.name);
        return true;
    }

    public boolean activatePendingEvent() {
        if (state.pendingEvent == null) {
            return false;
        }
        EventDef ev = state.pendingEvent;
        state.pendingEvent = null;
        state.pendingEventRemaining = 0.0;
        state.activeEvent = ev;
        state.activeEventRemaining = ev.durationSeconds;
        state.spirit += ev.spiritReward;
        notifications.add(ev.icon + " " + ev.title + " (+" + ev.spiritReward + " ✨)");
        return true;
    }

    public boolean canPrestige() {
        return state.totalGifts >= GameCatalog.GOAL_GIFTS_CHRISTMAS;
    }

    public boolean performPrestige() {
        if (!canPrestige()) {
            return false;
        }
        state.prestigeCount++;
        state.spirit += 5;
        state.resetRun(true);
        notifications.add("🎄 ¡Nueva Navidad iniciada! Bonus permanente x" + formatDecimal(state.getPrestigeMultiplier()));
        checkAchievements();
        return true;
    }

    public void tick(double deltaSeconds) {
        if (deltaSeconds <= 0.0 || deltaSeconds > 10.0) {
            return;
        }
        state.elapsedSeconds += deltaSeconds;

        double produced = getGiftsPerSecond() * deltaSeconds;
        if (produced > 0.0) {
            state.gifts += produced;
            state.totalGifts += produced;
        }

        // Actualizar evento activo
        if (state.activeEvent != null) {
            state.activeEventRemaining -= deltaSeconds;
            if (state.activeEventRemaining <= 0.0) {
                state.activeEvent = null;
                state.activeEventRemaining = 0.0;
            }
        }

        // Actualizar evento pendiente
        if (state.pendingEvent != null) {
            state.pendingEventRemaining -= deltaSeconds;
            if (state.pendingEventRemaining <= 0.0) {
                state.pendingEvent = null;
                state.pendingEventRemaining = 0.0;
            }
        } else if (state.activeEvent == null) {
            state.nextEventCooldown -= deltaSeconds;
            if (state.nextEventCooldown <= 0.0 && !GameCatalog.EVENTS.isEmpty()) {
                int idx = random.nextInt(GameCatalog.EVENTS.size());
                state.pendingEvent = GameCatalog.EVENTS.get(idx);
                state.pendingEventRemaining = 14.0;
                state.nextEventCooldown = 32.0 + random.nextInt(18);
            }
        }

        checkAchievements();
        checkVictory();
    }

    private void checkAchievements() {
        int totalProducers = state.getTotalProducersOwned();
        int currentDay = state.getCurrentDay();

        for (AchievementDef a : GameCatalog.ACHIEVEMENTS) {
            if (state.unlockedAchievements.contains(a.id)) {
                continue;
            }
            boolean unlocked = false;
            if ("TOTAL_GIFTS".equals(a.conditionType)) {
                unlocked = state.totalGifts >= a.threshold;
            } else if ("TOTAL_CLICKS".equals(a.conditionType)) {
                unlocked = state.totalClicks >= a.threshold;
            } else if ("PRODUCERS_OWNED".equals(a.conditionType)) {
                unlocked = totalProducers >= a.threshold;
            } else if ("DAY_REACHED".equals(a.conditionType)) {
                unlocked = currentDay >= a.threshold;
            } else if ("PRESTIGE".equals(a.conditionType)) {
                unlocked = state.prestigeCount >= a.threshold;
            }
            if (unlocked) {
                state.unlockedAchievements.add(a.id);
                state.spirit += a.spiritReward;
                notifications.add("🏅 Logro desbloqueado: " + a.name + " (+" + a.spiritReward + " ✨)");
            }
        }
    }

    private void checkVictory() {
        if (!state.victoryShown && state.totalGifts >= GameCatalog.GOAL_GIFTS_CHRISTMAS) {
            state.victoryShown = true;
            notifications.add("🎅 ¡HAS SALVADO LA NAVIDAD! Puedes seguir jugando o activar Nueva Navidad.");
        }
    }

    public ProducerDef findProducer(String id) {
        for (ProducerDef p : GameCatalog.PRODUCERS) {
            if (p.id.equals(id)) {
                return p;
            }
        }
        return null;
    }

    public UpgradeDef findUpgrade(String id) {
        for (UpgradeDef u : GameCatalog.UPGRADES) {
            if (u.id.equals(id)) {
                return u;
            }
        }
        return null;
    }

    public static String formatNumber(double value) {
        if (value >= 1_000_000_000.0) {
            return formatDecimal(value / 1_000_000_000.0) + " B";
        }
        if (value >= 1_000_000.0) {
            return formatDecimal(value / 1_000_000.0) + " M";
        }
        if (value >= 10_000.0) {
            return formatDecimal(value / 1_000.0) + " K";
        }
        return String.valueOf((long) Math.floor(value));
    }

    public static String formatDecimal(double value) {
        long rounded = Math.round(value * 10.0);
        long whole = rounded / 10;
        long frac = Math.abs(rounded % 10);
        return whole + "," + frac;
    }
}
