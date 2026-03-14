package com.mitsubishielectric.ahu.efw.cms.cmstestapp;

import static android.support.v4.app.NotificationCompat.PRIORITY_MIN;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.v4.app.NotificationCompat;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class PersistentListenerService extends Service {
    private static final String TAG = "PCLS";
    private final AtomicBoolean mRegistered = new AtomicBoolean(false);
    private final CmsListenerBinder mBinder = new CmsListenerBinder();
    private final NotificationsListener mNotificationsListener = new NotificationsListener();

    public PersistentListenerService() {
        w("Persistent");
    }

    @Override
    public IBinder onBind(Intent intent) {
        w("PersistentCmsListenerService.onBind");
        return new PersistentListenerBinder();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        w("PersistentCmsListenerService.onStartCommand");
        Intent emsIntent = new Intent();
        emsIntent.setComponent(new ComponentName(Const.ESM_PACKAGE, Const.ESM_SERVICE));
        bindService(emsIntent, mEsmServiceConnection, BIND_AUTO_CREATE);

        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "Usb Recording";

        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this, channelId);


        NotificationChannel channel = new NotificationChannel(channelId, channelId, NotificationManager.IMPORTANCE_HIGH);
        // omitted the LED color
        channel.setImportance(NotificationManager.IMPORTANCE_NONE);
        channel.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);
        notificationManager.createNotificationChannel(channel);

        Notification notification = notificationBuilder.setOngoing(true)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setPriority(PRIORITY_MIN)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .build();

        startForeground(999999, notification);

        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        w("PersistentCmsListenerService.onDestroy");
        super.onDestroy();
    }

    private ServiceConnection mEsmServiceConnection = new ServiceConnection() {
        public void onServiceConnected(ComponentName name, IBinder binder) {
            w("PersistentCmsListenerService.onServiceConnected");
            if (!mRegistered.get()) {
                ExtSrvManager.setBinder(binder);
                IBinder cmsBinder = ExtSrvManager.getInstance().getService(Const.CMS_SERVICE);
                ConnectionManagementServiceManager.setBinder(cmsBinder);
                ConnectionManagementServiceManager.getInstance().registerListener(mBinder);
                ConnectionManagementServiceManager
                        .getInstance()
                        .registerListener(mNotificationsListener.asCmsListener());
                mRegistered.set(true);
            }
        }

        public void onServiceDisconnected(ComponentName name) {
        }
    };

    private static void w(String m) {
        Log.w(TAG, m);
    }

    private class PersistentListenerBinder extends IPersistentListenerService.Stub {

        @Override
        public List<String> getUsbEvents() throws RemoteException {
            return mBinder.getUsbEvents();
        }

        @Override
        public List<String> getNotifications() {
            return mNotificationsListener.getNotifications();
        }
    }
}
