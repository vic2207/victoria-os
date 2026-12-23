# VictoriaOS — конфігурація системних шрифтів
# Коли додаси .ttf/.otf файли в vendor/victoria/fonts/,
# розкоментуй рядки нижче:

# PRODUCT_COPY_FILES += \
#     vendor/victoria/fonts/Inter-Regular.ttf:$(TARGET_COPY_OUT_PRODUCT)/fonts/Inter-Regular.ttf \
#     vendor/victoria/fonts/Inter-Medium.ttf:$(TARGET_COPY_OUT_PRODUCT)/fonts/Inter-Medium.ttf \
#     vendor/victoria/fonts/Inter-Bold.ttf:$(TARGET_COPY_OUT_PRODUCT)/fonts/Inter-Bold.ttf

# Пріоритет читабельності: трохи збільшений базовий масштаб для комфорту очей
PRODUCT_SYSTEM_PROPERTIES += \
    ro.sf.lcd_density=420
