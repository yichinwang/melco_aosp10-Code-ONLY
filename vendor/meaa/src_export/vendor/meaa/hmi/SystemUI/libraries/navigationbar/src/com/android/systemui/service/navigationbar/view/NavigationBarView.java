/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.navigationbar.view;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.RemoteViews;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.service.navigationbar.apps.adapter.NavBarItemsAdapter;
import com.android.systemui.service.navigationbar.apps.listener.AppClickListener;
import com.android.systemui.service.navigationbar.apps.model.NavBarItem;
import com.android.systemui.service.navigationbar.draganddrop.DragDropController;
import com.android.systemui.service.navigationbar.utils.GraphicUtils;
import com.android.systemui.service.statusbar.controller.ISMServiceConnection;
import com.android.systemui.service.statusbar.utils.CarInMotionManager;
import com.android.systemui.service.statusbar.utils.Utils;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import static com.android.systemui.service.navigationbar.NavBar.PREFS_SHOW_NAVBAR_ITEM_TITLE;
import static com.android.systemui.service.statusbar.StatusBarStateManager.Constants.ANIMATION_EXPANDED_BAR_ACTION;
import static com.android.systemui.service.statusbar.StatusBarStateManager.Constants.COLLAPSE_START_EXPANDED_BAR;
import static com.android.systemui.service.statusbar.StatusBarStateManager.Constants.EXPAND_END_EXPANDED_BAR;

/**
 * Created by Oleksandr Strelchuk on 22.07.16.
 */
public final class NavigationBarView extends com.android.systemui.statusbar.phone.NavigationBarView
        implements DragDropController.OnDragListener {

    private static final String LOG_TAG = NavigationBarView.class.getSimpleName();

    private NavBarItemsAdapter mNavBarItemsAdapter;
    private RecyclerView mRecyclerView;
    private ProgressBar mProgressBar;
    private FrameLayout mNavigationBarContainer;

    private NavBarViewState mNavBarState = NavBarViewState.None;
    private NavBarItemsChangedListener mNavBarItemsChangedListener;
    private SystemSettingServiceListener mSystemSettingServiceListener;
    private ISystemSettingServiceInterface mSystemSettingServiceInterface;
    private PlatformServicesManager.ServiceStateChangedCallback mSystemSettingsConnection;

    private View mExpandedPopupShadowView;
    private BroadcastReceiver mActionExpandedBarReceiver;
    private boolean mIsDetachedFromWindow;

    private DragDropController mDragDropController;

    private LinearLayoutManager mLayoutManager;
    private CarInMotionManager mCarInMotionManager;
    private CarInMotionManager.CarInMotionListener mCarInMotionListener;
    private ISMServiceConnection mISMServiceConnection;

    public NavigationBarView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public void onFinishInflate() {
        GLog.d(LOG_TAG, "onFinishInflate()");
    }

    @Override
    public void setDisabledFlags(int disabledFlags) {
        String logString = String.format(Locale.US, "setDisabledFlags(%d); this = %s",
                disabledFlags, this);
        GLog.d(LOG_TAG, logString);
    }

    @Override
    public View getCurrentView() {
        String logString = String.format(Locale.US, "getCurrentView() => %s",
                this);
        GLog.d(LOG_TAG, logString);

        return this;
    }

    @Override
    public void setNavigationIconHints(int hints) {
        String logString = String.format(Locale.US, "setNavigationIconHints(%d); this = %s",
                hints, this);
        GLog.d(LOG_TAG, logString);

        // We do not need to set the navigation icon hints for a vehicle
        // Calling setNavigationIconHints in the base class will result in a NPE as the car
        // navigation bar does not have a back button.
    }

    public void setNavBarItemsChangedListener(NavBarItemsChangedListener navBarItemsChangedListener) {
        String logString = String.format(Locale.US, "setNavBarItemsChangedListener(%s); this = %s",
                navBarItemsChangedListener, this);
        GLog.d(LOG_TAG, logString);

        mNavBarItemsChangedListener = navBarItemsChangedListener;
    }

    @Override
    public void updateNavButtonIcons() {
        //We do not need support of this method
    }

    @Override
    public void reorient() {
        GLog.d(LOG_TAG, "reorient()");
        //We do not need to support reorient
    }

    // Since we don't have design for light bar this is only for CTS tests.

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        mIsDetachedFromWindow = false;
        initNavBarState(GraphicUtils.isHorizontalNavigationBar(getContext()));
        mNavigationBarContainer = findViewById(R.id.navigation_bar_container);
        mExpandedPopupShadowView = findViewById(R.id.expanded_popup_shadow);
        initProgressBar();
        initOrientationUI();
        initBackground();
        bindSystemSettingsService();
        initCarInMotion();
        registerActionExpandedBarReceiver();
        mISMServiceConnection = new ISMServiceConnection(getContext());
        mISMServiceConnection.setScreenStateListener(isVisible -> {
            if (!isVisible) {
                cancelDragAndDrop();
            }
        });
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        mIsDetachedFromWindow = true;
        unbindSystemSettingsService();
        destroyCarInMotion();
        unregisterActionExpandedBarReceiver();
        if (mISMServiceConnection != null) {
            mISMServiceConnection.destroy();
            mISMServiceConnection = null;
        }
    }

    public void setRecyclerViewAdapter(NavBarItemsAdapter adapter) {
        String logString = String.format(Locale.US, "setRecyclerViewAdapter(%s); this = %s",
                adapter, this);
        GLog.d(LOG_TAG, logString);
        mNavBarItemsAdapter = adapter;
        mRecyclerView.setAdapter(mNavBarItemsAdapter);
        if (mNavBarItemsAdapter == null) {
            setNewDataIsLoading(true);
        }
    }

    private void initCarInMotion() {
        mCarInMotionManager = CarInMotionManager.getInstance();
        mCarInMotionListener = isInMotion -> {
            if (isInMotion && mDragDropController != null && mDragDropController.isDragged()) {
                mDragDropController.stopDrag();
                mCarInMotionManager.showDriverDistractionPopup(getContext());
            }
        };
        mCarInMotionManager.addCarInMotionListener(mCarInMotionListener);
    }

    private void destroyCarInMotion() {
        if (mCarInMotionManager != null) {
            mCarInMotionManager.removeCarInMotionListener(mCarInMotionListener);
            mCarInMotionListener = null;
            mCarInMotionManager = null;
        }
    }

    private void initNavBarState(boolean isHorizontalNavigationBar) {
        if (mNavBarState.equals(NavBarViewState.None) ||
                isHorizontalNavigationBar != isHorizontalNavigationBar()) {
            if (isHorizontalNavigationBar) {
                mNavBarState = NavBarViewState.Horizontal;
            } else {
                mNavBarState = NavBarViewState.Vertical;
            }
        }
    }

    private boolean isHorizontalNavigationBar() {
        return mNavBarState.equals(NavBarViewState.Horizontal);
    }

    private void initBackground() {
        if (mRecyclerView != null) {
            Drawable background = getContext().getResources()
                    .getDrawableForDensity(hmi.common.resources.R.drawable.menu_bar_bg,
                            getContext().getResources().getConfiguration().densityDpi,
                            getContext().getTheme());
            GLog.w(LOG_TAG, "initBackground background=" + background);
            mNavigationBarContainer.setBackground(background);
        }
    }


    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
        String logString = String.format(Locale.US, "onConfigurationChanged(%s)",
                newConfig);
        GLog.d(LOG_TAG, logString);

        super.onConfigurationChanged(newConfig);
        cleanDragAndDrop();
        GLog.d(LOG_TAG, "onConfigurationChanged " + mNavBarItemsAdapter);
        if (mNavBarItemsAdapter != null && mRecyclerView != null) {
            mRecyclerView.setAdapter(null);
            mRecyclerView.setLayoutManager(null);
            mRecyclerView.setAdapter(mNavBarItemsAdapter);
            mRecyclerView.setLayoutManager(mLayoutManager);
            mNavBarItemsAdapter.notifyDataSetChanged();
        }
    }

    public void cleanDragAndDrop() {
        GLog.d(LOG_TAG, "clean DragAndDrop");
        if (mDragDropController != null) {
            mDragDropController.stopDrag();
            onDragFinish();
        }
        if (mNavBarItemsAdapter != null) {
            mNavBarItemsAdapter.clearDrugIndexSettings();
        }
    }

    public void setNewDataIsLoading(boolean enable) {
        String logString = String.format(Locale.US, "setNewDataIsLoading(%b); this = %s",
                enable, this);
        GLog.d(LOG_TAG, logString);

        if (mRecyclerView != null && mProgressBar != null) {
            final int recyclerVisibility;
            final int progressVisibility;
            if (enable) {
                recyclerVisibility = INVISIBLE;
                progressVisibility = VISIBLE;
            } else {
                recyclerVisibility = VISIBLE;
                progressVisibility = INVISIBLE;
            }

            post(() -> {
                GLog.d(LOG_TAG, "setNewDataIsLoading(); post");
                mRecyclerView.setVisibility(recyclerVisibility);
                mProgressBar.setVisibility(progressVisibility);
            });
        }
    }

    private void initDivider() {
        GLog.d(LOG_TAG, "initDivider()");
        View divider = findViewById(R.id.divider);
        boolean isVisible = getResources()
                .getBoolean(hmi.common.resources.R.bool.navbar_divider_visibility);
        if (isHorizontalNavigationBar() || !isVisible) {
            divider.setVisibility(GONE);
        } else {
            divider.setVisibility(VISIBLE);
            ViewGroup.LayoutParams layoutParams = divider.getLayoutParams();
            layoutParams.width = (int) getResources().getDimension(R.dimen.navigation_bar_divider_width);
            if (layoutParams instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams frameLayoutParams = (FrameLayout.LayoutParams) layoutParams;
                frameLayoutParams.gravity = Gravity.RIGHT;
            }
            int dividerColor = getContext().getResources()
                    .getColor(hmi.common.resources.R.color.color_master_background_active_1,
                            getContext().getTheme());
            divider.setBackgroundColor(dividerColor);
        }
    }

    private void initRecyclerView() {
        GLog.d(LOG_TAG, "initRecyclerView()");

        mRecyclerView = findViewById(R.id.nav_bar_recycler_view);
        int direction = isHorizontalNavigationBar() ? LinearLayoutManager.HORIZONTAL : LinearLayoutManager.VERTICAL;
        mLayoutManager = new LinearLayoutManager(getContext(), direction, false) {
            @Override
            public boolean canScrollVertically() {
                return false;
            }

            @Override
            public boolean canScrollHorizontally() {
                return false;
            }
        };

        mRecyclerView.setLayoutManager(mLayoutManager);
        mRecyclerView.setHasFixedSize(false);
        mRecyclerView.setItemAnimator(null);

        applyMargin();
    }

    private void applyMargin() {
        GLog.d(LOG_TAG, "applyMargin()");
        if (mNavBarState.equals(NavBarViewState.Vertical)) {
            ViewGroup.LayoutParams layoutParams = mRecyclerView.getLayoutParams();
            boolean isDividerVisible = getResources()
                    .getBoolean(hmi.common.resources.R.bool.navbar_divider_visibility);
            if ((layoutParams instanceof ViewGroup.MarginLayoutParams) && isDividerVisible) {
                int margin = (int) getResources().getDimension(R.dimen.navigation_bar_divider_width);
                ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) layoutParams;
                marginLayoutParams.setMargins(marginLayoutParams.leftMargin, marginLayoutParams.topMargin,
                        marginLayoutParams.rightMargin + margin, marginLayoutParams.bottomMargin);
            }
            mNavBarState = NavBarViewState.VerticalWithMargin;
        }
    }

    private void initProgressBar() {
        GLog.d(LOG_TAG, "initProgressBar()");

        mProgressBar = mNavigationBarContainer.findViewById(R.id.progress_bar);
        final int navBarProgressBarSize = getContext().getResources().getDimensionPixelSize(
                hmi.common.resources.R.dimen.nav_bar_progress_bar_size);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                navBarProgressBarSize, navBarProgressBarSize
        );
        lp.gravity = Gravity.CENTER;

        mProgressBar.setLayoutParams(lp);
        mProgressBar.setIndeterminateTintList(ColorStateList
                .valueOf(getContext()
                        .getResources()
                        .getColor(hmi.common.resources.R.color.color_master_background_highlight_1)
                ));
    }

    public final void setAppClickListener(AppClickListener listener) {
        String logString = String.format(Locale.US, "setAppClickListener(%s); this = %s",
                listener, this);
        GLog.d(LOG_TAG, logString);
        if (mNavBarItemsAdapter != null) {
            mNavBarItemsAdapter.setAppClickListener(listener);
        }
    }

    public NavBarItemsAdapter updateAdapterWithData(List<NavBarItem> navBarItems, boolean isAntiTheftOn) {
        int currentSize = mNavBarItemsAdapter != null ? mNavBarItemsAdapter.getItemCount() : 0;
        boolean isHorizontalNavigationBar = GraphicUtils.isHorizontalNavigationBar(getContext());
        if (mNavBarItemsAdapter == null) {
            mNavBarItemsAdapter = new NavBarItemsAdapter(getContext(),
                    isHorizontalNavigationBar);
        }
        mNavBarItemsAdapter.setData(navBarItems, isAntiTheftOn);
        if (currentSize != navBarItems.size()
                || isHorizontalNavigationBar != isHorizontalNavigationBar()) {
            initNavBarState(isHorizontalNavigationBar);
            initOrientationUI();
        }

        String logString = String.format(Locale.US, "updateAdapterWithData(%s, %b) => %s; this = %s",
                navBarItems, isAntiTheftOn, mNavBarItemsAdapter, this);
        GLog.d(LOG_TAG, logString);
        return mNavBarItemsAdapter;
    }

    public void updateItemIcon(String item, Icon icon, String label, String packageToLaunch, int color,
                               String iconResName) {
        String logString = String.format(Locale.US, "updateItemIcon(%s, %s, %s, %s, %d, %s); this = %s",
                item, icon, label, packageToLaunch, color, iconResName, this);
        GLog.d(LOG_TAG, logString);
        if (mNavBarItemsAdapter == null) {
            return;
        }

        mNavBarItemsAdapter.updateItemIcon(item, icon, label, packageToLaunch, color, iconResName);
        if (mNavBarItemsChangedListener != null) {
            mNavBarItemsChangedListener.onDataSetChanged(mNavBarItemsAdapter.getData());
        }
    }

    public void updateItemView(String item, RemoteViews remoteViews) {
        String logString = String.format(Locale.US, "updateItemView(%s, %s); this = %s",
                item, remoteViews, this);
        GLog.d(LOG_TAG, logString);
        if (mNavBarItemsAdapter == null) {
            return;
        }
        mNavBarItemsAdapter.updateItemView(item, remoteViews);
        if (mNavBarItemsChangedListener != null) {
            mNavBarItemsChangedListener.onDataSetChanged(mNavBarItemsAdapter.getData());
        }
    }

    public final void setAntiTheftMode(boolean isAntiTheftOn) {
        GLog.d(LOG_TAG, "setIsAntiTheftOn = " + isAntiTheftOn);
        if (mNavBarItemsAdapter == null) {
            return;
        }
        mNavBarItemsAdapter.setAntiTheftMode(isAntiTheftOn);
    }

    private void initOrientationUI() {
        initRecyclerView();
        initDivider();
    }

    public void longClick(View view, int adapterPosition) {
        String logString = String.format(Locale.US, "longClick(%s, %d); this = %s",
                view, adapterPosition, this);
        GLog.d(LOG_TAG, logString);

        if (mCarInMotionManager.isCarInMotion()) {
            mCarInMotionManager.showDriverDistractionPopup(view.getContext());
            return;
        }
        if (mDragDropController == null) {
            mDragDropController = new DragDropController();
            mDragDropController.setOnDragListener(this);
        }
        mDragDropController.startDrag(mRecyclerView, view, adapterPosition);

    }

    @Override
    public void onStartDragItem(int oldPosition) {
        if (mNavBarItemsAdapter == null) {
            return;
        }
        mNavBarItemsAdapter.startDragItem(oldPosition);
    }

    @Override
    public void onResetDragOrder() {
        if (mNavBarItemsAdapter == null) {
            return;
        }
        mNavBarItemsAdapter.resetDragOrder();
    }

    @Override
    public void onSwapItems(int oldPosition, int newPosition) {
        if (mNavBarItemsAdapter == null) {
            return;
        }
        mNavBarItemsAdapter.onItemSwap(oldPosition, newPosition);
    }

    @Override
    public void onDragFinish() {
        GLog.i(LOG_TAG, "onDragFinish(); mNavBarItemsChangedListener = " + mNavBarItemsChangedListener);
        if (mNavBarItemsAdapter == null) {
            return;
        }
        mNavBarItemsAdapter.finishDragItem();
        if (mNavBarItemsChangedListener != null) {
            mNavBarItemsChangedListener.onDataSetChanged(mNavBarItemsAdapter.getData());
        }
    }

    private void bindSystemSettingsService() {
        GLog.d(LOG_TAG, "bindSystemSettingsService()");
        unbindSystemSettingsService();

        mSystemSettingsConnection = binder -> {
            if (mIsDetachedFromWindow) {
                GLog.d(LOG_TAG, "bindSystemSettingsService(): " +
                        "NavigationBarView has been destroyed");
                return;
            }
            GLog.d(LOG_TAG, "subscribeSystemSettingsService(): binder = " + binder);
            if (binder != null) {
                mSystemSettingServiceInterface =
                        ISystemSettingServiceInterface.Stub.asInterface(binder);
                try {
                    mSystemSettingServiceListener = new SystemSettingServiceListener(NavigationBarView.this);
                    mSystemSettingServiceInterface.subscribe(mSystemSettingServiceListener);
                    readIsShowMenuBarItemTitles();
                } catch (RemoteException e) {
                    GLog.d(LOG_TAG, e.getLocalizedMessage());
                }
            } else {
                mSystemSettingServiceInterface = null;
            }
        };

        SysUiServiceProvider.getComponent(getContext(), PlatformServicesManager.class)
                .subscribeSystemSettingsService(mSystemSettingsConnection);
    }

    private void unbindSystemSettingsService() {
        GLog.d(LOG_TAG, "unbindSystemSettingsService()");
        if (mSystemSettingServiceInterface != null && mSystemSettingServiceListener != null) {
            GLog.d(LOG_TAG, "unsubscribe mSystemSettingServiceListener");
            try {
                mSystemSettingServiceInterface.unsubscribe(mSystemSettingServiceListener);
            } catch (RemoteException e) {
                GLog.d(LOG_TAG, "unsubscribe mSystemSettingServiceListener failed");
            }
        }
        mSystemSettingServiceInterface = null;
        mSystemSettingServiceListener = null;

        final PlatformServicesManager platformServicesManager = SysUiServiceProvider
                .getComponent(getContext(), PlatformServicesManager.class);
        if (platformServicesManager != null && mSystemSettingsConnection != null) {
            GLog.d(LOG_TAG, "unsubscribe SystemSettingsService");
            platformServicesManager.unsubscribe(mSystemSettingsConnection);
            mSystemSettingsConnection = null;
        }
    }

    private void registerActionExpandedBarReceiver() {
        GLog.d(LOG_TAG, "registerActionExpandedBarReceiver, rv=" + mActionExpandedBarReceiver);
        if (mActionExpandedBarReceiver == null) {
            final IntentFilter filter = new IntentFilter(ANIMATION_EXPANDED_BAR_ACTION);
            mActionExpandedBarReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    final String action = Objects.requireNonNull(intent.getExtras()).getString(ANIMATION_EXPANDED_BAR_ACTION);
                    if (TextUtils.equals(action, COLLAPSE_START_EXPANDED_BAR)) {
                        mExpandedPopupShadowView.setVisibility(View.GONE);
                    } else if (TextUtils.equals(action, EXPAND_END_EXPANDED_BAR)) {
                        mExpandedPopupShadowView.setVisibility(View.VISIBLE);
                    }
                }
            };
            LocalBroadcastManager.getInstance(getContext()).registerReceiver(mActionExpandedBarReceiver, filter);
        }
    }

    private void unregisterActionExpandedBarReceiver() {
        GLog.d(LOG_TAG, "unregisterActionExpandedBarReceiver, rv=" + mActionExpandedBarReceiver);
        if (mActionExpandedBarReceiver != null) {
            try {
                LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(mActionExpandedBarReceiver);
            } catch (Exception e) {
                GLog.w(LOG_TAG, "unregisterActionExpandedBarReceiver: error");
            }
        }
    }

    private void showMenuBarItemTitle(boolean show) {
        String logString = String.format(Locale.US, "showMenuBarItemTitle(%b); this = %s",
                show, this);
        GLog.d(LOG_TAG, logString);

        new Handler(Looper.getMainLooper()).post(() -> {
            GLog.d(LOG_TAG, "Looper.getMainLooper()).post() at "
                    + new Throwable().getStackTrace()[0].getLineNumber());
            if (mNavBarItemsAdapter != null) {
                mNavBarItemsAdapter.setShowAllTitles(show);
            }
            final SharedPreferences defaultSharedPreferences =
                    PreferenceManager.getDefaultSharedPreferences(getContext());
            final boolean saveState = defaultSharedPreferences.getBoolean(
                    PREFS_SHOW_NAVBAR_ITEM_TITLE, false);
            GLog.d(LOG_TAG, "showMenuBarItemTitle() called with: show = [" + show + "]" +
                    " saveState = [" + saveState + "]");
            if (show != saveState) {
                defaultSharedPreferences
                        .edit()
                        .putBoolean(PREFS_SHOW_NAVBAR_ITEM_TITLE, show)
                        .apply();
            }
        });
    }

    private void readIsShowMenuBarItemTitles() {
        GLog.d(LOG_TAG, "readIsShowMenuBarItemTitles()");

        if (mSystemSettingServiceInterface != null) {
            try {
                int valueLabels = mSystemSettingServiceInterface
                        .getStatus(SysInterfaceConstant.Kind.SHOW_MAIN_CATEGORY_BAR_LABELS);
                GLog.d(LOG_TAG, "readIsShowMenuBarItemTitles: valueLabels = " + valueLabels);
                showMenuBarItemTitle(valueLabels == 1);
            } catch (RemoteException e) {
                GLog.w(LOG_TAG, "readIsShowMenuBarItemTitles " + e.getLocalizedMessage());
            }
        } else {
            GLog.d(LOG_TAG, "mSystemSettingServiceInterface == null");
        }
    }

    public void onTopPackageNameChanged(final String packageName, final String activityName) {
        cancelDragAndDrop();
    }

    private static class SystemSettingServiceListener extends ISystemSettingServiceListener.Stub {
        private WeakReference<NavigationBarView> mRef;

        public SystemSettingServiceListener(NavigationBarView view) {
            mRef = new WeakReference<>(view);
        }

        @Override
        public void notifyStatus(int kind, int value) {
            final NavigationBarView v = mRef.get();
            if (v == null) {
                if (Utils.isDebug(LOG_TAG)) {
                    GLog.d(LOG_TAG, "SystemSettingServiceListener NavigationBarView has been died");
                }
                return;
            }

            switch (kind) {
                case SysInterfaceConstant.Kind.SHOW_MAIN_CATEGORY_BAR_LABELS:
                    GLog.d(LOG_TAG, "SystemSettingServiceListener SHOW_MAIN_CATEGORY_BAR_LABELS kind = ["
                            + kind + "], value = [" + value + "]");
                    v.showMenuBarItemTitle(value == 1);
                    break;
                case SysInterfaceConstant.Kind.SHOW_MAIN_CATEGORY_BAR_LABELS_ACK:
                    GLog.d(LOG_TAG, "SystemSettingServiceListener SHOW_MAIN_CATEGORY_BAR_LABELS_ACK");
                    break;
                case SysInterfaceConstant.Kind.SHOW_MAIN_CATEGORY_BAR_LABELS_ERR:
                    GLog.d(LOG_TAG, "SystemSettingServiceListener SHOW_MAIN_CATEGORY_BAR_LABELS_ERR");
                    break;
            }
        }
    }

    public interface NavBarItemsChangedListener {
        void onDataSetChanged(List<NavBarItem> navBarItems);
    }

    private enum NavBarViewState {
        None,
        Horizontal,
        Vertical,
        VerticalWithMargin
    }
}
