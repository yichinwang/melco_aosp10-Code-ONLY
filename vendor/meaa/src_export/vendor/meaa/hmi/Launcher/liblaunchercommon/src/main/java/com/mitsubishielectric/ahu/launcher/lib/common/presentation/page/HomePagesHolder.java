/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.page;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.page.PageMapper;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.OnAccountInitializedListenerWrapper;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class HomePagesHolder {

    private static final String TAG = HomePagesHolder.class.getSimpleName();

    private final OnAccountInitializedListenerWrapper mOnAccountInitializedListener;
    private final PagesUpdatedListenerWrapper mPagesUpdatedListener;
    private final LauncherServiceProxy mLauncherServiceProxy;
    private final PageMapper mPageMapper;
    private final PagesUpdatedListenerWrapper.PagesUpdatedListener mListener =
            HomePagesHolder.this::onPagesUpdated;
    private final Set<UpdateCallback> mUpdateSubscribers =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private final Set<PagesInitializationCallback> mPagesInitializationSubscribers =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private final AtomicBoolean mArePagesInitialized = new AtomicBoolean(false);

    private List<Page> mPages;

    private final OnAccountInitializedListenerWrapper.OnAccountInitializedListener mAccountListener =
            new OnAccountInitializedListenerWrapper.OnAccountInitializedListener() {
                @Override
                public void onAccountInitialized(boolean isInitialized) {
                    GLog.i(TAG, String
                            .format(Locale.US, "onAccountInitialized(%b)", isInitialized));
                    //Do nothing
                }

                @Override
                public void onAccountChanged() {
                    GLog.i(TAG, "onAccountChanged();");
                    mArePagesInitialized.set(false);
                    notifyInitialized(false);
                }
            };

    public HomePagesHolder(LauncherServiceProxy launcherServiceProxy,
                           OnAccountInitializedListenerWrapper onAccountInitializedListener,
                           PagesUpdatedListenerWrapper pagesUpdatedListener,
                           PageMapper pageMapper) {
        GLog.d(TAG, "HomePagesHolder()");
        mLauncherServiceProxy = launcherServiceProxy;
        mOnAccountInitializedListener = onAccountInitializedListener;
        mPagesUpdatedListener = pagesUpdatedListener;
        mPageMapper = pageMapper;
        mPages = Collections.synchronizedList(new ArrayList<>());
    }

    public void registerListeners() {
        GLog.d(TAG, "registerListeners()");
        mOnAccountInitializedListener.setListener(mAccountListener);
        mLauncherServiceProxy.registerOnAccountInitializedListener(mOnAccountInitializedListener);
        mPagesUpdatedListener.setListener(mListener);
        mLauncherServiceProxy.registerOnPagesUpdatedListener(mPagesUpdatedListener);
    }

    public List<Page> getPages() {
        GLog.d(TAG, "getPages(); mPages: " + mPages.toString());
        synchronized (mPages) {
            return mPages;
        }
    }

    public void savePages(List<Page> pages) {
        GLog.d(TAG, "savePages(); pages to save: " + pages);
        synchronized (mPages) {
            mPages = pages;
        }
        try {
            String jsonPages = mPageMapper.toJson(pages);
            GLog.d(TAG, "try to parse pages");
            mLauncherServiceProxy.savePages(jsonPages);
        } catch (JSONException e) {
            GLog.d(TAG, "An error occurred while parsing pages.");
            e.printStackTrace();
        }
    }

    public void subscribeUpdate(UpdateCallback callback) {
        GLog.d(TAG, "subscribeUpdate(); callback = " + callback);
        synchronized (mUpdateSubscribers) {
            mUpdateSubscribers.add(callback);
        }

        synchronized (mPages) {
            if (!mPages.isEmpty()) {
                GLog.d(TAG, "Pages not empty; notify callback");
                callback.onPagesUpdated(mPages);
            }
        }
    }

    public void unsubscribeUpdate(UpdateCallback callback) {
        GLog.d(TAG, "unsubscribeUpdate(); callback = " + callback);
        synchronized (mUpdateSubscribers) {
            mUpdateSubscribers.remove(callback);
        }
    }

    public void subscribeInitialization(PagesInitializationCallback callback) {
        GLog.d(TAG, "subscribeInitialization(); callback = " + callback);
        synchronized (mPagesInitializationSubscribers) {
            mPagesInitializationSubscribers.add(callback);
            GLog.d(TAG, "notify callback; mArePagesInitialized = " + mArePagesInitialized.get());
            callback.notifyPagesAreInitialized(mArePagesInitialized.get());
        }
    }

    public void unsubscribeInitialization(PagesInitializationCallback callback) {
        GLog.d(TAG, "unsubscribeInitialization(); callback = " + callback);
        synchronized (mPagesInitializationSubscribers) {
            mPagesInitializationSubscribers.remove(callback);
        }
    }

    public void destroy() {
        GLog.d(TAG, "destroy()");
        mOnAccountInitializedListener.destroy();
        mPagesUpdatedListener.destroy();
        mLauncherServiceProxy.unregisterOnAccountInitializedListener(mOnAccountInitializedListener);
        mLauncherServiceProxy.unregisterOnPagesUpdatedListener(mPagesUpdatedListener);
        mArePagesInitialized.set(false);
    }

    private void onPagesUpdated(String jsonPages) {
        GLog.d(TAG, "onPagesUpdated(); jsonPages: " + jsonPages);
        try {
            List<Page> pages = mPageMapper.fromJson(jsonPages);
            GLog.d(TAG, "try parse pages");
            if (!pages.isEmpty()) {
                GLog.d(TAG, "Pages not empty -> can be notified");
                mPages = pages;
                notifyUpdated(mPages);
                mArePagesInitialized.set(true);
                notifyInitialized(true);
            }
        } catch (JSONException e) {
            GLog.d(TAG, "An error occurred while parsing pages.");
        }
    }

    private void notifyUpdated(List<Page> pages) {
        GLog.d(TAG, "notify pages were updated(); pages size = " + pages.size());
        synchronized (mUpdateSubscribers) {
            mUpdateSubscribers.forEach(callback -> callback.onPagesUpdated(pages));
        }
    }

    private void notifyInitialized(boolean areInitialized) {
        GLog.d(TAG, "notify pages were initialized(); areInitialized = " + areInitialized);
        synchronized (mPagesInitializationSubscribers) {
            mPagesInitializationSubscribers.forEach(callback -> callback
                    .notifyPagesAreInitialized(areInitialized));
        }
    }

    public interface UpdateCallback {
        void onPagesUpdated(List<Page> pages);
    }

    public interface PagesInitializationCallback {
        void notifyPagesAreInitialized(boolean areInitialized);
    }
}
