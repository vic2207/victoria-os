# VictoriaOS — базові налаштування збірки

PRODUCT_BRAND := VictoriaOS
VICTORIA_VERSION := 19.0
VICTORIA_BUILD_TYPE ?= stable

# Властивості, які видно в системі та вбудованому Updater
PRODUCT_SYSTEM_PROPERTIES += \
    ro.victoria.version=$(VICTORIA_VERSION) \
    ro.victoria.releasetype=$(VICTORIA_BUILD_TYPE) \
    ro.victoria.updater.uri=https://raw.githubusercontent.com/vic2207/victoria-os/main/ota/updates.json

# Вимкнення зайвої телеметрії та звітів про помилки за замовчуванням
PRODUCT_SYSTEM_PROPERTIES += \
    ro.config.nocheckin=1 \
    persist.sys.dun.override=0

# Підключення оверлеїв тем і шрифтів
PRODUCT_PACKAGE_OVERLAYS += vendor/victoria/overlay
