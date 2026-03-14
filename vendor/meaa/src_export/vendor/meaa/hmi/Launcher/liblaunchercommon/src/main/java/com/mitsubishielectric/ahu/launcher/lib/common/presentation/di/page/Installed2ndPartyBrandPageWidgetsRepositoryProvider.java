/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json.Installed2ndPartyBrandPageWidgetsRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.ProviderCommonProvider;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class Installed2ndPartyBrandPageWidgetsRepositoryProvider extends ProviderWeakReference<Installed2ndPartyBrandPageWidgetsRepository> {

    private ProviderCommonProvider mProviderCommonProvider;

    public Installed2ndPartyBrandPageWidgetsRepositoryProvider(final ProviderCommonProvider providerCommonProvider) {
        mProviderCommonProvider = providerCommonProvider;
    }

    @Override
    protected Installed2ndPartyBrandPageWidgetsRepository create() {
        return new Installed2ndPartyBrandPageWidgetsRepository(mProviderCommonProvider.get());
    }
}
