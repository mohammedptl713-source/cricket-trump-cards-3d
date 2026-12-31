# Cricket Trump Cards 3D (1970–2026)

An Android Jetpack Compose **3D Cricket Trump Card** application featuring **48 iconic international cricketers from 1970 to 2026** with famous cricketer portraits, interactive 3D tilt & flip cards, and **separated international stats** for **White Ball Cricket (ODI + T20I)** and **Red Ball Cricket (Test Matches)**.

## Features
- **True 3D Cards**: Touch-drag 3D perspective tilt, dynamic holographic foil sheen, and smooth 180° 3D card flip reveal.
- **White Ball vs Red Ball**: Choose **White Ball (ODI + T20I)** or **Red Ball (Test)** before every match—each card shows format-specific international numbers only.
- **10 Career Stats per Card**: Matches, Runs, 100s, 50s, Wickets, Catches, Age, Strike Rate, Batting Average, and Bowling Average.
- **All 3 Game Modes**:
  - **Play vs AI** (Rookie, Pro, Legend)
  - **Pass & Play** (2 players on one device with a privacy handoff screen)
  - **Online Duel** (2 devices over the internet using a 6-character Room Code)
- **3D Card Vault**: Browse and inspect all 48 legends (1970–2026) in both White Ball and Red Ball editions.

## Building & Downloading APK via GitHub Actions
Every push to `main` automatically runs unit tests and builds `CricketTrumpCards3D-debug-apk` in **Actions → Build Android APK**.
Or build locally:
```bash
./gradlew assembleDebug
```
