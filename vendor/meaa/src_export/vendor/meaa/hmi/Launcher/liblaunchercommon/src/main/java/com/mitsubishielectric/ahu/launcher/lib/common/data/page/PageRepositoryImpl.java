/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.data.page;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.AccountManager;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.interactor.GetAccountDataInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.interactor.SaveAccountDataInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.interactor.SubscribeAccountUpdateInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.PageRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 08.04.20
 */
public class PageRepositoryImpl implements PageRepository {
    private static final String TAG = PageRepositoryImpl.class.getSimpleName();
    private final GetAccountDataInteractor mGetAccountDataInteractor;
    private final SaveAccountDataInteractor mSaveAccountDataInteractor;
    private final SubscribeAccountUpdateInteractor mSubscribeAccountUpdateInteractor;
    private final AccountManager.UpdateCallback mAccountUpdateCallback =
            PageRepositoryImpl.this::onAccountUpdated;
    private final Set<UpdateCallback> mUpdateSubscribers =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private int mAccountId;

    public PageRepositoryImpl(GetAccountDataInteractor getAccountDataInteractor,
                              SaveAccountDataInteractor saveAccountDataInteractor,
                              AccountManager accountManager) {
        mGetAccountDataInteractor = getAccountDataInteractor;
        mSaveAccountDataInteractor = saveAccountDataInteractor;

        mSubscribeAccountUpdateInteractor = new SubscribeAccountUpdateInteractor(accountManager);
        mSubscribeAccountUpdateInteractor.subscribeUpdate(mAccountUpdateCallback);
    }

    @Override
    public void subscribeUpdate(UpdateCallback callback) {
        GLog.d(TAG, "subscribeUpdate()");
        synchronized (mUpdateSubscribers) {
            mUpdateSubscribers.add(callback);
        }
    }

    @Override
    public void unsubscribeUpdate(UpdateCallback callback) {
        GLog.d(TAG, "unsubscribeUpdate()");
        synchronized (mUpdateSubscribers) {
            mUpdateSubscribers.remove(callback);
        }
    }

    @Override
    public void unsubscribeAccountUpdate() {
        mSubscribeAccountUpdateInteractor.unsubscribeUpdate(mAccountUpdateCallback);
    }

    @Override
    public List<Page> getPages() {
        GLog.d(TAG, "getPages() for id = " + mAccountId);
        return mGetAccountDataInteractor.getListPagesForAccount(mAccountId);
    }

    @Override
    public void savePages(List<Page> pages) {
        GLog.d(TAG, "saveListOfPages()");
        if (mSaveAccountDataInteractor.savePagesForAccount(mAccountId, pages)) {
            notifyUpdated(pages);
        }
    }

    @Override
    public void savePages(String pages) {
        GLog.d(TAG, "saveStringOfPages()");
        if (mSaveAccountDataInteractor.savePagesForAccount(mAccountId, pages)) {
            notifyUpdated(pages);
        }
    }

    private void notifyUpdated(List<Page> pages) {
        GLog.d(TAG, "notify pages were updated() " + mUpdateSubscribers.size());
        synchronized (mUpdateSubscribers) {
            mUpdateSubscribers.forEach(callback -> callback.onPagesUpdated(pages));
        }
    }

    private void notifyUpdated(String pages) {
        GLog.d(TAG, "notify pages were updated() " + mUpdateSubscribers.size());
        synchronized (mUpdateSubscribers) {
            mUpdateSubscribers.forEach(callback -> callback.onPagesUpdated(pages));
        }
    }

    private void onAccountUpdated(int id) {
        GLog.d(TAG, "onAccountUpdated(); id = " + id);
        mAccountId = id;
    }
}