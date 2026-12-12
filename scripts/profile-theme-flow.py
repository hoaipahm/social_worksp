"""Measure first-use UI phases in the offline demo without accessing other apps."""

import argparse
import json
import re
import subprocess
import sys
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ADB = ROOT / ".tools/android-sdk/platform-tools/adb.exe"
PACKAGE = "app.hopnhat.demo"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    parser.add_argument("label", choices=["before", "after"])
    parser.add_argument("--input-only", action="store_true")
    args = parser.parse_args()
    if not re.fullmatch(r"[A-Za-z0-9._:-]+", args.serial):
        raise ValueError("Invalid serial")
    output = ROOT / "docs/evidence/local" / ("phases-" + args.label + ("-input-only" if args.input_only else ""))
    output.mkdir(parents=True, exist_ok=True)

    def adb(*arguments):
        result = subprocess.run([str(ADB), "-s", args.serial, *arguments], capture_output=True, check=True, timeout=40)
        return result.stdout.decode("utf-8", errors="replace")

    def ui(action, value=None, profile=None):
        command = [sys.executable, str(ROOT / "scripts/device-ui.py"), args.serial, action]
        if value is not None:
            command.append(value)
        if profile is not None:
            command.extend(["--profile-output", str(profile)])
        subprocess.run(command, capture_output=True, check=True, timeout=100)

    report = {}

    def measure(name, action, value=None):
        path = output / (name + ".txt")
        if args.input_only:
            ui(action, value, profile=path)
            raw = path.read_text(encoding="utf-8")
        else:
            adb("shell", "dumpsys", "gfxinfo", PACKAGE, "reset")
            ui(action, value)
            time.sleep(0.8)
            raw = adb("shell", "dumpsys", "gfxinfo", PACKAGE, "framestats")
            path.write_text(raw, encoding="utf-8")
        frames = re.search(r"Total frames rendered: (\d+)", raw)
        jank = re.search(r"Janky frames: (\d+) \(([\d.]+)%\)", raw)
        p95 = re.search(r"95th percentile: (\d+)ms", raw)
        report[name] = {"frames": int(frames[1]) if frames else None,
                        "janky": int(jank[1]) if jank else None,
                        "jank_percent": float(jank[2]) if jank else None,
                        "p95_ms": int(p95[1]) if p95 else None}
        print(name, json.dumps(report[name]), flush=True)

    adb("shell", "input", "keyevent", "KEYCODE_WAKEUP")
    adb("shell", "am", "force-stop", PACKAGE)
    launch = adb("shell", "am", "start", "-W", "-n", PACKAGE + "/app.hopnhat.MainActivity")
    if args.label == "after":
        # Match the light palette used at the start of the recorded before run.
        ui("tap", "Appearance")
        ui("tap", "Choose theme")
        ui("type", "Milkshake Mint")
        ui("tap", "Bearded Theme Milkshake Mint")
        adb("shell", "am", "force-stop", PACKAGE)
        launch = adb("shell", "am", "start", "-W", "-n", PACKAGE + "/app.hopnhat.MainActivity")
    (output / "startup.txt").write_text(launch, encoding="utf-8")
    time.sleep(1)
    measure("open-settings", "tap", "Appearance")
    measure("open-picker", "tap", "Choose theme")
    measure("select-umbra", "tap", "Activate UMBRA protocol")
    ui("back")
    measure("inbox-mode", "tap", "Timeline")
    measure("open-chat", "tap", "Minh Anh")
    measure("open-keyboard", "focus")
    ui("back")
    ui("back")
    measure("open-tasks", "tap-point", "405,2180")
    (output / "summary.json").write_text(json.dumps(report, indent=2), encoding="utf-8")


if __name__ == "__main__":
    main()
