/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.config.LidDataManager;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;

/**
 * Created by Volodymyr Maifet (volodymyr.maifet@globallogic.com)
 */
public class LidDataManagerProvider extends ProviderStrongReference<LidDataManager> {
    private final PlatformServicesManagerProvider mPlatformServicesManagerProvider;

    public LidDataManagerProvider(PlatformServicesManagerProvider platformServicesManagerProvider) {
        mPlatformServicesManagerProvider = platformServicesManagerProvider;
    }

    @Override
    protected LidDataManager create() {
        return new LidDataManager(mPlatformServicesManagerProvider.get());
    }
}
