/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public abstract class ProviderNewInstance<T> extends Provider<T> {

    @Override
    public final T get() {
        T instance = create();
        GLog.d(getClass().getSimpleName(), "instance = " + instance);
        return instance;
    }
}
