# godot-local-reminders

Local reminders for Godot 4 games on Android: notifications scheduled on the device itself,
with one permission, no network and no tracking. MIT.

Made by [StackBlender](https://stackblender.com) for Tidepool, a pet game for children, where
a grown-up can turn on a gentle daily reminder to visit the pets.

## Why another notification plugin

Most Godot notification plugins ask for several Android permissions: exact alarms, waking
the phone, starting on boot, even skipping battery saving. A game that sends a friendly
reminder needs none of that. This plugin asks for one:

- `POST_NOTIFICATIONS`, the permission to show notifications. On Android 13 and later the
  player (or their parent) is asked first; the game decides when.

And it does no more than it must:

- **Battery-friendly timing.** Reminders use ordinary inexact alarms, so Android may show one
  a minute or so late. No exact-alarm permission.
- **No start on boot.** Reminders do not survive the phone restarting. Schedule them again
  whenever the game opens (it is one call), which also keeps them up to date.
- **No network, no data.** The plugin has no network code, no analytics and no dependencies
  beyond Godot itself, so it suits games for children.
- **About 220 lines of Java** you can read in a few minutes.

## Install

1. Copy `addons/local_reminders/` into your project, with the built library
   `addons/local_reminders/bin/local-reminders-release.aar` (build it with `tools/build.sh`,
   or take it from a release).
2. Enable **Local Reminders** in Project Settings, Plugins.
3. In your Android export preset turn on **Use Gradle Build**, and install the Android build
   template (Project, Install Android Build Template).

## Use

```gdscript
# Ask first, when it makes sense in your game (for example a "remind me" switch).
LocalReminders.request_permission(func(granted: bool) -> void:
	if granted:
		var tomorrow_at_5pm := ...  # a unix time
		LocalReminders.schedule(1, "Your pets", "Pip would love a visit.", tomorrow_at_5pm))

LocalReminders.can_notify()   # true when reminders can show now
LocalReminders.cancel(1)      # one reminder, scheduled or showing
LocalReminders.cancel_all()   # every reminder this plugin scheduled
```

`LocalReminders` is safe everywhere: in the editor, on desktop and in tests every call does
nothing and `can_notify()` is false. On Android the plugin's own singleton is
`LocalRemindersAndroid`.

Reusing an id replaces that reminder. Tapping a reminder opens the game. The notification
channel is named after your game, so players can turn reminders off in Android's settings.

## Trying the demo

This repository is also a small Godot project with three buttons: ask, remind me in a
minute, cancel all.

```sh
export JAVA_HOME=/path/to/jdk-17 ANDROID_HOME=/path/to/android-sdk G=/path/to/godot
tools/build.sh
# Install the build template once: in the editor, Project, Install Android Build Template.
$G --headless --path . --export-debug Android build/local-reminders-demo.apk
adb install build/local-reminders-demo.apk
```

`tools/check.sh` does all of it and checks the APK asks for only `POST_NOTIFICATIONS`.

## Status

Android works and was tried on a Pixel 8 (Android 16): the permission prompt, a reminder a
minute later, and cancelling. An iOS half is planned.

## Licence

MIT. See [LICENSE](LICENSE). The Gradle wrapper files in `plugin/gradle/wrapper/` and
`plugin/gradlew*` are Gradle's own, under the Apache License 2.0.
