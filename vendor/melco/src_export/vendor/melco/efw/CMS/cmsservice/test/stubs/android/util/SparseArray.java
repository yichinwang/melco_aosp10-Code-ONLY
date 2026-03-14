package android.util;

import java.util.HashMap;

public class SparseArray<E> extends HashMap<Integer, E> {

    public void append(int key, E value) {
        super.put(key, value);
    }

    @Override
    public E get(Object key) {
        return super.get(key);
    }

    public E get(Object key, E defValue) {
        return super.getOrDefault(key, defValue);
    }

    @Override
    public E getOrDefault(Object key, E defaultValue) {
        throw new UnsupportedOperationException(
                "SparseArray does not contain this method."
                        + " Please use #get method with two parameters.");
    }
}
