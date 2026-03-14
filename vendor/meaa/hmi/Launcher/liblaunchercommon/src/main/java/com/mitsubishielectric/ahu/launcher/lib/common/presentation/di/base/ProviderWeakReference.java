/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.lang.ref.WeakReference;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public abstract class ProviderWeakReference<T> extends Provider<T> {
    private WeakReference<T> mReference = new WeakReference<>(null);

    @Override
    public final T get() {
        T instance = mReference.get();
        if (instance == null) {
            instance = create();
            mReference = new WeakReference<>(instance);
        }
        GLog.d(getClass().getSimpleName(), "instance = " + instance);
        return instance;
    }
}
