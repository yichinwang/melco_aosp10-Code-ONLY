package android.util;

import java.util.Iterator;
import java.util.LinkedHashMap;

public class ArrayMap<K, V> extends LinkedHashMap<K, V> {

    public static final ArrayMap EMPTY = new ArrayMap();

    public ArrayMap() {}

    public ArrayMap(ArrayMap<K, V> base) {
        super(base);
    }

    public V valueAt(int i) {
        int id = 0;
        Iterator<V> values = this.values().iterator();
        for (; id < i; id++) {
            if (values.hasNext()) {
                values.next();
            }
        }
        return values.hasNext() ? values.next() : null;
    }
}
