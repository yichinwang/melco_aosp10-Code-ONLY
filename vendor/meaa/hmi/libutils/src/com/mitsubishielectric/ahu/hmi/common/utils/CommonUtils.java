/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.common.utils;

import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.Iterator;

/**
 * Created by Vladyslav Naminas (vladyslav.naminas@globallogic.com)
 */
public class CommonUtils {

    /**
     * Removes all instances of {@code object} from {@code collection} of weak references
     * of objects of the same type
     *
     * @param collection   collection of {@link WeakReference} to remove {@code object} from.
     * @param object       object that should be removed
     *
     * @return number of removed instances
     */
    public static <T> int removeFromWeakReferenceCollection(
            Collection<WeakReference<T>> collection, T object) {
        int removedItemsCount = 0;
        Iterator<WeakReference<T>> iterator = collection.iterator();
        while (iterator.hasNext()) {
            WeakReference<T> weakRef = iterator.next();
            if (weakRef.get().equals(object)) {
                iterator.remove();
                removedItemsCount++;
            }
        }
        return removedItemsCount;
    }
}
