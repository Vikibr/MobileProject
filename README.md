# 🚀 Spaceship Survival – Android Game

An Android 2D endless space survival game built in **Kotlin** using **Jetpack Compose**, **Room Database**, **Google Maps SDK**, **Location Services**, and **Accelerometer Sensor Controls**.

---

## 🌟 Key Features

### 1. 🛸 5-Lane Space Arena
- **5 Vertical Lanes Grid**: Maneuver your spaceship across 5 lanes to dodge falling obstacle rocks and collect gold coins.
- **Dynamic Objects**:
  - 🪨 **Obstacle Asteroids**: Colliding with a rock reduces heart lives and triggers crash sound + haptic vibration.
  - 🪙 **Gold Coins (+50 pts)**: Collecting coins awards bonus points with coin pick-up sounds and toast feedback.
- **3 Lives & Auto-Restart**: Start with 3 heart lives.

### 2. 🎮 Multiple Control Modes
- 🚀 **Button Mode – Slow**: Touch control using bottom left/right arrow buttons at standard speed.
- ⚡ **Button Mode – Fast**: Touch control at elevated speed for high-speed obstacle challenge.
- 📱 **Sensor Mode (Tilt Controls)**:
  - **Roll (Tilt Left/Right)**: Shifts spaceship lane using device accelerometer.
  - **Pitch (Tilt Forward/Back)**: Tilting forward accelerates game speed.
  - **Arrow Buttons Hidden**: Touch arrows are automatically hidden in Sensor Mode.

### 3. 🏆 Leaderboard & Google Maps Integration
- **Dual Fragment Architecture**:
  - `HighScoresTableFragment`: Displays the top 10 highest scores with rank, player name, date, and location badge.
  - `MapFragment`: Displays an interactive Google Map with custom score markers.
- **Bi-Directional Synchronization**:
  - Selecting a score in the table animates the map camera to the saved location, highlights the marker in **RED**, and opens its Info Window.
  - Tapping a map marker selects the corresponding score row in the leaderboard table.
- **Persistent Local Database**: Built with **Room Database** (`AppDatabase`, `HighScoreEntity`, `HighScoreDao`) to persist the top 10 scores across app restarts.
- **Geographic Location Capture**: Uses Google Play Services **Fused Location Provider Client** to capture device latitude & longitude on Game Over.

### 4. 🔒 API Key Security
- Google Maps API key is stored securely in `local.properties` (`MAPS_API_KEY`) and loaded dynamically into `AndroidManifest.xml` via Gradle placeholders (`manifestPlaceholders`).
- `local.properties` is strictly included in `.gitignore` to prevent committing secrets to version control.

---

## 🛠️ Architecture & Tech Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Kotlin 2.0 |
| **UI Framework** | Jetpack Compose + Material 3 |
| **Database** | Room Database (SQLite + KSP Processor) |
| **Location** | Google Play Services Fused Location Client |
| **Maps** | Google Maps SDK for Android (`SupportMapFragment`) |
| **Sensors** | Android Accelerometer (`SensorEventListener`) |
| **Architecture** | MVVM (Shared `HighScoresViewModel` + StateFlow) |
| **Audio & Haptics** | ToneGenerator / Vibrator Service |

---

## 🚀 Setup & Installation

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/Vikibr/MobileProject.git
   ```

2. **Configure Google Maps API Key**:
   Create or edit `local.properties` in the project root directory and add your key:
   ```properties
   MAPS_API_KEY=YOUR_GOOGLE_MAPS_API_KEY_HERE
   ```

3. **Build & Run**:
   - Open the project in **Android Studio**.
   - Build debug APK:
     ```bash
     ./gradlew app:assembleDebug
     ```
   - Deploy to connected Android device or emulator.
