# Rayyan Todo App

A full-stack todo application with Android client and Express backend, built with a self-validating development workflow.

## Tech Stack

### Backend
- Node.js + Express
- SQLite database
- CORS enabled

### Frontend (Android)
- Jetpack Compose
- Kotlin
- Retrofit (API calls)
- OkHttp (HTTP client)

## Setup

### Backend Setup

```bash
cd backend
npm install
npm start
```

The backend runs on port `3001` by default.

Health check:

```bash
curl -s http://127.0.0.1:3001/health
```

Expected response:

```json
{"status":"ok"}
```

### Android Setup

Prerequisites:
- Android SDK installed
- Java 17 installed
- `adb` available
- Either an Android emulator or a connected device

Build the debug APK:

```bash
cd android
./gradlew assembleDebug
```

Output APK:

```bash
android/app/build/outputs/apk/debug/app-debug.apk
```

### CLI Emulator Setup

The emulator can be installed and created entirely from the command line.

Set SDK paths:

```bash
export ANDROID_SDK_ROOT=/home/ali/android-sdk
export PATH=$ANDROID_SDK_ROOT/cmdline-tools/latest/bin:$ANDROID_SDK_ROOT/platform-tools:$PATH
```

Accept licenses and install packages:

```bash
yes | sdkmanager --licenses
sdkmanager "emulator" "platform-tools" "platforms;android-34" "system-images;android-34;google_apis;x86_64"
```

Create an AVD:

```bash
avdmanager create avd -n Pixel_6_API_34 -k "system-images;android-34;google_apis;x86_64" -d pixel_6 --force
```

Start the emulator with a window:

```bash
$ANDROID_SDK_ROOT/emulator/emulator -avd Pixel_6_API_34
```

Start the emulator in a terminal-only or remote environment:

```bash
export QT_QPA_PLATFORM=offscreen
$ANDROID_SDK_ROOT/emulator/emulator -avd Pixel_6_API_34 -no-window -no-snapshot-load -gpu swiftshader_indirect
```

Check device status:

```bash
adb devices
```

### Install And Launch The App

Install the APK on the emulator or device:

```bash
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```

Launch the app:

```bash
adb shell monkey -p com.todoapp -c android.intent.category.LAUNCHER 1
```

Verify the foreground activity:

```bash
adb shell dumpsys activity activities | rg topResumedActivity
```

### UI Automation Tests

Run all Android instrumentation tests on a connected emulator or device:

```bash
cd android
./gradlew connectedAndroidTest
```

Run only the real backend end-to-end test:

```bash
cd android
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.todoapp.RealBackendTodoFlowTest
```

The real backend test talks to the live backend at `http://10.0.2.2:3001/` from the emulator and verifies:
- the app loads an existing todo from the backend
- adding a todo through the UI persists to the backend
- toggling a todo through the UI persists to the backend
- deleting a todo through the UI persists to the backend

For deterministic test state, the backend exposes a test-only reset endpoint:

```bash
DELETE /api/testing/todos
```

The instrumentation test uses that endpoint to clear backend state before and after the run.

### Learnings From The Working Setup

- Use `http://127.0.0.1:3001` from the host machine when testing the backend directly with tools like `curl`.
- Use `http://10.0.2.2:3001/` inside the Android emulator. In the emulator, `127.0.0.1` points back to the emulator itself, while `10.0.2.2` is the host machine's loopback alias.
- Local cleartext HTTP must be enabled in the Android app for emulator-to-host traffic to `10.0.2.2`.
- The project builds with Java 17. `android/gradle.properties` should point `org.gradle.java.home` to a valid Java 17 install.
- The Gradle wrapper must be at least `7.5` for the current Android plugin setup.
- The root Gradle build should not redefine repositories when `settings.gradle.kts` uses `RepositoriesMode.FAIL_ON_PROJECT_REPOS`.
- The app needed missing Android resources and theme definitions before it could package successfully.
- In a headless Linux environment, the emulator may fail with Qt `xcb` errors unless it is started with `QT_QPA_PLATFORM=offscreen` and `-no-window`.

## Project Structure

```
rayyan1.0/
├── backend/              # Express server + SQLite
│   ├── src/
│   │   └── server.js    # API endpoints
│   └── database.db      # SQLite database (auto-created)
├── android/             # Android app
│   ├── app/
│   │   └── src/main/java/com/todoapp/
│   │       ├── MainActivity.kt
│   │       ├── TodoItem.kt
│   │       ├── TodoViewModel.kt
│   │       ├── api/
│   │       └── ui/
│   └── build.gradle.kts
└── README.md
```

## API Endpoints

- `GET /api/todos` - Get all todos
- `POST /api/todos` - Add a new todo
- `PATCH /api/todos/:id/complete` - Toggle todo completion
- `DELETE /api/todos/:id` - Delete a todo
- `GET /health` - Health check

## Features

- ✅ Add todos
- ✅ Mark todos as complete/incomplete
- ✅ Delete todos
- ✅ Real-time sync with backend
- ✅ Clean Material Design UI
- ✅ Responsive Android app

## Self-Validating Development

This project follows a self-validating workflow:
1. Code generation
2. Build execution
3. UI and functionality validation
4. Bug fixing
5. Documentation

See `android-dev-workflow.md` for details.

## License

MIT
