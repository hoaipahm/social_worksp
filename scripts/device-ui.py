"""Capture and exercise only the explicitly selected Hợp Nhất demo application."""

import argparse
import json
import re
import subprocess
import struct
import sys
import time
import uuid
import unicodedata
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ADB = ROOT / ".tools/android-sdk/platform-tools/adb.exe"
PACKAGE = "app.hopnhat.demo"
OUTPUT = ROOT / "docs/evidence/local/device"


def main():
    sys.stdout.reconfigure(encoding="utf-8")
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    parser.add_argument("action", choices=["launch", "capture", "tap", "locate", "tap-point", "back", "type", "focus", "type-open", "scroll", "scroll-back"])
    parser.add_argument("value", nargs="?", default="inbox")
    parser.add_argument("--capture-after")
    parser.add_argument("--profile-output")
    args = parser.parse_args()
    if not re.fullmatch(r"[A-Za-z0-9._:-]+", args.serial):
        raise ValueError("Invalid device serial")

    def adb(*arguments, binary=False):
        result = subprocess.run([str(ADB), "-s", args.serial, *arguments], capture_output=True, timeout=40)
        if result.returncode:
            raise RuntimeError(result.stderr.decode("utf-8", errors="replace"))
        return result.stdout if binary else result.stdout.decode("utf-8", errors="replace")

    def nodes():
        root = None
        for attempt in range(2):
            temporary = "/data/local/tmp/hopnhat-ui-" + uuid.uuid4().hex + ".xml"
            try:
                # MIUI can report a missing system theme file despite producing valid app XML.
                subprocess.run([str(ADB), "-s", args.serial, "shell", "uiautomator", "dump", "--compressed", temporary],
                               capture_output=True, timeout=40)
                root = ET.fromstring(adb("shell", "cat", temporary))
                break
            except (RuntimeError, ET.ParseError, subprocess.TimeoutExpired):
                if attempt == 1:
                    raise RuntimeError("The device did not provide a valid UI tree; no app input or screenshot was performed") from None
            finally:
                adb("shell", "rm", "-f", temporary)
        selected = [node.attrib for node in root.iter("node") if node.get("package") == PACKAGE]
        if not selected:
            raise RuntimeError("Hợp Nhất demo is not visible; no screenshot or input was captured")
        return selected

    def tap_label(label):
        def normalized(value):
            return "".join(character for character in unicodedata.normalize("NFD", value.replace("đ", "d").replace("Đ", "D"))
                           if unicodedata.category(character) != "Mn").casefold()
        candidates = [node for node in nodes() if normalized(node.get("text", "")) == normalized(label)
                      or normalized(node.get("content-desc", "")) == normalized(label)]
        if not candidates:
            raise ValueError(f"App control is not visible: {label}")
        bounds = [int(value) for value in re.findall(r"\d+", candidates[0]["bounds"])]
        if bounds[2] <= bounds[0] or bounds[3] <= bounds[1]:
            raise RuntimeError("The app control has no usable accessibility bounds; inspect its screenshot before tapping")
        if args.action == "locate":
            print(json.dumps({"x": (bounds[0] + bounds[2]) // 2, "y": (bounds[1] + bounds[3]) // 2}))
            return
        profile_begin()
        adb("shell", "input", "tap", str((bounds[0] + bounds[2]) // 2), str((bounds[1] + bounds[3]) // 2))
        time.sleep(0.6)

    profile_path = None
    if args.profile_output:
        profile_path = Path(args.profile_output).resolve()
        if not profile_path.is_relative_to((ROOT / "docs/evidence/local").resolve()):
            raise ValueError("Profile output must remain inside local app evidence")

    def profile_begin():
        if profile_path is not None:
            adb("shell", "dumpsys", "gfxinfo", PACKAGE, "reset")

    adb("shell", "input", "keyevent", "KEYCODE_WAKEUP")
    OUTPUT.mkdir(parents=True, exist_ok=True)
    if args.action == "launch":
        print(adb("shell", "am", "start", "-W", "-n", PACKAGE + "/app.hopnhat.MainActivity"))
    elif args.action in ["tap", "locate"]:
        tap_label(args.value)
        if args.capture_after:
            if not re.fullmatch(r"[a-z0-9-]{1,60}", args.capture_after):
                raise ValueError("Invalid capture name")
            output = OUTPUT / (args.capture_after + ".png")
            output.write_bytes(adb("exec-out", "screencap", "-p", binary=True))
            print(output.relative_to(ROOT))
    elif args.action == "tap-point":
        nodes()
        if not re.fullmatch(r"\d+,\d+", args.value):
            raise ValueError("Coordinates must use x,y format")
        x, y = map(int, args.value.split(","))
        width, height = struct.unpack(">II", adb("exec-out", "screencap", "-p", binary=True)[16:24])
        if not (0 <= x < width and 0 <= y < height):
            raise ValueError("Coordinates are outside the inspected screen")
        profile_begin()
        adb("shell", "input", "tap", str(x), str(y))
        time.sleep(0.6)
    elif args.action == "back":
        nodes()
        adb("shell", "input", "keyevent", "KEYCODE_BACK")
    elif args.action in ["type", "focus", "type-open"]:
        candidates = [node for node in nodes() if node.get("class") == "android.widget.EditText"]
        if not candidates:
            raise RuntimeError("No editable field is visible in Hợp Nhất")
        bounds = [int(value) for value in re.findall(r"\d+", candidates[0]["bounds"])]
        profile_begin()
        adb("shell", "input", "tap", str((bounds[0] + bounds[2]) // 2), str((bounds[1] + bounds[3]) // 2))
        if args.action == "focus":
            if profile_path is not None:
                time.sleep(1.4)
                profile_path.parent.mkdir(parents=True, exist_ok=True)
                profile_path.write_text(adb("shell", "dumpsys", "gfxinfo", PACKAGE, "framestats"), encoding="utf-8")
            return
        if not re.fullmatch(r"[a-zA-Z0-9 ]{1,60}", args.value):
            raise ValueError("This test input accepts only short ASCII sample queries")
        adb("shell", "input", "text", args.value.replace(" ", "%s"))
        if args.action == "type":
            adb("shell", "input", "keyevent", "KEYCODE_BACK")
    elif args.action in ["scroll", "scroll-back"]:
        visible = nodes()
        maximum_x = max(int(re.findall(r"\d+", node["bounds"])[2]) for node in visible)
        maximum_y = max(int(re.findall(r"\d+", node["bounds"])[3]) for node in visible)
        start, end = (0.72, 0.34) if args.action == "scroll" else (0.34, 0.72)
        adb("shell", "input", "swipe", str(maximum_x // 2), str(int(maximum_y * start)),
            str(maximum_x // 2), str(int(maximum_y * end)), "350")
    elif args.action == "capture":
        visible = nodes()
        if not re.fullmatch(r"[a-z0-9-]{1,60}", args.value):
            raise ValueError("Invalid capture name")
        output = OUTPUT / (args.value + ".png")
        output.write_bytes(adb("exec-out", "screencap", "-p", binary=True))
        print(output.relative_to(ROOT))
        for node in visible:
            if node.get("text") or node.get("content-desc"):
                print({key: node.get(key, "") for key in ["text", "content-desc", "bounds"]})
    if profile_path is not None:
        time.sleep(0.8)
        profile_path.parent.mkdir(parents=True, exist_ok=True)
        profile_path.write_text(adb("shell", "dumpsys", "gfxinfo", PACKAGE, "framestats"), encoding="utf-8")


if __name__ == "__main__":
    main()
