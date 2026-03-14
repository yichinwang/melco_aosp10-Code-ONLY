/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.homepage.page;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.graphics.Bitmap;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.presentation.view.addwidget.FragmentAddWidget;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.mvc.BaseObservableViewMvc;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.widget.WidgetCommon;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.animation.WidgetAnimationFacade;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.widget.WidgetFragmentFactory;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.widget.WidgetViewMvc;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.widget.WidgetViewMvcFactory;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static com.mitsubishielectric.ahu.launcher.presentation.view.homepage.widget.WidgetViewMvc.WIDGET_POSITION_UNDEFINED;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 11.09.19.
 */
abstract class HomePageViewMvcBase extends BaseObservableViewMvc<HomePageViewMvc.Listener> implements HomePageViewMvc {
    private final String mTag = getClass().getSimpleName();
    private final WidgetFactory mWidgetFactory;
    private final WidgetFragmentFactory mWidgetFragmentFactory;
    private final WidgetAnimationFacade mWidgetAnimationFacade;
    private WidgetViewMvc[] mWidgetViewMvcArray;
    private WidgetViewMvc.Listener mWidgetViewMvcListener;
    private FragmentManager mChildFragmentManager;
    private boolean mIsVisibleToUser;
    protected abstract PageLayoutType getLayoutType();

    protected abstract View[] getViews();


    HomePageViewMvcBase(@NonNull final LayoutInflater inflater, @Nullable ViewGroup parent,
                        WidgetFactory widgetFactory, WidgetFragmentFactory widgetFragmentFactory,
                        int layoutResId) {
        setRootView(inflater.inflate(layoutResId, parent, false));
        mWidgetFragmentFactory = widgetFragmentFactory;
        mWidgetAnimationFacade = new WidgetAnimationFacade();
        mWidgetFactory = widgetFactory;
        initWidgetViews();
        initWidgetViewMvcListener();
    }

    private void initWidgetViews() {
        PageLayoutType layoutType = getLayoutType();
        int widgetsCount = layoutType.getWidgetsCount();
        List<WidgetSize> sizes = layoutType.getWidgetSizes();
        mWidgetViewMvcArray = new WidgetViewMvc[widgetsCount];
        for (int widgetIndex = 0; widgetIndex < widgetsCount; widgetIndex++) {
            Widget emptyWidget = mWidgetFactory.createEmptyWidget(widgetIndex, sizes.get(widgetIndex));
            mWidgetViewMvcArray[widgetIndex] = WidgetViewMvcFactory.build(emptyWidget);
        }
    }

    private void initWidgetViewMvcListener() {
        mWidgetViewMvcListener = new WidgetViewMvc.Listener() {
            @Override
            public void onEditButtonClick(@NonNull final Widget widget) {
                GLog.d(mTag, "onEditButtonClick(); widget = " + widget
                        + "; mIsVisibleToUser: " + mIsVisibleToUser);
                if (mIsVisibleToUser) {
                    for (Listener listener : getListeners()) {
                        listener.onEditWidget(widget);
                    }
                }
            }

            @Override
            public void onDragEnter(@NonNull final View dragView, @NonNull final View dropView) {
                String widgetContentTag =
                        getContext().getResources().getString(R.string.widget_content_tag);

                int dragViewId = dragView.findViewWithTag(widgetContentTag).getId();
                int dropViewId = dropView.findViewWithTag(widgetContentTag).getId();
                Fragment dragFragment = mChildFragmentManager.findFragmentById(dragViewId);
                Fragment dropFragment = mChildFragmentManager.findFragmentById(dropViewId);
                int dragPosition = getPositionFor(dragFragment);
                int dropPosition = getPositionFor(dropFragment);

                GLog.d(mTag, "onDragEnter(); dragPosition = " + dragPosition
                        + "; dropPosition = " + dropPosition);

                if ((dragFragment instanceof FragmentAddWidget) &&
                        (dropFragment instanceof FragmentAddWidget)) {
                    return;
                }

                for (Listener listener : getListeners()) {
                    listener.onDragWidget(dragPosition, dropPosition);
                }
            }

            @Override
            public void onDrag(View dragView) {
                for (Listener listener : getListeners()) {
                    listener.onDrag(dragView);
                }
            }
        };
    }

    private int getPositionFor(Fragment otherFragment) {
        for (int pos = 0; pos < mWidgetViewMvcArray.length; pos++) {
            Fragment fragment = mWidgetViewMvcArray[pos].getFragment();
            if (fragment == null) {
                continue;
            }
            if (fragment.equals(otherFragment)) {
                return pos;
            }
        }
        return WIDGET_POSITION_UNDEFINED;
    }

    @Override
    public void bindPage(@NonNull final Page page) {
        GLog.d(mTag, "bindPage(); page = " + page.toString());
        populateWidgetContents(page);
        populateWidgetViews();
        for (WidgetViewMvc widgetViewMvc : mWidgetViewMvcArray) {
            widgetViewMvc.subscribe(mWidgetViewMvcListener);
        }
    }

    private void populateWidgetContents(Page page) {
        int widgetsCount = page.getLayoutType().getWidgetsCount();
        for (int i = 0; i < widgetsCount; i++) {
            insertWidgetContent(page.getWidget(i));
        }
    }

    @Override
    public void insertWidgetContent(@NonNull final Widget widget) {
        GLog.d(mTag, "insertWidgetContent(); widget = " + widget);
        int widgetIndex = widget.getWidgetIndex();

        // TODO: 5/27/20 Move Fragment interactions to WidgetViewMvc layer
        Fragment fragment = mWidgetFragmentFactory.getFragment(getContext(), widget);
        mWidgetViewMvcArray[widgetIndex].setWidget(widget);
        mWidgetViewMvcArray[widgetIndex].setFragment(getContext(), fragment);

        Bundle fragmentBundle = fragment.getArguments() == null ? new Bundle() : fragment.getArguments();
        fragmentBundle.putString(WidgetCommon.KEY_EXTRA_WIDGET_ID, widget.getId());
        fragmentBundle.putString(WidgetCommon.KEY_EXTRA_WIDGET_SIZE, widget.getWidgetSize().name());
        fragment.setArguments(fragmentBundle);

        FragmentTransaction transaction = mChildFragmentManager.beginTransaction();
        int fragmentContainerResId = mWidgetViewMvcArray[widgetIndex].getWidgetContentViewId();

        transaction.replace(fragmentContainerResId, fragment, null);
        transaction.runOnCommit(() -> fragment.setUserVisibleHint(mIsVisibleToUser));
        transaction.commitAllowingStateLoss();
    }

    @Override
    public void swapWidgets(final int indexLeft, final int indexRight) {
        GLog.d(mTag, "swapWidgets(); indexLeft = " + indexLeft
                + "; indexRight = " + indexRight);
        View leftView = mWidgetViewMvcArray[indexLeft].getRootView();
        View rightView = mWidgetViewMvcArray[indexRight].getRootView();
        mWidgetAnimationFacade.swap(leftView, rightView);

        swapWidgetViews(indexLeft, indexRight);
    }

    @Override
    public void swapWidgetAfterDrag(int indexLeft, int indexRight) {
        GLog.d(mTag, "swapWidgetAfterDrag(); indexLeft = " + indexLeft
                + "; indexRight = " + indexRight);
        View leftView = mWidgetViewMvcArray[indexLeft].getRootView();
        View rightView = mWidgetViewMvcArray[indexRight].getRootView();

        mWidgetAnimationFacade.push(leftView, rightView);
        swapWidgetViews(indexLeft, indexRight);
    }

    private void swapWidgetViews(final int indexLeft, final int indexRight) {
        WidgetViewMvc leftWidgetViewMvc = mWidgetViewMvcArray[indexLeft];
        WidgetViewMvc rightWidgetViewMvc = mWidgetViewMvcArray[indexRight];

        mWidgetViewMvcArray[indexLeft] = rightWidgetViewMvc;
        mWidgetViewMvcArray[indexRight] = leftWidgetViewMvc;

        List<WidgetSize> sizeList = getLayoutType().getWidgetSizes();
        mWidgetViewMvcArray[indexLeft].setWidgetSize(sizeList.get(indexLeft));
        mWidgetViewMvcArray[indexRight].setWidgetSize(sizeList.get(indexRight));
    }

    @Override
    public CompletableFuture<Void> hideWidget(final int index) {
        GLog.d(mTag, "hideWidget(); index = " + index);
        return mWidgetAnimationFacade.hide(mWidgetViewMvcArray[index].getRootView());
    }

    @Override
    public void setActiveState(final int index, final boolean activeState) {
        GLog.d(mTag, "setActiveState(); activeState = " + activeState);
        mWidgetViewMvcArray[index].setActiveState(activeState);
    }


    @Override
    public CompletableFuture<Void> showWidget(final int index) {
        GLog.d(mTag, "showWidget(); index = " + index);
        return mWidgetAnimationFacade.show(mWidgetViewMvcArray[index].getRootView());
    }

    private void populateWidgetViews() {
        View[] widgetsView = getViews();

        for (int i = 0; i < mWidgetViewMvcArray.length; i++) {
            mWidgetViewMvcArray[i].populateView(widgetsView[i]);
        }
    }

    @Override
    public void setChildFragmentManager(@NonNull final FragmentManager childFragmentManager) {
        mChildFragmentManager = childFragmentManager;
    }

    @Override
    public void setUserVisibleHint(final boolean isVisibleToUser) {
        GLog.d(mTag, "setUserVisibilityHint(); isVisibleToUser = " + isVisibleToUser);
        mIsVisibleToUser = isVisibleToUser;
        for (WidgetViewMvc widgetViewMvc : mWidgetViewMvcArray) {
            widgetViewMvc.setUserVisibleHint(isVisibleToUser);
        }
    }

    @Override
    public void updateCarInMotionUi(final boolean isCarInMotion) {
        GLog.d(mTag, "updateCarInMotionUi(); isCarInMotion = " + isCarInMotion);
        for (WidgetViewMvc widgetViewMvc : mWidgetViewMvcArray) {
            widgetViewMvc.updateCarInMotionUi(isCarInMotion);
        }
    }

    @Override
    public void updateTMBStatusUi(int tbmStatus) {
        GLog.d(mTag, "updateTMBStatusUi(); tbmStatus = " + tbmStatus);
        for (WidgetViewMvc widgetViewMvc : mWidgetViewMvcArray) {
            widgetViewMvc.updateTMBStatusUi(tbmStatus);
        }
    }

    @Override
    public Bitmap getHomePageContentSnapshot() {
        GLog.d(mTag, "getHomePageContentSnapshot()");
        Bitmap snapshot = null;
        View pageContentView = getRootView().findViewById(R.id.page_content);
        if (pageContentView != null) {
            pageContentView.setDrawingCacheEnabled(true);
            pageContentView.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_LOW);

            Bitmap mutable = pageContentView.getDrawingCache();
            if (mutable != null) {
                snapshot = Bitmap.createBitmap(pageContentView.getDrawingCache());
            }
            pageContentView.setDrawingCacheEnabled(false);
        }
        return snapshot;
    }

    @Override
    public void updateWidget(@NonNull Widget widget) {
        GLog.d(mTag, "updateWidget(); widget = " + widget);

        int widgetIndex = widget.getWidgetIndex();
        mWidgetViewMvcArray[widgetIndex].setWidget(widget);
    }
}