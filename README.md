# FreeGames

**FreeGames** — Android-застосунок для перегляду каталогу безкоштовних free-to-play ігор із фільтрацією за платформою й жанром, пошуком, переглядом мінімальних системних вимог та особистою добіркою обраного.

## Скріншоти

| Екран 1 | Екран 2 | Екран 3 |
| :---: | :---: | :---: |
| <img src="docs/screenshots/photo_2026-12-06_17-33-03.jpg" width="220" /> | <img src="docs/screenshots/photo_2026-12-06_17-33-50.jpg" width="220" /> | <img src="docs/screenshots/photo_2026-12-06_17-33-58.jpg" width="220" /> |

| Екран 4 | Екран 5 | Екран 6 |
| :---: | :---: | :---: |
| <img src="docs/screenshots/photo_2026-12-06_17-34-03.jpg" width="220" /> | <img src="docs/screenshots/photo_2026-12-06_17-34-08.jpg" width="220" /> | <img src="docs/screenshots/photo_2026-12-06_17-34-14.jpg" width="220" /> |
## Функціонал
- Каталог ігор із [FreeToGame API](https://www.freetogame.com/api-doc) (без API-ключа, ліміт до 10 запитів/сек).
- Фільтрація за жанром та платформою за замовчуванням (`all`, `pc`, `browser`).
- Пошук по каталогу із затримкою введення (debounce) та окремим порожнім станом.
- Картка деталей гри з повним описом, системними вимогами та локальними сповіщеннями (`POST_NOTIFICATIONS`).
- Особиста добірка обраних ігор (збереження набору `id` у Preferences DataStore, підвантаження свіжих даних з API).
- Паралельне довантаження деталей перших ігор із обмеженням запитів (`Semaphore`) та оновлення жестом pull-to-refresh.
- Обробка відсутності мережі, помилок сервера та некоректних відповідей із кнопкою повтору.
- Власна світла та темна тема Material 3, векторна іконка та Splash Screen.

## Стек технологій
- **Kotlin**, **Jetpack Compose**, **Material 3**
- **Navigation Compose** — навігація між екранами (`catalog`, `favorites`, `details/{gameId}`, `settings`)
- **ViewModel + StateFlow + Coroutines** — керування станом і асинхронні запити
- **Retrofit + kotlinx.serialization + OkHttp** — робота з REST API
- **Coil** — завантаження та кешування зображень
- **Preferences DataStore** — локальне збереження налаштувань і списку обраного
- **AndroidX SplashScreen** — екран запуску

## Як зібрати проєкт

1. Клонуйте репозиторій та відкрийте його в **Android Studio** (Kotlin DSL).
2. Для **debug-збірки** додаткові ключі не потрібні (FreeToGame API відкритий).
3. Для підписаної **release-збірки** створіть власний keystore (терміном від 25 років) **поза папкою репозиторію** та додайте у файл `local.properties` (у корені проєкту) такі рядки:

```properties
RELEASE_STORE_FILE=C:\\path\\to\\freegames-release.jks
RELEASE_STORE_PASSWORD=your_store_password
RELEASE_KEY_ALIAS=freegames
RELEASE_KEY_PASSWORD=your_key_password