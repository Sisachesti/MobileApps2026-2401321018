# 📚 Smart Study Tracker (Умен Тракер за Учене)

**Smart Study Tracker** е модерно Android приложение, създадено да помага на ученици и студенти да проследяват, организират и анализират своите учебни сесии по лесен, бърз и интуитивен начин.

---

## 💡 Идея (Concept)

Много студенти изпитват затруднения с управлението на времето си за подготовка. **Smart Study Tracker** решава този проблем, като предоставя локално, офлайн-първо (offline-first) решение за:
- Записване на времетраенето на учебните сесии чрез избор на начален и краен час.
- Автоматично изчисляване и визуализиране на продължителността на всяка сесия.
- Прикачване на снимки от записки или учебници чрез Камера или Галерия.
- Статистика за общото прекарано време в учене.
- Поддръжка на Светла и Тъмна тема (Material Design 3 Day/Night).

---

## ⚙️ Как работи (How It Works)

1. **Табло за управление (Dashboard)**:
   - Показва общото натрупано време за учене (в часове и минути).
   - Изброява последните записвания за бърз преглед.
   - Осигурява бързи бутони за стартиране на нова сесия или преглед на всички записи.

2. **Добавяне / Редактиране на сесия (Session Detail)**:
   - **Избор на Начална и Крайна дата и час**: Вградени Material3 DatePicker & TimePicker.
   - **Автоматична калкулация**: Продължителността се изчислява автоматически в минути, с проверка срещу въвеждане на невалиден времеви интервал.
   - **Визуализация**: Визуална карта за динамично показване на часовете и минутите.
   - **Прикачване на снимка**: Използва Android Camera Intent чрез secure `FileProvider` или галерия за прикачване на визуални бележки.

3. **Списък с всички сесии (Sessions List)**:
   - Пълен преглед на историята с опция за изтриване на сесия или преглед на детайлите.

4. **Дневна и Нощна тема (Day / Night Mode)**:
   - Динамично превключване от заглавната лента с запазване на предпочитанията.

---

## 🏗️ Архитектура (Architecture & Tech Stack)

Приложението е изградено по стандартните препоръки за Android разработка от Google:

- **Архитектурен шаблон**: **MVVM** (Model-View-ViewModel) + **Repository Pattern**.
- **Език**: **Kotlin** & **Java**.
- **База данни**: **Room Persistence Library** (SQLite с автоматични транзакции и потоци).
- **Навигация**: **Jetpack Navigation Component** (`nav_graph.xml`).
- **Потребителски интерфейс (UI)**: **Material Design 3**, **ViewBinding**, **RecyclerView** (`ListAdapter` & `DiffUtil`).
- **Асинхронност**: **Kotlin Coroutines** & **LiveData**.
- **Зареждане на изображения**: **Coil Library**.
- **Тестване**:
  - **Unit Тестове**: 20 Unit теста за Repository, ViewModels, Entity и Utility класове (>80% покритие).
  - **UI / Instrument Тестове**: **Espresso UI Test** (`StudyTrackerUiTest.kt`).

---

## 🔄 Потребителски поток (User Flow)

```mermaid
graph TD
    A[Dashboard / Начален екран] -->|Quick Start| B[Session Detail / Нов запис]
    A -->|View All| C[Sessions List / Всички сесии]
    B -->|Избор на Начална & Крайна дата/час| D[Автоматична калкулация на времето]
    B -->|Снимане / Избор от галерия| E[Прикачване на снимка]
    B -->|Запазване| A
    C -->|Избор на сесия| B
    C -->|FAB +| B
```

---

## 🚀 Стъпки за стартиране (Installation & Setup)

### Изисквания:
* **Android Studio**: Ladybug / Jellyfish or newer (2024.1+)
* **JDK**: Version 17 or higher
* **Android SDK**: Compile SDK 36 (Minimum SDK 24 / Android 7.0)

### Клониране и компилация:
```bash
# 1. Клонирайте репозиторито
git clone https://github.com/Sisachesti/MobileApps2026-2401321018

# 2. Отворете проекта в Android Studio и изчакайте Gradle Sync

# 3. Стартирайте Unit тестовете
./gradlew testDebugUnitTest

# 4. Билднете Debug APK
./gradlew assembleDebug

# 5. Билднете Release APK
./gradlew assembleRelease
```

---

## 🔑 Тестови акаунти (Test Accounts)

> [!NOTE]
> **Няма изискване за вход / акаунт.**
> Приложението работи изцяло офлайн (Local-First Architecture). Всички данни се съхраняват сигурно в локалната **Room** база данни на устройството (`study_tracker_db`).

---

## 🖼️ Скрийншотове (Screenshots)

| Табло (Dashboard) | Добавяне на сесия (Session Detail) | Списък със сесии (Sessions List) |
| :---: | :---: | :---: |
| ![Dashboard](https://github.com/Sisachesti/MobileApps2026-2401321018/blob/03954824a834945bcdff839e6b0df884ca194bc7/screenshots/Home_Screen.png) | ![Session Detail](https://github.com/Sisachesti/MobileApps2026-2401321018/blob/03954824a834945bcdff839e6b0df884ca194bc7/screenshots/Add_Edit_Screen.png) | ![Sessions List](https://github.com/Sisachesti/MobileApps2026-2401321018/blob/03954824a834945bcdff839e6b0df884ca194bc7/screenshots/List_All_Notes_Screen.png) |

---

## 📦 APK Файл

Готовият инсталационен **Release APK** файл се намира в папката `apk/` на репозитория:

- 📱 **Път до APK:** [`apk/app-release.apk`](https://github.com/Sisachesti/MobileApps2026-2401321018/blob/03954824a834945bcdff839e6b0df884ca194bc7/apk/app-release.apk)
- ⚖️ **Размер:** **7.2 MB**
- ✍️ **Подпис:** Подписан и готов за инсталиране на всеки Android телефон или емулатор.
