# Мониторинг 51 — приложение с виджетом (без GMS)

Android-приложение для сайта mon51.ru: датчики Мурманска и Колы, прогноз
Open-Meteo, световой день, приливы Кольского залива, погода по 19 населённым
пунктам области и камера теплицы. Не использует Google-сервисы — работает
на Huawei (EMUI/HarmonyOS на базе Android).

## Экраны

- **Главная** — текущие температуры датчиков, метеосводка и прогноз на 3 дня
  (Open-Meteo), световой день/полярная ночь, приливы Кольского залива,
  график температуры с периодами 6 ч / 24 ч / 7 дн и трендом за час.
- **Область** — погода в 19 населённых пунктах Мурманской области.
- **Теплица** — снимок с камеры.

Виджет: обе температуры и время обновления, обновление каждые 15 минут.
После перезагрузки телефона будильник восстанавливается автоматически.

## Как собрать APK (GitHub, без Android Studio)

1. Зарегистрируйтесь на https://github.com.
2. "+" → New repository → имя `mon51-android` → Public → Create.
3. «uploading an existing file» → перетащите ВСЁ содержимое распакованной
   папки, КРОМЕ `.github` (её добавим отдельно).
4. Add file → Create new file → имя: `.github/workflows/build.yml`
   → вставьте текст:

```yaml
name: Build APK

on: [push, workflow_dispatch]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'

      - name: Set up Gradle
        uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '8.7'

      - name: Build APK
        run: gradle assembleDebug --no-daemon

      - name: Upload APK
        uses: actions/upload-artifact@v4
        with:
          name: mon51-apk
          path: app/build/outputs/apk/debug/app-debug.apk
```

5. Commit new file → сборка запустится (3–5 минут, Actions → зелёная галочка).
6. Actions → запуск → внизу Artifacts → скачать `mon51-apk` (внутри app-debug.apk).
7. Скопировать на телефон и установить.

## Настройка на Huawei

1. Длинное нажатие на столе → Виджеты → «Мониторинг 51».
2. Настройки → Батарея → Запуск приложений → «Мониторинг 51» →
   отключить «Автоматическое управление», включить вручную:
   автозапуск, косвенный запуск, работа в фоне.
3. Не свайпать приложение из списка недавних.
