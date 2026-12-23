#!/usr/bin/env python3
"""Генератор і обновлятор ota/updates.json для VictoriaOS."""

import argparse
import hashlib
import json
from pathlib import Path


def calc_sha256(file_path: Path) -> str:
    digest = hashlib.sha256()
    with file_path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def main() -> None:
    parser = argparse.ArgumentParser(
        description="Оновити ota/updates.json на основі готового ZIP-архіву прошивки."
    )
    parser.add_argument("zip_path", type=Path, help="Шлях до файлу збірки (.zip)")
    parser.add_argument("--version", default="19.0", help="Версія OS (за замовчуванням: 19.0)")
    parser.add_argument(
        "--romtype",
        default="stable",
        choices=["stable", "nightly"],
        help="Гілка релізу (stable або nightly)",
    )
    parser.add_argument(
        "--tag",
        default="",
        help="Тег GitHub Release (якщо не вказано, береться з версії)",
    )
    parser.add_argument(
        "--repo",
        default="vic2207/victoria-os",
        help="Репозиторій на GitHub у форматі owner/repo",
    )
    parser.add_argument(
        "--url",
        default="",
        help="Явний URL завантаження (перекриває автозбірку за --repo та --tag)",
    )
    parser.add_argument(
        "--output",
        type=Path,
        default=Path("ota/updates.json"),
        help="Шлях до вихідного JSON-файлу",
    )
    parser.add_argument(
        "--replace",
        action="store_true",
        help="Перезаписати весь список замість додавання нової збірки на початок",
    )
    args = parser.parse_args()

    zip_path = args.zip_path.resolve()
    if not zip_path.is_file():
        raise SystemExit(f"Файл не знайдено: {zip_path}")

    stat = zip_path.stat()
    sha256 = calc_sha256(zip_path)
    filename = zip_path.name
    datetime_unix = int(stat.st_mtime)

    if args.url:
        download_url = args.url
    else:
        tag = args.tag or f"v{args.version}"
        download_url = (
            f"https://github.com/{args.repo}/releases/download/{tag}/{filename}"
        )

    entry = {
        "datetime": datetime_unix,
        "filename": filename,
        "id": sha256,
        "romtype": args.romtype,
        "size": stat.st_size,
        "url": download_url,
        "version": args.version,
    }

    output_path = args.output
    output_path.parent.mkdir(parents=True, exist_ok=True)

    existing_entries = []
    if not args.replace and output_path.is_file():
        data = json.loads(output_path.read_text(encoding="utf-8"))
        existing_entries = [
            item
            for item in data.get("response", [])
            if item.get("filename") != filename
        ]

    payload = {"response": [entry, *existing_entries]}
    output_path.write_text(
        json.dumps(payload, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8",
    )

    print(f"Оновлено: {output_path}")
    print(f"  filename : {filename}")
    print(f"  version  : {args.version} ({args.romtype})")
    print(f"  size     : {stat.st_size}")
    print(f"  datetime : {datetime_unix}")
    print(f"  sha256   : {sha256}")
    print(f"  url      : {download_url}")


if __name__ == "__main__":
    main()
