"""Check the pinned M0 native artifact before packaging or installing it."""

import argparse
import hashlib
import json
import struct
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--apk", type=Path)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    lock = json.loads((ROOT / "scripts/tdlib/sources.json").read_text(encoding="utf-8"))
    directory = ROOT / ".tools/tdlib-android"
    native = directory / "jniLibs/arm64-v8a/libtdjsonjava.so"
    data = native.read_bytes()
    assert data[:6] == b"\x7fELF\x02\x01", "Expected a 64-bit little-endian ELF library"
    assert struct.unpack_from("<H", data, 16)[0] == 3, "Expected a shared object"
    assert struct.unpack_from("<H", data, 18)[0] == 183, "Expected AArch64"
    assert b"JNI_OnLoad\x00" in data, "JNI entrypoint is missing"
    assert len(data) > 1_000_000, "Native artifact is unexpectedly small"
    assert (directory / "licenses/TDLib-Boost.txt").is_file()
    assert (directory / "licenses/OpenSSL-Apache-2.0.txt").is_file()
    report = {"sources": lock, "bytes": len(data), "abi": "arm64-v8a", "native_sha256": hashlib.sha256(data).hexdigest()}
    if args.apk:
        with zipfile.ZipFile(args.apk) as archive:
            packaged = archive.read("lib/arm64-v8a/libtdjsonjava.so")
            assert packaged == data, "APK native bytes differ from the verified source-build output"
            for license_name in ["TDLib-Boost.txt", "OpenSSL-Apache-2.0.txt"]:
                assert archive.read("assets/" + license_name), license_name
        report["apk_sha256"] = hashlib.sha256(args.apk.read_bytes()).hexdigest()
        report["apk_matches"] = True
    if args.output:
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(json.dumps(report, indent=2), encoding="utf-8")
    print(json.dumps(report))


if __name__ == "__main__":
    main()
