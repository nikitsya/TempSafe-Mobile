# TempSafe-Mobile

An Android demonstration app inspired by the TempSafe temperature monitoring
project, built with Kotlin and Jetpack Compose for Mobile Integration CA3.

## Features

- View and move between sample temperature readings on the dashboard.
- Save readings, view them later and delete them. Room stores the saved readings
  locally.
- Switch between light and dark themes. DataStore remembers the selected theme.
- Navigate between the dashboard, saved readings and settings, with a back button
  on each secondary screen.

The readings are local sample data. The app does not fetch live readings over the
internet or connect to a real temperature sensor.

## Running the app

Open the project in Android Studio, let Gradle sync, and run the `app`
configuration on an Android device or emulator.
