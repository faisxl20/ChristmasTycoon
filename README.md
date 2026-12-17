# 🎄 Christmas Tycoon

Juego de gestión (*Tycoon*) de Navidad en español desarrollado con **Java (TeaVM)** y **Python**, exportado como aplicación web estática **HTML5** lista para GitHub Pages.

## Arquitectura (Java + Python → HTML5)

* **Python (`python/`)**:
  * `game_data.py`: Fuente única de verdad con todos los productores, mejoras, eventos navideños y logros en español.
  * `generate_java_catalog.py`: Genera automáticamente `GameCatalog.java` a partir de los datos en Python.
  * `economy_simulator.py`: Simula una campaña completa del 1 al 24 de diciembre para verificar el equilibrio económico y exporta `docs/data/balance_report.json`.
  * `build_and_serve.py`: Orquesta todo el pipeline (generación de datos, simulación, compilación Java → JS con TeaVM, empaquetado en `docs/` y servidor HTTP local).
* **Java (`src/main/java/com/christmastycoon/`)**:
  * `model/`: Estado de partida (`GameState`) y definiciones inmutables (`ProducerDef`, `UpgradeDef`, `EventDef`, `AchievementDef`, `GameCatalog`).
  * `engine/`: Motor principal (`GameEngine`) con producción por segundo, eventos aleatorios, logros, prestigio (*Nueva Navidad*) y persistencia en `localStorage` (`SaveManager`).
  * `ui/`: Escena animada en HTML5 Canvas (`WorkshopCanvas`), controlador reactivo del DOM (`DomController`) y punto de entrada TeaVM (`Main`).
* **Web estática (`docs/`)**:
  * Salida lista para publicar directamente con **GitHub Pages** (rama `main`, carpeta `/docs`).

## Cómo compilar y ejecutar localmente

```bash
python3 python/build_and_serve.py --serve
```

Después abre `http://127.0.0.1:8000` en tu navegador.

## Publicación en GitHub Pages

1. Sube el proyecto a `https://github.com/faisxl20/ChristmasTycoon.git`.
2. En GitHub, ve a **Settings → Pages**.
3. Selecciona **Deploy from a branch**, rama **`main`** y carpeta **`/docs`**.
