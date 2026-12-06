# Integrating saved readings and settings

The saved readings and settings screens are connected in `MainActivity`. One
`SavedReadingsViewModel` is shared across the dashboard, destinations, and theme
so that all screens observe the same state.

```kotlin
val savedViewModel: SavedReadingsViewModel = viewModel()

TempSafeTheme(darkTheme = savedViewModel.darkTheme) {
    // App navigation goes here.
}
```

The navigation routes pass a back callback to each destination:

```kotlin
SavedReadingsDestination(viewModel = savedViewModel, onBack = { navController.popBackStack() })
SettingsDestination(viewModel = savedViewModel, onBack = { navController.popBackStack() })
```

Both destinations also accept an optional `modifier`.

On the dashboard, connect the Save button to the reading currently displayed:

```kotlin
savedViewModel.saveReading(reading)
```

Saving the same reading ID again replaces the existing entry. The saved screen
calls `deleteReading`, and the settings switch calls `updateDarkTheme`.
Room stores readings, and `ThemePreferences` stores the theme using DataStore.
Existing readings from the earlier SharedPreferences version are imported into
Room once, without replacing entries that are already in the database.

## Manual checks

Saving and deleting readings, changing the theme, and the back buttons were
checked in the running app. Saved readings and the selected theme remained after
the app was stopped and started again. Testing both destinations on a larger
screen is still to be confirmed.
