/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.account;

import com.mitsubishielectric.ahu.launcher.lib.common.data.account.exception.AccountNotFoundException;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;

import java.util.List;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public interface AccountRepository {
    /**
     * Gets the list of pages from local storage for requested user
     *
     * @param id requested account id
     * @return list of {@link Page} if loaded successfully or
     * throws {@link AccountNotFoundException} if there is no
     * info for requested id
     */
    List<Page> loadAccountDataFromStorage(int id) throws AccountNotFoundException;

    /**
     * Gets the list of pages from PersonalAccount' database
     *
     * @return list of {@link Page}
     */
    List<Page> loadAccountDataFromPA();

    /**
     * Saves the provided list of pages for provided account id.
     *
     * @param id account id to save
     * @param pages list of pages to save
     * @return true if saved successfully, false - failed to save
     */
    boolean saveAccountData(int id, List<Page> pages);

    /**
     * Saves the provided parsed Json String of pages for provided account id.
     *
     * @param id account id to save
     * @param pages json string of pages to save
     * @return true if saved successfully, false - failed to save
     */
    boolean saveAccountData(int id, String pages);

    /**
     * Removes stored data for provided account id.
     *
     * @param id account id
     */
    void removeAccountData(int id);

    /**
     * Removes all stored accounts data.
     */
    void clearAccountsData();
}
