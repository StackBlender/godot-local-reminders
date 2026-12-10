class_name LocalReminders
## Local reminders, scheduled on the device. Safe on every platform: where the Android plugin
## is missing (desktop, editor, tests) every call does nothing and can_notify() is false.
##
## Android may show a reminder a few minutes late to save battery. Reminders do not survive
## the phone restarting: schedule them again whenever the game opens.


## The Android plugin's singleton name (a different name from this class, which it would hide).
const ANDROID := "LocalRemindersAndroid"


static func _plugin() -> Object:
	return Engine.get_singleton(ANDROID) if Engine.has_singleton(ANDROID) else null


## True when the Android plugin is in this build.
static func available() -> bool:
	return _plugin() != null


## True when reminders can show now: permission granted and notifications not turned off.
static func can_notify() -> bool:
	var p := _plugin()
	return p != null and p.can_notify()


## Asks Android for permission (13 and later), then calls done(granted: bool).
static func request_permission(done: Callable) -> void:
	var p := _plugin()
	if p == null:
		done.call(false)
		return
	p.connect("permission_result", done, CONNECT_ONE_SHOT)
	p.request_permission()


## Shows title and text at about unix time at. The same id replaces an earlier reminder.
static func schedule(id: int, title: String, text: String, at: int) -> void:
	var p := _plugin()
	if p != null:
		p.schedule(id, title, text, at)


## Cancels one reminder, scheduled or showing.
static func cancel(id: int) -> void:
	var p := _plugin()
	if p != null:
		p.cancel(id)


## Cancels every reminder scheduled through this plugin.
static func cancel_all() -> void:
	var p := _plugin()
	if p != null:
		p.cancel_all()
