/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.data.account;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.AccountManager;

import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class AccountManagerImpl implements AccountManager {

    private static final String TAG = AccountManagerImpl.class.getSimpleName();
    /**
     * Account ID value that indicates that the account was not loaded
     */
    public static final int INVALID_ACCOUNT_ID = 0;
    private int mCurrentAccountId;
    private int mPreviousAccountId;

    private final Set<UpdateCallback> mUpdateSubscribers =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    public AccountManagerImpl() {
    }

    @Override
    public int getCurrentAccountId() {
        String msg = String.format(Locale.US, "getCurrentAccountId(%d)", mCurrentAccountId);
        GLog.d(TAG, msg);
        return mCurrentAccountId;
    }

    @Override
    public int getPreviousAccountId() {
        String msg = String.format(Locale.US, "getPreviousAccountId(%d)", mPreviousAccountId);
        GLog.d(TAG, msg);
        return mPreviousAccountId;
    }

    @Override
    public void setPreviousAccountId(int id) {
        String msg = String.format(Locale.US, "setPreviousAccountId(%d)", id);
        GLog.d(TAG, msg);
        mPreviousAccountId = id;
    }

    @Override
    public void subscribeAccountIdUpdate(UpdateCallback callback) {
        String msg = String.format(Locale.US, "subscribeAccountIdUpdate(); callback(%s)",
                callback);
        GLog.d(TAG, msg);
        synchronized (mUpdateSubscribers) {
            mUpdateSubscribers.add(callback);
        }

        if (mCurrentAccountId != INVALID_ACCOUNT_ID) {
            callback.onAccountUpdated(mCurrentAccountId);
        }
    }

    @Override
    public void unsubscribeAccountIdUpdate(UpdateCallback callback) {
        String msg = String.format(Locale.US, "unsubscribeAccountIdUpdate(); callback(%s)",
                callback);
        GLog.d(TAG, msg);
        synchronized (mUpdateSubscribers) {
            mUpdateSubscribers.remove(callback);
        }
    }

    @Override
    public void updateAccountId(int id) {
        String msg = String.format(Locale.US, "updateAccountId from (%d) to (%d)",
                mCurrentAccountId, id);
        GLog.d(TAG, msg);

        if (mCurrentAccountId != id) {
            GLog.d(TAG, "mCurrentAccountId != id; set new values");
            mPreviousAccountId = mCurrentAccountId;
            mCurrentAccountId = id;
            notifyCallbacks(id);
        }
    }

    private void notifyCallbacks(int id) {
        GLog.d(TAG, "notifyCallbacks(); id = " + id);
        synchronized (mUpdateSubscribers) {
            for (UpdateCallback callback : mUpdateSubscribers) {
                callback.onAccountUpdated(id);
            }
        }
    }
}
