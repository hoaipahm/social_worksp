"""Exercise native lab controls. Never inspect login screens or a website DOM.

The explicit public-web capture action is only for the initial unauthenticated
S6 page-load experiment, before the user starts signing in.
"""

import argparse
import re
import subprocess
import time
import uuid
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ADB = ROOT / ".tools/android-sdk/platform-tools/adb.exe"
PACKAGE = "app.hopnhat.m0lab"
EVIDENCE = ROOT / "docs/evidence/local/m0-lab-device"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    parser.add_argument("action", choices=["launch", "tap", "scroll", "back", "capture", "public-web-capture"])
    parser.add_argument("value", nargs="?", default="overview")
    args = parser.parse_args()
    if not re.fullmatch(r"[A-Za-z0-9._:-]+", args.serial):
        raise ValueError("Invalid serial")

    def adb(*arguments, binary=False):
        result = subprocess.run([str(ADB), "-s", args.serial, *arguments], check=True, capture_output=True, timeout=40)
        return result.stdout if binary else result.stdout.decode("utf-8", errors="replace")

    def guard(web=False):
        top = adb("shell", "dumpsys activity activities | grep topResumedActivity")
        main = PACKAGE + "/.LabActivity" in top
        public = any(PACKAGE + "/." + name in top for name in ["ZaloWebActivity", "WhatsappWebActivity", "MessengerWebActivity", "FacebookWebActivity"])
        if not main and not (web and public):
            raise RuntimeError("Only the lab overview or an explicitly selected public web test may be exercised; no login/notification UI was read")

    def nodes():
        guard()
        temporary = "/data/local/tmp/m0-native-" + uuid.uuid4().hex + ".xml"
        try:
            subprocess.run([str(ADB), "-s", args.serial, "shell", "uiautomator", "dump", "--compressed", temporary], capture_output=True, timeout=40)
            root = ET.fromstring(adb("shell", "cat", temporary))
            selected = [node.attrib for node in root.iter("node") if node.get("package") == PACKAGE]
            if not selected:
                raise RuntimeError("Lab overview is not visible/unlocked")
            return selected
        finally:
            adb("shell", "rm", "-f", temporary)

    if args.action == "launch":
        adb("shell", "input", "keyevent", "KEYCODE_WAKEUP")
        adb("shell", "am", "start", "-W", "-n", PACKAGE + "/.LabActivity")
    elif args.action == "tap":
        selected = [node for node in nodes() if node.get("text") == args.value or node.get("content-desc") == args.value]
        if not selected:
            raise ValueError("The requested native lab control is not visible")
        left, top, right, bottom = map(int, re.findall(r"\d+", selected[0]["bounds"]))
        if right <= left or bottom <= top:
            raise ValueError("The control has no visible bounds")
        adb("shell", "input", "tap", str((left + right) // 2), str((top + bottom) // 2))
    elif args.action == "scroll":
        visible = nodes()
        max_x = max(int(re.findall(r"\d+", node["bounds"])[2]) for node in visible)
        max_y = max(int(re.findall(r"\d+", node["bounds"])[3]) for node in visible)
        adb("shell", "input", "swipe", str(max_x // 2), str(int(max_y * .75)), str(max_x // 2), str(int(max_y * .3)), "350")
    elif args.action == "back":
        guard(web=True)
        adb("shell", "input", "keyevent", "KEYCODE_BACK")
    else:
        guard(web=args.action == "public-web-capture")
        if args.action == "capture":
            nodes()
        if not re.fullmatch(r"[a-z0-9-]{1,60}", args.value):
            raise ValueError("Invalid capture label")
        EVIDENCE.mkdir(parents=True, exist_ok=True)
        destination = EVIDENCE / (args.value + ".png")
        destination.write_bytes(adb("exec-out", "screencap", "-p", binary=True))
        print(destination.relative_to(ROOT))


if __name__ == "__main__":
    main()
