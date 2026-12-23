# VictoriaOS

Кастомна прошивка на базі AOSP / LineageOS з акцентом на приватність, стабільність та спокійний дизайн без реклами і зайвої телеметрії.

## Структура репозиторію

* `ota/updates.json` — маніфест OTA-оновлень.
* `scripts/gen_ota_json.py` — скрипт для автоматичного підрахунку `size`, `datetime`, `sha256` та оновлення `ota/updates.json`.
* `vendor/victoria/config/` — базові конфігурації (`victoria.mk`, `fonts.mk`, `victoria_packages.mk`).
* `vendor/victoria/fonts/` — системні шрифти (`Inter-Regular.ttf`, `Inter-Medium.ttf`, `Inter-Bold.ttf`).
* `vendor/victoria/overlay/` — кольорова схема (`colors.xml`).
* `vendor/victoria/apps/` — вбудовані системні модулі (див. `SPEC.md`):
  * **VictoriaPulse** — локальний монітор батареї, температури, ОЗП та сховища без доступу до інтернету.
  * **VictoriaDNS** — менеджер приватного DNS (DoT) з пресетами та плиткою у шторці.
  * **VictoriaFiles** — локальний файловий менеджер із підрахунком SHA-256.
* `.github/workflows/validate.yml` — автоматична перевірка JSON, скрипта OTA та наявності конфігів.

## Оновлення OTA-маніфесту

```bash
python3 scripts/gen_ota_json.py /шлях/до/прошивки.zip --romtype stable --tag v19.0

