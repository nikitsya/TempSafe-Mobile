# TempSafe-Mobile

An Android demonstration app inspired by the TempSafe temperature monitoring
project, built with Kotlin and Jetpack Compose for Mobile Integration CA3.

## Features

- View the latest temperature and measurement time from the TempSafe API.
  The dashboard checks again automatically every 15 seconds while visible.
- Save readings, view them later and delete them. Room stores the saved readings
  locally.
- Switch between light and dark themes. DataStore remembers the selected theme.
- Sign in to an existing TempSafe account, view its assigned container IDs and
  sign out. The form handles connection, authentication and server errors.
- Navigate between the dashboard, saved readings and settings, with a back button
  on each secondary screen.

The dashboard uses the first container assigned to the signed-in account. It
labels old readings and reports missing data or sensor errors. If an update
fails, the last received reading stays on screen with its original time and a
connection or server message. This temporary copy lasts for the app session;
use **Save reading** to keep a measurement with a known temperature and time in
Room for later offline viewing.

## Running the app

Open the project in Android Studio, let Gradle sync, and run the `app`
configuration on an Android device or emulator.

Select **Sign in** on the dashboard using an existing
account from `tempsafe.app`. Passwords are not saved. The session stays in memory
and survives screen navigation and rotation; restarting the app process requires
signing in again. Successful sign-in returns to the dashboard and loads the
latest available reading. Open **TempSafe account** to view the account or sign out.
