"""Read official repository metadata without modifying the user's global tools."""

import json
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / ".tools" / "metadata"
SOURCES = {
    "android-repository.xml": "https://dl.google.com/android/repository/repository2-3.xml",
    "agp.xml": "https://dl.google.com/dl/android/maven2/com/android/tools/build/gradle/maven-metadata.xml",
    "kotlin.xml": "https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/kotlin-gradle-plugin/maven-metadata.xml",
    "compose-bom.xml": "https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/maven-metadata.xml",
    "activity.xml": "https://dl.google.com/dl/android/maven2/androidx/activity/activity-compose/maven-metadata.xml",
    "lifecycle.xml": "https://dl.google.com/dl/android/maven2/androidx/lifecycle/lifecycle-runtime-compose/maven-metadata.xml",
    "room.xml": "https://dl.google.com/dl/android/maven2/androidx/room/room-runtime/maven-metadata.xml",
    "navigation.xml": "https://dl.google.com/dl/android/maven2/androidx/navigation/navigation-compose/maven-metadata.xml",
    "ksp.xml": "https://repo.maven.apache.org/maven2/com/google/devtools/ksp/symbol-processing-gradle-plugin/maven-metadata.xml",
    "coil.xml": "https://repo.maven.apache.org/maven2/io/coil-kt/coil3/coil-compose/maven-metadata.xml",
    "appcompat.xml": "https://dl.google.com/dl/android/maven2/androidx/appcompat/appcompat/maven-metadata.xml",
    "coroutines.xml": "https://repo.maven.apache.org/maven2/org/jetbrains/kotlinx/kotlinx-coroutines-android/maven-metadata.xml",
    "exif.xml": "https://dl.google.com/dl/android/maven2/androidx/exifinterface/exifinterface/maven-metadata.xml",
}


def main():
    OUTPUT.mkdir(parents=True, exist_ok=True)
    for name, url in SOURCES.items():
        with urllib.request.urlopen(url, timeout=45) as response:
            data = response.read()
        (OUTPUT / name).write_bytes(data)
        print(json.dumps({"file": name, "bytes": len(data)}), flush=True)


if __name__ == "__main__":
    main()
