"""Validate the built-in Liquid Glass Pack in the tree or an assembled APK."""
import json
from pathlib import Path
import struct
import sys
import zipfile


def check(read):
    meta = json.loads(read("metadata.json"))
    icons = meta["icons"]
    required = {"msg_camera", "yili_symbol_contacts", "yili_symbol_settings",
                "yili_symbol_search", "yili_symbol_attach_file", "yili_symbol_mic"}
    missing = required.difference(icons)
    if missing:
        raise ValueError(f"Unmapped controls: {sorted(missing)}")
    images = set(icons.values())
    for name in images:
        if Path(name).name != name:
            raise ValueError(name)
        data = read(name + ".png")
        if data[:8] != bytes.fromhex("89504e470d0a1a0a") or struct.unpack(">II", data[16:24]) != (96, 96):
            raise ValueError(f"Invalid PNG: {name}")
    print(f"{meta['packName']}: {len(images)} images, {len(icons)} mappings")


if __name__ == "__main__":
    if len(sys.argv) == 2:
        with zipfile.ZipFile(sys.argv[1]) as apk:
            check(lambda name: apk.read("assets/yili_glass/" + name))
    else:
        folder = Path(__file__).resolve().parents[1] / "TMessagesProj/src/main/assets/yili_glass"
        check(lambda name: (folder / name).read_bytes())
