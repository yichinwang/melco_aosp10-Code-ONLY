package android.util;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public class ArrayMap<K, V> extends LinkedHashMap<K, V> {

    public void putAll(ArrayMap<? extends K, ? extends V> m) {
        super.putAll(m);
    }

    public V valueAt(int index) {
        Iterator<Map.Entry<K, V>> iterator = this.entrySet().iterator();

        int i = 0;
        while (i < index && iterator.hasNext()) {
            i++;
            iterator.next();
        }
        return iterator.hasNext() ? iterator.next().getValue() : null;
    }
}
