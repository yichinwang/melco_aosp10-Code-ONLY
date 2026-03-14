/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.data.account;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.account.exception.AccountNotFoundException;
import com.mitsubishielectric.ahu.launcher.lib.common.data.page.PageMapper;
import com.mitsubishielectric.ahu.launcher.lib.common.data.page.PageSource;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.AccountRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class AccountRepositoryImpl implements AccountRepository {
    private static final String TAG = AccountRepositoryImpl.class.getSimpleName();
    private final AccountStorage mAccountStorage;
    private final PageMapper mPageMapper;
    private final PageSource mPageSource;

    public AccountRepositoryImpl(AccountStorage accountStorage,
                                 PageMapper pageMapper,
                                 PageSource pageSource) {
        mAccountStorage = accountStorage;
        mPageMapper = pageMapper;
        mPageSource = pageSource;
    }

    @Override
    public List<Page> loadAccountDataFromStorage(int id) throws AccountNotFoundException {
        GLog.d(TAG, String.format(Locale.US, "loadAccountDataFromStorage for id [%d]", id));

        String jsonPages = mAccountStorage.loadAccount(id);
        try {
            return mPageMapper.fromJson(jsonPages);
        } catch (JSONException e) {
            GLog.d(TAG, "An error occurred while parsing pages.");
            return new ArrayList<>();
        }
    }

    @Override
    public List<Page> loadAccountDataFromPA() {
        GLog.d(TAG, "loadAccountDataPA");
        String jsonPages = mPageSource.loadPages();
        if (jsonPages == null) {
            GLog.d(TAG, "jsonPages == null");
            return new ArrayList<>();
        }
        try {
            GLog.d(TAG, "jsonPages != null");
            return mPageMapper.fromJson(jsonPages);
        } catch (JSONException e) {
            GLog.d(TAG, "An error occurred while parsing pages.");
            return new ArrayList<>();
        }
    }

    @Override
    public boolean saveAccountData(int id, List<Page> pages) {
        try {
            String jsonString = mPageMapper.toJson(pages);
            GLog.d(TAG, String.format(Locale.US,
                    "For account id (%d) try to save data: (%s)", id, jsonString));
            mAccountStorage.saveAccount(id, jsonString);
            mPageSource.savePages(jsonString);
            return true;
        } catch (JSONException e) {
            GLog.d(TAG, "An error occurred while parsing pages.");
            return false;
        }
    }

    @Override
    public boolean saveAccountData(int id, String pages) {
        GLog.d(TAG, String.format(Locale.US,
                "For account id (%d) save json data: (%s)", id, pages));
        mAccountStorage.saveAccount(id, pages);
        mPageSource.savePages(pages);
        return true;
    }

    @Override
    public void removeAccountData(int id) {
        GLog.d(TAG, String.format(Locale.US, "For account id (%d) remove data", id));
        mAccountStorage.deleteAccount(id);
    }

    @Override
    public void clearAccountsData() {
        GLog.d(TAG, "clearAccountsData()");
        mAccountStorage.clearData();
    }
}
