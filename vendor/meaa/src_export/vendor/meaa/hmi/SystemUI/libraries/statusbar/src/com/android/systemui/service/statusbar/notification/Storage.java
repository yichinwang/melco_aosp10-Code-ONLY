/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.notification;

import androidx.annotation.NonNull;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

final class Storage<E> implements Executioner<E> {

    private static final String TAG = Storage.class.getSimpleName();
    private final CopyOnWriteArraySet<E> mItems = new CopyOnWriteArraySet<>();

    /**
     * See {@link java.util.Set#add(Object)}
     */
    boolean addItem(@NonNull E object) {
        return mItems.add(object);
    }

    /**
     * See {@link java.util.Set#remove(Object)}
     */
    boolean removeItem(@NonNull E object) {
        return mItems.remove(object);
    }

    /**
     * See {@link Set#clear()}
     */
    void removeAllItems() {
        mItems.clear();
    }

    List<E> getItems() {
        GLog.d(TAG, "Storage: " + mItems );
        return mItems.stream().collect(Collectors.toList());
    }

    E getItem(int index) {
        return getItems().get(index);
    }

    @Override
    public void performEntry(@NonNull Consumer<E> consumer) {
        mItems.forEach(consumer);
    }

    boolean hasItems() {
        return !mItems.isEmpty();
    }

    int quantityItems() {
        return mItems.size();
    }
}
