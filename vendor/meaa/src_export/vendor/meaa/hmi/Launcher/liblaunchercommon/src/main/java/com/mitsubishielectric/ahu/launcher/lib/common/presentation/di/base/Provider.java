/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

abstract class Provider<T> {
    public abstract T get();

    protected abstract T create();
}
