"""Simulador económico en Python para verificar el equilibrio de Christmas Tycoon.

Simula un jugador activo (clics moderados + compra inteligente de productores y mejoras)
durante los 24 días de Adviento y exporta un informe JSON a `docs/data/balance_report.json`.
"""

import json
from pathlib import Path
from typing import Dict, Set
import game_data


ROOT_DIR = Path(__file__).resolve().parent.parent
REPORT_PATH = ROOT_DIR / "docs/data/balance_report.json"


def producer_cost(p: game_data.ProducerConfig, owned: int) -> float:
    return p.base_cost * (p.cost_multiplier ** owned)


def simulate(clicks_per_second: float = 2.0, dt: float = 1.0) -> dict:
    total_seconds = int(game_data.DAYS_UNTIL_CHRISTMAS * game_data.SECONDS_PER_DAY)
    gifts = 0.0
    total_gifts = 0.0
    spirit = 0
    owned: Dict[str, int] = {p.id: 0 for p in game_data.PRODUCERS}
    bought_upgrades: Set[str] = set()
    unlocked_achievements: Set[str] = set()
    total_clicks = 0
    goal_reached_day = None

    daily_snapshots = []

    for sec in range(1, total_seconds + 1):
        # Calcular multiplicadores
        click_mult = 1.0
        global_mult = 1.0
        prod_mult: Dict[str, float] = {p.id: 1.0 for p in game_data.PRODUCERS}
        for u in game_data.UPGRADES:
            if u.id in bought_upgrades:
                if u.effect_type == "CLICK_MULT":
                    click_mult *= u.multiplier
                elif u.effect_type == "GLOBAL_MULT":
                    global_mult *= u.multiplier
                elif u.effect_type == "PRODUCER_MULT":
                    prod_mult[u.target_id] *= u.multiplier

        # Producción automática + clics
        gps = sum(
            owned[p.id] * p.base_gps * prod_mult[p.id]
            for p in game_data.PRODUCERS
        ) * global_mult
        click_gain = (1.0 + gps * 0.02) * click_mult * clicks_per_second * dt
        gain = gps * dt + click_gain
        gifts += gain
        total_gifts += gain
        total_clicks += int(clicks_per_second * dt)

        # Evento periódico cada 45s (simula aceptación de eventos)
        if sec % 45 == 0:
            spirit += 1

        # Logros
        day = min(game_data.DAYS_UNTIL_CHRISTMAS, int(sec // game_data.SECONDS_PER_DAY) + 1)
        total_owned = sum(owned.values())
        for a in game_data.ACHIEVEMENTS:
            if a.id in unlocked_achievements:
                continue
            ok = False
            if a.condition_type == "TOTAL_GIFTS" and total_gifts >= a.threshold:
                ok = True
            elif a.condition_type == "TOTAL_CLICKS" and total_clicks >= a.threshold:
                ok = True
            elif a.condition_type == "PRODUCERS_OWNED" and total_owned >= a.threshold:
                ok = True
            elif a.condition_type == "DAY_REACHED" and day >= a.threshold:
                ok = True
            if ok:
                unlocked_achievements.add(a.id)
                spirit += a.spirit_reward

        if goal_reached_day is None and total_gifts >= game_data.GOAL_GIFTS_CHRISTMAS:
            goal_reached_day = day

        # Comprar mejoras disponibles
        for u in game_data.UPGRADES:
            if u.id not in bought_upgrades and gifts >= u.cost and spirit >= u.spirit_cost:
                gifts -= u.cost
                spirit -= u.spirit_cost
                bought_upgrades.add(u.id)

        # Comprar productor con mejor retorno (gps / coste)
        best_p = None
        best_score = -1.0
        for p in game_data.PRODUCERS:
            c = producer_cost(p, owned[p.id])
            if gifts >= c:
                score = (p.base_gps * prod_mult[p.id]) / c
                if score > best_score:
                    best_score = score
                    best_p = p
        if best_p is not None:
            gifts -= producer_cost(best_p, owned[best_p.id])
            owned[best_p.id] += 1

        if sec % int(game_data.SECONDS_PER_DAY) == 0:
            daily_snapshots.append({
                "day": day,
                "total_gifts": round(total_gifts, 1),
                "gps": round(gps, 1),
                "producers": sum(owned.values()),
                "upgrades": len(bought_upgrades),
            })

    report = {
        "goal_gifts": game_data.GOAL_GIFTS_CHRISTMAS,
        "days_campaign": game_data.DAYS_UNTIL_CHRISTMAS,
        "simulated_clicks_per_second": clicks_per_second,
        "final_total_gifts": round(total_gifts, 1),
        "goal_reached_on_day": goal_reached_day,
        "balanced": goal_reached_day is not None,
        "producers_final": owned,
        "upgrades_bought": len(bought_upgrades),
        "achievements_unlocked": len(unlocked_achievements),
        "daily_snapshots": daily_snapshots,
    }
    return report


def export_report() -> Path:
    report = simulate()
    REPORT_PATH.parent.mkdir(parents=True, exist_ok=True)
    REPORT_PATH.write_text(json.dumps(report, indent=2, ensure_ascii=False), encoding="utf-8")
    return REPORT_PATH


if __name__ == "__main__":
    path = export_report()
    data = json.loads(path.read_text(encoding="utf-8"))
    print(f"[Python] Informe de balanceo exportado en: {path}")
    print(
        f"[Python] Regalos finales (24 dic): {data['final_total_gifts']:,.0f} | "
        f"Meta alcanzada el día: {data['goal_reached_on_day']} | "
        f"Equilibrado: {data['balanced']}"
    )
