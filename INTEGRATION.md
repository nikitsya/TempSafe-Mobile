# Integrating saved readings and settings

The saved readings and settings code uses `SavedReadingsViewModel`. Create one
instance at the app level and share it across the dashboard, destinations, and
theme so that all screens observe the same state.

```kotlin
val savedViewModel: SavedReadingsViewModel = viewModel()

TempSafeTheme(darkTheme = savedViewModel.darkTheme) {
    // App navigation goes here.
}
```

When wiring navigation, show `SavedReadingsDestination(savedViewModel)` and
`SettingsDestination(savedViewModel)` for their respective routes. Both accept
an optional `modifier`, which can be used to pass the scaffold's content padding.

On the dashboard, connect the Save button to the reading currently displayed:

```kotlin
savedViewModel.saveReading(reading)
```

Saving the same reading ID again replaces the existing entry. The saved screen
calls `deleteReading`, and the settings switch calls `updateDarkTheme`.
Room stores readings, and `ThemePreferences` stores the theme using DataStore.
Existing readings from the earlier SharedPreferences version are imported into
Room once, without replacing entries that are already in the database.

After connecting the app, check saving, deletion, theme changes and persistence
after a full app restart. Also test both destinations on a phone and a larger
screen. These steps have not yet been verified in a running build.
