package com.christmastycoon.ui;

import com.christmastycoon.engine.GameEngine;
import com.christmastycoon.engine.SaveManager;
import com.christmastycoon.model.GameState;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.MouseEvent;
import org.teavm.jso.dom.html.HTMLCanvasElement;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

/**
 * Punto de entrada de Christmas Tycoon compilado por TeaVM a HTML5/JavaScript.
 */
public final class Main {

    private static GameEngine engine;
    private static DomController dom;
    private static WorkshopCanvas workshopCanvas;
    private static double lastTimestamp = -1.0;
    private static double uiAccumulator = 0.0;
    private static double saveAccumulator = 0.0;

    public static void main(String[] args) {
        HTMLDocument doc = Window.current().getDocument();
        GameState state = new GameState();
        SaveManager.load(state);

        engine = new GameEngine(state);
        dom = new DomController(doc, engine);

        HTMLCanvasElement canvas = (HTMLCanvasElement) doc.getElementById("workshop-canvas");
        if (canvas != null) {
            workshopCanvas = new WorkshopCanvas(canvas);
            canvas.addEventListener("click", evt -> {
                MouseEvent me = (MouseEvent) evt;
                double gain = engine.clickWorkshop();
                double rectLeft = canvas.getBoundingClientRect().getLeft();
                double rectTop = canvas.getBoundingClientRect().getTop();
                double scaleX = canvas.getWidth() / Math.max(1.0, canvas.getBoundingClientRect().getWidth());
                double scaleY = canvas.getHeight() / Math.max(1.0, canvas.getBoundingClientRect().getHeight());
                double cx = (me.getClientX() - rectLeft) * scaleX;
                double cy = (me.getClientY() - rectTop) * scaleY;
                workshopCanvas.spawnClickFeedback(cx, cy, gain);
                dom.render();
            });
        }

        HTMLElement craftBtn = doc.getElementById("btn-craft");
        if (craftBtn != null) {
            craftBtn.addEventListener("click", evt -> {
                double gain = engine.clickWorkshop();
                if (workshopCanvas != null && canvas != null) {
                    workshopCanvas.spawnClickFeedback(canvas.getWidth() * 0.5, canvas.getHeight() * 0.45, gain);
                }
                dom.render();
            });
        }

        dom.render();
        Window.requestAnimationFrame(Main::loop);
    }

    private static void loop(double timestamp) {
        if (lastTimestamp < 0.0) {
            lastTimestamp = timestamp;
        }
        double dt = Math.min(0.25, Math.max(0.0, (timestamp - lastTimestamp) / 1000.0));
        lastTimestamp = timestamp;

        engine.tick(dt);
        if (workshopCanvas != null) {
            workshopCanvas.updateAndRender(dt, engine);
        }

        uiAccumulator += dt;
        if (uiAccumulator >= 0.12) {
            dom.render();
            uiAccumulator = 0.0;
        }

        saveAccumulator += dt;
        if (saveAccumulator >= 8.0) {
            SaveManager.save(engine.getState());
            saveAccumulator = 0.0;
        }

        Window.requestAnimationFrame(Main::loop);
    }
}
