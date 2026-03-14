/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.di.common;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.PlatformServicesManagerProvider;
import com.mitsubishielectric.ahu.launcher.presentation.model.LauncherExternalInputManager;

/**
 * Created by Oleksandr Chubenko (oleksandr.chubenko@globallogic.com)
 */

public class ExternalInputManagerProvider extends ProviderStrongReference<LauncherExternalInputManager> {

    private final PlatformServicesManagerProvider mPlatformServicesManagerProvider;

    public ExternalInputManagerProvider(PlatformServicesManagerProvider platformServicesManagerProvider) {
        mPlatformServicesManagerProvider = platformServicesManagerProvider;
    }

    @Override
    protected LauncherExternalInputManager create() {
        return new LauncherExternalInputManager(mPlatformServicesManagerProvider.get());
    }
}
