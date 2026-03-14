/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.data.account;

import android.content.Context;
import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.account.exception.AccountNotFoundException;

import java.util.Locale;
import java.util.Map;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class AccountStorage {

    private static final String TAG = AccountStorage.class.getSimpleName();
    private static final String STORAGE_PREFERENCE_KEY = "ACCOUNT_STORAGE_PREFERENCE_KEY";
    private final SharedPreferences mSharedPreferences;

    public AccountStorage(Context context) {
        String logString = String.format(Locale.US, "AccountStorage(%s); this = %s",
                context, this);
        GLog.d(TAG, logString);
        mSharedPreferences = context.getSharedPreferences(STORAGE_PREFERENCE_KEY,
                Context.MODE_PRIVATE);
    }

    public String loadAccount(int id) throws AccountNotFoundException {
        String msg = String.format(Locale.US, "loadAccount(%d)", id);
        GLog.d(TAG, msg);

        Map<String, ?> accountsDataMap = mSharedPreferences.getAll();
        GLog.i(TAG, "accountsDataMap.keySet() = " + accountsDataMap.keySet().toString());
        String accountId = String.valueOf(id);
        if (accountsDataMap.containsKey(accountId)) {
            return String.valueOf(accountsDataMap.get(accountId));
        } else {
            GLog.d(TAG, "Inner storage doesn't contains requested id");
            throw new AccountNotFoundException();
        }
    }

    public void saveAccount(int id, String pages) {
        String msg = String.format(Locale.US, "saveAccount(%d); data: [%s]", id, pages);
        GLog.d(TAG, msg);
        mSharedPreferences.edit()
                .putString(String.valueOf(id), pages)
                .apply();
    }

    public void deleteAccount(int id) {
        String msg = String.format(Locale.US, "deleteAccount(%d)", id);
        GLog.d(TAG, msg);

        mSharedPreferences.edit()
                .remove(String.valueOf(id))
                .apply();
    }

    public void clearData() {
        GLog.d(TAG, "clearData()");

        mSharedPreferences.edit()
                .clear()
                .apply();
    }
}
