package android.os;

import android.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class Bundle {

    Map<String, Parcelable> parcelableMap = new HashMap<>();

    public IBinder getBinder(String esmService) {
        return null;
    }

    public Set<String> keySet() {
        return parcelableMap.keySet();
    }

    public Object get(String key) {
        return parcelableMap.get(key);
    }

    public void putParcelable(@Nullable String key, @Nullable Parcelable value) {
        parcelableMap.put(key, value);
    }
}
