// godot-local-reminders: local reminders for Godot on Android. MIT, (c) 2026 StackBlender LLC.
package com.stackblender.localreminders;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import org.godotengine.godot.Godot;
import org.godotengine.godot.plugin.GodotPlugin;
import org.godotengine.godot.plugin.SignalInfo;
import org.godotengine.godot.plugin.UsedByGodot;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Schedules reminders on the device itself. One permission (POST_NOTIFICATIONS), no network,
 * no exact alarms, no start on boot: a game schedules its reminders again whenever it opens.
 */
public class LocalRemindersPlugin extends GodotPlugin {
	static final String PREFS = "local_reminders";
	static final String KEY_IDS = "ids";
	private static final int PERMISSION_REQUEST = 7301;

	public LocalRemindersPlugin(Godot godot) {
		super(godot);
	}

	@Override
	public String getPluginName() {
		return "LocalRemindersAndroid";
	}

	@Override
	public Set<SignalInfo> getPluginSignals() {
		return Collections.singleton(new SignalInfo("permission_result", Boolean.class));
	}

	private Context context() {
		Activity activity = getActivity();
		return activity != null ? activity.getApplicationContext() : null;
	}

	/** True when this app may show notifications now (permission granted and not turned off). */
	@UsedByGodot
	public boolean can_notify() {
		Context c = context();
		if (c == null) {
			return false;
		}
		if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
				!= PackageManager.PERMISSION_GRANTED) {
			return false;
		}
		NotificationManager nm = c.getSystemService(NotificationManager.class);
		return nm != null && nm.areNotificationsEnabled();
	}

	/**
	 * Asks Android for the notification permission (Android 13 and later); emits
	 * permission_result(granted). Earlier Android versions need no question and answer at once.
	 */
	@UsedByGodot
	public void request_permission() {
		Activity activity = getActivity();
		if (activity == null) {
			emitSignal("permission_result", false);
		} else if (Build.VERSION.SDK_INT < 33 || can_notify()) {
			emitSignal("permission_result", can_notify());
		} else {
			activity.runOnUiThread(() -> activity.requestPermissions(
					new String[] {Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_REQUEST));
		}
	}

	@Override
	public void onMainRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
		if (requestCode == PERMISSION_REQUEST) {
			emitSignal("permission_result", can_notify());
		}
	}

	/**
	 * Shows a reminder at about unix time atSeconds (Android may move it a little to save
	 * battery). The same id replaces an earlier reminder with that id.
	 */
	@UsedByGodot
	public void schedule(int id, String title, String text, long atSeconds) {
		Context c = context();
		if (c == null) {
			return;
		}
		AlarmManager alarms = c.getSystemService(AlarmManager.class);
		if (alarms == null) {
			return;
		}
		Intent intent = new Intent(c, ReminderReceiver.class)
				.putExtra(ReminderReceiver.EXTRA_ID, id)
				.putExtra(ReminderReceiver.EXTRA_TITLE, title)
				.putExtra(ReminderReceiver.EXTRA_TEXT, text);
		// Inexact and allowed while idle: no SCHEDULE_EXACT_ALARM permission needed.
		alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atSeconds * 1000L, pending(c, id, intent));
		Set<String> ids = new HashSet<>(prefs(c).getStringSet(KEY_IDS, Collections.emptySet()));
		ids.add(Integer.toString(id));
		prefs(c).edit().putStringSet(KEY_IDS, ids).apply();
	}

	/** Cancels the reminder with this id, scheduled or already showing. */
	@UsedByGodot
	public void cancel(int id) {
		Context c = context();
		if (c == null) {
			return;
		}
		cancelOne(c, id);
		Set<String> ids = new HashSet<>(prefs(c).getStringSet(KEY_IDS, Collections.emptySet()));
		ids.remove(Integer.toString(id));
		prefs(c).edit().putStringSet(KEY_IDS, ids).apply();
	}

	/** Cancels every reminder this plugin scheduled. */
	@UsedByGodot
	public void cancel_all() {
		Context c = context();
		if (c == null) {
			return;
		}
		for (String id : prefs(c).getStringSet(KEY_IDS, Collections.emptySet())) {
			cancelOne(c, Integer.parseInt(id));
		}
		prefs(c).edit().remove(KEY_IDS).apply();
	}

	private static void cancelOne(Context c, int id) {
		AlarmManager alarms = c.getSystemService(AlarmManager.class);
		if (alarms != null) {
			alarms.cancel(pending(c, id, new Intent(c, ReminderReceiver.class)));
		}
		NotificationManager nm = c.getSystemService(NotificationManager.class);
		if (nm != null) {
			nm.cancel(ReminderReceiver.TAG, id);
		}
	}

	private static PendingIntent pending(Context c, int id, Intent intent) {
		return PendingIntent.getBroadcast(c, id, intent,
				PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
	}

	private static SharedPreferences prefs(Context c) {
		return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
	}
}
