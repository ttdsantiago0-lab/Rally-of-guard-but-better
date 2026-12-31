#!/usr/bin/env python3
"""Cambia el nombre del mod en todo el código, de una vez.

    python3 tools/renombrar.py nuevoid "Nuevo Nombre" [paquete.java.nuevo]

Ejemplo: python3 tools/renombrar.py mesnada "Mesnada" com.david.mesnada
El id va en minúsculas, sin espacios ni tildes (letras, números y _). Después: ./gradlew build.
Un mundo viejo pierde los ítems y bloques del mod: hacerlo antes de abrir un mundo que se quiera conservar.
No toca docs/, tools/ ni el historial. No lo corre nadie solo: el nombre lo decide David.
"""
import os
import re
import subprocess
import sys

OLD_ID, OLD_NAME, OLD_PACKAGE = "rallyguard", "Rally of the Guard", "net.hfstack.rallyguard"
TEXT = (".java", ".json", ".toml", ".mcmeta", ".gradle", ".properties", ".yml", ".cfg", ".txt", ".md")


def main():
    if len(sys.argv) < 3 or not re.fullmatch(r"[a-z][a-z0-9_]{1,63}", sys.argv[1]):
        sys.exit(__doc__)
    new_id, name = sys.argv[1], sys.argv[2]
    package = sys.argv[3] if len(sys.argv) > 3 else f"net.{new_id}"
    root = subprocess.check_output(["git", "rev-parse", "--show-toplevel"], text=True).strip()
    os.chdir(root)
    if subprocess.check_output(["git", "status", "--porcelain", "--", "src"], text=True).strip():
        sys.exit("Hay cambios sin guardar en src/: haz commit primero.")
    files = [f for f in subprocess.check_output(["git", "ls-files", "-z", "src", "gradle", ".github", "build.gradle", "gradle.properties", "settings.gradle"], text=True).split("\0")
             if f.endswith(TEXT)]
    changed = 0
    for f in files:
        with open(f, encoding="utf-8", newline="") as h:
            s = h.read()
        t = s.replace(OLD_PACKAGE, package).replace(OLD_PACKAGE.replace(".", "/"), package.replace(".", "/")).replace(OLD_ID, new_id).replace(OLD_NAME, name)
        if t != s:
            changed += 1
            with open(f, "w", encoding="utf-8", newline="") as h:
                h.write(t)
    old_java, new_java = "src/main/java/" + OLD_PACKAGE.replace(".", "/"), "src/main/java/" + package.replace(".", "/")
    os.makedirs(os.path.dirname(new_java), exist_ok=True)
    subprocess.check_call(["git", "mv", old_java, new_java])
    # folders and files that carry the id: assets/<id>, data/<id>, <id>.mixins.json, <id>_sim
    for f in sorted({p for g in subprocess.check_output(["git", "ls-files", "src/main/resources"], text=True).splitlines() for p in parents(g) if OLD_ID in os.path.basename(p)}, key=len):
        if os.path.exists(f):
            subprocess.check_call(["git", "mv", f, os.path.join(os.path.dirname(f), os.path.basename(f).replace(OLD_ID, new_id))])
    left = subprocess.run(["git", "grep", "-lI", OLD_ID, "--", "src", "build.gradle", "gradle", ".github"], capture_output=True, text=True).stdout.split()
    print(f"{changed} archivos cambiados. Quedan con el nombre viejo: {left or 'ninguno'}")
    print("Falta a mano: licencia y autores en gradle.properties, y el logo.")


def parents(path):
    out = [path]
    while os.path.dirname(path):
        path = os.path.dirname(path)
        out.append(path)
    return out


if __name__ == "__main__":
    main()
