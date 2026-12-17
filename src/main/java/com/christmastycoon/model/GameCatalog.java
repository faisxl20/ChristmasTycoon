package com.christmastycoon.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Catálogo generado automáticamente por python/generate_java_catalog.py.
 * No editar manualmente: modifica python/game_data.py y vuelve a generar.
 */
public final class GameCatalog {

    public static final double GOAL_GIFTS_CHRISTMAS = 250000.0;
    public static final int DAYS_UNTIL_CHRISTMAS = 24;
    public static final double SECONDS_PER_DAY = 25.0;

    public static final List<ProducerDef> PRODUCERS = Collections.unmodifiableList(Arrays.asList(
        new ProducerDef("elfo", "Elfo Aprendiz", "🧝", "Envuelve regalos a mano con ilusión y villancicos.", 15.0, 1.15, 0.6),
        new ProducerDef("carpinteria", "Banco de Carpintería", "🪵", "Talla trenes de madera, peonzas y cascanueces clásicos.", 100.0, 1.15, 4.0),
        new ProducerDef("envoltorio", "Estación de Envoltorio", "🎀", "Cinta mágica que envuelve y pone lazos automáticamente.", 650.0, 1.16, 18.0),
        new ProducerDef("horno", "Horno de Jengibre", "🍪", "Galletas calientes que disparan la energía del taller.", 3200.0, 1.16, 75.0),
        new ProducerDef("renos", "Establo de Renos", "🦌", "Logística aérea impulsada por Rodolfo y su equipo.", 16000.0, 1.17, 310.0),
        new ProducerDef("fabrica", "Fábrica Mágica", "🏭", "Línea de montaje encantada con polvo de estrellas.", 85000.0, 1.18, 1450.0),
        new ProducerDef("trineo", "Trineo Supersónico", "🛷", "Reparto cuántico capaz de cubrir continentes en segundos.", 420000.0, 1.19, 6800.0)
    ));

    public static final List<UpgradeDef> UPGRADES = Collections.unmodifiableList(Arrays.asList(
        new UpgradeDef("guantes_lana", "Guantes de Lana Mágica", "🧤", "Duplica los regalos obtenidos por cada clic en el taller.", 50.0, 0, "CLICK_MULT", "", 2.0),
        new UpgradeDef("gorros_cascabel", "Gorros con Cascabel", "🎅", "Los Elfos Aprendices producen el doble de regalos.", 220.0, 0, "PRODUCER_MULT", "elfo", 2.0),
        new UpgradeDef("herramientas_polo", "Herramientas del Polo Norte", "🔨", "Los Bancos de Carpintería producen x2 regalos.", 950.0, 0, "PRODUCER_MULT", "carpinteria", 2.0),
        new UpgradeDef("cacao_caliente", "Chocolate Caliente Infinito", "☕", "Aumenta un 50% toda la producción del taller.", 2500.0, 1, "GLOBAL_MULT", "", 1.5),
        new UpgradeDef("lazos_dorados", "Lazos Dorados Automáticos", "✨", "Duplica la producción de las Estaciones de Envoltorio.", 5500.0, 0, "PRODUCER_MULT", "envoltorio", 2.0),
        new UpgradeDef("taller_turbo", "Martillo de Nieve Turbo", "❄️", "Triplica los regalos obtenidos por cada clic.", 12000.0, 2, "CLICK_MULT", "", 3.0),
        new UpgradeDef("zanahorias_brillantes", "Zanahorias Estelares", "🥕", "Duplica la eficiencia de los Establos de Renos.", 45000.0, 2, "PRODUCER_MULT", "renos", 2.0),
        new UpgradeDef("estrella_navidad", "Estrella de Belén", "🌟", "Duplica TODA la producción global del taller.", 110000.0, 5, "GLOBAL_MULT", "", 2.0)
    ));

    public static final List<EventDef> EVENTS = Collections.unmodifiableList(Arrays.asList(
        new EventDef("lluvia_galletas", "¡Lluvia de Galletas de Jengibre!", "🍪", "Los elfos están pletóricos: producción x2 durante 20 segundos.", 20.0, 2.0, 1.5, 1),
        new EventDef("visita_rodolfo", "¡Visita de Rodolfo!", "🦌", "Su nariz ilumina todo el Polo Norte: producción x2.5 durante 18 segundos.", 18.0, 2.5, 1.0, 2),
        new EventDef("carta_especial", "¡Carta de un Niño Especial!", "✉️", "Inspiración navideña: tus clics valen x4 durante 15 segundos.", 15.0, 1.25, 4.0, 2),
        new EventDef("aurora_boreal", "¡Aurora Boreal Mágica!", "🌌", "Energía polar en el cielo: producción x3 durante 15 segundos.", 15.0, 3.0, 2.0, 3)
    ));

    public static final List<AchievementDef> ACHIEVEMENTS = Collections.unmodifiableList(Arrays.asList(
        new AchievementDef("primer_regalo", "Primer Regalo", "🎁", "Fabrica tu primer regalo en el taller.", "TOTAL_GIFTS", 1.0, 1),
        new AchievementDef("manos_rapidas", "Manos Rápidas", "👆", "Haz clic 50 veces en el taller de Papá Noel.", "TOTAL_CLICKS", 50.0, 1),
        new AchievementDef("pequeno_taller", "Pequeño Taller", "🏠", "Acumula 1.000 regalos fabricados en total.", "TOTAL_GIFTS", 1000.0, 2),
        new AchievementDef("equipo_completo", "Gran Equipo Navideño", "🎄", "Consigue al menos 25 productores en total.", "PRODUCERS_OWNED", 25.0, 2),
        new AchievementDef("mitad_diciembre", "Espíritu de Adviento", "📅", "Llega al 12 de diciembre gestionando el taller.", "DAY_REACHED", 12.0, 2),
        new AchievementDef("fabrica_imparable", "Fábrica Imparable", "⚡", "Fabrica 50.000 regalos en total.", "TOTAL_GIFTS", 50000.0, 3),
        new AchievementDef("salvador_navidad", "Salvador de la Navidad", "🏆", "Alcanza la meta de 250.000 regalos para Nochebuena.", "TOTAL_GIFTS", 250000.0, 5),
        new AchievementDef("nueva_navidad", "Espíritu Eterno", "🔄", "Completa tu primer prestigio de Nueva Navidad.", "PRESTIGE", 1.0, 4)
    ));

    private GameCatalog() {}
}
