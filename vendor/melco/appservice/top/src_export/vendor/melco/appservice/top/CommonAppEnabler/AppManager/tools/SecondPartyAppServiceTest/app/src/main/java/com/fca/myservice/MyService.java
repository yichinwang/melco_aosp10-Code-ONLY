package com.fca.myservice;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.NotificationCompat;

public class MyService extends Service {

    private static final String TAG = "SecondAppTag";
    private static final String AOTA_SERVICE_NOTIFICATION_CHANNEL = "SecondAppChannel";
    public MyService() {
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
    @Override
    public void onCreate() {
        super.onCreate();
        NotificationChannel channel = new NotificationChannel(AOTA_SERVICE_NOTIFICATION_CHANNEL,
                TAG, NotificationManager.IMPORTANCE_DEFAULT);
        ((NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)).
                createNotificationChannel(channel);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, AOTA_SERVICE_NOTIFICATION_CHANNEL)
                        .setSmallIcon(android.R.drawable.ic_secure)
                        .setContentTitle(TAG)
                        .setContentText("AotaService is running")
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setAutoCancel(true);
        startForeground(12348, builder.build());
        Log.i(TAG, "SERVICE START");
    }
}
