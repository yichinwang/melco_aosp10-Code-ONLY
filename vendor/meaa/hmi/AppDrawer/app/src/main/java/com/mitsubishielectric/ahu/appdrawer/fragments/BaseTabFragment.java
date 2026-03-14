/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.fragments;

import android.content.res.Resources;
import android.os.Bundle;
import android.os.Parcelable;
import android.os.RemoteException;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.mitsubishielectric.ahu.appdrawer.ISMServiceConnection;
import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.appdrawer.adapters.PageAdapter;
import com.mitsubishielectric.ahu.appdrawer.togglebutton.FeatureToggleController;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ServiceConnectionManager;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.IteratorConfig;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.AppsGridLayoutManager;
import com.mitsubishielectric.ahu.appdrawer.controllers.ScrollResetController;
import com.mitsubishielectric.ahu.appdrawer.controllers.ScrollResetController.ScrollResetControllerNotifier;
import com.mitsubishielectric.ahu.lib.commonappdrawer.fragments.IDisableScrollLayoutManager;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ServiceConnectionManager.ExternalKnobInputCallback;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.ItemIteratorController;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.AudioManager;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

import com.mitsubishielectric.ahu.verticalscroll.ScrollController;
import com.mitsubishielectric.ahu.verticalscroll.ScrollData;
import com.mitsubishielectric.ahu.verticalscroll.VerticalScrollBarListener;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */

public abstract class BaseTabFragment extends Fragment {
    private static final String TAG = BaseTabFragment.class.getSimpleName();

    private static final String ADAPTER_STATE_KEY = "ADAPTER_STATE_KEY";

    private RecyclerView mRecyclerView;
    protected String mDisplayType;

    private ExternalKnobInputCallback mExternalKnobInputCallback;
    private ScrollController mScrollController;
    private ItemIteratorController mItemIteratorController;
    private PageAdapter mPageAdapter;
    private IDisableScrollLayoutManager mDisableScrollLayoutManager;
    private RecyclerView.LayoutManager mLayoutManager;
    private boolean mShouldResetState;
    private ISMServiceConnection mISMServiceConnection;

    private final ScrollResetControllerNotifier mScrollResetNotifier = this::onScrollReset;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mDisplayType = getString(R.string.display_type);
        ScrollResetController.getInstance().subscribeScrollResetNotifier(mScrollResetNotifier);
    }

    void onScrollReset() {
        RecyclerView recyclerView = getRecyclerView();
        if (recyclerView != null) {
            recyclerView.scrollToPosition(0);
        }
        mShouldResetState = true;
    }

    protected boolean isFSSReady(IAppDrawerService mAppDrawerService) {
        boolean isFssReady = false;
        try {
            isFssReady = mAppDrawerService != null && mAppDrawerService.isFSSReady();
        } catch (RemoteException e) {
            GLog.d(TAG, "Remote exception in isFSSReady()");
        }
        GLog.d(TAG, "isFSSReady" + isFssReady);
        return isFssReady;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        if (isFragmentScrollable()) {
            initScrollController(view);
        }
        mISMServiceConnection = new ISMServiceConnection(getContext());
        mISMServiceConnection.setScreenStateListener(isVisible -> {
            if (mPageAdapter != null && !isVisible) {
                mPageAdapter.cancelDragEvent();
                suppressRecyclerView(true);
            } else {
                suppressRecyclerView(false, true);
            }
            if (mItemIteratorController != null) {
                mItemIteratorController.setActiveState(isVisible);
            }
        });
        suppressRecyclerView(false);
    }

    private void suppressRecyclerView(boolean suppress) {
        suppressRecyclerView(suppress, false);
    }

    private void suppressRecyclerView(boolean suppress, boolean resetScroll) {
        if (mRecyclerView != null) {
            mRecyclerView.post(() -> {
                if (mRecyclerView != null) {
                    mRecyclerView.suppressLayout(suppress);
                    GLog.d(TAG, "suppressRecyclerView suppress=" + suppress +
                            ",resetScroll=" + resetScroll);
                    //Android supports scrollToPosition only when suppressLayout is disabled
                    if(!suppress && resetScroll) {
                        onScrollReset();
                    }
                } else {
                    GLog.w(TAG, "post: can't change suppress option: recyclerView == null");
                }
            });
        } else {
            GLog.w(TAG, "suppressLayout: can't change suppress option: recyclerView == null");
        }
    }

    protected void updateAdapterDataInternal(List<R1LApplication> list, String lastItem) {
        GLog.i(TAG, "updateAdapterDataInternal " + mPageAdapter);
        if (mPageAdapter == null || list == null) {
            return;
        }
        mPageAdapter.updateDataSet(list, findAppByName(list, lastItem));
        updateItemIteratorConfig(list);
    }

    protected void updateItemIteratorConfig(List<R1LApplication> list) {
        if (getItemIteratorController() != null) {
            getItemIteratorController().setItemIteratorConfig(createIteratorConfig(list));
        } else {
            GLog.i(TAG, "updateAdapterDataInternal getItemIteratorController() == null ");
        }
    }

    protected IteratorConfig createIteratorConfig(List<R1LApplication> list) {
        return IteratorConfig.createCommonIteratorConfig(list,
                FeatureToggleController.getInstance(), getMaxNumberOfColumn());
    }

    protected int getMaxNumberOfColumn(){
        if (getActivity() != null && isAdded()) {
            return getResources().getInteger(getMaxColumnResId());
        }
        return IteratorConfig.sDefaultMaxItemCount;
    }

    private R1LApplication findAppByName(List<R1LApplication> list, String name) {
        AtomicReference<R1LApplication> lastApp = new AtomicReference<>();
        list.stream()
                .filter(application -> application.getUniqueName().equals(name))
                .findAny()
                .ifPresent(lastApp::set);
        return lastApp.get();
    }


    public void setPageAdapter(@NonNull PageAdapter pageAdapter) {
        mPageAdapter = pageAdapter;
        getRecyclerView().setAdapter(mPageAdapter);
        updateItemIteratorController();
    }

    public void updateItemIteratorController(){
        if (mItemIteratorController != null && mPageAdapter != null) {
            mPageAdapter.setItemIteratorController(mItemIteratorController);
        }
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser) {
            recalculateRangeRecyclerView();
        }
    }

    protected void initScrollController(@NonNull View view) {
        boolean isGridLayout = mRecyclerView.getLayoutManager() instanceof GridLayoutManager;
        int maxAppsForPage = getResources().getInteger(getMaxAppForPageResId());
        String log = String.format(Locale.US,
                "init ScrollController with params: maxAppsPerPage (%d)", maxAppsForPage);
        GLog.i(TAG, log);
        ScrollData scrollData = new ScrollData.ScrollDataBuilder()
                .setRootView(getView())
                .setRecyclerView(mRecyclerView)
                .setScrollContainer(view.findViewById(R.id.include_tabs_scroll_layout))
                .setVisibleItemForGrid(maxAppsForPage)
                .setContentHide(getResources().getBoolean(R.bool.content_hide_scroll_bar))
                .setIsTimeDelayedScrollbarVisibility(getResources().getBoolean(R.bool.time_delayed_scrollbar_visibility))
                .setIsUseInternalScrollBar(getResources().getBoolean(hmi.common.resources.R.bool.use_internal_scroll_bar))
                .setHeightItemWithDimens(getResources().getDimensionPixelSize(isGridLayout
                        ? hmi.common.resources.R.dimen.app_item_height
                        : hmi.common.resources.R.dimen.category_list_item_layout_height))
                .setMarginItem(isGridLayout ? getResources().getDimensionPixelSize(hmi.common.resources.R.dimen.app_grid_item_margin_bottom) : 0)
                .setStartDistanceOffset(getStartDistanceOffsetId() != Resources.ID_NULL ?
                        getResources().getDimensionPixelSize(getStartDistanceOffsetId()) : 0)
                .build();
        mScrollController = new ScrollController();
        mScrollController.init(scrollData);
        mScrollController.setVerticalScrollBarListener(new VerticalScrollBarListener() {
            @Override
            public void enableScroll(boolean isEnableScroll) {
                if (mDisableScrollLayoutManager != null) {
                    mDisableScrollLayoutManager.enableScroll(isEnableScroll);
                }
            }

            @Override
            public void canNotScroll() {
                AudioManager.getInstance().playRejectionTone(TAG);
            }

            @Override
            public void onScrollDone() {
                AudioManager.getInstance().playConfirmationTone(TAG);
            }
        });
        recalculateRangeRecyclerView();
    }

    protected void initRecyclerView(View view, Bundle savedInstanceState) {
        mRecyclerView = view.findViewById(getRecyclerViewId());
        initItemIteratorController(view);
        initLayoutManager(savedInstanceState);
        initAdapter(view);
        if (mRecyclerView != null) {
            mRecyclerView.setSaveEnabled(false);
            mRecyclerView.setLayoutManager(getLayoutManager());
            ((SimpleItemAnimator) mRecyclerView.getItemAnimator()).setSupportsChangeAnimations(false);
        } else {
            GLog.w(TAG, "initRecyclerView: recyclerView == null");
        }
    }

    protected RecyclerView getRecyclerView() {
        return mRecyclerView;
    }

    protected abstract void initAdapter(View view);

    protected int getRecyclerViewId() {
        return R.id.content_recycler_view;
    }

    protected int getMaxAppForPageResId() {
        return R.integer.max_apps_for_page;
    }

    protected int getStartDistanceOffsetId() {
        return Resources.ID_NULL;
    }

    protected void initItemIteratorController(@NonNull View view) {
        mExternalKnobInputCallback = mItemIteratorController =
                new ItemIteratorController(view, mRecyclerView);
        updateItemIteratorController();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        ScrollResetController.getInstance().unsubscribeScrollResetNotifier(mScrollResetNotifier);
        ServiceConnectionManager.getInstance().unsubscribeCallback();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mItemIteratorController != null) {
            mItemIteratorController.clear();
            if (getView() != null) {
                getView().setOnTouchListener(null);
            }
        }
        if (mScrollController != null) {
            mScrollController.clear();
            mScrollController.setVerticalScrollBarListener(null);
            mScrollController  = null;
        }
        if (mISMServiceConnection != null) {
            mISMServiceConnection.setScreenStateListener(null);
            mISMServiceConnection.destroy();
            mISMServiceConnection = null;
        }
        if (mRecyclerView != null) {
            mRecyclerView.setAdapter(null);
            mRecyclerView.setLayoutManager(null);
            mRecyclerView = null;
        }
    }

    @Nullable
    public ItemIteratorController getItemIteratorController() {
        return mItemIteratorController;
    }

    ExternalKnobInputCallback getExternalKnobInputCallback() {
        return mExternalKnobInputCallback;
    }

    void setExternalKnobInputCallback(ExternalKnobInputCallback externalKnobInputCallback) {
        mExternalKnobInputCallback = externalKnobInputCallback;
    }

    protected void recalculateRangeRecyclerView() {
        if (mScrollController != null) {
            mScrollController.recalculateRangeRecyclerView();
        }
    }

    protected abstract boolean isFragmentScrollable();

    protected void setDisableScrollLayoutManager(IDisableScrollLayoutManager disableScrollLayoutManager) {
        mDisableScrollLayoutManager = disableScrollLayoutManager;
    }

    protected void initLayoutManager(Bundle savedInstanceState) {
        if (mLayoutManager == null && getContext() != null) {
            mLayoutManager = createLayoutManager();
        }
        if (savedInstanceState != null && ScrollResetController.getInstance().shouldRestoreState()) {
            final Parcelable parcelable = savedInstanceState.getParcelable(ADAPTER_STATE_KEY);
            if (parcelable != null) {
                mLayoutManager.onRestoreInstanceState(parcelable);
            }
        }
    }

    protected RecyclerView.LayoutManager createLayoutManager() {
        int maxColumn = getResources().getInteger(getMaxColumnResId());
        AppsGridLayoutManager appsGridLayoutManager = new AppsGridLayoutManager(getContext(),
                maxColumn);
        setDisableScrollLayoutManager(appsGridLayoutManager);
        return appsGridLayoutManager;
    }

    public RecyclerView.LayoutManager getLayoutManager() {
        return mLayoutManager;
    }

    protected int getMaxColumnResId() {
        return R.integer.max_number_of_columns;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mLayoutManager != null && !mShouldResetState) {
            outState.putParcelable(ADAPTER_STATE_KEY, mLayoutManager.onSaveInstanceState());
        }
        mShouldResetState = false;
    }
}
