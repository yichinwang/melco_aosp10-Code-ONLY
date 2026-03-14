/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.BackgroundThreadExecutor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Tymofii Ostafiev (tymofii.ostafiev@globallogic.com)
 */

public class BackgroundThreadExecutorProvider extends ProviderWeakReference<BackgroundThreadExecutor> {

    @Override
    protected BackgroundThreadExecutor create() {
        return new BackgroundThreadExecutor();
    }
}
