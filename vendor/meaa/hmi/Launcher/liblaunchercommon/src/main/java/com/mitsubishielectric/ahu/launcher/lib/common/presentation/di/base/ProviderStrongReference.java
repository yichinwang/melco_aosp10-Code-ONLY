/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public abstract class ProviderStrongReference<T> extends Provider<T> {
    private T mInstance = null;

    @Override
    public final T get() {
        if (mInstance == null) {
            mInstance = create();
            GLog.d(getClass().getSimpleName(), "instance = " + mInstance);
        }
        return mInstance;
    }
}
