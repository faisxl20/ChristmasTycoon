package com.christmastycoon.ui;

import com.christmastycoon.engine.GameEngine;
import com.christmastycoon.engine.SaveManager;
import com.christmastycoon.model.AchievementDef;
import com.christmastycoon.model.EventDef;
import com.christmastycoon.model.GameCatalog;
import com.christmastycoon.model.GameState;
import com.christmastycoon.model.ProducerDef;
import com.christmastycoon.model.UpgradeDef;
import org.teavm.jso.dom.html.HTMLButtonElement;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

/**
 * Controlador de la interfaz DOM en español.
 */
public final class DomController {

    private final HTMLDocument doc;
    private final GameEngine engine;
    private String activeTab = "producers";

    public DomController(HTMLDocument doc, GameEngine engine) {
        this.doc = doc;
        this.engine = engine;
        bindStaticEvents();
        buildLists();
    }

    private void bindStaticEvents() {
        bindTab("tab-producers", "producers");
        bindTab("tab-upgrades", "upgrades");
        bindTab("tab-achievements", "achievements");
        bindTab("tab-stats", "stats");

        HTMLElement saveBtn = doc.getElementById("btn-save");
        if (saveBtn != null) {
            saveBtn.addEventListener("click", evt -> {
                SaveManager.save(engine.getState());
                showToast("💾 Partida guardada correctamente.");
            });
        }

        HTMLElement resetBtn = doc.getElementById("btn-reset");
        if (resetBtn != null) {
            resetBtn.addEventListener("click", evt -> {
                SaveManager.clear();
                engine.getState().resetRun(false);
                showToast("🔄 Partida reiniciada desde el 1 de diciembre.");
                render();
            });
        }

        HTMLElement prestigeBtn = doc.getElementById("btn-prestige");
        if (prestigeBtn != null) {
            prestigeBtn.addEventListener("click", evt -> {
                if (engine.performPrestige()) {
                    SaveManager.save(engine.getState());
                    render();
                }
            });
        }

        HTMLElement eventBanner = doc.getElementById("event-banner");
        if (eventBanner != null) {
            eventBanner.addEventListener("click", evt -> {
                if (engine.activatePendingEvent()) {
                    render();
                }
            });
        }
    }

    private void bindTab(String btnId, String tabName) {
        HTMLElement btn = doc.getElementById(btnId);
        if (btn != null) {
            btn.addEventListener("click", evt -> {
                activeTab = tabName;
                updateTabsVisibility();
                render();
            });
        }
    }

    private void updateTabsVisibility() {
        String[] tabs = {"producers", "upgrades", "achievements", "stats"};
        for (String t : tabs) {
            HTMLElement panel = doc.getElementById("panel-" + t);
            HTMLElement btn = doc.getElementById("tab-" + t);
            boolean active = t.equals(activeTab);
            if (panel != null) {
                panel.setClassName(active ? "tab-panel active" : "tab-panel");
            }
            if (btn != null) {
                btn.setClassName(active ? "tab-btn active" : "tab-btn");
            }
        }
    }

    private void buildLists() {
        // Productores
        HTMLElement prodList = doc.getElementById("producers-list");
        if (prodList != null) {
            prodList.setInnerHTML("");
            for (ProducerDef p : GameCatalog.PRODUCERS) {
                HTMLElement card = doc.createElement("div");
                card.setClassName("item-card");
                card.setAttribute("id", "prod-card-" + p.id);

                HTMLElement info = doc.createElement("div");
                info.setClassName("item-info");

                HTMLElement title = doc.createElement("div");
                title.setClassName("item-title");
                title.setInnerHTML(
                        "<span class='item-icon'>" + p.icon + "</span> "
                        + "<span>" + p.name + "</span> "
                        + "<span class='badge' id='prod-count-" + p.id + "'>0</span>");

                HTMLElement desc = doc.createElement("div");
                desc.setClassName("item-desc");
                desc.setInnerText(p.description);

                HTMLElement rate = doc.createElement("div");
                rate.setClassName("item-meta");
                rate.setAttribute("id", "prod-rate-" + p.id);

                info.appendChild(title);
                info.appendChild(desc);
                info.appendChild(rate);

                HTMLButtonElement buyBtn = (HTMLButtonElement) doc.createElement("button");
                buyBtn.setClassName("buy-btn");
                buyBtn.setAttribute("id", "prod-btn-" + p.id);
                buyBtn.addEventListener("click", evt -> {
                    if (engine.buyProducer(p.id)) {
                        render();
                    }
                });

                card.appendChild(info);
                card.appendChild(buyBtn);
                prodList.appendChild(card);
            }
        }

        // Mejoras
        HTMLElement upgList = doc.getElementById("upgrades-list");
        if (upgList != null) {
            upgList.setInnerHTML("");
            for (UpgradeDef u : GameCatalog.UPGRADES) {
                HTMLElement card = doc.createElement("div");
                card.setClassName("item-card");
                card.setAttribute("id", "upg-card-" + u.id);

                HTMLElement info = doc.createElement("div");
                info.setClassName("item-info");

                HTMLElement title = doc.createElement("div");
                title.setClassName("item-title");
                title.setInnerHTML("<span class='item-icon'>" + u.icon + "</span> " + u.name);

                HTMLElement desc = doc.createElement("div");
                desc.setClassName("item-desc");
                desc.setInnerText(u.description);

                info.appendChild(title);
                info.appendChild(desc);

                HTMLButtonElement buyBtn = (HTMLButtonElement) doc.createElement("button");
                buyBtn.setClassName("buy-btn");
                buyBtn.setAttribute("id", "upg-btn-" + u.id);
                buyBtn.addEventListener("click", evt -> {
                    if (engine.buyUpgrade(u.id)) {
                        render();
                    }
                });

                card.appendChild(info);
                card.appendChild(buyBtn);
                upgList.appendChild(card);
            }
        }

        // Logros
        HTMLElement achList = doc.getElementById("achievements-list");
        if (achList != null) {
            achList.setInnerHTML("");
            for (AchievementDef a : GameCatalog.ACHIEVEMENTS) {
                HTMLElement card = doc.createElement("div");
                card.setClassName("item-card achievement-card locked");
                card.setAttribute("id", "ach-card-" + a.id);
                card.setInnerHTML(
                        "<div class='item-info'>"
                        + "<div class='item-title'><span class='item-icon'>" + a.icon + "</span> " + a.name + "</div>"
                        + "<div class='item-desc'>" + a.description + "</div>"
                        + "</div>"
                        + "<div class='ach-reward'>+" + a.spiritReward + " ✨</div>");
                achList.appendChild(card);
            }
        }
        updateTabsVisibility();
    }

    public void render() {
        GameState state = engine.getState();

        // Notificaciones del motor
        for (String msg : engine.drainNotifications()) {
            showToast(msg);
        }

        setText("stat-gifts", GameEngine.formatNumber(state.gifts));
        setText("stat-gps", GameEngine.formatDecimal(engine.getGiftsPerSecond()) + " /s");
        setText("stat-gpc", "+" + GameEngine.formatDecimal(engine.getGiftsPerClick()) + " /clic");
        setText("stat-spirit", String.valueOf(state.spirit));
        setText("stat-day", state.getCurrentDay() + " de Diciembre");

        // Progreso hacia la meta navideña
        double pct = Math.min(100.0, (state.totalGifts / GameCatalog.GOAL_GIFTS_CHRISTMAS) * 100.0);
        HTMLElement bar = doc.getElementById("goal-progress-fill");
        if (bar != null) {
            bar.getStyle().setProperty("width", pct + "%");
        }
        setText("goal-progress-text",
                GameEngine.formatNumber(state.totalGifts) + " / "
                + GameEngine.formatNumber(GameCatalog.GOAL_GIFTS_CHRISTMAS)
                + " regalos (" + GameEngine.formatDecimal(pct) + "%)");

        // Banner de evento pendiente o activo
        HTMLElement banner = doc.getElementById("event-banner");
        if (banner != null) {
            if (state.pendingEvent != null) {
                EventDef ev = state.pendingEvent;
                banner.setClassName("event-banner pending");
                banner.setInnerHTML(
                        "<strong>" + ev.icon + " " + ev.title + "</strong> — ¡Haz clic aquí para activarlo! ("
                        + (int) Math.ceil(state.pendingEventRemaining) + "s)");
            } else if (state.activeEvent != null) {
                EventDef ev = state.activeEvent;
                banner.setClassName("event-banner active");
                banner.setInnerHTML(
                        "<strong>" + ev.icon + " " + ev.title + "</strong> — "
                        + ev.description + " (" + (int) Math.ceil(state.activeEventRemaining) + "s)");
            } else {
                banner.setClassName("event-banner hidden");
            }
        }

        // Botón de prestigio
        HTMLButtonElement prestigeBtn = (HTMLButtonElement) doc.getElementById("btn-prestige");
        if (prestigeBtn != null) {
            boolean ready = engine.canPrestige();
            prestigeBtn.setDisabled(!ready);
            prestigeBtn.setClassName(ready ? "action-btn prestige ready" : "action-btn prestige");
        }

        // Actualizar productores
        for (ProducerDef p : GameCatalog.PRODUCERS) {
            int owned = state.getOwnedCount(p.id);
            double cost = p.getCost(owned);
            double eachGps = p.baseGps * engine.getProducerMultiplier(p.id) * engine.getGlobalProductionMultiplier();
            setText("prod-count-" + p.id, String.valueOf(owned));
            setText("prod-rate-" + p.id, "+" + GameEngine.formatDecimal(eachGps) + " regalos/s c/u");

            HTMLButtonElement btn = (HTMLButtonElement) doc.getElementById("prod-btn-" + p.id);
            if (btn != null) {
                btn.setInnerText("🎁 " + GameEngine.formatNumber(cost));
                btn.setDisabled(state.gifts < cost);
            }
        }

        // Actualizar mejoras
        for (UpgradeDef u : GameCatalog.UPGRADES) {
            boolean bought = state.boughtUpgrades.contains(u.id);
            HTMLButtonElement btn = (HTMLButtonElement) doc.getElementById("upg-btn-" + u.id);
            HTMLElement card = doc.getElementById("upg-card-" + u.id);
            if (card != null) {
                card.setClassName(bought ? "item-card bought" : "item-card");
            }
            if (btn != null) {
                if (bought) {
                    btn.setInnerText("✓ Comprada");
                    btn.setDisabled(true);
                } else {
                    String label = "🎁 " + GameEngine.formatNumber(u.cost);
                    if (u.spiritCost > 0) {
                        label += " + " + u.spiritCost + " ✨";
                    }
                    btn.setInnerText(label);
                    btn.setDisabled(state.gifts < u.cost || state.spirit < u.spiritCost);
                }
            }
        }

        // Actualizar logros
        for (AchievementDef a : GameCatalog.ACHIEVEMENTS) {
            HTMLElement card = doc.getElementById("ach-card-" + a.id);
            if (card != null) {
                boolean unlocked = state.unlockedAchievements.contains(a.id);
                card.setClassName(unlocked ? "item-card achievement-card unlocked" : "item-card achievement-card locked");
            }
        }

        // Estadísticas detalladas
        setText("detail-total-gifts", GameEngine.formatNumber(state.totalGifts));
        setText("detail-total-clicks", String.valueOf(state.totalClicks));
        setText("detail-producers", String.valueOf(state.getTotalProducersOwned()));
        setText("detail-upgrades", state.boughtUpgrades.size() + " / " + GameCatalog.UPGRADES.size());
        setText("detail-achievements", state.unlockedAchievements.size() + " / " + GameCatalog.ACHIEVEMENTS.size());
        setText("detail-prestige", state.prestigeCount + " (x" + GameEngine.formatDecimal(state.getPrestigeMultiplier()) + ")");
    }

    public void showToast(String message) {
        HTMLElement toast = doc.getElementById("toast");
        if (toast != null) {
            toast.setInnerText(message);
            toast.setClassName("toast visible");
        }
    }

    private void setText(String id, String text) {
        HTMLElement el = doc.getElementById(id);
        if (el != null) {
            el.setInnerText(text);
        }
    }
}
