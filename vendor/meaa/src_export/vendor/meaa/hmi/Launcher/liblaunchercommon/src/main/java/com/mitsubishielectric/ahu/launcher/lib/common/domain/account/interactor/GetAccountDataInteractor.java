/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.account.interactor;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.account.exception.AccountNotFoundException;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.AccountRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class GetAccountDataInteractor extends BaseAccountInteractor {
    private static final String TAG = GetAccountDataInteractor.class.getSimpleName();

    public GetAccountDataInteractor(AccountRepository accountRepository,
                                    OperationsQueue operationsQueue) {
        super(accountRepository, operationsQueue);
    }

    public CompletableFuture<List<Page>> getPagesForAccount(int id) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return mAccountRepository.loadAccountDataFromStorage(id);
            } catch (AccountNotFoundException e) {
                GLog.d(TAG, "Account id not found in storage. Load data from PA");
                return mAccountRepository.loadAccountDataFromPA();
            }
        }, mOperationsQueue.getQueueExecutor());
    }

    public List<Page> getListPagesForAccount(int id) {
        try {
            return mAccountRepository.loadAccountDataFromStorage(id);
        } catch (AccountNotFoundException e) {
            GLog.d(TAG, "Account id not found in storage. Load data from PA");
            return mAccountRepository.loadAccountDataFromPA();
        }
    }
}
