/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.service.page;

import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.IPagesUpdatedListener;
import com.mitsubishielectric.ahu.launcher.lib.common.data.page.PageMapper;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.DisposableContainer;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.PageRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.GetPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.InitPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;

import org.json.JSONException;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class PagesUpdateHandler {
    private static final String TAG = PagesUpdateHandler.class.getSimpleName();
    private final PageRepository mPageRepository;
    private final InitPagesInteractor mInitPagesInteractor;
    private final GetPagesInteractor mGetPagesInteractor;
    private final PageMapper mPageMapper;
    private final MainThreadExecutor mMainThreadExecutor;
    private final DisposableContainer mDisposableContainer;
    private final AtomicBoolean mArePagesInitialized = new AtomicBoolean(false);
    private final RemoteCallbackList<IPagesUpdatedListener> mPagesUpdatedListeners;

    private final PageRepository.UpdateCallback mPageRepositoryUpdateCallback =
            new PageRepository.UpdateCallback() {
                @Override
                public void onPagesUpdated(List<Page> pages) {
                    PagesUpdateHandler.this.onPagesInRepositoryUpdated(pages);
                }

                @Override
                public void onPagesUpdated(String pages) {
                    PagesUpdateHandler.this.onPagesInRepositoryUpdated(pages);
                }
            };

    public PagesUpdateHandler(PageRepository pageRepository,
                              InitPagesInteractor initPagesInteractor,
                              GetPagesInteractor getPagesInteractor,
                              PageMapper pageMapper,
                              MainThreadExecutor mainThreadExecutor) {
        mPageRepository = pageRepository;
        mInitPagesInteractor = initPagesInteractor;
        mGetPagesInteractor = getPagesInteractor;
        mPageMapper = pageMapper;
        mMainThreadExecutor = mainThreadExecutor;
        mPagesUpdatedListeners = new RemoteCallbackList<>();
        GLog.d(TAG, "created RemoteCallbackList=" + mPagesUpdatedListeners);
        mDisposableContainer = new DisposableContainer();
    }

    public void onPagesUpdated(List<Page> pages) {
        GLog.d(TAG, "onPagesUpdated(); list pages = " + pages.toString());
        try {
            String jsonPages = mPageMapper.toJson(pages);
            notifyPagesAreUpdated(jsonPages);
        } catch (JSONException e) {
            GLog.d(TAG, "An error occurred while parsing pages.");
        }
    }

    public void onPagesUpdated(String pages) {
        GLog.d(TAG, "onPagesUpdated(); json pages = " + pages);
        notifyPagesAreUpdated(pages);
    }

    private void notifyPagesAreUpdated(String jsonPages) {
        synchronized (mPagesUpdatedListeners) {
            int count = mPagesUpdatedListeners.beginBroadcast();
            GLog.d(TAG, String.format(Locale.US,
                    "try to notify subscribers (%d) about updated pages", count));
            mArePagesInitialized.set(true);
            for (int i = 0; i < count; i++) {
                IPagesUpdatedListener listener = mPagesUpdatedListeners.getBroadcastItem(i);
                try {
                    listener.onPagesUpdated(jsonPages);
                } catch (RemoteException e) {
                    GLog.d(TAG, "Error occurred while notifying about updated pages");
                }
            }
            mPagesUpdatedListeners.finishBroadcast();
        }
    }

    public void savePages(String jsonPages) {
        GLog.d(TAG, "savePages(); pages = " + jsonPages);
        CompletableFuture<Void> future = mInitPagesInteractor.init(jsonPages)
                .thenAcceptAsync(aVoid -> GLog.d(TAG, "pages have been saved"),
                        mMainThreadExecutor);
        mDisposableContainer.add(future);
    }

    public void registerOnPagesUpdatedListener(IPagesUpdatedListener listener) {
        GLog.d(TAG, "registerOnPagesUpdatedListener(); listener = " + listener);
        synchronized (mPagesUpdatedListeners) {
            mPagesUpdatedListeners.register(listener);
            GLog.d(TAG, "registerOnPagesUpdatedListener RemoteCallbackList=" + mPagesUpdatedListeners
                    + " list size=" + mPagesUpdatedListeners.getRegisteredCallbackCount());
        }
        if (mArePagesInitialized.get()) {
            GLog.d(TAG, "Pages were initialized -> can notify");
            CompletableFuture<Void> future = mGetPagesInteractor.getPages()
                    .thenAccept(this::onPagesUpdated)
                    .thenAcceptAsync(aVoid -> {
                        String msg = String.format(Locale.US,
                                "added listener (%s) was notified about pages", listener);
                        GLog.d(TAG, msg);
                    }, mMainThreadExecutor);
            mDisposableContainer.add(future);
        }
    }

    public void unregisterOnPagesUpdatedListener(IPagesUpdatedListener listener) {
        GLog.d(TAG, "unregisterOnPagesUpdatedListener(); listener = " + listener);
        synchronized (mPagesUpdatedListeners) {
            mPagesUpdatedListeners.unregister(listener);
            GLog.d(TAG, "unregisterOnPagesUpdatedListener RemoteCallbackList=" + mPagesUpdatedListeners
                    + "list size=" + mPagesUpdatedListeners.getRegisteredCallbackCount());
        }
    }

    public void startListeningPageRepositoryUpdates() {
        GLog.d(TAG, "subscribeOnPagesInRepositoryUpdated()");
        mPageRepository.subscribeUpdate(mPageRepositoryUpdateCallback);
        GLog.d(TAG, "subscribeOnPagesInRepositoryUpdated() finished");
    }

    public void stopListeningPageRepositoryUpdates() {
        GLog.d(TAG, "unsubscribeOnPagesInRepositoryUpdated()");
        mPageRepository.unsubscribeUpdate(mPageRepositoryUpdateCallback);
        mArePagesInitialized.set(false);
        GLog.d(TAG, "unsubscribeOnPagesInRepositoryUpdated() finished");
    }

    private void onPagesInRepositoryUpdated(List<Page> pages) {
        GLog.d(TAG, "onPagesInRepositoryUpdated(); pages: " + pages.toString());
        mMainThreadExecutor.execute(() -> onPagesUpdated(pages));
    }

    private void onPagesInRepositoryUpdated(String pages) {
        GLog.d(TAG, "onPagesInRepositoryUpdated(); Json pages: " + pages);
        mMainThreadExecutor.execute(() -> onPagesUpdated(pages));
    }
}
