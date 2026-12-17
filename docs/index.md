# Privacy Policy – GABUT Launcher

**Last Updated: December 17, 2026**

## 1. Introduction

GABUT Launcher (`com.ganz.launcher`) is an Android Home Launcher application designed to provide a lightweight, customizable, and user-friendly home screen experience.

Your privacy is important to us.

The current version of GABUT Launcher (version 1.1.0) is designed to process user information locally on your device. The application does not have the Android `INTERNET` permission and does not operate a backend server or transmit user information to external servers.

This Privacy Policy explains what information is accessed, how it is processed, and how it is stored.

## 2. Information Collection and Local Processing

GABUT Launcher does not collect or transmit personal or sensitive user data to the developer or third-party servers.

The application does not collect:

- Personal identification information, such as names, email addresses, or phone numbers.
- Contact information.
- Precise or approximate location information.
- Advertising identifiers or tracking identifiers.
- Usage analytics or behavioral tracking information.
- Messages, audio recordings, or personal documents.

### Information Processed Locally

Some information is accessed and processed locally to provide the application's core functionality:

**Installed Applications**

GABUT Launcher accesses the list of installed applications using Android's `QUERY_ALL_PACKAGES` permission.

This information is used exclusively to:
- Display applications in the App Drawer.
- Manage Home Screen shortcuts.
- Display Favorites and Game folders.
- Identify applications that can be launched by the user.

The installed application list is processed locally and is not transmitted to the developer or external servers.

**Device Memory and Storage Information**

The application accesses basic RAM and internal storage statistics through Android system APIs.

This information is used to display the built-in Performance Widget and is processed locally.

**Wallpapers and Theme Preferences**

User-selected wallpapers are accessed through Android's system Photo Picker or Storage Access Framework.

Wallpaper images are processed locally for display and automatic theme color extraction.

Theme preferences, home screen layouts, folders, favorites, and other launcher configurations are stored locally on the device.

**Lock Screen Schedules**

User-configured automatic lock schedules are stored locally and managed through Android's AlarmManager.

These settings are used exclusively to provide the optional Auto-Lock Screen functionality.

## 3. Android Permissions

GABUT Launcher uses the following Android permissions for its core functionality:

| Permission | Purpose |
|---|---|
| `QUERY_ALL_PACKAGES` | Identify installed applications to display them in the App Drawer, Home Screen, Favorites, and Game folders. |
| `REQUEST_DELETE_PACKAGES` | Allow users to initiate the standard Android system uninstall confirmation dialog for an application. |
| `EXPAND_STATUS_BAR` | Support the Home Screen swipe-down gesture to open the Android notification panel. |
| `SCHEDULE_EXACT_ALARM` | Schedule automatic screen-lock actions at times configured by the user. |
| `BIND_ACCESSIBILITY_SERVICE` | Allow Android to bind the optional GABUT Auto-Lock Screen Accessibility Service after the user explicitly enables it in system settings. |

GABUT Launcher does not request or use the following permissions:

- `INTERNET`
- `ACCESS_NETWORK_STATE`
- `ACCESS_FINE_LOCATION`
- `ACCESS_COARSE_LOCATION`
- `ACCESS_BACKGROUND_LOCATION`
- `ACCESS_MEDIA_LOCATION`
- `READ_MEDIA_IMAGES`
- `READ_CONTACTS`
- `CAMERA`
- `RECORD_AUDIO`

## 4. Accessibility Service – Optional Auto-Lock Screen

GABUT Launcher provides an optional Accessibility Service called **GABUT Auto Kunci Layar**.

This feature uses the Android AccessibilityService API exclusively to lock the device screen through Android's `GLOBAL_ACTION_LOCK_SCREEN` functionality.

The service is used when:
- The user selects "Kunci Sekarang".
- A user-configured automatic lock schedule expires.

Before directing users to Android Accessibility Settings, the application displays a prominent in-app disclosure explaining the service's purpose and requires explicit user consent.

The Accessibility Service:

- Does not retrieve or read screen content (`canRetrieveWindowContent="false"`).
- Does not capture keystrokes or user input.
- Does not monitor activity inside other applications.
- Does not collect, store, or transmit personal or sensitive information.
- Does not communicate with external servers.

This functionality is optional. Users can decline the disclosure or disable the service at any time through Android Accessibility Settings.

## 5. Data Storage, Backup, and Deletion

GABUT Launcher does not operate its own backend server or developer-managed cloud storage.

Application settings and configurations are stored locally using Android's application storage mechanisms, including Room Database and SharedPreferences.

Examples include:
- Home Screen layouts.
- Application shortcuts and favorites.
- Recent application shortcuts.
- Folder configurations.
- Theme and wallpaper preferences.
- Automatic lock schedules.

### Android System Backup

GABUT Launcher currently allows Android's system backup functionality.

Depending on the Android version, device configuration, and backup settings, Android may include eligible application data in its system-managed backup service associated with the user's Google account.

This backup functionality is managed by Android and the user's device/account settings. GABUT Launcher does not operate the backup infrastructure or independently access the user's backup data.

### Deleting Application Data

Users can delete locally stored GABUT Launcher data by:

1. Opening Android Settings.
2. Navigating to Apps.
3. Selecting GABUT Launcher.
4. Choosing Clear Storage or Clear Data.

Uninstalling the application also removes its local application data, subject to any system-managed backups.

Because GABUT Launcher does not maintain a developer-managed account or backend database, there is no developer-side user account or server-stored application data to request deletion of.

## 6. Data Sharing and Third-Party Services

GABUT Launcher does not sell, rent, or share personal information with third parties.

The application does not integrate third-party:

- Advertising SDKs.
- Analytics SDKs.
- Crash-reporting SDKs.
- Location-tracking SDKs.
- Attribution or behavioral tracking services.

The current release dependencies consist of AndroidX/Jetpack and Kotlin libraries used for application functionality.

No user information is intentionally transmitted to external servers by GABUT Launcher.

## 7. Data Security

GABUT Launcher stores application configurations within Android's application-specific storage environment.

The application does not maintain a remote database containing user information.

Users are encouraged to keep their Android operating system and device security settings up to date.

## 8. Children's Privacy

GABUT Launcher does not knowingly collect or transmit personal information from children or other users.

The application does not provide user accounts, behavioral advertising, or personal information collection services.

## 9. Changes to This Privacy Policy

This Privacy Policy may be updated when application functionality, permissions, dependencies, or privacy practices change.

Any updates will be published on this page with a revised Last Updated date.

Users are encouraged to review this page periodically.

## 10. Contact Information

If you have questions, concerns, or requests regarding this Privacy Policy, please contact the developer:

**Developer:** Arjun Nurdin  
**Email:** ganzide404@gmail.com  
**Website:** https://agungdev.github.io/

---

GABUT Launcher respects your privacy.

**Your device, your data, your control.**