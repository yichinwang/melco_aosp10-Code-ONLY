/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.account.interactor;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.AccountRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;

import java.util.List;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class SaveAccountDataInteractor extends BaseAccountInteractor {

    public SaveAccountDataInteractor(AccountRepository accountRepository,
                                     OperationsQueue operationsQueue) {
        super(accountRepository, operationsQueue);
    }

    public boolean savePagesForAccount(int id, String pages) {
        return mAccountRepository.saveAccountData(id, pages);
    }

    public boolean savePagesForAccount(int id, List<Page> pages) {
        return mAccountRepository.saveAccountData(id, pages);
    }
}
