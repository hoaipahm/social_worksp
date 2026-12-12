"""Capture sampled method stacks for two first-use screens in the demo package."""

import argparse
import json
import re
import subprocess
import sys
import time
import uuid
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ADB = ROOT / ".tools/android-sdk/platform-tools/adb.exe"
PACKAGE = "app.hopnhat.demo"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    args = parser.parse_args()
    if not re.fullmatch(r"[A-Za-z0-9._:-]+", args.serial):
        raise ValueError("Invalid serial")
    output = ROOT / "docs/evidence/local/method-traces"
    output.mkdir(parents=True, exist_ok=True)

    def adb(*arguments):
        result = subprocess.run([str(ADB), "-s", args.serial, *arguments], capture_output=True, timeout=40, check=True)
        return result.stdout.decode("utf-8", errors="replace")

    def ui(action, value=None):
        command = [sys.executable, str(ROOT / "scripts/device-ui.py"), args.serial, action]
        if value is not None:
            command.append(value)
        return subprocess.run(command, capture_output=True, check=True, timeout=100).stdout.decode("utf-8")

    def trace(name, label):
        point = json.loads(ui("locate", label))
        temporary = "/data/local/tmp/hopnhat-profile-" + uuid.uuid4().hex + ".trace"
        started = False
        try:
            result = adb("shell", "am", "profile", "start", "--sampling", "1000", PACKAGE, temporary)
            if "Error" in result:
                raise RuntimeError(result)
            started = True
            adb("shell", "input", "tap", str(point["x"]), str(point["y"]))
            time.sleep(1.5)
        finally:
            if started:
                adb("shell", "am", "profile", "stop", PACKAGE)
            try:
                if started:
                    adb("pull", temporary, str(output / (name + ".trace")))
            finally:
                adb("shell", "rm", "-f", temporary)
        print(name, (output / (name + ".trace")).stat().st_size, flush=True)

    adb("shell", "input", "keyevent", "KEYCODE_WAKEUP")
    adb("shell", "am", "force-stop", PACKAGE)
    adb("shell", "am", "start", "-W", "-n", PACKAGE + "/app.hopnhat.MainActivity")
    time.sleep(1)
    trace("open-settings", "Appearance")
    ui("back")
    ui("tap", "Timeline")
    trace("open-chat", "Minh Anh")


if __name__ == "__main__":
    main()
