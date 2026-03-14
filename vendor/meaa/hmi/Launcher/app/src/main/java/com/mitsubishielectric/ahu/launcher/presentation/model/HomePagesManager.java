/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.model;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import androidx.viewpager.widget.ViewPager;
import android.view.View;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.SubscribePagesUpdateInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.page.HomePagesHolder;
import com.mitsubishielectric.ahu.launcher.presentation.view.base.HomePagesChangeListener;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.BaseHomePageFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.pageslist.HomePageAdapter;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common.ShortcutUpdatesListenerWrapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static com.mitsubishielectric.ahu.hmi.support.homeapp.HomeSupport.URI_QUERY_VISIBLE_WIDGETS;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

public final class HomePagesManager implements HomePagesChangeListener {

    private static final String TAG = HomePagesManager.class.getSimpleName();

    public final static int MIN_PAGES = 1;
    public final static int MAXIMUM_PAGES = 5;

    private final List<OnPageCountChangeListener> mOnPageCountChangeListeners = new ArrayList<>();
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private Context mContext;
    private ViewPager mHomeViewPager;
    private List<Page> mPages = new ArrayList<>();
    private HomePagesChangeListener mHomePagesChangeListener;
    private SubscribePagesUpdateInteractor mSubscribePagesUpdateInteractor;
    private final HomePagesHolder.UpdateCallback mOnPagesUpdatedCallback = this::onPagesUpdated;
    private RectF mHomePageContentMargin;
    private Handler mBackgroundHandler;
    private final Object mLock = new Object();
    private final Runnable mNotifyPageUpdatedRunnable = () ->
            mContext.getContentResolver().notifyChange(URI_QUERY_VISIBLE_WIDGETS, null);

    private final ViewPager.OnPageChangeListener mOnPageChangeListener = new ViewPager.OnPageChangeListener() {
        @Override
        public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
        }

        @Override
        public void onPageSelected(int position) {
            String logString = String.format(Locale.US, "onPageSelected(%s)", position);
            GLog.d(TAG, logString);

            notifyVisibleWidgetsUpdated();
        }

        @Override
        public void onPageScrollStateChanged(int state) {
        }
    };

    private HomePagesManager() {
        initBackgroundHandler();
    }

    public void initBackgroundHandler() {
        GLog.d(TAG, "initBackgroundHandler()");

        HandlerThread backgroundHandlerThread = new HandlerThread("HandlerThread");
        backgroundHandlerThread.start();
        mBackgroundHandler = new Handler(backgroundHandlerThread.getLooper());
    }

    public static HomePagesManager getInstance() {
        return HomePagesManager.InstanceHolder.sInstance;
    }

    private synchronized void onPagesUpdated(List<Page> pages) {
        GLog.d(TAG, "onPagesUpdated(); pages: " + pages.toString());
        mPages = pages;
        GLog.d(TAG, "onPagesUpdated(); -> mPages.size: " + mPages.size());

        notifyVisibleWidgetsUpdated();
    }

    public void init(Context context, LauncherServiceProxy launcherServiceProxy,
                     ShortcutUpdatesListenerWrapper shortcutUpdatesListener,
                     HomePagesHolder homePagesHolder) {
        GLog.d(TAG, "init()");
        mContext = context.getApplicationContext();
        mSubscribePagesUpdateInteractor = new SubscribePagesUpdateInteractor(homePagesHolder);

        Resources resources = mContext.getResources();
        mHomePageContentMargin = new RectF(
                resources.getDimension(R.dimen.home_page_margin_start),
                resources.getDimension(R.dimen.home_page_margin_top),
                resources.getDimension(R.dimen.home_page_margin_end),
                resources.getDimension(R.dimen.home_page_margin_bottom)
        );

        shortcutUpdatesListener.setListener(
                new ShortcutUpdatesListenerWrapper.ShortcutUpdatesListener() {
                    @Override
                    public void onShortcutRemoved(int id) {
                        GLog.d(TAG, "onShortcutRemoved(); id = " + id);
                        mSubscribePagesUpdateInteractor
                                .subscribeUpdate(mOnPagesUpdatedCallback);
                    }
                });
        launcherServiceProxy.registerOnShortcutUpdatesListener(shortcutUpdatesListener);
    }

    public synchronized int getCountPages() {
        int result = mPages == null ? 0 : mPages.size();

        GLog.d(TAG, "getCountPages() => " + result);

        return result;
    }

    public synchronized List<Page> getPages() {
        GLog.d(TAG, "getPages() => " + mPages);

        return mPages;
    }

    private void notifyListeners() {
        GLog.d(TAG, "notifyListeners()");

        mHandler.post(() -> mOnPageCountChangeListeners
                .forEach(OnPageCountChangeListener::onPageCountChanged));
    }

    public void subscribePagesUpdate() {
        GLog.d(TAG, "subscribePagesUpdate");
        mSubscribePagesUpdateInteractor.subscribeUpdate(mOnPagesUpdatedCallback);
    }

    public void unsubscribePagesUpdate() {
        GLog.d(TAG, "unsubscribePagesUpdate");
        if (mSubscribePagesUpdateInteractor != null) {
            mSubscribePagesUpdateInteractor.unsubscribeUpdate(mOnPagesUpdatedCallback);
        }
    }

    public void subscribeHomeViewPager(ViewPager homeViewPager) {
        GLog.d(TAG, "subscribeHomeViewPager()");
        mHomeViewPager = homeViewPager;
        mHomeViewPager.removeOnPageChangeListener(mOnPageChangeListener);
        mHomeViewPager.addOnPageChangeListener(mOnPageChangeListener);
    }

    private void notifyVisibleWidgetsUpdated() {
        GLog.d(TAG, "notifyVisibleWidgetsUpdated()");

        mBackgroundHandler.post(mNotifyPageUpdatedRunnable);
    }

    public void unsubscribeHomeViewPager() {
        GLog.d(TAG, "unsubscribeHomeViewPager()");
        synchronized (mLock) {
            if (mHomeViewPager != null) {
                mHomeViewPager = null;
            }
        }
    }

    List<String> getVisibleWidgets() {
        List<String> result = new ArrayList<>();
        synchronized (mLock) {
            if (mPages != null && mHomeViewPager != null) {
                int visiblePageIndex = getCurrentPageIndex();
                if (visiblePageIndex < mPages.size()) {
                    Page page = mPages.get(visiblePageIndex);
                    for (int i = 0; i < page.getLayoutType().getWidgetsCount(); i++) {
                        result.add(page.getWidget(i).getType());
                    }
                }
            }
        }

        GLog.d(TAG, "getVisibleWidgets() => " + result);
        return result;
    }

    public Optional<Bitmap> getHomePageContentSnapshot(int position) {
        GLog.d(TAG, "getHomePageContentSnapshot(" + position + ")");

        if (mHomeViewPager != null && mHomeViewPager.getAdapter() != null) {
            HomePageAdapter adapter = (HomePageAdapter) mHomeViewPager.getAdapter();
            BaseHomePageFragment fragment = adapter.getItem(position);
            return Optional.ofNullable(fragment.getHomePageContentSnapshot());
        }

        return Optional.empty();
    }

    public Rect getHomePageContentRect(int position) {
        int pageCountOffset;
        if (mHomeViewPager.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
            position *= -1;
            pageCountOffset = position + getCurrentPageIndex();
            pageCountOffset--;
        } else {
            pageCountOffset = position - getCurrentPageIndex();
        }

        Rect result = new Rect();
        if (mHomeViewPager != null) {
            int[] locationOnScreen = new int[2];
            mHomeViewPager.getGlobalVisibleRect(result);
            mHomeViewPager.getLocationOnScreen(locationOnScreen);
            result.offsetTo(locationOnScreen[0], locationOnScreen[1]);

            result.left += mHomePageContentMargin.left;
            result.top += mHomePageContentMargin.top;
            result.right -= mHomePageContentMargin.right;
            result.bottom -= mHomePageContentMargin.bottom;

            int xOffset = pageCountOffset * result.width();
            result.offset(xOffset, 0);
        }

        String logString = String.format(Locale.US, "getHomePageContentRect(%d) => %s",
                position, result);
        GLog.d(TAG, logString);
        return result;
    }

    public void setHomeFragmentChangeListener(HomePagesChangeListener homePagesChangeListener) {
        GLog.d(TAG, "setHomeFragmentChangeListener()");

        mHomePagesChangeListener = homePagesChangeListener;
    }

    @Override
    public void onRemovePages(List<Integer> pageIndexes) {
        GLog.d(TAG, "onRemovePages(): " + pageIndexes);

        if (mHomePagesChangeListener != null) {
            mHomePagesChangeListener.onRemovePages(pageIndexes);
        } else {
            GLog.d(TAG, "HomePagesChangeListener isn't set");
        }
    }

    @Override
    public void onRemovePageCurrent() {
        GLog.d(TAG, "onRemovePageCurrent()");
        if (mHomePagesChangeListener != null) {
            mHomePagesChangeListener.onRemovePageCurrent();
        } else {
            GLog.d(TAG, "HomePagesChangeListener isn't set");
        }
    }

    @Override
    public void onAddPage(PageLayoutType layoutType) {
        String logString = String.format(Locale.US, "onAddPage(%s)", layoutType);
        GLog.d(TAG, logString);

        if (mHomePagesChangeListener != null) {
            mHomePagesChangeListener.onAddPage(layoutType);
        } else {
            GLog.d(TAG, "HomePagesChangeListener isn't set");
        }
    }

    @Override
    public void onReorderPages(List<Integer> newIndexes) {
        String logString = String.format(Locale.US, "onReorderPages(%s)", newIndexes);
        GLog.d(TAG, logString);

        if (mHomePagesChangeListener != null) {
            mHomePagesChangeListener.onReorderPages(newIndexes);
        } else {
            GLog.d(TAG, "HomePagesChangeListener isn't set");
        }
    }

    @Override
    public void onUndoRemovePageCurrent() {
        GLog.d(TAG, "onUndoRemovePageCurrent()");

        if (mHomePagesChangeListener != null) {
            mHomePagesChangeListener.onUndoRemovePageCurrent();
        } else {
            GLog.d(TAG, "HomePagesChangeListener isn't set");
        }
    }

    public void onPageCountChanged() {
        GLog.d(TAG, "onPageCountChanged()");
        notifyListeners();
    }

    public boolean canPageBeAdded() {
        boolean result = getCountPages() < HomePagesManager.MAXIMUM_PAGES;
        GLog.d(TAG, "canPageBeAdded() => " + result);
        return result;
    }

    public boolean canPageBeRemoved() {
        boolean result = getCountPages() > HomePagesManager.MIN_PAGES;
        GLog.d(TAG, "canPageBeRemoved() => " + result);
        return result;
    }

    public boolean canPageBeRearranged() {
        boolean result = getCountPages() > HomePagesManager.MIN_PAGES;
        GLog.d(TAG, "canPageBeRearranged() => " + result);
        return result;
    }

    public void addOnPageCountChangeListener(OnPageCountChangeListener onPageCountChangeListener) {
        String logString = String.format(Locale.US, "addOnPageCountChangeListener(%s)", onPageCountChangeListener);
        GLog.d(TAG, logString);

        if (!mOnPageCountChangeListeners.contains(onPageCountChangeListener)) {
            mOnPageCountChangeListeners.add(onPageCountChangeListener);
        }
    }

    public void removeOnPageCountChangeListener(OnPageCountChangeListener onPageCountChangeListener) {
        String logString = String.format(Locale.US, "removeOnPageCountChangeListener(%s)", onPageCountChangeListener);
        GLog.d(TAG, logString);

        mOnPageCountChangeListeners.remove(onPageCountChangeListener);
    }

    public int getCurrentPageIndex() {
        int result = mHomeViewPager.getCurrentItem();
        GLog.d(TAG, "getCurrentPageIndex() => " + result);
        return result;
    }

    public interface OnPageCountChangeListener {
        void onPageCountChanged();
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final HomePagesManager sInstance = new HomePagesManager();
    }
}
