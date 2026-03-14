/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.account.interactor;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.AccountRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public abstract class BaseAccountInteractor {
    protected final AccountRepository mAccountRepository;
    protected final OperationsQueue mOperationsQueue;

    public BaseAccountInteractor(AccountRepository accountRepository,
                                 OperationsQueue operationsQueue) {
        mAccountRepository = accountRepository;
        mOperationsQueue = operationsQueue;
    }
}
