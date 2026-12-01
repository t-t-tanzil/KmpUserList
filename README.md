# 📱 Kotlin Multiplatform User List — Offline-First with Clean Architecture

A Kotlin Multiplatform sample: an offline-first user list built with clean architecture
and MVVM. An Android app and a desktop app share one `shared` module. iOS targets compile, but
the iOS connectivity and background-sync actuals are stubbed and there is no iOS app.

**Save users locally → auto-sync to server when online → retry failed syncs in background.**

---

## 🏗 Tech Stack

| Layer | Technology |
|-------|-----------|
| **UI** | Jetpack Compose (Android), Compose Multiplatform (desktop), Material 3 |
| **Architecture** | Clean Architecture (data / domain / presentation) + MVVM |
| **DI** | Koin |
| **Local DB** | SQLDelight |
| **Networking** | Ktor Client |
| **Background Sync** | WorkManager (Android), coroutine loop (desktop) |
| **Connectivity** | A shared `NetworkInfo` interface, one implementation per platform |
| **Tests** | `kotlin.test` + `kotlinx-coroutines-test`, hand-written fakes and mocks, Ktor `MockEngine`, in-memory SQLite |
| **Error Handling** | A small `Either<Failure, T>` type (dartz-style) |

---

## 🔄 How It Works

```
User taps "Add" → dialog parses input → ViewModel
                                            │
                                            ▼
                       AddUserUseCase  (checks the business rules)
                                            │
                                            ▼
                       Repository.addUser()
                          1. INSERT into SQLDelight (isSynced = false) → list updates at once
                          2. online?  yes → POST → mark synced
                                      no  → stays pending
                                            │
                 retried when the network returns, and by the periodic background sync
```

**Key behaviour:**
- Data is **always saved locally first** (SQLDelight/SQLite), making the app fully usable offline
- If online, an immediate POST is attempted; on success the row is marked as synced
- If offline or the POST fails, the row stays `isSynced = false`
- **Real-time connectivity monitoring** via `ConnectivityManager.NetworkCallback` — the UI reacts instantly
- When connectivity returns, an **immediate sync** pushes all pending rows
- A periodic sync (every 15 min) is the safety net; on Android, WorkManager retries with backoff while rows are pending
- The UI shows "Synced" / "Pending" badges and an offline banner

---

## 📁 Project Structure

```
shared/src/
├── commonMain/kotlin/com/potential/kmpuserlist/
│   ├── di/                  the composition root: wires core and features together
│   ├── features/user_list/
│   │   ├── domain/          entity/, repository/ (interface), usecase/   ← no outward dependencies
│   │   ├── data/            model/, mapper/, source/ (interfaces + implementations), repository/
│   │   ├── presentation/    UserListViewModel, UserListState
│   │   ├── sync/            SyncScheduler (interface) + PeriodicSyncScheduler
│   │   └── di/              userListModule
│   └── core/                error/, util/, usecase/, network/, database/, platform/, di/
│                            (knows no feature; features depend on core, never the reverse)
├── commonMain/sqldelight/   features/user_list/data/local/User.sq
├── commonTest/              use case, repository, view model, scheduler and data source tests
├── desktopTest/             SQLDelight queries on in-memory SQLite, app wiring, mapping cost
├── androidUnitTest/         what the background worker tells WorkManager
├── androidMain/             connectivity, database driver, WorkManager worker, OkHttp engine
├── desktopMain/             connectivity, database driver, CIO engine
└── iosMain/                 database driver, Darwin engine; connectivity stubbed

androidApp/                  Jetpack Compose UI + androidx ViewModel wrapper
desktopApp/                  Compose Multiplatform UI
```

---

## ✨ Features

- **Add User** — the name must not be blank or contain digits; age must be 1–150
- **Delete User** — remove entries with a single tap
- **Offline Banner** — appears/disappears instantly based on real-time connectivity
- **Sync Status Badges** — each row shows "Synced" or "Pending"
- **Auto-Sync on Reconnect** — pending rows are pushed immediately when internet returns
- **Background Sync** — retries pending rows even if nothing else triggers a sync
- **Material 3** — supports light/dark theme with system preference

---

## 🚀 Getting Started

You need JDK 17 or newer and the Android SDK (for the desktop app and the tests too). Android
Studio creates `local.properties` for you; otherwise set `ANDROID_HOME`.

```bash
./gradlew :androidApp:installDebug   # Android, with a device or emulator connected
./gradlew :desktopApp:run            # desktop
```

> The project uses `jsonplaceholder.typicode.com` as a mock API. The base URL is set in
> `di/SharedModules.kt`.

## ✅ Run the tests

```bash
./gradlew :shared:desktopTest --rerun
```

No emulator needed. Each test name is printed. `--rerun` makes Gradle run them again even if
nothing changed. `./gradlew :shared:testDebugUnitTest` runs the shared tests on the Android
side, plus the worker test.

| Test double | What it is | Used for |
|---|---|---|
| **Fakes** (`testdoubles/Fakes.kt`) | Small working implementations: a list instead of a database, a server that can be told to fail | Repository tests: act, then check the state |
| **Mocks** (`testdoubles/Mocks.kt`) | Scripted answers, every call recorded | Use case, view model and scheduler tests: check which calls were made |
| **Contract** (`UserLocalSourceContract`) | One set of tests run against the fake and the real SQLDelight source | Proves the fake behaves like the database |
| **Ktor `MockEngine`** | The real HTTP client with a scripted server | Checks the request sent and that 4xx/5xx replies throw |

The mocks are hand-written: mocking libraries such as MockK run only on the JVM, and these
tests run on every target.

To measure what mapping between layers costs on your machine:

```bash
./gradlew :shared:desktopTest --tests "*MappingCost*" --rerun -i
```

---

## 🧪 Testing Offline Sync

1. Add a few users **with internet ON** → they show "Synced"
2. Turn on **Airplane Mode** → offline banner appears instantly
3. Add more users → they show "Pending"
4. Turn Airplane Mode **OFF** → banner disappears, pending rows sync automatically

---

## 📌 iOS

`iosX64`, `iosArm64` and `iosSimulatorArm64` are declared. The database driver and HTTP engine
are real; `IosNetworkInfo` (always "online") is a stub, there is no background sync, and there
is no iOS app or iOS dependency-injection setup yet.

---

## 📋 Checklist

- [x] Offline-first with SQLDelight + isSynced flag
- [x] Clean Architecture (data / domain / presentation)
- [x] Immediate sync attempt on add
- [x] Real-time connectivity monitoring
- [x] Auto-sync when connectivity returns
- [x] Periodic background sync
- [x] MVVM presentation layer (StateFlow-based)
- [x] Koin dependency injection
- [x] Ktor HTTP client with logging + timeouts
- [x] Business rules in the use case, not in the UI
- [x] Delete user support
- [x] Either-based error handling
- [x] Material 3 + light/dark theme
- [x] Reactive UI via Flow
- [x] Unit tests (use case, repository, view model, sync scheduler, data sources, worker)
- [ ] Pull-to-refresh
- [ ] Edit user functionality
- [ ] iOS app target (shared module is ready; actuals are stubbed)
