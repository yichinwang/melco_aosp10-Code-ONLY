/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.account.interactor;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.AccountRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;

import java.util.concurrent.CompletableFuture;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class DeleteAccountDataInteractor extends BaseAccountInteractor {

    public DeleteAccountDataInteractor(AccountRepository accountRepository,
                                       OperationsQueue operationsQueue) {
        super(accountRepository, operationsQueue);
    }

    public CompletableFuture<Void> removePagesForAccount(int id) {
        return CompletableFuture.runAsync(() ->
                mAccountRepository.removeAccountData(id), mOperationsQueue.getQueueExecutor());
    }

    public CompletableFuture<Void> clearAccountsData() {
        return CompletableFuture.runAsync(() ->
                mAccountRepository.clearAccountsData(), mOperationsQueue.getQueueExecutor());
    }
}
