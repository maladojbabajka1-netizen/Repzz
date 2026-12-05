# REPZ

REPZ is a dark-themed Android workout companion. The first milestone establishes the native app shell and core navigation.

## Current status

- [x] Jetpack Compose app shell
- [x] Home, Plan, Library, Progress and Profile tabs
- [x] Starter plan preferences (experience, location, days, focus)
- [ ] Exercise data model and workout session tracking
- [ ] Local persistence with Room and DataStore
- [ ] Deterministic plan validation and safety rules
- [ ] AI plan generation through a secure backend
- [ ] GitHub Actions APK build

## Tech

- Kotlin
- Android Gradle Plugin
- Jetpack Compose + Material 3
- Navigation-ready tab structure

## Build

Open the project in Android Studio or use the included GitHub Actions workflow once it is added. The app requires JDK 17 and Android SDK 35.

## Design

- Background: #0B0D12
- Cards: #171B24
- Accent: #C6FF4D

AI-generated plans will be validated by deterministic app/backend rules before being shown. No API secrets belong in the Android app.
