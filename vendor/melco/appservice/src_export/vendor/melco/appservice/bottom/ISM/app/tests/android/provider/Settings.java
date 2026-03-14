package android.provider;

import android.content.ContentResolver;
import android.util.AndroidException;

public final class Settings {
    public static final class Secure {
        public static final String LOCATION_MODE = "location_mode";
        public static final int LOCATION_MODE_ON = 3;
        public static final int LOCATION_MODE_OFF = 0;

        public static boolean putInt(ContentResolver cr, String name, int value) {
            return true;
        }

        public static int getInt(ContentResolver cr, String name) {
            return 0;
        }
    }

    public static class SettingNotFoundException extends AndroidException {
        public SettingNotFoundException(String msg) {
            // super(msg);
        }
    }
}
