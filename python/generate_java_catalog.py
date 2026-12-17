"""Genera `GameCatalog.java` a partir de la configuración definida en Python.

Permite mantener el balanceo, textos en español y datos del juego en Python
como fuente única de verdad, garantizando coherencia con el motor Java/TeaVM.
"""

from pathlib import Path
import game_data


ROOT_DIR = Path(__file__).resolve().parent.parent
OUTPUT_JAVA = ROOT_DIR / "src/main/java/com/christmastycoon/model/GameCatalog.java"


def escape_java(text: str) -> str:
    return (
        text.replace("\\", "\\\\")
        .replace('"', '\\"')
        .replace("\n", "\\n")
    )


def generate() -> Path:
    lines = [
        "package com.christmastycoon.model;",
        "",
        "import java.util.Arrays;",
        "import java.util.Collections;",
        "import java.util.List;",
        "",
        "/**",
        " * Catálogo generado automáticamente por python/generate_java_catalog.py.",
        " * No editar manualmente: modifica python/game_data.py y vuelve a generar.",
        " */",
        "public final class GameCatalog {",
        "",
        f"    public static final double GOAL_GIFTS_CHRISTMAS = {game_data.GOAL_GIFTS_CHRISTMAS};",
        f"    public static final int DAYS_UNTIL_CHRISTMAS = {game_data.DAYS_UNTIL_CHRISTMAS};",
        f"    public static final double SECONDS_PER_DAY = {game_data.SECONDS_PER_DAY};",
        "",
        "    public static final List<ProducerDef> PRODUCERS = Collections.unmodifiableList(Arrays.asList(",
    ]

    for idx, p in enumerate(game_data.PRODUCERS):
        comma = "," if idx < len(game_data.PRODUCERS) - 1 else ""
        lines.append(
            f'        new ProducerDef("{escape_java(p.id)}", "{escape_java(p.name)}", '
            f'"{escape_java(p.icon)}", "{escape_java(p.description)}", '
            f'{p.base_cost}, {p.cost_multiplier}, {p.base_gps}){comma}'
        )
    lines.append("    ));")
    lines.append("")
    lines.append("    public static final List<UpgradeDef> UPGRADES = Collections.unmodifiableList(Arrays.asList(")

    for idx, u in enumerate(game_data.UPGRADES):
        comma = "," if idx < len(game_data.UPGRADES) - 1 else ""
        lines.append(
            f'        new UpgradeDef("{escape_java(u.id)}", "{escape_java(u.name)}", '
            f'"{escape_java(u.icon)}", "{escape_java(u.description)}", '
            f'{u.cost}, {u.spirit_cost}, "{escape_java(u.effect_type)}", '
            f'"{escape_java(u.target_id)}", {u.multiplier}){comma}'
        )
    lines.append("    ));")
    lines.append("")
    lines.append("    public static final List<EventDef> EVENTS = Collections.unmodifiableList(Arrays.asList(")

    for idx, e in enumerate(game_data.EVENTS):
        comma = "," if idx < len(game_data.EVENTS) - 1 else ""
        lines.append(
            f'        new EventDef("{escape_java(e.id)}", "{escape_java(e.title)}", '
            f'"{escape_java(e.icon)}", "{escape_java(e.description)}", '
            f'{e.duration_seconds}, {e.production_multiplier}, {e.click_multiplier}, {e.spirit_reward}){comma}'
        )
    lines.append("    ));")
    lines.append("")
    lines.append("    public static final List<AchievementDef> ACHIEVEMENTS = Collections.unmodifiableList(Arrays.asList(")

    for idx, a in enumerate(game_data.ACHIEVEMENTS):
        comma = "," if idx < len(game_data.ACHIEVEMENTS) - 1 else ""
        lines.append(
            f'        new AchievementDef("{escape_java(a.id)}", "{escape_java(a.name)}", '
            f'"{escape_java(a.icon)}", "{escape_java(a.description)}", '
            f'"{escape_java(a.condition_type)}", {a.threshold}, {a.spirit_reward}){comma}'
        )
    lines.append("    ));")
    lines.append("")
    lines.append("    private GameCatalog() {}")
    lines.append("}")
    lines.append("")

    OUTPUT_JAVA.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT_JAVA.write_text("\n".join(lines), encoding="utf-8")
    return OUTPUT_JAVA


if __name__ == "__main__":
    out = generate()
    print(f"[Python] Generado catálogo Java en: {out}")
