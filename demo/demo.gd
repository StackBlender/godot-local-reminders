extends VBoxContainer
## Buttons to try each call on a phone.

@onready var _status: Label = $Status


func _ready() -> void:
	_show()


func _show(note := "") -> void:
	_status.text = "plugin: %s\ncan notify: %s\n%s" % [LocalReminders.available(), LocalReminders.can_notify(), note]


func _on_ask_pressed() -> void:
	LocalReminders.request_permission(func(granted: bool) -> void: _show("granted: %s" % granted))


func _on_soon_pressed() -> void:
	LocalReminders.schedule(1, "Local Reminders", "This reminder was scheduled a minute ago.",
			int(Time.get_unix_time_from_system()) + 60)
	_show("scheduled in about a minute")


func _on_cancel_pressed() -> void:
	LocalReminders.cancel_all()
	_show("cancelled")
