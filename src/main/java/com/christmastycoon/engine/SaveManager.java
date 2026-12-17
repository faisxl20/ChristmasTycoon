package com.christmastycoon.engine;

import com.christmastycoon.model.GameCatalog;
import com.christmastycoon.model.GameState;
import com.christmastycoon.model.ProducerDef;
import org.teavm.jso.browser.Storage;
import org.teavm.jso.browser.Window;

/**
 * Persistencia en localStorage del navegador sin dependencias externas.
 */
public final class SaveManager {

    private static final String STORAGE_KEY = "christmas_tycoon_save_v1";

    private SaveManager() {}

    public static void save(GameState state) {
        Storage storage = Window.current().getLocalStorage();
        if (storage == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("gifts=").append(state.gifts).append("\n");
        sb.append("totalGifts=").append(state.totalGifts).append("\n");
        sb.append("spirit=").append(state.spirit).append("\n");
        sb.append("totalClicks=").append(state.totalClicks).append("\n");
        sb.append("elapsedSeconds=").append(state.elapsedSeconds).append("\n");
        sb.append("prestigeCount=").append(state.prestigeCount).append("\n");
        sb.append("victoryShown=").append(state.victoryShown ? "1" : "0").append("\n");

        StringBuilder prod = new StringBuilder();
        for (ProducerDef p : GameCatalog.PRODUCERS) {
            if (prod.length() > 0) {
                prod.append(",");
            }
            prod.append(p.id).append(":").append(state.getOwnedCount(p.id));
        }
        sb.append("producers=").append(prod).append("\n");
        sb.append("upgrades=").append(joinSet(state.boughtUpgrades)).append("\n");
        sb.append("achievements=").append(joinSet(state.unlockedAchievements)).append("\n");

        storage.setItem(STORAGE_KEY, sb.toString());
    }

    public static boolean load(GameState state) {
        Storage storage = Window.current().getLocalStorage();
        if (storage == null) {
            return false;
        }
        String raw = storage.getItem(STORAGE_KEY);
        if (raw == null || raw.isEmpty()) {
            return false;
        }
        try {
            state.resetRun(false);
            String[] lines = raw.split("\n");
            for (String line : lines) {
                int eq = line.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                String key = line.substring(0, eq).trim();
                String val = line.substring(eq + 1).trim();
                switch (key) {
                    case "gifts":
                        state.gifts = Double.parseDouble(val);
                        break;
                    case "totalGifts":
                        state.totalGifts = Double.parseDouble(val);
                        break;
                    case "spirit":
                        state.spirit = Integer.parseInt(val);
                        break;
                    case "totalClicks":
                        state.totalClicks = Long.parseLong(val);
                        break;
                    case "elapsedSeconds":
                        state.elapsedSeconds = Double.parseDouble(val);
                        break;
                    case "prestigeCount":
                        state.prestigeCount = Integer.parseInt(val);
                        break;
                    case "victoryShown":
                        state.victoryShown = "1".equals(val);
                        break;
                    case "producers":
                        if (!val.isEmpty()) {
                            for (String item : val.split(",")) {
                                String[] parts = item.split(":");
                                if (parts.length == 2) {
                                    state.producerCounts.put(parts[0], Integer.parseInt(parts[1]));
                                }
                            }
                        }
                        break;
                    case "upgrades":
                        if (!val.isEmpty()) {
                            for (String id : val.split(",")) {
                                if (!id.isEmpty()) {
                                    state.boughtUpgrades.add(id);
                                }
                            }
                        }
                        break;
                    case "achievements":
                        if (!val.isEmpty()) {
                            for (String id : val.split(",")) {
                                if (!id.isEmpty()) {
                                    state.unlockedAchievements.add(id);
                                }
                            }
                        }
                        break;
                    default:
                        break;
                }
            }
            return true;
        } catch (Exception e) {
            state.resetRun(false);
            return false;
        }
    }

    public static void clear() {
        Storage storage = Window.current().getLocalStorage();
        if (storage != null) {
            storage.removeItem(STORAGE_KEY);
        }
    }

    private static String joinSet(Iterable<String> items) {
        StringBuilder sb = new StringBuilder();
        for (String item : items) {
            if (sb.length() > 0) {
                sb.append(",");
            }
            sb.append(item);
        }
        return sb.toString();
    }
}
