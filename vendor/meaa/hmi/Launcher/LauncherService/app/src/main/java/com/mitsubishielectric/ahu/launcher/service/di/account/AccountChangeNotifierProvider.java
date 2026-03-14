/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.di.account;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.MainThreadExecutorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.PlatformServicesManagerProvider;
import com.mitsubishielectric.ahu.launcher.service.account.AccountChangeNotifier;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class AccountChangeNotifierProvider extends ProviderStrongReference<AccountChangeNotifier> {
    private final PlatformServicesManagerProvider mPlatformServicesManagerProvider;
    private final MainThreadExecutorProvider mMainThreadExecutorProvider;

    public AccountChangeNotifierProvider(PlatformServicesManagerProvider platformServicesManagerProvider,
                                         MainThreadExecutorProvider mainThreadExecutorProvider) {
        mPlatformServicesManagerProvider = platformServicesManagerProvider;
        mMainThreadExecutorProvider = mainThreadExecutorProvider;
    }

    @Override
    protected AccountChangeNotifier create() {
        return new AccountChangeNotifier(mPlatformServicesManagerProvider.get(),
                mMainThreadExecutorProvider.get());
    }
}
