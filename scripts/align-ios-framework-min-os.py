#!/usr/bin/env python3

import plistlib
import sys
from pathlib import Path


def version_key(version: str) -> tuple[int, ...]:
    parts = [int(part) for part in version.split(".")]
    return tuple(parts + [0] * (3 - len(parts)))


def align_framework(plist_path: Path, app_minimum: str) -> None:
    raw = plist_path.read_bytes()
    info = plistlib.loads(raw)
    current = info.get("MinimumOSVersion")
    if current is not None and version_key(current) >= version_key(app_minimum):
        return
    info["MinimumOSVersion"] = app_minimum
    plist_format = plistlib.FMT_BINARY if raw.startswith(b"bplist") else plistlib.FMT_XML
    plist_path.write_bytes(plistlib.dumps(info, fmt=plist_format, sort_keys=False))
    print(f"{plist_path.parent.name}: MinimumOSVersion {current} -> {app_minimum}")


def main() -> None:
    if len(sys.argv) != 2:
        sys.exit(f"Usage: {Path(sys.argv[0]).name} <path-to-app>")
    app_path = Path(sys.argv[1])
    app_info_path = app_path / "Info.plist"
    if not app_info_path.is_file():
        sys.exit(f"Application Info.plist not found at {app_info_path}")
    app_minimum = plistlib.loads(app_info_path.read_bytes())["MinimumOSVersion"]
    for plist_path in sorted(app_path.glob("Frameworks/*.framework/Info.plist")):
        align_framework(plist_path, app_minimum)


if __name__ == "__main__":
    main()
