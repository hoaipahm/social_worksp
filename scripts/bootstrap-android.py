"""Install a project-local Android toolchain from checksum-verified official archives."""

import concurrent.futures
import hashlib
import json
import shutil
import urllib.request
import xml.etree.ElementTree as ET
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
TOOLS = ROOT / ".tools"
SDK = TOOLS / "android-sdk"
GRADLE_VERSION = "9.6.0"
PACKAGES = {
    "cmdline-tools;19.0": "cmdline-tools/19.0",
    "build-tools;36.0.0": "build-tools/36.0.0",
    "platform-tools": "platform-tools",
}


def download(url, destination, expected=None, algorithm="sha1"):
    if not destination.exists():
        with urllib.request.urlopen(url, timeout=90) as response:
            with destination.open("wb") as output:
                shutil.copyfileobj(response, output)
    checksum = hashlib.new(algorithm, destination.read_bytes()).hexdigest()
    if expected and checksum != expected:
        destination.unlink()
        raise ValueError(f"Checksum mismatch: {destination.name}")
    return checksum


def unpack(archive, target):
    if (target / "source.properties").exists() or (target / "bin/gradle.bat").exists():
        return
    with zipfile.ZipFile(archive) as bundle:
        entries = [entry for entry in bundle.infolist() if not entry.is_dir()]
        prefixes = {entry.filename.split('/')[0] for entry in entries}
        strip_root = len(prefixes) == 1
        for entry in entries:
            relative = Path(*entry.filename.split('/')[1:]) if strip_root else Path(entry.filename)
            output = (target / relative).resolve()
            if not output.is_relative_to(target.resolve()):
                raise ValueError("Archive path escaped its destination")
            output.parent.mkdir(parents=True, exist_ok=True)
            with bundle.open(entry) as source, output.open('wb') as destination:
                shutil.copyfileobj(source, destination)


def install_package(package):
    metadata = ET.parse(TOOLS / 'metadata/android-repository.xml').getroot()
    node = next(node for node in metadata.findall('remotePackage')
                if node.get('path') == package and
                (node.find('channelRef') is None or node.find('channelRef').get('ref') == 'channel-0'))
    archive = next(node for node in node.findall('archives/archive')
                   if node.findtext('host-os') in (None, 'windows'))
    filename = archive.findtext('complete/url')
    output = TOOLS / 'downloads' / filename
    checksum = download('https://dl.google.com/android/repository/' + filename, output,
                        archive.findtext('complete/checksum'))
    unpack(output, SDK / PACKAGES[package])
    print(json.dumps({'installed': package, 'sha1': checksum}), flush=True)


def main():
    (TOOLS / 'downloads').mkdir(parents=True, exist_ok=True)
    with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
        list(pool.map(install_package, PACKAGES))
    url = f'https://services.gradle.org/distributions/gradle-{GRADLE_VERSION}-bin.zip'
    with urllib.request.urlopen(url + '.sha256', timeout=45) as response:
        expected = response.read().decode().strip()
    archive = TOOLS / f'downloads/gradle-{GRADLE_VERSION}-bin.zip'
    download(url, archive, expected, 'sha256')
    unpack(archive, TOOLS / f'gradle-{GRADLE_VERSION}')
    (ROOT / 'local.properties').write_text('sdk.dir=' + SDK.as_posix().replace(':', '\\:') + '\n', encoding='utf-8', newline='\n')
    print(json.dumps({'gradle': GRADLE_VERSION, 'sha256': expected, 'sdk': str(SDK)}), flush=True)


if __name__ == '__main__':
    main()
