/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.account;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.account.interactor.GetAccountDataInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.InitPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.PageRestorer;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.RestorablePage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by stepan.tarasenko@globallogic.com on 25.09.20.
 */
public class KeepCurrentDataResolver {
    private static final String TAG = KeepCurrentDataResolver.class.getSimpleName();
    private final List<Page> mPrevUserPages;
    private final List<Page> mCurrentUserPages;
    private final PageRestorer mPageRestorer;
    private final GetAccountDataInteractor mGetAccountDataInteractor;
    private final InitPagesInteractor mInitPagesInteractor;
    private final MainThreadExecutor mMainThreadExecutor;

    /**
     * To know whether account was changed via creating new one
     */
    private boolean mIsAccountChanged = false;
    /**
     * To know whether account was changed via deletion
     */
    private boolean mIsAccountChangedViaDeletion = false;

    public KeepCurrentDataResolver(PageRestorer pageRestorer,
                                   GetAccountDataInteractor getAccountDataInteractor,
                                   InitPagesInteractor initPagesInteractor,
                                   MainThreadExecutor mainThreadExecutor) {
        GLog.d(TAG, "KeepCurrentDataResolver()");
        mPageRestorer = pageRestorer;
        mGetAccountDataInteractor = getAccountDataInteractor;
        mInitPagesInteractor = initPagesInteractor;
        mMainThreadExecutor = mainThreadExecutor;
        mPrevUserPages = new ArrayList<>();
        mCurrentUserPages = new ArrayList<>();
    }

    public void onAccountChanged(int id) {
        GLog.d(TAG, "onAccountChanged(); from id = " + id);
        mIsAccountChanged = true;
        mGetAccountDataInteractor.getPagesForAccount(id)
                .thenAcceptAsync(mPrevUserPages::addAll, mMainThreadExecutor);
    }

    public void onAccountChangedViaDeletion() {
        GLog.d(TAG, "onAccountChangedViaDeletion()");
        mIsAccountChangedViaDeletion = true;
    }

    public CompletableFuture<List<Page>> onAccountDataLoaded(List<Page> pages) {
        GLog.d(TAG, "onAccountDataLoaded(); pages = " + pages);
        mCurrentUserPages.addAll(pages);
        return handlePages(pages)
                .thenAcceptAsync(aVoid -> {
                    GLog.d(TAG, "onAccountDataLoaded(); thenAccept");
                    mIsAccountChangedViaDeletion = false;
                }, mMainThreadExecutor)
                .thenCompose(aVoid -> CompletableFuture.completedFuture(pages));
    }

    /**
     * After switching to a new account with keeping the current settings,
     * process added widgets and shortcuts to prevent having the same
     * SystemWidget ids and Shortcut ids through different users
     */
    private CompletableFuture<Void> handlePages(List<Page> pages) {
        GLog.d(TAG, "handlePages(); mIsAccountChanged = " + mIsAccountChanged +
                " mIsAccountChangedViaDeletion = " + mIsAccountChangedViaDeletion);
        CompletableFuture<Void> future = CompletableFuture.completedFuture(null);
        if (mIsAccountChanged && !mIsAccountChangedViaDeletion && shouldWidgetsBeRestored()) {
            mIsAccountChanged = false;
            for (int i = 0; i < pages.size(); i++) {
                RestorablePage restorablePage = mPageRestorer.saveState(i, pages.get(i));
                Page pageToRecover = mPageRestorer.restore(restorablePage);
                pages.set(i, pageToRecover);
            }
            future = future.thenCompose(aVoid -> mInitPagesInteractor.init(pages));
        }
        mPrevUserPages.clear();
        mCurrentUserPages.clear();
        return future;
    }

    /**
     * @return Returns true if user was created via KEEP CURRENT button
     * Personal account obviously copies user JSON data, so if
     * user was created using keep current settings, this method will return true
     */
    private boolean shouldWidgetsBeRestored() {

        boolean shouldWidgetsBeRestored = mPrevUserPages.equals(mCurrentUserPages);
        GLog.d(TAG, "shouldWidgetsBeRestored() " + shouldWidgetsBeRestored);
        return shouldWidgetsBeRestored;
    }
}
