/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.service.di.account;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account.AccountManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account.DeleteAccountDataInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account.GetAccountDataInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderStrongReference;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.MainThreadExecutorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.GetPagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.service.account.AccountChangeHandler;
import com.mitsubishielectric.ahu.launcher.service.di.page.PagesProcessorProvider;
import com.mitsubishielectric.ahu.launcher.service.di.page.PagesUpdateHandlerProvider;
import com.mitsubishielectric.ahu.launcher.service.di.shortcut.ShortcutViewsUpdateHandlerProvider;
import com.mitsubishielectric.ahu.launcher.service.di.widget.WidgetViewsUpdateHandlerProvider;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class AccountChangeHandlerProvider extends ProviderStrongReference<AccountChangeHandler> {

    private final AccountManagerProvider mAccountManagerProvider;
    private final PagesProcessorProvider mPagesProcessorProvider;
    private final ShortcutViewsUpdateHandlerProvider mShortcutViewsUpdateHandlerProvider;
    private final AccountChangeNotifierProvider mAccountChangeNotifierProvider;
    private final KeepCurrentDataResolverProvider mKeepCurrentDataResolverProvider;
    private final MainThreadExecutorProvider mMainThreadExecutorProvider;
    private final WidgetViewsUpdateHandlerProvider mWidgetViewsUpdateHandlerProvider;
    private final PagesUpdateHandlerProvider mPagesUpdateHandlerProvider;
    private final GetAccountDataInteractorProvider mGetAccountDataInteractorProvider;
    private final DeleteAccountDataInteractorProvider mDeleteAccountDataInteractorProvider;

    public AccountChangeHandlerProvider(AccountManagerProvider accountManagerProvider,
                                        PagesProcessorProvider pagesProcessorProvider,
                                        ShortcutViewsUpdateHandlerProvider shortcutViewsUpdateHandlerProvider,
                                        AccountChangeNotifierProvider accountChangeNotifierProvider,
                                        KeepCurrentDataResolverProvider keepCurrentDataResolverProvider,
                                        MainThreadExecutorProvider mainThreadExecutorProvider,
                                        WidgetViewsUpdateHandlerProvider widgetViewsUpdateHandlerProvider,
                                        PagesUpdateHandlerProvider pagesUpdateHandlerProvider,
                                        GetAccountDataInteractorProvider getAccountDataInteractorProvider,
                                        DeleteAccountDataInteractorProvider deleteAccountDataInteractorProvider) {

        mAccountManagerProvider = accountManagerProvider;
        mPagesProcessorProvider = pagesProcessorProvider;
        mShortcutViewsUpdateHandlerProvider = shortcutViewsUpdateHandlerProvider;
        mAccountChangeNotifierProvider = accountChangeNotifierProvider;
        mKeepCurrentDataResolverProvider = keepCurrentDataResolverProvider;
        mMainThreadExecutorProvider = mainThreadExecutorProvider;
        mWidgetViewsUpdateHandlerProvider = widgetViewsUpdateHandlerProvider;
        mPagesUpdateHandlerProvider = pagesUpdateHandlerProvider;
        mGetAccountDataInteractorProvider = getAccountDataInteractorProvider;
        mDeleteAccountDataInteractorProvider = deleteAccountDataInteractorProvider;
    }

    @Override
    protected AccountChangeHandler create() {
        return new AccountChangeHandler(mAccountManagerProvider.get(),
                mPagesProcessorProvider.get(), mShortcutViewsUpdateHandlerProvider.get(),
                mAccountChangeNotifierProvider.get(), mKeepCurrentDataResolverProvider.get(),
                mMainThreadExecutorProvider.get(), mWidgetViewsUpdateHandlerProvider.get(),
                mPagesUpdateHandlerProvider.get(), mGetAccountDataInteractorProvider.get(),
                mDeleteAccountDataInteractorProvider.get());
    }
}
