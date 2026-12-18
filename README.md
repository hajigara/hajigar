# Hajigar Client (Forge 1.8.9)

## ساخت jar (دو راه)

### راه ۱: GitHub Actions (بدون نصب هیچی)
1. یه ریپوی جدید تو GitHub بساز و همه فایل‌های این پوشه رو آپلود/پوش کن.
2. برو تب **Actions** ← workflow به اسم *Build Hajigar Client* ← بعد از تموم شدن، پایین صفحه **Artifacts** ← `HajigarClient` رو دانلود کن.
3. فایل `HajigarClient-1.0.jar` داخلشه.

### راه ۲: روی کامپیوتر خودت
- JDK 8 لازمه.
- داخل پوشه پروژه: `gradlew setupDecompWorkspace` و بعد `gradlew build`
- خروجی: `build/libs/HajigarClient-1.0.jar`

## نصب
فایل jar رو بنداز تو `.minecraft/mods` (Forge 1.8.9 - نسخه 11.15.1.2318).

## کلیدها
- **Right Shift**: منوی تنظیمات (تو بازی)، یا دکمه HAJIGAR SETTINGS تو منوی اصلی
- **C** (نگه‌دار): زوم، با چرخ ماوس سطح زوم عوض میشه
- کلیدها از Options > Controls > Hajigar Client قابل تغییرن

## ماژول‌ها
Motion Blur, Hurt Camera, Keystrokes, FPS, CPS, Ping, Old Animations (1.7 block-hit),
Better Sounds, Auto Text, Auto GG, Hitbox, Block Overlay, Damage Tint, Hit Color, Lighting, Zoom
