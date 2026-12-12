"""Validate the experimental app boundary, translations and numeric-only reports."""

import argparse
import json
import re
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LAB = ROOT / "spikes/m0/src/main"
EVENTS = set(re.findall(r"\b[A-Z][A-Z_]+\b", (LAB / "kotlin/app/hopnhat/m0lab/LabJournal.kt").read_text(encoding="utf-8").split("enum class LabEvent {", 1)[1].split("}", 1)[0]))
ALLOWED_KEYS = {
    "event", "wall_ms", "elapsed_ms", "network", "battery_percent", "charging", "interactive",
    "service_start_count", "session_elapsed_ms", "since_heartbeat_ms", "group_summary", "title_present",
    "text_present", "big_text_present", "messaging_style", "messages_count", "shortcut_present", "remote_input_count",
    "platform", "handoff", "authenticated", "idle_cycles", "new_messages", "duration_ms", "http_status",
    "tls", "state", "is_cellular", "file_chooser", "camera", "microphone", "boot_changed", "native_ready",
}


def validate_text(text):
    events = []
    for line_number, line in enumerate(text.splitlines(), 1):
        if not line.strip():
            continue
        entry = json.loads(line)
        assert set(entry) <= ALLOWED_KEYS, f"Unknown report fields at line {line_number}"
        assert entry.get("event") in EVENTS, f"Unknown event at line {line_number}"
        assert all(isinstance(value, (int, bool)) for key, value in entry.items() if key != "event"), line_number
        events.append(entry)
    return events


def validate_report(path):
    return validate_text(path.read_text(encoding="utf-8"))


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--report", type=Path)
    args = parser.parse_args()
    resources = []
    for folder in ["values", "values-vi"]:
        rows = ET.parse(LAB / "res" / folder / "strings.xml").getroot()
        names = [row.attrib["name"] for row in rows]
        assert len(names) == len(set(names))
        resources.append({row.attrib["name"]: row.text or "" for row in rows})
    assert resources[0].keys() == resources[1].keys()
    for key in resources[0]:
        assert sorted(re.findall(r"%\d+\$[sdf]", resources[0][key])) == sorted(re.findall(r"%\d+\$[sdf]", resources[1][key])), key
    manifest = (LAB / "AndroidManifest.xml").read_text(encoding="utf-8")
    assert 'android:allowBackup="false"' in manifest
    assert 'android:usesCleartextTraffic="false"' in manifest
    assert 'android:foregroundServiceType="specialUse"' in manifest
    assert "dataSync" not in manifest and "remoteMessaging" not in manifest
    for source in (LAB / "kotlin").rglob("*.kt"):
        content = source.read_text(encoding="utf-8")
        assert not re.search(r"\b(?:evaluateJavascript|addJavascriptInterface|loadDataWithBaseURL)\s*\(", content), source
        assert not re.search(r"^import app\.hopnhat\.(?:testing|database|shell)", content, re.M), source
    events = validate_report(args.report) if args.report else []
    print(json.dumps({"lab_translations": len(resources[0]), "boundaries": "passed", "report_events": len(events)}))


if __name__ == "__main__":
    main()
