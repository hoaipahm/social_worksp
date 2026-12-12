"""Generate offline Android palettes from pinned, public upstream theme data."""

import hashlib
import json
import re
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CACHE = ROOT / ".tools/theme-sources"
SOURCES = {
    "Cyberpunk": ("prometheux-ar/cyberpunk", "632f187e343fafc499d89f5ddaa6895ebc10ab94"),
    "Bearded": ("BeardedBear/bearded-theme", "d7fe40e1977589849ab81cba0d4301c9f4396493"),
}


def fetch(family, path):
    repository, commit = SOURCES[family]
    destination = CACHE / family.lower() / path
    if not destination.exists():
        url = f"https://raw.githubusercontent.com/{repository}/{commit}/{urllib.parse.quote(path, safe='/')}"
        request = urllib.request.Request(url, headers={"User-Agent": "HopNhat-theme-import"})
        data = urllib.request.urlopen(request, timeout=45).read()
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_bytes(data)
    return destination.read_bytes()


def parse_jsonc(data):
    text = data.decode("utf-8-sig")
    output = []
    index = 0
    while index < len(text):
        if text[index] == '"':
            start = index
            index += 1
            while index < len(text):
                if text[index] == "\\":
                    index += 2
                elif text[index] == '"':
                    index += 1
                    break
                else:
                    index += 1
            output.append(text[start:index])
        elif text.startswith("//", index):
            end = text.find("\n", index)
            index = len(text) if end < 0 else end
        elif text.startswith("/*", index):
            end = text.find("*/", index + 2)
            if end < 0:
                raise ValueError("Unterminated JSON comment")
            index = end + 2
        elif text[index] == "," and text[index + 1:].lstrip().startswith(("}", "]")):
            index += 1
        else:
            output.append(text[index])
            index += 1
    return json.loads("".join(output))


def color(value, background="#000000"):
    if not isinstance(value, str) or not re.fullmatch(r"#[0-9a-fA-F]{6}([0-9a-fA-F]{2})?", value):
        raise ValueError(f"Unsupported theme color: {value}")
    channels = [int(value[index:index + 2], 16) for index in (1, 3, 5)]
    if len(value) == 9:
        alpha = int(value[7:9], 16) / 255
        channels = [round(channel * alpha + int(background[index:index + 2], 16) * (1 - alpha))
                    for channel, index in zip(channels, (1, 3, 5))]
    return "0xFF" + "".join(f"{channel:02X}" for channel in channels)


def main():
    themes = []
    provenance = []
    for family in SOURCES:
        package = json.loads(fetch(family, "package.json"))
        entries = package["contributes"]["themes"]
        if family == "Bearded":
            raw = fetch(family, "dist/zed/themes/bearded-theme.json")
            generated = {theme["name"]: theme for theme in json.loads(raw)["themes"]}
            assert set(generated) == {entry["label"] for entry in entries}
        for entry in entries:
            if family == "Bearded":
                theme = generated[entry["label"]]
                source = theme["style"]
                values = [source[key] for key in ["editor.background", "surface.background", "element.background",
                                                  "text", "text.muted", "text.accent", "border", "error"]]
                source_path = "dist/zed/themes/bearded-theme.json"
                dark = theme["appearance"] == "dark"
            else:
                source_path = entry["path"].removeprefix("./")
                source = parse_jsonc(fetch(family, source_path))["colors"]
                background = source["editor.background"]
                foreground = source.get("editor.foreground", source["foreground"])
                values = [background, source.get("sideBar.background", background),
                          source.get("input.background", background), foreground,
                          source.get("descriptionForeground", foreground), source.get("activityBar.foreground", source["button.background"]),
                          source.get("panel.border", source.get("focusBorder", foreground)),
                          source.get("errorForeground", "#E35535")]
                dark = entry["uiTheme"] in ("vs-dark", "hc-black")
            identifier = family.lower() + "-" + re.sub(r"[^a-z0-9]+", "-", entry["label"].lower()).strip("-")
            colors = [color(value, values[0]) for value in values]
            themes.append((identifier, entry["label"], family, dark, colors))
            provenance.append({"id": identifier, "name": entry["label"], "family": family,
                               "dark": dark, "source": source_path, "colors": values})
        license_data = fetch(family, "LICENSE")
        license_path = ROOT / "licenses" / (family + "-GPL-3.0.txt")
        license_path.write_bytes(license_data)
        asset = ROOT / "core/ui/src/main/assets/theme-licenses" / license_path.name
        asset.parent.mkdir(parents=True, exist_ok=True)
        asset.write_bytes(license_data)
    assert len(themes) == 67 and len({theme[0] for theme in themes}) == len(themes)
    lines = ["// SPDX-License-Identifier: GPL-3.0-only", "// Generated by scripts/import-theme-catalog.py. Do not edit palette values manually.",
             "package app.hopnhat.model", "", "internal val importedThemePresets: List<ThemePreset> = listOf("]
    for identifier, name, family, dark, colors in themes:
        lines.append(f"    ThemePreset({json.dumps(identifier)}, {json.dumps(name)}, {json.dumps(family)}, {str(dark).lower()},")
        lines.append("        " + ", ".join(colors) + "),")
    lines.append(")\n")
    (ROOT / "core/model/src/main/kotlin/app/hopnhat/model/ImportedThemePresets.kt").write_text("\n".join(lines), encoding="utf-8")
    manifest = {"sources": {family: {"repository": repo, "commit": commit, "license": "GPL-3.0"}
                             for family, (repo, commit) in SOURCES.items()}, "themes": provenance}
    output = ROOT / "docs/design/theme-catalog.json"
    output.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps({"themes": len(themes), "families": {family: sum(t[2] == family for t in themes) for family in SOURCES},
                      "catalog_sha256": hashlib.sha256(output.read_bytes()).hexdigest()}))


if __name__ == "__main__":
    main()
