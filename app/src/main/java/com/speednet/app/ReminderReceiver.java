package com.speednet.app;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

public class ReminderReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("title");
        String note = intent.getStringExtra("note");
        if (title == null) title = "موعد من Speed Net";
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel("speednet_reminders", "تذكيرات المواعيد", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("تنبيهات مواعيد العملاء والزيارات");
            manager.createNotificationChannel(channel);
        }
        NotificationCompat.Builder notification = new NotificationCompat.Builder(context, "speednet_reminders")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Speed Net • " + title)
                .setContentText(note == null || note.trim().isEmpty() ? "حان موعد المتابعة أو الزيارة" : note)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);
        manager.notify((int) (System.currentTimeMillis() & 0x7fffffff), notification.build());
    }
}
