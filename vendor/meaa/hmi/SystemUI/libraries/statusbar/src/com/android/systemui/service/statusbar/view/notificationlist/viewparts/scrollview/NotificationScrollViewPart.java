/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.view.notificationlist.viewparts.scrollview;

import static com.android.systemui.service.statusbar.view.notificationlist.EssentialConstants.ACTION_UNDO_CLEAR_NOTIFICATION;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.content.Intent;
import android.content.Context;

import android.content.res.Resources;
import android.view.View;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.utils.CarInMotionManager;
import com.android.systemui.service.statusbar.view.NotificationsRecyclerView;
import com.android.systemui.service.statusbar.view.common.LifecycleListener;
import com.android.systemui.service.statusbar.view.common.ViewPart;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.android.systemui.service.statusbar.view.utils.AudioManager;

import com.mitsubishielectric.ahu.verticalscroll.ScrollController;
import com.mitsubishielectric.ahu.verticalscroll.ScrollData;
import com.mitsubishielectric.ahu.verticalscroll.ScrollDirection;
import com.mitsubishielectric.ahu.verticalscroll.VerticalScrollBarListener;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class NotificationScrollViewPart implements ViewPart {

    private static final String TAG = NotificationScrollViewPart.class.getSimpleName();
    private View mRootView;
    private ScrollController mScrollController;
    private CarInMotionManager mCarInMotionManager;
    private NotificationsRecyclerView mNotificationsViewList;
    private boolean mElementRestored;

    private IntentFilter mIntentFilter;
    private BroadcastReceiver mUndoClearNotificationsReceiver;
    private CarInMotionManager.CarInMotionListener mCarInMotionListener;

    public NotificationScrollViewPart() {
        GLog.d(TAG, "NotificationScrollViewPart() called");
    }

    @Override
    public void initialize(View rootView) {
        GLog.d(TAG, "initialize() called with: rootView = [" + rootView + "]");
        mRootView = rootView;
        registerUndoClearNotificationBroadcastReceiver();
        initializeViewsAndScrollState();
    }

    public void registerUndoClearNotificationBroadcastReceiver() {
         mUndoClearNotificationsReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                final String action = intent.getAction();

                if (action != null && action.equals(ACTION_UNDO_CLEAR_NOTIFICATION)) {
                    mElementRestored = true;
                }
            }
        };

        mIntentFilter = new IntentFilter();
        mIntentFilter.addAction(ACTION_UNDO_CLEAR_NOTIFICATION);
        mRootView.getContext().registerReceiver(mUndoClearNotificationsReceiver, mIntentFilter);
    }

    @Override
    public LifecycleListener getLifecycleListener() {
        return new LifecycleListener() {
            @Override
            public void onResume() {
                super.onResume();
                GLog.d(TAG, "onResume: ");
                mScrollController.recalculateRangeRecyclerView();
            }

            @Override
            public void onPause() {
                GLog.d(TAG, "onPause: ");
                super.onPause();
            }
        };
    }

    public void destroy() {
        if (mCarInMotionManager != null) {
            mCarInMotionManager.removeCarInMotionListener(mCarInMotionListener);
            mCarInMotionListener = null;
            mCarInMotionManager = null;
        }
        if (mNotificationsViewList != null) {
            mNotificationsViewList.destroy();
        }

        mRootView.getContext().unregisterReceiver(mUndoClearNotificationsReceiver);
    }

    public void updateScrollViewState() {
        if (mScrollController != null) {
            mScrollController.recalculateRangeRecyclerView();
            mScrollController.updateArrowViews();
        }
    }

    void initializeViewsAndScrollState() {
        initRecyclerView();
        initCarInMotionManager();
        initScrollController();
        GLog.d(TAG, "initializeViewsAndScrollState() called");
    }

    private void initRecyclerView() {
        mNotificationsViewList = mRootView.findViewById(R.id.notifications_list);
        mNotificationsViewList.init();
    }

    private void initScrollController() {
        Resources resources = mRootView.getResources();
        int numberOfVisibleNotification = resources
                .getInteger(R.integer.number_of_visible_notification);
        boolean isInnerScroll = resources.getBoolean(R.bool.config_is_inner_notification_scroll);
        boolean isScrollHide = resources.getBoolean(R.bool.config_is_scroll_hide);
        int itemHeight = resources.getDimensionPixelSize(R.dimen.notification_item_layout_height);
        ScrollData scrollData = new ScrollData.ScrollDataBuilder()
                .setRootView(mRootView)
                .setRecyclerView(mNotificationsViewList)
                .setScrollContainer(mRootView.findViewById(R.id.include_tabs_scroll_layout))
                .setVisibleItemForGrid(numberOfVisibleNotification)
                .setIsUseInternalScrollBar(isInnerScroll)
                .setIsTimeDelayedScrollbarVisibility(isScrollHide)
                .setHeightItemWithDimens(itemHeight)
                .build();
        mScrollController = new ScrollController();
        mScrollController.init(scrollData);
        mScrollController.setVerticalScrollBarListener(new VerticalScrollBarListener() {
            @Override
            public boolean positionChangedOnElementRestored() {
                if(mElementRestored) {
                    mElementRestored = false;
                    return true;
                } else {
                    return false;
                }
            }

            @Override
            public boolean canScroll(ScrollDirection scrollDirection) {
                return !(mNotificationsViewList != null &&
                        mNotificationsViewList.isScrollBlockedByCarInMotion());
            }

            @Override
            public void canNotScroll() {
                if (mNotificationsViewList != null &&
                        mNotificationsViewList.isScrollBlockedByCarInMotion()) {
                    showDriverDistractionPopup();
                } else {
                    AudioManager.getInstance().playRejectionTone();
                }
            }

            @Override
            public void onScrollDone() {
                AudioManager.getInstance().playConfirmationTone();
            }
        });
        mScrollController.recalculateRangeRecyclerView();
    }

    private void initCarInMotionManager() {
        mCarInMotionManager = CarInMotionManager.getInstance();
        mCarInMotionListener = isInMotion -> {
            if (isInMotion && mNotificationsViewList != null && mScrollController != null) {
                mNotificationsViewList.setScrollBlockable(false);
                mScrollController.snapToTargetExistingView();
                mNotificationsViewList.setScrollBlockable(true);
            }
            updateScrollViewState();
        };
        mCarInMotionManager.addCarInMotionListener(mCarInMotionListener);
    }

    private void showDriverDistractionPopup() {
        if (mCarInMotionManager.isCarInMotion()) {
            mCarInMotionManager.showDriverDistractionPopup(mRootView.getContext());
        }
    }
}
