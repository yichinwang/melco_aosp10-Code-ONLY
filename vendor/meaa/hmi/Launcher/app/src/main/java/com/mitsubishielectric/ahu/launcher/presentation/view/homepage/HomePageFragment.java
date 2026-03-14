/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.homepage;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.DisposableContainer;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.SubscribePagesUpdateInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.exception.WidgetNotSupportSizeException;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.interactor.InsertWidgetInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.interactor.SwapWidgetsInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.WidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.page.HomePagesHolder;
import com.mitsubishielectric.ahu.launcher.presentation.LauncherApp;
import com.mitsubishielectric.ahu.launcher.presentation.di.DependencyProvider;
import com.mitsubishielectric.ahu.launcher.presentation.model.CarInMotionManager;
import com.mitsubishielectric.ahu.launcher.presentation.model.HomePagesManager;
import com.mitsubishielectric.ahu.launcher.presentation.navigation.Navigator;
import com.mitsubishielectric.ahu.launcher.presentation.view.base.CommonDialogFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.choosewidget.ChooseWidgetFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.choosewidget.ISMServiceConnection;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.page.HomePageViewMvc;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.page.HomePageViewMvcFactory;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.widget.WidgetFragmentFactory;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.chooseshortcut.TBMAppsStatusUpdatedListenerWrapper;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

public class HomePageFragment extends BaseHomePageFragment {
    static final int WIDGET_POSITION_UNDEFINED = -1;
    private static final String TAG = HomePageFragment.class.getSimpleName();
    private static final String LOG_TAG = HomePageFragment.class.getSimpleName();
    private static final String KEY_BUNDLE_PAGE_LAYOUT_TYPE = "key_page_layout_type";
    public static final String KEY_BUNDLE_PAGE_INDEX = "key_page_index";

    private MainThreadExecutor mMainThreadExecutor;
    private DisposableContainer mDisposableContainer;
    private final CarInMotionManager.Listener mCarInMotionListener = this::carInMotionUpdateUi;
    private final HomePagesHolder.UpdateCallback mOnPagesUpdatedCallback = this::onPagesUpdated;
    private final AtomicBoolean mIsWidgetsUpdated = new AtomicBoolean(false);
    private final AtomicBoolean mIsWidgetsUpdateOngoing = new AtomicBoolean(false);
    private Page mPage;
    private HomePageViewMvc mHomePageViewMvc;
    private HomePageViewMvc.Listener mHomePageViewMvcListener;
    private InsertWidgetInteractor mInsertWidgetInteractor;
    private SwapWidgetsInteractor mSwapWidgetsInteractor;
    private WidgetFactory mWidgetFactory;
    private WidgetFragmentFactory mWidgetFragmentFactory;
    private PageLayoutType mLayoutType;
    private SubscribePagesUpdateInteractor mSubscribePagesUpdateInteractor;
    private static HomePagesHolder mHomePagesHolder;
    private LauncherServiceProxy mLauncherServiceProxy;
    private TBMAppsStatusUpdatedListenerWrapper mTBMAppsStatusUpdatedListenerWrapper;
    private ISMServiceConnection mISMServiceConnection;
    private WeakReference<View> mDraggedView;

    public static Bundle createBundle(int pageIndex, PageLayoutType layoutType) {
        Bundle bundle = new Bundle();
        bundle.putInt(KEY_BUNDLE_PAGE_INDEX, pageIndex);
        bundle.putString(KEY_BUNDLE_PAGE_LAYOUT_TYPE, layoutType.getName());
        return bundle;
    }

    public static void setHomePagesHolder(HomePagesHolder homePagesHolder) {
        GLog.d(TAG, "setHomePagesHolder(); holder = " + homePagesHolder);
        mHomePagesHolder = homePagesHolder;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mMainThreadExecutor = new MainThreadExecutor();
        initHomePageViewMvcListener();
        initPage();
        DependencyProvider dependencyProvider = ((LauncherApp) getActivity()
                .getApplicationContext()).getDependencyProvider();
        mInsertWidgetInteractor = dependencyProvider.getInsertWidgetInteractorProvider().get();
        mSwapWidgetsInteractor = dependencyProvider.getSwapWidgetsInteractorProvider().get();
        mWidgetFactory = dependencyProvider.getWidgetFactoryProvider().get();
        mWidgetFragmentFactory = dependencyProvider.getWidgetFragmentFactoryProvider().get();
        mLauncherServiceProxy = dependencyProvider.getLauncherServiceProxyProvider().get();
        mSubscribePagesUpdateInteractor = new SubscribePagesUpdateInteractor(mHomePagesHolder);
        mSubscribePagesUpdateInteractor.subscribeUpdate(mOnPagesUpdatedCallback);
    }

    @Override
    public void onPause() {
        super.onPause();
        disableDragDrop();
    }

    private void carInMotionUpdateUi(boolean isCarInMotion) {
        View view = getView();
        if (view != null) {
            view.post(() -> mHomePageViewMvc.updateCarInMotionUi(isCarInMotion));
        }
    }

    private void initHomePageViewMvcListener() {
        mHomePageViewMvcListener = new HomePageViewMvc.Listener() {
            @Override
            public void onEditWidget(@NonNull final Widget widget) {
                GLog.d(TAG, "onEditWidget()");
                ChooseWidgetFragment.OnChooseWidgetTypeListener onChooseWidgetTypeListener
                        = new ChooseWidgetFragment.OnChooseWidgetTypeListener() {
                    @Override
                    public void onChooseWidgetType(WidgetType chosenWidgetType) {
                        GLog.d(TAG, "onChooseWidgetType(); chosenWidgetType = " +
                                chosenWidgetType.getName());
                        mIsWidgetsUpdateOngoing.set(true);
                        GLog.d(TAG, "onChooseWidgetType(); mIsWidgetsUpdateOngoing = " + mIsWidgetsUpdateOngoing.toString());
                        String name = chosenWidgetType.getName();
                        int widgetIndexNew = getPositionFor(name);
                        int widgetIndexOld = widget.getWidgetIndex();
                        if (DefinedWidgetType.ADD_WIDGET.toString().equals(name) ||
                                widgetIndexNew == WIDGET_POSITION_UNDEFINED) {
                            GLog.d(TAG, "change widget");
                            changeWidget(chosenWidgetType, widgetIndexOld, widget);
                        } else {
                            GLog.d(TAG, "swap widget");
                            swapWidgets(widgetIndexNew, widgetIndexOld);
                        }
                    }

                    @Override
                    public void onDismiss(CommonDialogFragment commonDialogFragment) {
                        GLog.d(TAG, "onDismiss: commonDialogFragment");
                        release();
                    }
                };

                Bundle bundle = new Bundle();
                bundle.putString(KEY_BUNDLE_PAGE_INDEX, mPage.getId());
                Supplier<DialogFragment> dialogFragmentSupplier = () -> {
                    ChooseWidgetFragment chooseWidgetFragment = new ChooseWidgetFragment();
                    chooseWidgetFragment.setParams(widget, mLayoutType);
                    chooseWidgetFragment.setOnChooseWidgetTypeListener(onChooseWidgetTypeListener);
                    return chooseWidgetFragment;
                };
                Navigator.getInstance().showDialog(ChooseWidgetFragment.TAG, getFragmentManager(),
                        bundle, dialogFragmentSupplier, HomePageFragment.this);
            }

            private void changeWidget(WidgetType chosenWidgetType, int widgetIndexOld, Widget widget) {
                mHomePageViewMvc.setActiveState(widgetIndexOld, false);
                CompletableFuture<Void> future = mHomePageViewMvc.hideWidget(widgetIndexOld)
                        .thenCompose(aVoid ->
                                updateWidgetContent(widgetIndexOld, chosenWidgetType, widget))
                        .whenComplete((aVoid, throwable) -> {
                            mIsWidgetsUpdated.set(true);
                            mHomePageViewMvc.showWidget(widgetIndexOld);
                            mHomePageViewMvc.setActiveState(widgetIndexOld, true);
                        });
                mDisposableContainer.add(future);
            }

            private void swapWidgets(int from, int to) {
                CompletableFuture<Void> future = CompletableFuture.completedFuture(null);
                future = future.thenAcceptAsync(aVoid -> {
                    try {
                        mSwapWidgetsInteractor.swapWidgets(mPage, from, to);
                    } catch (WidgetNotSupportSizeException e) {
                        GLog.d(TAG, "Widget can't be swapped");
                    }
                }, mMainThreadExecutor).whenComplete((aVoid, throwable) -> {
                    mIsWidgetsUpdated.set(true);
                    mHomePageViewMvc.swapWidgets(from, to);
                });
                mDisposableContainer.add(future);
            }

            private void release() {
                GLog.d(TAG, "release(); mIsWidgetsUpdateOngoing = " + mIsWidgetsUpdateOngoing.toString());
                if(!mIsWidgetsUpdateOngoing.get()) {
                    mIsWidgetsUpdated.set(false);
                }
            }

            @Override
            public void onDragWidget(final int dragPosition, final int dropPosition) {
                CompletableFuture<Void> future = CompletableFuture.completedFuture(null);
                future = future.thenAcceptAsync(aVoid -> {
                    try {
                        mSwapWidgetsInteractor.swapWidgets(mPage, dragPosition, dropPosition);
                    } catch (WidgetNotSupportSizeException e) {
                        GLog.d(TAG, "Widget can't be dragged");
                    }
                }, mMainThreadExecutor).whenComplete((aVoid, throwable) -> {
                    mIsWidgetsUpdated.set(true);
                    mHomePageViewMvc.swapWidgetAfterDrag(dragPosition, dropPosition);
                });
                mDisposableContainer.add(future);
            }

            @Override
            public void onDrag(View dragView) {
                if (mDraggedView != null && dragView == mDraggedView.get()) {
                    return;
                }
                mDraggedView = new WeakReference<>(dragView);
            }
        };
    }

    private int getPositionFor(@NonNull String tag) {
        for (int i = 0; i < mPage.getLayoutType().getWidgetsCount(); ++i) {
            Widget widget = mPage.getWidget(i);
            if (widget == null) {
                continue;
            }

            String saveTag = widget.getType();
            if (tag.equals(saveTag)) {
                return i;
            }
        }
        return WIDGET_POSITION_UNDEFINED;
    }

    private CompletableFuture<Void> updateWidgetContent(int widgetIndex, WidgetType newWidgetType,
                                                        Widget oldWidget) {
        GLog.d(TAG, "updateWidgetContent()");
        Widget newWidget = mWidgetFactory.create(widgetIndex, oldWidget.getWidgetSize(),
                newWidgetType);

        return mInsertWidgetInteractor.insertWidget(mPage, newWidget)
                .thenAcceptAsync(aVoid -> {
                    GLog.d(TAG, "updateWidgetContent(); thenAccept");
                    mHomePageViewMvc.insertWidgetContent(newWidget);
                }, mMainThreadExecutor);
    }

    private void initPage() {
        GLog.d(TAG, "initPage()");
        int pageIndex = getArguments().getInt(KEY_BUNDLE_PAGE_INDEX, 0);
        List<Page> pages = HomePagesManager.getInstance().getPages();
        mPage = pages.get(pageIndex);
        setPageIndex(pageIndex);
    }

    private void onPagesUpdated(List<Page> pages) {
        GLog.d(TAG, "onPagesUpdated(); pages: " + pages.toString());
        if (mIsWidgetsUpdated.get()) {
            GLog.d(TAG, "Page data need to be updated");
            int pageIndex = getPageIndex();
            List<Widget> widgets = pages.get(pageIndex).getWidgets();
            for (Widget widget : widgets) {
                mHomePageViewMvc.updateWidget(widget);
            }
            mPage = pages.get(pageIndex);
            mIsWidgetsUpdateOngoing.set(false);
            mIsWidgetsUpdated.set(false);
        }
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup parent, Bundle savedInstanceState) {
        String layoutTypeName = getArguments().getString(KEY_BUNDLE_PAGE_LAYOUT_TYPE, PageLayoutType.LAYOUT_50x50.getName());
        mLayoutType = PageLayoutType.create(layoutTypeName);
        mHomePageViewMvc = HomePageViewMvcFactory.build(mLayoutType, inflater, parent,
                mWidgetFactory, mWidgetFragmentFactory);
        // userVisibleHint can be set before the fragment's view is created, so we need to update
        // it directly
        mHomePageViewMvc.setUserVisibleHint(getUserVisibleHint());
        GLog.d(TAG, "onCreateView()" );
        return mHomePageViewMvc.getRootView();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        GLog.d(LOG_TAG, "onViewCreated()");
        super.onViewCreated(view, savedInstanceState);

        mHomePageViewMvc.setChildFragmentManager(getChildFragmentManager());
        mHomePageViewMvc.bindPage(mPage);

        mHomePageViewMvc.subscribe(mHomePageViewMvcListener);

        GLog.d(TAG, "onViewCreated(); mCarInMotionListener = " + mCarInMotionListener);
        CarInMotionManager.getInstance().add(mCarInMotionListener);
        mDisposableContainer = new DisposableContainer();
        initializeTBMAppsStatusListener();
        mISMServiceConnection = new ISMServiceConnection(getContext());
        mISMServiceConnection.setScreenStateListener(isVisible -> {
            if (!isVisible) disableDragDrop();
        });
    }

    private void disableDragDrop() {
        if (mDraggedView != null && mDraggedView.get() != null) {
            mDraggedView.get().cancelDragAndDrop();
        }
    }

    private void initializeTBMAppsStatusListener() {
        GLog.d(LOG_TAG, "initializeTBMAppsStatusListener" );
        mTBMAppsStatusUpdatedListenerWrapper = new TBMAppsStatusUpdatedListenerWrapper(mMainThreadExecutor);
        TBMAppsStatusUpdatedListenerWrapper.TBMAppsStatusListener tbmAppsStatusListener = tbmStatus -> {
            GLog.d(LOG_TAG, "tbmAppsStatusListener: newCode = " + tbmStatus);
            mHomePageViewMvc.updateTMBStatusUi(tbmStatus);
        };
        mTBMAppsStatusUpdatedListenerWrapper.setTBMAppsStatusListener(tbmAppsStatusListener);
        int currentTmbStatusCode = mLauncherServiceProxy
                .registerOnTBMAppsStatusUpdatedListener(mTBMAppsStatusUpdatedListenerWrapper);
        tbmAppsStatusListener.onStatusUpdated(currentTmbStatusCode);
    }

    private void destroyTBMAppsStatusListener() {
        GLog.d(LOG_TAG, "destroyTBMAppsStatusListener:");
        mLauncherServiceProxy
                .unregisterOnTBMAppsStatusUpdatedListener(mTBMAppsStatusUpdatedListenerWrapper);
        mTBMAppsStatusUpdatedListenerWrapper.onDestroy();
    }

    @Override
    public void onDestroyView() {
        GLog.d(TAG, "onDestroyView(); context = " + this);

        super.onDestroyView();
        if (mHomePageViewMvc != null) {
            mHomePageViewMvc.setUserVisibleHint(false);
            mHomePageViewMvc.unsubscribe(mHomePageViewMvcListener);
        }
        GLog.d(TAG, "onDestroyView(); mCarInMotionListener = " + mCarInMotionListener);
        CarInMotionManager.getInstance().remove(mCarInMotionListener);
        mDisposableContainer.dispose();
        if (mSubscribePagesUpdateInteractor != null) {
            mSubscribePagesUpdateInteractor.unsubscribeUpdate(mOnPagesUpdatedCallback);
        }
        destroyTBMAppsStatusListener();
        if (mISMServiceConnection != null) {
            mISMServiceConnection.setScreenStateListener(null);
            mISMServiceConnection.destroy();
            mISMServiceConnection = null;
        }
        mDraggedView = null;
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        GLog.d(TAG, "setUserVisibleHint : " + isVisibleToUser);
        if (mHomePageViewMvc != null) {
            mHomePageViewMvc.setUserVisibleHint(isVisibleToUser);
        }
    }

    @Override
    public Bitmap getHomePageContentSnapshot() {
        if (mHomePageViewMvc == null) {
            GLog.d(TAG, "getHomePageContentSnapshot, mHomePageViewMvc is not ready");
            return null;
        }
        return mHomePageViewMvc.getHomePageContentSnapshot();
    }
}