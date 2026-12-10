// godot-local-reminders: local reminders for Godot on Android. MIT, (c) 2026 StackBlender LLC.
package com.stackblender.localreminders;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.os.Build;

import java.util.HashSet;
import java.util.Set;

/** Shows a reminder when its alarm comes due; tapping it opens the game. */
public class ReminderReceiver extends BroadcastReceiver {
	static final String TAG = "local_reminders";
	static final String CHANNEL = "reminders";
	static final String EXTRA_ID = "id";
	static final String EXTRA_TITLE = "title";
	static final String EXTRA_TEXT = "text";

	@Override
	public void onReceive(Context c, Intent intent) {
		int id = intent.getIntExtra(EXTRA_ID, 0);
		Set<String> ids = new HashSet<>(c.getSharedPreferences(LocalRemindersPlugin.PREFS, Context.MODE_PRIVATE)
				.getStringSet(LocalRemindersPlugin.KEY_IDS, new HashSet<>()));
		ids.remove(Integer.toString(id));
		c.getSharedPreferences(LocalRemindersPlugin.PREFS, Context.MODE_PRIVATE).edit()
				.putStringSet(LocalRemindersPlugin.KEY_IDS, ids).apply();

		NotificationManager nm = c.getSystemService(NotificationManager.class);
		if (nm == null || !nm.areNotificationsEnabled()) {
			return;
		}
		Notification.Builder b;
		if (Build.VERSION.SDK_INT >= 26) {
			ApplicationInfo app = c.getApplicationInfo();
			// The channel's name is the game's own name: Android shows it in the app's settings.
			nm.createNotificationChannel(new NotificationChannel(CHANNEL,
					c.getPackageManager().getApplicationLabel(app), NotificationManager.IMPORTANCE_DEFAULT));
			b = new Notification.Builder(c, CHANNEL);
		} else {
			b = new Notification.Builder(c);
		}
		b.setSmallIcon(R.drawable.local_reminders_icon)
				.setContentTitle(intent.getStringExtra(EXTRA_TITLE))
				.setContentText(intent.getStringExtra(EXTRA_TEXT))
				.setAutoCancel(true);
		Intent open = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
		if (open != null) {
			open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
			b.setContentIntent(PendingIntent.getActivity(c, id, open,
					PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
		}
		nm.notify(TAG, id, b.build());
	}
}
