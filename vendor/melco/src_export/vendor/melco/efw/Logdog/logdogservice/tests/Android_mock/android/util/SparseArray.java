/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.util;

import java.util.HashMap;

public class SparseArray<E> {
    private HashMap<Integer, E> myMap;

    public SparseArray() {
        myMap = new HashMap<>();
    }
    public SparseArray(int initialCapacity) {
        myMap = new HashMap<>(initialCapacity);
    }

    public void put(int key, E variable) {
        myMap.put(key, variable);
    }

    public E get(Integer i) {
        return myMap.get(i);
    }

    public void remove(int audioSourceId) {
        myMap.remove(audioSourceId);
    }
}
