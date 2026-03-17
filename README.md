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

1. Navigate to backend directory:
```bash
cd backend
npm install
npm start
```

The backend will run on port 3001 by default.

### Android Setup

**Prerequisites:**
1. Install Android Studio
2. Install Android SDK (API level 34)
3. Install ADB (Android Debug Bridge)
4. Set up Android emulator or connect a device

**Build the app:**

1. Open Android Studio
2. File → Open → Select this project
3. Wait for Gradle sync to complete
4. Build the app:
   - Build → Build Bundle(s) / APK(s) → Build APK(s)
   - Or use the terminal:
     ```bash
     cd android
     ./gradlew assembleDebug
     ```

**Run the app:**

- Using Android Studio: Run → Run 'app'
- Using ADB:
  ```bash
  adb install app/build/outputs/apk/debug/app-debug.apk
  ```

### Emulator Setup (if needed)

If you don't have an emulator, create one in Android Studio:
- Tools → Device Manager → Create Device
- Choose a device (e.g., Pixel 6)
- Download a system image (API 34)
- Start the emulator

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