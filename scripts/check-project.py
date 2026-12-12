"""Check localization, architecture boundaries, and demo/live source isolation."""

import json
import re
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def main():
    resource_root = ROOT / "feature/shell/src/main/res"
    translations = {}
    for folder in ["values", "values-vi"]:
        tree = ET.parse(resource_root / folder / "strings.xml")
        names = [node.attrib["name"] for node in tree.getroot()]
        assert len(names) == len(set(names)), f"Duplicate resource names in {folder}"
        translations[folder] = {node.attrib["name"]: node.text or "" for node in tree.getroot()}
    assert translations["values"].keys() == translations["values-vi"].keys(), "Missing translations"
    for name, english in translations["values"].items():
        pattern = r"%\d+\$[dsf]"
        assert sorted(re.findall(pattern, english)) == sorted(re.findall(pattern, translations["values-vi"][name])), name
    for source in (ROOT / "core/model/src").rglob("*.kt"):
        assert not re.search(r"^import (android\.|androidx\.)", source.read_text(encoding="utf-8"), re.M), source
    for source in (ROOT / "feature").rglob("*.kt"):
        assert not re.search(r"^import app\.hopnhat\.(connector|testing)", source.read_text(encoding="utf-8"), re.M), source
    for source in (ROOT / "app/src/main").rglob("*.kt"):
        assert "app.hopnhat.testing" not in source.read_text(encoding="utf-8"), source
    for source in (ROOT / "app/src/live").rglob("*.kt"):
        assert "DemoFixtures" not in source.read_text(encoding="utf-8"), source
    manifest = (ROOT / "app/src/main/AndroidManifest.xml").read_text(encoding="utf-8")
    assert 'android:allowBackup="false"' in manifest
    assert 'android:usesCleartextTraffic="false"' in manifest
    for permission in ["READ_CONTACTS", "READ_SMS", "READ_EXTERNAL_STORAGE", "READ_MEDIA_IMAGES", "QUERY_ALL_PACKAGES"]:
        assert permission not in manifest, permission
    print(json.dumps({"translated_strings": len(translations["values"]), "architecture": "passed", "source_isolation": "passed", "manifest": "passed"}))


if __name__ == "__main__":
    main()
