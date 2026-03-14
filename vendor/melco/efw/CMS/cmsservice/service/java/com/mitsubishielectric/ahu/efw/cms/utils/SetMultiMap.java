/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.utils;

import android.util.ArraySet;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class SetMultiMap<K, V> {
    private final Map<K, Collection<V>> mMap = createMap();
    private final AtomicInteger mTotalSize = new AtomicInteger(0);
    private final Object mLock = new Object();

    public Map<K, Collection<V>> asMap() {
        synchronized (mLock) {
            Map<K, Collection<V>> copiedMap = createMap();
            mMap.forEach(
                    (key, collection) -> {
                        collection.forEach(
                                value -> {
                                    put(copiedMap, key, value);
                                });
                    });
            return copiedMap;
        }
    }

    public int size() {
        return mTotalSize.get();
    }

    public Collection<V> get(K key) {
        synchronized (mLock) {
            Collection<V> collection = mMap.get(key);
            if (collection == null) {
                collection = createCollection();
            }
            return collection;
        }
    }

    public boolean put(K key, V value) {
        synchronized (mLock) {
            boolean result = put(mMap, key, value);
            if (result) {
                mTotalSize.incrementAndGet();
            }
            return result;
        }
    }

    private boolean put(Map<K, Collection<V>> map, K key, V value) {
        Collection<V> collection = map.get(key);
        if (collection == null) {
            collection = createCollection();
            if (collection.add(value)) {
                map.put(key, collection);
                return true;
            } else {
                return false;
            }
        }
        return collection.add(value);
    }

    public boolean remove(K key, V value) {
        synchronized (mLock) {
            if (!mMap.containsKey(key)) {
                return false;
            }
            boolean result = mMap.get(key).remove(value);
            if (result) {
                mTotalSize.decrementAndGet();
            }
            return result;
        }
    }

    public void clear() {
        synchronized (mLock) {
            mTotalSize.set(0);
            mMap.clear();
        }
    }

    private Set<V> createCollection() {
        return new ArraySet<>();
    }

    private Map<K, Collection<V>> createMap() {
        return new HashMap<>();
    }
}
