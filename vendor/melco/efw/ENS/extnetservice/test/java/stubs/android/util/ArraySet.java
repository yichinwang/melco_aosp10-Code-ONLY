package android.util;

import java.util.HashSet;

public class ArraySet<K> extends HashSet<K> {

    public ArraySet() {
        super(10);
    }

    public ArraySet(int capacity) {
        super(capacity);
    }

    public ArraySet(ArraySet<? extends K> collection) {
        super(collection);
    }

    public void addAll(ArraySet<? extends K> c) {
        super.addAll(c);
    }
}
