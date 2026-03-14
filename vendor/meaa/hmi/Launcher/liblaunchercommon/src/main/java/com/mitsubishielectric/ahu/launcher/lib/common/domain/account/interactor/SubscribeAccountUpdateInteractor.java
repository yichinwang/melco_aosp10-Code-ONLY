/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.account.interactor;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.AccountManager;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class SubscribeAccountUpdateInteractor {

    private final AccountManager mAccountManager;

    public SubscribeAccountUpdateInteractor(AccountManager accountManager) {
        mAccountManager = accountManager;
    }

    public void subscribeUpdate(AccountManager.UpdateCallback callback) {
        mAccountManager.subscribeAccountIdUpdate(callback);
    }

    public void unsubscribeUpdate(AccountManager.UpdateCallback callback) {
        mAccountManager.unsubscribeAccountIdUpdate(callback);
    }
}
