"""Fuente única de datos y equilibrio económico de Christmas Tycoon (en español).

Este módulo define todos los productores, mejoras, eventos navideños y logros
del juego. A partir de aquí, `generate_java_catalog.py` genera el código Java
(`GameCatalog.java`) y `economy_simulator.py` verifica la progresión.
"""

from dataclasses import dataclass
from typing import List


@dataclass(frozen=True)
class ProducerConfig:
    id: str
    name: str
    icon: str
    description: str
    base_cost: float
    cost_multiplier: float
    base_gps: float  # Regalos por segundo


@dataclass(frozen=True)
class UpgradeConfig:
    id: str
    name: str
    icon: str
    description: str
    cost: float
    spirit_cost: int
    effect_type: str  # CLICK_MULT, GLOBAL_MULT, PRODUCER_MULT, EVENT_BOOST
    target_id: str    # id de productor o "" si es global/clic
    multiplier: float


@dataclass(frozen=True)
class EventConfig:
    id: str
    title: str
    icon: str
    description: str
    duration_seconds: float
    production_multiplier: float
    click_multiplier: float
    spirit_reward: int


@dataclass(frozen=True)
class AchievementConfig:
    id: str
    name: str
    icon: str
    description: str
    condition_type: str  # TOTAL_GIFTS, TOTAL_CLICKS, PRODUCERS_OWNED, DAY_REACHED, PRESTIGE
    threshold: float
    spirit_reward: int


GOAL_GIFTS_CHRISTMAS = 250_000.0
DAYS_UNTIL_CHRISTMAS = 24
SECONDS_PER_DAY = 25.0  # 24 días * 25s = ~10 minutos de campaña completa


PRODUCERS: List[ProducerConfig] = [
    ProducerConfig(
        id="elfo",
        name="Elfo Aprendiz",
        icon="🧝",
        description="Envuelve regalos a mano con ilusión y villancicos.",
        base_cost=15.0,
        cost_multiplier=1.15,
        base_gps=0.6,
    ),
    ProducerConfig(
        id="carpinteria",
        name="Banco de Carpintería",
        icon="🪵",
        description="Talla trenes de madera, peonzas y cascanueces clásicos.",
        base_cost=100.0,
        cost_multiplier=1.15,
        base_gps=4.0,
    ),
    ProducerConfig(
        id="envoltorio",
        name="Estación de Envoltorio",
        icon="🎀",
        description="Cinta mágica que envuelve y pone lazos automáticamente.",
        base_cost=650.0,
        cost_multiplier=1.16,
        base_gps=18.0,
    ),
    ProducerConfig(
        id="horno",
        name="Horno de Jengibre",
        icon="🍪",
        description="Galletas calientes que disparan la energía del taller.",
        base_cost=3_200.0,
        cost_multiplier=1.16,
        base_gps=75.0,
    ),
    ProducerConfig(
        id="renos",
        name="Establo de Renos",
        icon="🦌",
        description="Logística aérea impulsada por Rodolfo y su equipo.",
        base_cost=16_000.0,
        cost_multiplier=1.17,
        base_gps=310.0,
    ),
    ProducerConfig(
        id="fabrica",
        name="Fábrica Mágica",
        icon="🏭",
        description="Línea de montaje encantada con polvo de estrellas.",
        base_cost=85_000.0,
        cost_multiplier=1.18,
        base_gps=1_450.0,
    ),
    ProducerConfig(
        id="trineo",
        name="Trineo Supersónico",
        icon="🛷",
        description="Reparto cuántico capaz de cubrir continentes en segundos.",
        base_cost=420_000.0,
        cost_multiplier=1.19,
        base_gps=6_800.0,
    ),
]


UPGRADES: List[UpgradeConfig] = [
    UpgradeConfig(
        id="guantes_lana",
        name="Guantes de Lana Mágica",
        icon="🧤",
        description="Duplica los regalos obtenidos por cada clic en el taller.",
        cost=50.0,
        spirit_cost=0,
        effect_type="CLICK_MULT",
        target_id="",
        multiplier=2.0,
    ),
    UpgradeConfig(
        id="gorros_cascabel",
        name="Gorros con Cascabel",
        icon="🎅",
        description="Los Elfos Aprendices producen el doble de regalos.",
        cost=220.0,
        spirit_cost=0,
        effect_type="PRODUCER_MULT",
        target_id="elfo",
        multiplier=2.0,
    ),
    UpgradeConfig(
        id="herramientas_polo",
        name="Herramientas del Polo Norte",
        icon="🔨",
        description="Los Bancos de Carpintería producen x2 regalos.",
        cost=950.0,
        spirit_cost=0,
        effect_type="PRODUCER_MULT",
        target_id="carpinteria",
        multiplier=2.0,
    ),
    UpgradeConfig(
        id="cacao_caliente",
        name="Chocolate Caliente Infinito",
        icon="☕",
        description="Aumenta un 50% toda la producción del taller.",
        cost=2_500.0,
        spirit_cost=1,
        effect_type="GLOBAL_MULT",
        target_id="",
        multiplier=1.5,
    ),
    UpgradeConfig(
        id="lazos_dorados",
        name="Lazos Dorados Automáticos",
        icon="✨",
        description="Duplica la producción de las Estaciones de Envoltorio.",
        cost=5_500.0,
        spirit_cost=0,
        effect_type="PRODUCER_MULT",
        target_id="envoltorio",
        multiplier=2.0,
    ),
    UpgradeConfig(
        id="taller_turbo",
        name="Martillo de Nieve Turbo",
        icon="❄️",
        description="Triplica los regalos obtenidos por cada clic.",
        cost=12_000.0,
        spirit_cost=2,
        effect_type="CLICK_MULT",
        target_id="",
        multiplier=3.0,
    ),
    UpgradeConfig(
        id="zanahorias_brillantes",
        name="Zanahorias Estelares",
        icon="🥕",
        description="Duplica la eficiencia de los Establos de Renos.",
        cost=45_000.0,
        spirit_cost=2,
        effect_type="PRODUCER_MULT",
        target_id="renos",
        multiplier=2.0,
    ),
    UpgradeConfig(
        id="estrella_navidad",
        name="Estrella de Belén",
        icon="🌟",
        description="Duplica TODA la producción global del taller.",
        cost=110_000.0,
        spirit_cost=5,
        effect_type="GLOBAL_MULT",
        target_id="",
        multiplier=2.0,
    ),
]


EVENTS: List[EventConfig] = [
    EventConfig(
        id="lluvia_galletas",
        title="¡Lluvia de Galletas de Jengibre!",
        icon="🍪",
        description="Los elfos están pletóricos: producción x2 durante 20 segundos.",
        duration_seconds=20.0,
        production_multiplier=2.0,
        click_multiplier=1.5,
        spirit_reward=1,
    ),
    EventConfig(
        id="visita_rodolfo",
        title="¡Visita de Rodolfo!",
        icon="🦌",
        description="Su nariz ilumina todo el Polo Norte: producción x2.5 durante 18 segundos.",
        duration_seconds=18.0,
        production_multiplier=2.5,
        click_multiplier=1.0,
        spirit_reward=2,
    ),
    EventConfig(
        id="carta_especial",
        title="¡Carta de un Niño Especial!",
        icon="✉️",
        description="Inspiración navideña: tus clics valen x4 durante 15 segundos.",
        duration_seconds=15.0,
        production_multiplier=1.25,
        click_multiplier=4.0,
        spirit_reward=2,
    ),
    EventConfig(
        id="aurora_boreal",
        title="¡Aurora Boreal Mágica!",
        icon="🌌",
        description="Energía polar en el cielo: producción x3 durante 15 segundos.",
        duration_seconds=15.0,
        production_multiplier=3.0,
        click_multiplier=2.0,
        spirit_reward=3,
    ),
]


ACHIEVEMENTS: List[AchievementConfig] = [
    AchievementConfig(
        id="primer_regalo",
        name="Primer Regalo",
        icon="🎁",
        description="Fabrica tu primer regalo en el taller.",
        condition_type="TOTAL_GIFTS",
        threshold=1.0,
        spirit_reward=1,
    ),
    AchievementConfig(
        id="manos_rapidas",
        name="Manos Rápidas",
        icon="👆",
        description="Haz clic 50 veces en el taller de Papá Noel.",
        condition_type="TOTAL_CLICKS",
        threshold=50.0,
        spirit_reward=1,
    ),
    AchievementConfig(
        id="pequeno_taller",
        name="Pequeño Taller",
        icon="🏠",
        description="Acumula 1.000 regalos fabricados en total.",
        condition_type="TOTAL_GIFTS",
        threshold=1_000.0,
        spirit_reward=2,
    ),
    AchievementConfig(
        id="equipo_completo",
        name="Gran Equipo Navideño",
        icon="🎄",
        description="Consigue al menos 25 productores en total.",
        condition_type="PRODUCERS_OWNED",
        threshold=25.0,
        spirit_reward=2,
    ),
    AchievementConfig(
        id="mitad_diciembre",
        name="Espíritu de Adviento",
        icon="📅",
        description="Llega al 12 de diciembre gestionando el taller.",
        condition_type="DAY_REACHED",
        threshold=12.0,
        spirit_reward=2,
    ),
    AchievementConfig(
        id="fabrica_imparable",
        name="Fábrica Imparable",
        icon="⚡",
        description="Fabrica 50.000 regalos en total.",
        condition_type="TOTAL_GIFTS",
        threshold=50_000.0,
        spirit_reward=3,
    ),
    AchievementConfig(
        id="salvador_navidad",
        name="Salvador de la Navidad",
        icon="🏆",
        description="Alcanza la meta de 250.000 regalos para Nochebuena.",
        condition_type="TOTAL_GIFTS",
        threshold=GOAL_GIFTS_CHRISTMAS,
        spirit_reward=5,
    ),
    AchievementConfig(
        id="nueva_navidad",
        name="Espíritu Eterno",
        icon="🔄",
        description="Completa tu primer prestigio de Nueva Navidad.",
        condition_type="PRESTIGE",
        threshold=1.0,
        spirit_reward=4,
    ),
]
