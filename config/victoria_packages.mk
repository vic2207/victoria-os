# VictoriaOS — список вбудованих пакетів і конфігів

# Основні конфігурації
$(call inherit-product, vendor/victoria/config/victoria.mk)
$(call inherit-product, vendor/victoria/config/fonts.mk)

# Вбудовані модулі VictoriaOS
PRODUCT_PACKAGES += \
    VictoriaDNS \
    VictoriaFiles \
    VictoriaPulse
