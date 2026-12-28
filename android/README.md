# Планировщик задач (Daily Planner) — Android

Нативное офлайн-приложение: Kotlin · Jetpack Compose (Material 3) · Room · AlarmManager · MVVM + StateFlow.

## Как запустить
1. Android Studio Ladybug (2024.2.1) или новее, JDK 17.
2. `File → Open…` и выберите эту папку (`DailyPlanner`).
3. Дождитесь Gradle Sync (если нужен `gradlew`: в терминале `gradle wrapper --gradle-version 8.9`).
4. Запустите на устройстве или эмуляторе с Android 8.0 (API 26) и новее.

## Быстрые настройки
| Что | Где |
| --- | --- |
| Название приложения | `app/src/main/res/values/strings.xml` → `app_name` |
| Иконка приложения | `app/src/main/res/drawable/ic_launcher_foreground.xml` (или New → Image Asset) |
| Синяя ↔ бордовая тема | `app/src/main/java/com/example/planner/ui/theme/Color.kt` → `ActivePalette` |
| Цвета иконки и сплэша | `app/src/main/res/values/colors.xml` |

## Структура
```
app/src/main/java/com/example/planner
├── PlannerApp.kt                 Application: БД, планировщик, каналы уведомлений
├── MainActivity.kt
├── data/                         Room: Entities, Daos, Database, Repository, Settings
├── domain/                       Правила повторов, расчёт времени напоминаний, форматирование дат
├── notifications/                AlarmManager, NotificationReceiver, BootReceiver, уведомления
└── ui/                           ViewModel, навигация, разрешения, экраны, тема
```
