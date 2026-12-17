"""Pipeline automatizado en Python para compilar y publicar Christmas Tycoon.

Pasos que ejecuta:
1. Genera `GameCatalog.java` desde `python/game_data.py`.
2. Ejecuta `economy_simulator.py` y exporta el informe de balanceo en `docs/data/`.
3. Localiza el JDK (incluyendo el JDK integrado de VS Code) y Maven (descargando
   Apache Maven portable en `.tools/` si no está instalado globalmente).
4. Compila el proyecto Java a JavaScript/HTML5 con TeaVM (`mvn package`).
5. Empaqueta la web estática final en `docs/` lista para GitHub Pages.
6. Opcionalmente levanta un servidor HTTP local con `--serve`.
"""

import argparse
import os
import shutil
import subprocess
import sys
import tarfile
import urllib.request
from pathlib import Path

import economy_simulator
import generate_java_catalog


ROOT_DIR = Path(__file__).resolve().parent.parent
TOOLS_DIR = ROOT_DIR / ".tools"
DOCS_DIR = ROOT_DIR / "docs"
WEBAPP_DIR = ROOT_DIR / "src/main/webapp"
GENERATED_JS = ROOT_DIR / "target/generated/js/classes.js"

MAVEN_VERSION = "3.9.9"
MAVEN_URL = (
    f"https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/"
    f"{MAVEN_VERSION}/apache-maven-{MAVEN_VERSION}-bin.tar.gz"
)


def find_java_home() -> Path:
    # 1. JAVA_HOME explícito
    env_java = os.environ.get("JAVA_HOME")
    if env_java and (Path(env_java) / "bin/javac").exists():
        return Path(env_java)

    # 2. javac en PATH
    javac = shutil.which("javac")
    if javac:
        return Path(javac).resolve().parent.parent

    # 3. JDK embebido en la extensión RedHat Java de VS Code
    vscode_ext = Path.home() / ".vscode/extensions"
    if vscode_ext.exists():
        for javac_path in sorted(vscode_ext.glob("redhat.java-*/jre/*/bin/javac"), reverse=True):
            return javac_path.parent.parent

    raise RuntimeError(
        "No se encontró ningún JDK (javac). Instala OpenJDK 17+ o configura JAVA_HOME."
    )


def find_or_install_maven() -> Path:
    mvn = shutil.which("mvn")
    if mvn:
        return Path(mvn)

    local_mvn = TOOLS_DIR / f"apache-maven-{MAVEN_VERSION}/bin/mvn"
    if local_mvn.exists():
        return local_mvn

    TOOLS_DIR.mkdir(parents=True, exist_ok=True)
    archive_path = TOOLS_DIR / f"apache-maven-{MAVEN_VERSION}-bin.tar.gz"
    print(f"[Python] Descargando Apache Maven {MAVEN_VERSION} en {TOOLS_DIR}...")
    urllib.request.urlretrieve(MAVEN_URL, archive_path)
    with tarfile.open(archive_path, "r:gz") as tar:
        tar.extractall(TOOLS_DIR, filter="data")
    archive_path.unlink(missing_ok=True)
    if not local_mvn.exists():
        raise RuntimeError("No se pudo extraer Apache Maven correctamente.")
    return local_mvn


def package_docs() -> None:
    DOCS_DIR.mkdir(parents=True, exist_ok=True)
    (DOCS_DIR / "js").mkdir(parents=True, exist_ok=True)

    for filename in ("index.html", "styles.css"):
        src = WEBAPP_DIR / filename
        if not src.exists():
            raise FileNotFoundError(f"Falta archivo web: {src}")
        shutil.copy2(src, DOCS_DIR / filename)

    if not GENERATED_JS.exists():
        raise FileNotFoundError(f"TeaVM no generó {GENERATED_JS}")
    shutil.copy2(GENERATED_JS, DOCS_DIR / "js/classes.js")
    print(f"[Python] Web estática lista para GitHub Pages en: {DOCS_DIR}")


def build() -> None:
    print("[Python] 1/4 Generando catálogo Java desde game_data.py...")
    generate_java_catalog.generate()

    print("[Python] 2/4 Simulando equilibrio económico...")
    economy_simulator.export_report()

    print("[Python] 3/4 Compilando Java -> HTML5/JS con TeaVM...")
    java_home = find_java_home()
    mvn_bin = find_or_install_maven()
    env = os.environ.copy()
    env["JAVA_HOME"] = str(java_home)
    env["PATH"] = f"{java_home / 'bin'}:{env.get('PATH', '')}"

    print(f"[Python] Usando JAVA_HOME={java_home}")
    subprocess.run(
        [str(mvn_bin), "-q", "package"],
        cwd=ROOT_DIR,
        env=env,
        check=True,
    )

    print("[Python] 4/4 Empaquetando sitio estático en docs/...")
    package_docs()


def serve(port: int) -> None:
    import http.server
    import socketserver

    os.chdir(DOCS_DIR)
    handler = http.server.SimpleHTTPRequestHandler
    with socketserver.TCPServer(("127.0.0.1", port), handler) as httpd:
        print(f"[Python] Christmas Tycoon disponible en http://127.0.0.1:{port}")
        httpd.serve_forever()


def main() -> None:
    parser = argparse.ArgumentParser(description="Compila y publica Christmas Tycoon.")
    parser.add_argument("--serve", action="store_true", help="Levanta servidor local tras compilar.")
    parser.add_argument("--port", type=int, default=8000, help="Puerto HTTP local (por defecto 8000).")
    args = parser.parse_args()

    build()
    if args.serve:
        serve(args.port)


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"[Error] {exc}", file=sys.stderr)
        sys.exit(1)
