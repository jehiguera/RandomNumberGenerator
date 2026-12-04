"""Smoke-test Randomizer on an already running emulator and capture real UI images."""
import os
import re
import struct
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PACKAGE = os.environ.get("RANDOMIZER_PACKAGE", "com.jehiguera.randomnumbergenerator")
DUMP_FILE = "/sdcard/randomizer-window.xml"
DIAGNOSTICS = Path("emulator-diagnostics")


def adb(*args, binary=False, timeout=30):
    return subprocess.check_output(["adb", *args], text=not binary, timeout=timeout)


def shell(*args):
    return adb("shell", *args)


def nodes():
    shell("uiautomator", "dump", DUMP_FILE)
    view = adb("exec-out", "cat", DUMP_FILE)
    return list(ET.fromstring(view).iter("node"))


def wait_node(label, *, prefix=False, swipe=None):
    observed = []
    for attempt in range(7):
        try:
            current_nodes = nodes()
            observed = [
                node.attrib.get("text", "") or node.attrib.get("content-desc", "")
                for node in current_nodes
            ]
            for node, value in zip(current_nodes, observed):
                match = value.startswith(label) if prefix else (
                    value == label or label in [part.strip() for part in re.split(r"[,\n]", value)]
                )
                if match and node.attrib.get("bounds"):
                    left, top, right, bottom = map(int, re.findall(r"\d+", node.attrib["bounds"]))
                    if left < right and top < bottom:
                        return node
        except (ET.ParseError, subprocess.SubprocessError):
            pass
        if swipe == "down" and attempt < 3:
            shell("input", "swipe", "540", "1550", "540", "650", "400")
        elif swipe == "up" and attempt < 3:
            shell("input", "swipe", "540", "650", "540", "1550", "400")
        time.sleep(0.65)
    raise AssertionError(f"Could not find {label!r}. Visible items: {[item for item in observed if item]}")


def tap(label, *, swipe=None):
    target = wait_node(label, swipe=swipe)
    left, top, right, bottom = map(int, re.findall(r"\d+", target.attrib["bounds"]))
    if left == right or top == bottom:
        raise AssertionError(f"Empty bounds for {label!r}")
    shell("input", "tap", str((left + right) // 2), str((top + bottom) // 2))


def capture(directory, name):
    picture = adb("exec-out", "screencap", "-p", binary=True)
    if not picture.startswith(b"\x89PNG\r\n\x1a\n"):
        raise AssertionError("Emulator screencap did not return a PNG")
    width, height = struct.unpack_from(">II", picture, 16)
    if (width, height) != (1080, 1920):
        raise AssertionError(f"Expected 1080x1920, captured {width}x{height}")
    (directory / (name + ".png")).write_bytes(picture)
    print(f"Captured {name}: {width}x{height}", flush=True)


def back_to_home():
    shell("input", "keyevent", "KEYCODE_BACK")
    wait_node("Elige una herramienta")


def smoke(directory):
    directory.mkdir(parents=True, exist_ok=True)
    shell("am", "start", "-W", "-n", f"{PACKAGE}/com.jehiguera.randomnumbergenerator.MainActivity")
    wait_node("Elige una herramienta")
    capture(directory, "01-inicio")

    tap("Ruleta")
    tap("Girar la ruleta", swipe="down")
    winner = wait_node("Ganadora: ", prefix=True, swipe="up").attrib["text"]
    assert winner.removeprefix("Ganadora: ") in {
        "Pizza", "Película", "Paseo", "Leer", "Videojuego", "Cocinar"
    }, f"Unexpected roulette result: {winner}"
    shell("input", "swipe", "540", "530", "540", "1510", "350")
    wait_node("Ruleta")
    capture(directory, "02-ruleta")

    back_to_home()
    tap("Dados")
    tap("Lanzar dados", swipe="down")
    total = int(wait_node("Total: ", prefix=True).attrib["text"].removeprefix("Total: "))
    assert 2 <= total <= 12, f"Two six-sided dice yielded {total}"
    capture(directory, "03-dados")

    back_to_home()
    tap("Equipos")
    tap("Crear equipos", swipe="down")
    wait_node("Equipos preparados: 2", swipe="down")
    wait_node("Equipo 1")
    wait_node("Equipo 2", swipe="down")
    capture(directory, "04-equipos")
    back_to_home()
    tap("Números")
    wait_node("Laboratorio al azar")
    tap("Generar", swipe="down")
    wait_node("Copiar todos", swipe="down")
    shell("input", "swipe", "540", "550", "540", "1680", "350")
    topics = {
        "Amplificador MOSFET", "Amplificador BJT", "Regulador lineal LM317", "Referencia TL431",
        "Convertidor DC/DC Buck", "Sistema fotovoltaico", "Baterías", "Amplificador operacional"
    }
    displayed = {node.attrib.get("text") for node in nodes()} & topics
    assert len(displayed) == 1, f"Expected a single CESA scene, found {displayed}"
    capture(directory, "05-numeros-cesa")
    back_to_home()
    tap("Acerca de y privacidad", swipe="down")
    wait_node("Jorge Higuera Portilla")
    wait_node("jhiguera@ieee.org")
    wait_node("Escribir al desarrollador")
    capture(directory, "06-acerca-de")
    wait_node("Qué puedes hacer", swipe="down")
    wait_node("Privacidad", swipe="down")
    back_to_home()
    print("Randomizer smoke checks passed on Android.", flush=True)


if __name__ == "__main__":
    try:
        smoke(Path(sys.argv[1]))
    except Exception:
        DIAGNOSTICS.mkdir(exist_ok=True)
        try:
            (DIAGNOSTICS / "failure.png").write_bytes(adb("exec-out", "screencap", "-p", binary=True))
            shell("uiautomator", "dump", DUMP_FILE)
            (DIAGNOSTICS / "failure-window.xml").write_text(adb("exec-out", "cat", DUMP_FILE), encoding="utf-8")
        except Exception as diagnostic_error:
            print(f"Could not save extra diagnostics: {diagnostic_error}", file=sys.stderr)
        raise
