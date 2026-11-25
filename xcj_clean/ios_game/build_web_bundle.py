#!/usr/bin/env python3
"""Packages assets_hd into XCJ_iOS/Resources/WebApp for offline iOS WKWebView bundling."""
import base64
import json
import os
import shutil

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS_SRC = os.path.join(ROOT, "assets_hd")
WEB_OUT = os.path.join(ROOT, "XCJ_iOS", "Resources", "WebApp")
ASSETS_OUT = os.path.join(WEB_OUT, "assets")


def main():
    os.makedirs(ASSETS_OUT, exist_ok=True)
    data_pack = {}
    copied_media = 0

    for dirpath, _, filenames in os.walk(ASSETS_SRC):
        for fname in sorted(filenames):
            src_path = os.path.join(dirpath, fname)
            rel_path = os.path.relpath(src_path, ASSETS_SRC).replace("\\", "/")
            if rel_path.startswith("META-INF/"):
                continue

            lower = fname.lower()
            if lower.endswith(".png") or lower.endswith(".mp3"):
                dst_path = os.path.join(ASSETS_OUT, rel_path.replace("/", os.sep))
                os.makedirs(os.path.dirname(dst_path), exist_ok=True)
                shutil.copy2(src_path, dst_path)
                copied_media += 1
            else:
                with open(src_path, "rb") as f:
                    data_pack[rel_path] = base64.b64encode(f.read()).decode("ascii")

    pack_path = os.path.join(ASSETS_OUT, "data_pack.json")
    with open(pack_path, "w", encoding="utf-8") as f:
        json.dump(data_pack, f, separators=(",", ":"))

    pack_kb = os.path.getsize(pack_path) / 1024.0
    print(f"Packed {len(data_pack)} binary/config assets into {pack_path} ({pack_kb:.1f} KB)")
    print(f"Copied {copied_media} PNG/MP3 media assets into {ASSETS_OUT}")


if __name__ == "__main__":
    main()
