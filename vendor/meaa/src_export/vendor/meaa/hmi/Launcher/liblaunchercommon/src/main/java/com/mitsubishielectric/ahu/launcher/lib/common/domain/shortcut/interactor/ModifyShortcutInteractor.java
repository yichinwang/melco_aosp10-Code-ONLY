/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.interactor;

import android.os.Bundle;
import android.os.SystemClock;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.page.PageMapper;
import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.ShortcutUtil;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.GetPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.InitPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Created by Tymofii Ostafiev (tymofii.ostafiev@globallogic.com)
 */

public class ModifyShortcutInteractor {
    private static final String TAG = ModifyShortcutInteractor.class.getSimpleName();
    private static final long CACHED_PAGES_TIMEOUT = TimeUnit.SECONDS.toMillis(1);
    private final GetPagesInteractor mGetPagesInteractor;
    private final InitPagesInteractor mInitPagesInteractor;
    private final ShortcutUtil mShortcutUtil;
    private final OperationsQueue mOperationsQueue;
    private final PageMapper mPageMapper;
    private final List<Page> mCachedPages = Collections.synchronizedList(new ArrayList<>());
    private long mLastPagesRequestTime = -1;


    public ModifyShortcutInteractor(GetPagesInteractor getPagesInteractor,
                                    InitPagesInteractor initPagesInteractor,
                                    ShortcutUtil shortcutUtil,
                                    OperationsQueue operationsQueue,
                                    PageMapper pageMapper) {
        mGetPagesInteractor = getPagesInteractor;
        mInitPagesInteractor = initPagesInteractor;
        mShortcutUtil = shortcutUtil;
        mOperationsQueue = operationsQueue;
        mPageMapper = pageMapper;
    }

    public CompletableFuture<Void> removeShortcut(int shortcutId) {
        GLog.d(TAG, "removeShortcut(); shortcutId = " + shortcutId);

        return CompletableFuture.runAsync(() -> {
            List<Page> pages = getSavedPages();
            if (mShortcutUtil.removeShortcut(pages, shortcutId)) {
                savePages(pages);
            } else {
                GLog.d(TAG, "removeShortcut(); shortcutId = " + shortcutId + ". Shortcut not found");
            }
        }, mOperationsQueue.getQueueExecutor());
    }

    public void updateShortcutBundle(int id, Bundle bundle) {
        GLog.d(TAG, "updateShortcutBundle(); id = " + id);

        CompletableFuture.runAsync(() -> {
            List<Page> pages = getSavedPages();
            if (mShortcutUtil.updateShortcutBundle(pages, id, bundle)) {
                savePages(pages);
            } else {
                GLog.d(TAG, "updateShortcutBundle(); id = " + id + ". Shortcut not found");
            }
        }, mOperationsQueue.getQueueExecutor()).thenRun(() -> {
            GLog.d(TAG, "updateShortcutBundle(); id = " + id + ". Finished");
        });
    }

    private List<Page> getSavedPages() {
        synchronized (mCachedPages) {
            if (SystemClock.elapsedRealtime() - mLastPagesRequestTime > CACHED_PAGES_TIMEOUT) {
                mCachedPages.clear();
                mCachedPages.addAll(mGetPagesInteractor.getPagesSync());
            }
            mLastPagesRequestTime = SystemClock.elapsedRealtime();
        }
        return mCachedPages;
    }

    private void savePages(List<Page> pages) {
        try {
            String json = mPageMapper.toJson(pages);
            mInitPagesInteractor.initSync(json);
        } catch (JSONException e) {
            GLog.d(TAG, "An error occurred while parsing pages.");
        }
    }
}
