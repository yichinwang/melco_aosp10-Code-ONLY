package android.content;

import android.util.ArrayMap;
import java.util.Set;

public class ContentValues {

    private final ArrayMap<String, Object> mMap;

    /** Creates an empty set of values using the default initial size */
    public ContentValues() {
        mMap = new ArrayMap<>();
    }

    public void put(String key, String value) {
        mMap.put(key, value);
    }

    public void put(String key, Integer value) {
        mMap.put(key, value);
    }

    public int size() {
        return mMap.size();
    }

    public String getAsString(String key) {
        Object value = mMap.get(key);
        return value != null ? value.toString() : null;
    }

    public Integer getAsInteger(String key) {
        Object value = mMap.get(key);
        try {
            return value != null ? ((Number) value).intValue() : null;
        } catch (ClassCastException e) {
            if (value instanceof CharSequence) {
                try {
                    return Integer.valueOf(value.toString());
                } catch (NumberFormatException e2) {
                    return null;
                }
            } else {
                return null;
            }
        }
    }

    public boolean isEmpty() {
        return mMap.isEmpty();
    }

    public Set<String> keySet() {
        return mMap.keySet();
    }

    public Object get(String key) {
        return mMap.get(key);
    }
}
