package com.christmastycoon.ui;

import com.christmastycoon.engine.GameEngine;
import com.christmastycoon.model.GameState;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import org.teavm.jso.canvas.CanvasGradient;
import org.teavm.jso.canvas.CanvasRenderingContext2D;
import org.teavm.jso.dom.html.HTMLCanvasElement;

/**
 * Escena animada en HTML5 Canvas del Taller de Papá Noel.
 * Dibuja cielo invernal, aurora boreal durante eventos, nieve, cabaña que evoluciona,
 * árbol iluminado, trineo volador y partículas flotantes al hacer clic.
 */
public final class WorkshopCanvas {

    private static final class Snowflake {
        double x, y, r, speed, drift;
    }

    private static final class FloatingText {
        double x, y, life, maxLife;
        String text;
    }

    private final HTMLCanvasElement canvas;
    private final CanvasRenderingContext2D ctx;
    private final List<Snowflake> flakes = new ArrayList<>();
    private final List<FloatingText> floats = new ArrayList<>();
    private final Random rng = new Random();
    private double time = 0.0;
    private double pulse = 0.0;

    public WorkshopCanvas(HTMLCanvasElement canvas) {
        this.canvas = canvas;
        this.ctx = (CanvasRenderingContext2D) canvas.getContext("2d");
        initSnow();
    }

    private void initSnow() {
        int w = canvas.getWidth();
        int h = canvas.getHeight();
        for (int i = 0; i < 65; i++) {
            Snowflake f = new Snowflake();
            f.x = rng.nextDouble() * w;
            f.y = rng.nextDouble() * h;
            f.r = 1.2 + rng.nextDouble() * 2.6;
            f.speed = 18.0 + rng.nextDouble() * 34.0;
            f.drift = -10.0 + rng.nextDouble() * 20.0;
            flakes.add(f);
        }
    }

    public void spawnClickFeedback(double x, double y, double gain) {
        FloatingText ft = new FloatingText();
        ft.x = x;
        ft.y = y;
        ft.life = 0.0;
        ft.maxLife = 1.05;
        ft.text = "+" + GameEngine.formatNumber(Math.max(1.0, gain)) + " 🎁";
        floats.add(ft);
        pulse = 1.0;
    }

    public void updateAndRender(double dt, GameEngine engine) {
        time += dt;
        pulse = Math.max(0.0, pulse - dt * 5.0);

        int w = canvas.getWidth();
        int h = canvas.getHeight();
        GameState state = engine.getState();

        // 1. Cielo nocturno polar
        CanvasGradient sky = ctx.createLinearGradient(0, 0, 0, h);
        if (state.activeEvent != null) {
            sky.addColorStop(0.0, "#091c3a");
            sky.addColorStop(0.5, "#114b5f");
            sky.addColorStop(1.0, "#1d3557");
        } else {
            sky.addColorStop(0.0, "#0b132b");
            sky.addColorStop(0.6, "#1c2541");
            sky.addColorStop(1.0, "#3a506b");
        }
        ctx.setFillStyle(sky);
        ctx.fillRect(0, 0, w, h);

        // 2. Estrellas parpadeantes
        for (int i = 0; i < 28; i++) {
            double sx = (i * 73.1) % w;
            double sy = (i * 41.7) % (h * 0.55);
            double alpha = 0.35 + 0.55 * Math.abs(Math.sin(time * 1.5 + i));
            ctx.setFillStyle("rgba(255, 250, 220, " + alpha + ")");
            ctx.beginPath();
            ctx.arc(sx, sy, (i % 3 == 0) ? 1.8 : 1.1, 0, Math.PI * 2);
            ctx.fill();
        }

        // 3. Luna llena
        ctx.setFillStyle("rgba(255, 248, 214, 0.92)");
        ctx.beginPath();
        ctx.arc(w - 72, 62, 26, 0, Math.PI * 2);
        ctx.fill();

        // 4. Trineo volador si hay renos o trineos
        if (state.getOwnedCount("renos") > 0 || state.getOwnedCount("trineo") > 0) {
            double sleighX = ((time * 55.0) % (w + 160)) - 80;
            double sleighY = 78 + Math.sin(time * 2.5) * 10;
            ctx.setFont("24px sans-serif");
            ctx.fillText("🦌🦌🛷", sleighX, sleighY);
        }

        // 5. Colinas nevadas
        ctx.setFillStyle("#d8e9f8");
        ctx.beginPath();
        ctx.moveTo(0, h * 0.76);
        ctx.quadraticCurveTo(w * 0.3, h * 0.66, w * 0.62, h * 0.76);
        ctx.quadraticCurveTo(w * 0.85, h * 0.83, w, h * 0.73);
        ctx.lineTo(w, h);
        ctx.lineTo(0, h);
        ctx.closePath();
        ctx.fill();

        ctx.setFillStyle("#f0f7ff");
        ctx.beginPath();
        ctx.moveTo(0, h * 0.82);
        ctx.quadraticCurveTo(w * 0.5, h * 0.74, w, h * 0.84);
        ctx.lineTo(w, h);
        ctx.lineTo(0, h);
        ctx.closePath();
        ctx.fill();

        // 6. Taller de Papá Noel (con ligero pulso al hacer clic)
        double scale = 1.0 + pulse * 0.035;
        double cx = w * 0.5;
        double baseY = h * 0.82;
        ctx.save();
        ctx.translate(cx, baseY);
        ctx.scale(scale, scale);

        // Chimenea y humo
        ctx.setFillStyle("#7f1d1d");
        ctx.fillRect(42, -138, 22, 46);
        for (int s = 0; s < 3; s++) {
            double smokePhase = (time * 0.6 + s * 0.33) % 1.0;
            double sy = -145 - smokePhase * 42;
            double sx = 53 + Math.sin(time * 2 + s) * 8;
            ctx.setFillStyle("rgba(255,255,255," + (0.45 * (1.0 - smokePhase)) + ")");
            ctx.beginPath();
            ctx.arc(sx, sy, 7 + smokePhase * 10, 0, Math.PI * 2);
            ctx.fill();
        }

        // Paredes de madera
        ctx.setFillStyle("#8d4a2b");
        ctx.fillRect(-82, -88, 164, 88);

        // Puerta
        ctx.setFillStyle("#5c2d16");
        ctx.fillRect(-18, -46, 36, 46);
        ctx.setFillStyle("#fbbf24");
        ctx.beginPath();
        ctx.arc(10, -23, 3.2, 0, Math.PI * 2);
        ctx.fill();

        // Ventanas cálidas iluminadas
        ctx.setFillStyle("#fde68a");
        ctx.fillRect(-66, -66, 32, 28);
        ctx.fillRect(34, -66, 32, 28);
        ctx.setStrokeStyle("#78350f");
        ctx.setLineWidth(2.5);
        ctx.strokeRect(-66, -66, 32, 28);
        ctx.strokeRect(34, -66, 32, 28);

        // Tejado rojo con borde de nieve
        ctx.setFillStyle("#b91c1c");
        ctx.beginPath();
        ctx.moveTo(-98, -86);
        ctx.lineTo(0, -152);
        ctx.lineTo(98, -86);
        ctx.closePath();
        ctx.fill();

        ctx.setStrokeStyle("#ffffff");
        ctx.setLineWidth(7);
        ctx.beginPath();
        ctx.moveTo(-98, -86);
        ctx.lineTo(0, -152);
        ctx.lineTo(98, -86);
        ctx.stroke();

        // Cartel del taller
        ctx.setFillStyle("#14532d");
        ctx.fillRect(-52, -104, 104, 20);
        ctx.setFillStyle("#fef08a");
        ctx.setFont("bold 11px sans-serif");
        ctx.setTextAlign("center");
        ctx.fillText("TALLER DE SANTA", 0, -90);
        ctx.restore();

        // 7. Árbol de Navidad a la izquierda (luces según nivel)
        drawTree(w * 0.17, h * 0.84, state.getTotalProducersOwned());

        // 8. Regalos apilados a la derecha según progreso
        int giftPiles = Math.min(6, 1 + (int) Math.log10(Math.max(10.0, state.totalGifts)));
        ctx.setFont("22px sans-serif");
        ctx.setTextAlign("center");
        for (int g = 0; g < giftPiles; g++) {
            double gx = w * 0.78 + (g % 3) * 24 - 20;
            double gy = h * 0.83 - (g / 3) * 22;
            ctx.fillText("🎁", gx, gy);
        }

        // 9. Copos de nieve
        ctx.setFillStyle("rgba(255, 255, 255, 0.85)");
        for (Snowflake f : flakes) {
            f.y += f.speed * dt;
            f.x += f.drift * dt;
            if (f.y > h) {
                f.y = -4;
                f.x = rng.nextDouble() * w;
            }
            if (f.x < 0) f.x = w;
            if (f.x > w) f.x = 0;
            ctx.beginPath();
            ctx.arc(f.x, f.y, f.r, 0, Math.PI * 2);
            ctx.fill();
        }

        // 10. Textos flotantes de clics
        Iterator<FloatingText> it = floats.iterator();
        ctx.setFont("bold 17px sans-serif");
        ctx.setTextAlign("center");
        while (it.hasNext()) {
            FloatingText ft = it.next();
            ft.life += dt;
            ft.y -= 48.0 * dt;
            if (ft.life >= ft.maxLife) {
                it.remove();
                continue;
            }
            double alpha = 1.0 - (ft.life / ft.maxLife);
            ctx.setFillStyle("rgba(254, 240, 138, " + alpha + ")");
            ctx.fillText(ft.text, ft.x, ft.y);
        }
    }

    private void drawTree(double x, double y, int producersOwned) {
        ctx.setFillStyle("#5c3a21");
        ctx.fillRect(x - 7, y - 16, 14, 18);

        ctx.setFillStyle("#15803d");
        for (int tier = 0; tier < 3; tier++) {
            double tw = 44 - tier * 10;
            double ty = y - 14 - tier * 24;
            ctx.beginPath();
            ctx.moveTo(x - tw, ty);
            ctx.lineTo(x, ty - 34);
            ctx.lineTo(x + tw, ty);
            ctx.closePath();
            ctx.fill();
        }

        // Estrella superior
        ctx.setFont("18px sans-serif");
        ctx.setTextAlign("center");
        ctx.fillText("⭐", x, y - 92);

        // Luces navideñas que brillan al comprar productores
        if (producersOwned > 0) {
            String[] colors = {"#ef4444", "#fbbf24", "#38bdf8", "#f472b6"};
            for (int i = 0; i < Math.min(8, producersOwned + 2); i++) {
                double lx = x - 20 + (i * 11 % 40);
                double ly = y - 24 - (i * 8 % 52);
                double glow = 0.5 + 0.5 * Math.sin(time * 4 + i);
                ctx.setFillStyle(colors[i % colors.length]);
                ctx.beginPath();
                ctx.arc(lx, ly, 2.5 + glow * 1.4, 0, Math.PI * 2);
                ctx.fill();
            }
        }
    }
}
