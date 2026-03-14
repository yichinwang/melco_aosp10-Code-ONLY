package android.os;

import android.util.ArrayMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class ServiceManager {

    private static Map<String, IBinder> sCache = new ArrayMap<String, IBinder>();
    private static Set<String> sCacheHide = new HashSet<String>();

    /** For testing purposes. Makes service unreachable (null). */
    public static void hideService(String name) {
        sCacheHide.add(name);
    }

    /** For testing purposes. Makes service reachable. */
    public static void unhideService(String name) {
        sCacheHide.remove(name);
    }

    public static void addService(String name, IBinder service) {
        sCache.put(name, service);
    }

    public static IBinder getService(String name) {
        if (sCacheHide.contains(name)) {
            return null;
        }

        IBinder result = sCache.get(name);
        if (result == null) {
            throw new IllegalArgumentException("Unknown service: " + name + ", please add mock");
        }
        return result;
    }
}
