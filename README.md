# godot-local-reminders

Local reminders for Godot games on Android: notifications scheduled on the device itself,
with one permission, no network and no tracking. MIT.

Work in progress: the plugin is being written and tested in a StackBlender game first. This
repository will hold it once it works.

## What it will do

- Schedule a reminder at a time of day, cancel it, and ask for permission to post it.
- Request only `POST_NOTIFICATIONS`. No exact alarms, no waking the phone, no battery
  exemptions, no start on boot: the game schedules its reminders again whenever it opens.
- Use no network and collect nothing, so it suits games for children.

An iOS half is planned.

Made by [StackBlender](https://stackblender.com).
