# VictoriaOS — список вбудованих пакетів і конфігів

# Основні конфігурації
$(call inherit-product, vendor/victoria/config/victoria.mk)
$(call inherit-product, vendor/victoria/config/fonts.mk)

# Заготовки під власні модулі (розкоментуй, коли з'являться відповідні Android.bp / APK)
# PRODUCT_PACKAGES += \
#     VictoriaDNS \
#     VictoriaFiles \
#     VictoriaPulse
