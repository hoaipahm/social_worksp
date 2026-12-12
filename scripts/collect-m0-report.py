"""Collect only the M0 lab's fixed numeric journal, never Android notification dumps."""

import argparse
import datetime as dt
import importlib.util
import json
import re
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ADB = ROOT / ".tools/android-sdk/platform-tools/adb.exe"
PACKAGE = "app.hopnhat.m0lab"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    args = parser.parse_args()
    if not re.fullmatch(r"[A-Za-z0-9._:-]+", args.serial):
        raise ValueError("Invalid device serial")

    def adb(*arguments):
        return subprocess.run([str(ADB), "-s", args.serial, *arguments], check=True,
                              capture_output=True, timeout=30).stdout.decode("utf-8", errors="strict")

    validator_spec = importlib.util.spec_from_file_location("m0_validator", ROOT / "scripts/check-m0-lab.py")
    validator = importlib.util.module_from_spec(validator_spec)
    validator_spec.loader.exec_module(validator)
    raw = adb("exec-out", "run-as", PACKAGE, "cat", "files/m0-events.jsonl")
    events = validator.validate_text(raw)
    destination = ROOT / "docs/evidence/local/m0-lab" / dt.datetime.now(dt.timezone.utc).strftime("%Y%m%dT%H%M%SZ")
    destination.mkdir(parents=True, exist_ok=False)
    (destination / "events.jsonl").write_text(raw, encoding="utf-8")
    by_event = {}
    for event in events:
        by_event.setdefault(event["event"], []).append(event)
    starts = by_event.get("SERVICE_START", [])
    latest_start = starts[-1]["elapsed_ms"] if starts else 0
    heartbeats = [event for event in by_event.get("HEARTBEAT", []) if event["elapsed_ms"] >= latest_start]
    observed = max((event.get("session_elapsed_ms", 0) for event in heartbeats), default=0)
    summary = {
        "model": adb("shell", "getprop", "ro.product.model").strip(),
        "android_api": int(adb("shell", "getprop", "ro.build.version.sdk").strip()),
        "event_counts": {event: len(rows) for event, rows in by_event.items()},
        "latest_session_observed_minutes": observed // 60_000,
        "service_start_count": starts[-1].get("service_start_count") if starts else None,
        "last_heartbeat": heartbeats[-1] if heartbeats else None,
        "notification_platforms_seen": sorted({event["platform"] for event in by_event.get("NOTIFICATION_POSTED", [])}),
        "imap_mobile_connection_seen": any(event.get("is_cellular") for event in by_event.get("IMAP_CONNECTED", [])),
        "telegram_fresh_messages_seen": len(by_event.get("TELEGRAM_NEW_MESSAGE", [])),
        "web_platforms_finished": sorted({event["platform"] for event in by_event.get("WEB_FINISHED", [])}),
        "gate_status": "Evidence only. No gate is automatically declared passed.",
    }
    (destination / "summary.json").write_text(json.dumps(summary, indent=2), encoding="utf-8")
    print(json.dumps({"output": str(destination.relative_to(ROOT)), "summary": summary}))


if __name__ == "__main__":
    main()
