# SchoolFalid 📚⏰

Android-приложение школьного расписания с **настоящими системными виджетами**:
живой обратный отсчёт до конца урока тикает нативно через `Chronometer`
(без обновлений раз в секунду, батарею не расходует), а переключение уроков
происходит точно в момент начала/конца урока через `AlarmManager.setExactAndAllowWhileIdle`.

## Как это работает

- **MainActivity** — WebView, загружающий `assets/index.html` (веб-версия SchoolFalid).
- **JS-мост `AndroidBridge`** (`saveSchedule` / `getSchedule`) синхронизирует
  расписание между веб-частью и `SharedPreferences`.
- **4 нативных AppWidgetProvider**: 2×2, 4×2, 4×4 и ретро (пиксель-арт).
  Каждый рисует состояние «ИДЁТ УРОК / ПЕРЕМЕНА / ВСЕ УРОКОВ НЕТ» через `RemoteViews`.
- **WidgetScheduler + WidgetUpdateReceiver** планируют точный будильник на ближайшую
  границу урока; по срабатыванию все виджеты перерисовываются и планируется следующий.

## Сборка

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Требования: JDK 17, Android SDK (compileSdk 34, minSdk 24, targetSdk 34).

## GitHub Actions

При каждом push запускается `.github/workflows/build-apk.yml`:
сборка `assembleDebug` на ubuntu-latest + Java 17 (temurin) и загрузка
артефакта **`schoolfalid-apk`** (`app/build/outputs/apk/debug/app-debug.apk`).

Скачать: вкладка **Actions** → последний запуск *Build APK* → **Artifacts → schoolfalid-apk**.

## Установка APK

1. Скачайте `app-debug.apk` на телефон.
2. Разрешите установку из неизвестных источников (Настройки → Безопасность).
3. Установите APK, откройте приложение хотя бы один раз — оно инициализирует
   расписание и запланирует обновления виджетов.
4. На Android 12+ при необходимости выдайте разрешение на точные будильники:
   Настройки → Приложения → SchoolFalid → Точные уведомления/Alarms & reminders.

## Добавить виджет на домашний экран

1. Долгий тап на пустом месте рабочего стола → **Виджеты**.
2. Найдите **SchoolFalid** — доступны 4 варианта: `2×2`, `4×2`, `4×4`, `Ретро`.
3. Перетащите нужный на рабочий стол. Виджет сразу начнёт показывать текущий
   урок и тикающий обратный отсчёт.

## Формат расписания (JSON)

Массив из 7 элементов (0=Пн … 6=Вс):

```json
[{ "lessons": [ { "subject": "Информатика", "start": "09:20", "end": "10:00",
                  "dz": true, "kr": false, "type": "school" } ] }]
```

`type` = `"school"` | `"after"`. Уроки сортируются по времени автоматически.
Если расписание не задано — используются данные по умолчанию (Пн–Пт).

## Структура проекта

```
app/src/main/java/com/schoolfalid/app/
├── MainActivity.kt              # WebView + assets/index.html
├── web/WebAppInterface.kt       # JS-мост saveSchedule/getSchedule
├── data/                        # Lesson, Day, NowState, ScheduleRepository
└── widget/                      # 4 провайдера, WidgetRenderer, WidgetScheduler,
                                 # WidgetUpdateReceiver
```
