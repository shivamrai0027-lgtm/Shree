# Shree ✨

Shree is an Android voice-assistant starter app. It can listen when the user taps the microphone, reply using Android text-to-speech, open selected installed apps, and perform Home, Back, Recents, Notifications and Quick Settings actions after the user explicitly enables Shree Voice Control in Android Accessibility settings.

## Build the APK

GitHub Actions builds a debug APK on every push to `main` and can also be started manually from the Actions tab.

1. Open **Actions** in this repository.
2. Select **Build Shree APK**.
3. Open a completed run and download the **Shree-debug-apk** artifact.
4. Extract the ZIP and install `app-debug.apk` on your Android phone.

## First run

1. Open Shree and grant microphone permission.
2. Tap **Enable phone control**.
3. In Android Accessibility settings, enable **Shree Voice Control**.
4. Return to Shree and tap **Speak to Shree**.

Say commands such as “open YouTube”, “open WhatsApp”, “home”, “back”, or “recent apps”.

## Privacy and limitations

Speech recognition uses the Android speech-recognition service. Shree only starts listening after the microphone button is tapped; it does not run a hidden always-on wake-word listener. Accessibility access is optional and must be enabled by the user in Android settings. This starter does not read messages, send messages, place calls, or bypass Android security prompts.
