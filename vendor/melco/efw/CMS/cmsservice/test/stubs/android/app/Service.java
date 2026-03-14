package android.app;

import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import java.io.FileOutputStream;

public abstract class Service extends Context {
    public static int START_STICKY = 0;

    public void onCreate() {}

    public abstract IBinder onBind(Intent intent);

    public int onStartCommand(Intent intent, int flags, int startId) {
        return 0;
    }

    public void onDestroy() {}

    public FileOutputStream openFileOutput(String substituteCountryCodeTableName, int modePrivate) {
        return null;
    }
}
