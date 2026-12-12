"""Ensure a built live APK contains no sample fixture classes or sample conversations."""

import argparse
import json
import zipfile
from pathlib import Path

parser = argparse.ArgumentParser()
parser.add_argument("apk", type=Path)
args = parser.parse_args()
forbidden = ["DemoFixtures", "FakeConnector", "tg-minh", "tg-dev", "zl-mom", "lofi-chill-12.mp3", "Nhóm Dev Android VN", "1:08 / 3:24", "62% · 18 / 29 MB"]
with zipfile.ZipFile(args.apk) as archive:
    dex_files = [entry for entry in archive.namelist() if entry.endswith(".dex")]
    assert dex_files, "APK has no DEX files"
    for entry in dex_files:
        data = archive.read(entry)
        for marker in forbidden:
            assert marker.encode("utf-8") not in data, f"Live APK contains sample content: {marker}"
    assert not any("fixture" in name.lower() or "hopnhat-sample" in name.lower() for name in archive.namelist())
print(json.dumps({"apk": str(args.apk), "dex_files": len(dex_files), "live_isolation": "passed"}))
