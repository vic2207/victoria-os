# VictoriaOS — конфігурація системних шрифтів

PRODUCT_COPY_FILES += \
    vendor/victoria/fonts/Inter-Regular.ttf:$(TARGET_COPY_OUT_SYSTEM)/fonts/Inter-Regular.ttf \
    vendor/victoria/fonts/Inter-Medium.ttf:$(TARGET_COPY_OUT_SYSTEM)/fonts/Inter-Medium.ttf \
    vendor/victoria/fonts/Inter-Bold.ttf:$(TARGET_COPY_OUT_SYSTEM)/fonts/Inter-Bold.ttf

PRODUCT_SYSTEM_PROPERTIES += \
    ro.sf.lcd_density=420
