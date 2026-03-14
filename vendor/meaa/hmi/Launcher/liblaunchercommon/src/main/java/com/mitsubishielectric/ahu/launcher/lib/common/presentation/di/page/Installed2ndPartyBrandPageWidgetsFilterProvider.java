/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.Installed2ndPartyBrandPageWidgetsFilter;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.ConfigManagerProvider;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class Installed2ndPartyBrandPageWidgetsFilterProvider extends ProviderWeakReference<Installed2ndPartyBrandPageWidgetsFilter> {

    private final ConfigManagerProvider mConfigManagerProvider;
    private final Installed2ndPartyBrandPageWidgetsRepositoryProvider mInstalled2ndPartyBrandPageWidgetsRepositoryProvider;

    public Installed2ndPartyBrandPageWidgetsFilterProvider(final ConfigManagerProvider configManagerProvider,
                                                           final Installed2ndPartyBrandPageWidgetsRepositoryProvider installed2ndPartyBrandPageWidgetsRepositoryProvider) {
        mConfigManagerProvider = configManagerProvider;
        mInstalled2ndPartyBrandPageWidgetsRepositoryProvider = installed2ndPartyBrandPageWidgetsRepositoryProvider;
    }

    @Override
    protected Installed2ndPartyBrandPageWidgetsFilter create() {
        return new Installed2ndPartyBrandPageWidgetsFilter(mConfigManagerProvider.get(),
                mInstalled2ndPartyBrandPageWidgetsRepositoryProvider.get());
    }
}
