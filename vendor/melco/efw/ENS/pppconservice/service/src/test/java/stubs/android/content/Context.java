package android.content;

import android.content.pm.ApplicationInfo;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.os.Handler;
import android.os.UserHandle;

public class Context {
    private BroadcastReceiver mBroadcastReceiver;
    private ServiceConnection mServiceConnection;
    public static final String NETWORKMANAGEMENT_SERVICE = "NETWORKMANAGEMENT_SERVICE";
    public static final String CONNECTIVITY_SERVICE = "CONNECTIVITY_SERVICE";
    public static final int BIND_AUTO_CREATE = 1;
    public static final String ETHERNET_SERVICE = "ETHERNET_SERVICE";
    public static final String NETWORK_POLICY_SERVICE = "netpolicy";

    public Resources getResources() {
        return null;
    }

    public String getPackageName() {
        return null;
    }

    public Object getSystemService(String service) {
        return null;
    }

    public Intent registerReceiver(BroadcastReceiver r, IntentFilter f, String name, Handler obj) {
        mBroadcastReceiver = r;
        return null;
    }

    public void sendBroadcastAsUser(Intent i, UserHandle h, String s) {}

    public boolean bindService(Intent i, ServiceConnection connection, int start) {
        mServiceConnection = connection;
        return false;
    }

    public ApplicationInfo getApplicationInfo() {
        return new ApplicationInfo();
    }

    public void enforceCallingOrSelfPermission(String permission, String message) {}

    public BroadcastReceiver getBroadcastReceiver() {
        return mBroadcastReceiver;
    }

    public ServiceConnection getServiceConnection() {
        return mServiceConnection;
    }

    public AssetManager getAssets() {
        return null;
    }
}
