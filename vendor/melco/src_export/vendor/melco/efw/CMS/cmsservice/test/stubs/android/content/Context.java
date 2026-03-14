package android.content;

import android.content.res.AssetManager;
import android.content.res.Resources;
import android.os.UserHandle;
import com.mitsubishielectric.ahu.efw.cms.service.EventReceiver;

public class Context {
    public static final String WIFI_SERVICE = "WIFI_SERVICE";
    public static final String USB_SERVICE = "USB_SERVICE";
    public static final int BIND_AUTO_CREATE = 1;
    public static final int MODE_PRIVATE = 2;
    public static final String NETWORKMANAGEMENT_SERVICE = "network_management";

    public Object getSystemService(String name) {
        return null;
    }

    public boolean registerReceiver(
            BroadcastReceiver esmBroadcastReceiver,
            IntentFilter intentFilter,
            String accessMelcoServices,
            Object o) {
        return false;
    }

    public boolean registerReceiverAsUser(
            BroadcastReceiver broadcastReceiver,
            Object all,
            IntentFilter filter,
            Object o,
            Object o1) {
        return false;
    }

    public boolean registerReceiver(EventReceiver eventReceiver, IntentFilter filter) {
        return false;
    }

    public boolean unregisterReceiver(BroadcastReceiver actionReceiver) {
        return false;
    }

    public boolean bindService(
            Intent bindEmsIntent, ServiceConnection connection, int bindAutoCreate) {
        return false;
    }

    public void unbindService(ServiceConnection conn) {}

    public void sendBroadcastAsUser(
            Intent sendIntent, UserHandle userHandle, String accessMelcoServices) {}

    public Resources getResources() {
        return null;
    }

    public AssetManager getAssets() {
        return null;
    }

    public Context getApplicationContext() {
        return null;
    }

    public SharedPreferences getSharedPreferences(String str, int mode) {
        return null;
    }

    public void enforceCallingOrSelfPermission(String permission, String message) {}
}
