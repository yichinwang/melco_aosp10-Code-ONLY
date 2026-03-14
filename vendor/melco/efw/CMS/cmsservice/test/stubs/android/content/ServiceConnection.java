package android.content;

import android.os.IBinder;

public abstract class ServiceConnection {
    public abstract void onServiceConnected(ComponentName name, IBinder service);

    public abstract void onServiceDisconnected(ComponentName name);
}
