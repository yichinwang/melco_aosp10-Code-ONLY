/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import androidx.core.view.MotionEventCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.OrientationHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.core.view.InputDeviceCompat;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.utils.CarInMotionManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.ArrayList;

/**
 * Created by Vladyslav Naminas (vladyslav.naminas@globallogic.com)
 */
public class NotificationsRecyclerView extends RecyclerView {
    private static final String TAG = NotificationsRecyclerView.class.getSimpleName();
    private static final int MAX_PAGE_FOR_CAR_IN_MOTION = 2;
    private static final int INVALID_POINTER = -1;
    private final ArrayList<OnItemTouchListener> mOnItemTouchListeners =
            new ArrayList<>();
    private LinearLayoutManager mLayoutManager;
    private OrientationHelper mOrientationHelper;
    private int mTouchSlop;
    private int mScrollPointerId = INVALID_POINTER;
    private int mLastTouchY;
    private int mMaxItemCountForCarInMotion;
    private CarInMotionManager mCarInMotionManager;
    private boolean mIsScrollBlockable = false;
    private OnItemTouchListener mInterceptingOnItemTouchListener;
    private boolean mIsShowPopupSent = false;


    public NotificationsRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initViews(context);
    }

    private void initViews(@NonNull Context context) {
        mLayoutManager = new LinearLayoutManager(context) {
            @Override
            public boolean canScrollVertically() {
                return !isScrollBlockedByCarInMotion();
            }
        };
        setLayoutManager(mLayoutManager);
        mOrientationHelper = OrientationHelper.createVerticalHelper(mLayoutManager);
        int numberOfVisibleNotification = getResources()
                .getInteger(R.integer.number_of_visible_notification);
        mMaxItemCountForCarInMotion = numberOfVisibleNotification * MAX_PAGE_FOR_CAR_IN_MOTION;

        final ViewConfiguration vc = ViewConfiguration.get(getContext());
        mTouchSlop = vc.getScaledTouchSlop();
    }

    public void init() {
        GLog.d(TAG, "init");
        initCarInMotionManager();
    }

    public void destroy() {
        GLog.d(TAG, "destroy");
        if (mCarInMotionManager != null) {
            mCarInMotionManager = null;
        }
    }

    private void initCarInMotionManager() {
        mCarInMotionManager = CarInMotionManager.getInstance();
    }

    @Override
    public boolean canScrollVertically(int direction) {
        if (isScrollBlockedByCarInMotion()) {
            return false;
        } else {
            return super.canScrollVertically(direction);
        }
    }

    @Override
    public boolean onGenericMotionEvent(MotionEvent event) {
        if (isScrollBlockedByCarInMotion() && event.getAction() == MotionEvent.ACTION_SCROLL) {
            final float vScroll;
            if ((event.getSource() & InputDeviceCompat.SOURCE_CLASS_POINTER) != 0) {
                vScroll = -event.getAxisValue(MotionEvent.AXIS_VSCROLL);
            } else if ((event.getSource() & InputDeviceCompat.SOURCE_ROTARY_ENCODER) != 0) {
                final float axisScroll = event.getAxisValue(MotionEventCompat.AXIS_SCROLL);
                vScroll = -axisScroll;
            } else {
                return false;
            }
            if (vScroll != 0) {
                showDriverDistractionPopup();
            }
            return true;
        } else {
            return super.onGenericMotionEvent(event);
        }
    }


    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
        onInnerTouchEvent(e);
        return super.onInterceptTouchEvent(e);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (dispatchToOnItemTouchListeners(e)) {
            return true;
        }
        onInnerTouchEvent(e);
        return super.onTouchEvent(e);
    }

    /**
     * Copy of dispatchToOnItemTouchListeners from {@link RecyclerView}
     *
     * @param e The MotionEvent
     * @return True if handled by an intercepting OnItemTouchListener.
     */
    private boolean dispatchToOnItemTouchListeners(MotionEvent e) {

        if (mInterceptingOnItemTouchListener == null) {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                return false;
            }
            return findInterceptingOnItemTouchListener(e);
        } else {
            mInterceptingOnItemTouchListener.onTouchEvent(this, e);
            final int action = e.getAction();
            if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_UP) {
                mInterceptingOnItemTouchListener = null;
            }
            return true;
        }
    }

    /**
     * Copy of dispatchToOnItemTouchListeners from {@link RecyclerView}
     *
     * @param e The MotionEvent
     * @return true if an OnItemTouchListener is saved as intercepting.
     */
    private boolean findInterceptingOnItemTouchListener(MotionEvent e) {
        int action = e.getAction();
        final int listenerCount = mOnItemTouchListeners.size();
        for (int i = 0; i < listenerCount; i++) {
            final OnItemTouchListener listener = mOnItemTouchListeners.get(i);
            if (listener.onInterceptTouchEvent(this, e) && action != MotionEvent.ACTION_CANCEL) {
                mInterceptingOnItemTouchListener = listener;
                return true;
            }
        }
        return false;
    }

    private void onInnerTouchEvent(MotionEvent e) {
        final int action = e.getActionMasked();
        final int actionIndex = e.getActionIndex();

        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                mIsShowPopupSent = false;
                mScrollPointerId = e.getPointerId(0);
                mLastTouchY = (int) (e.getY() + 0.5f);

            }
            break;
            case MotionEvent.ACTION_POINTER_DOWN: {
                mScrollPointerId = e.getPointerId(actionIndex);
                mLastTouchY = (int) (e.getY(actionIndex) + 0.5f);
            }
            break;
            case MotionEvent.ACTION_MOVE: {
                if (!isScrollBlockedByCarInMotion()) {
                    mLastTouchY = (int) (e.getY(actionIndex) + 0.5f);
                }
            }
            break;
            case MotionEvent.ACTION_POINTER_UP: {
                mIsShowPopupSent = false;
                final int newIndex = actionIndex == 0 ? 1 : 0;
                mScrollPointerId = e.getPointerId(newIndex);
                mLastTouchY = (int) (e.getY(newIndex) + 0.5f);
            }
        }

        if (isScrollBlockedByCarInMotion() && action == MotionEvent.ACTION_MOVE) {
            final int index = e.findPointerIndex(mScrollPointerId);
            if (index < 0) {
                return;
            }

            final int y = (int) (e.getY(index) + 0.5f);
            if (Math.abs(mLastTouchY - y) > mTouchSlop && !mIsShowPopupSent) {
                showDriverDistractionPopup();
                mIsShowPopupSent = true;
                mLastTouchY = y;
            }
        }
    }

    public void addOnItemTouchListener(@NonNull OnItemTouchListener listener) {
        mOnItemTouchListeners.add(listener);
        super.addOnItemTouchListener(listener);
    }

    public void removeOnItemTouchListener(@NonNull OnItemTouchListener listener) {
        mOnItemTouchListeners.remove(listener);
        if (mInterceptingOnItemTouchListener == listener) {
            mInterceptingOnItemTouchListener = null;
        }
        super.removeOnItemTouchListener(listener);
    }

    public boolean reachMaxPageLimit() {
        return mMaxItemCountForCarInMotion < getAdapter().getItemCount();
    }

    public boolean isScrollBlockedByCarInMotion() {
        if (mCarInMotionManager == null) {
            return false;
        }
        return mCarInMotionManager.isCarInMotion() && reachMaxPageLimit() && mIsScrollBlockable;
    }

    public void showDriverDistractionPopup() {
        if (mCarInMotionManager.isCarInMotion()) {
            mCarInMotionManager.showDriverDistractionPopup(getContext());
        }
    }

    public boolean isScrollBlockable() {
        return mIsScrollBlockable;
    }

    public void setScrollBlockable(boolean isScrollBlockable) {
        mIsScrollBlockable = isScrollBlockable;
    }

    @Override
    public int computeVerticalScrollRange() {
        if (isScrollBlockedByCarInMotion()) {
            // Simplified computeScrollRange from ScrollbarHelper. Used when scroll is blocked
            RecyclerView.Adapter adapter = getAdapter();
            if ((adapter != null) && (adapter.getItemCount() > 0)) {
                View view = getFirstVisibleChildView();
                if (view != null) {
                    return view.getHeight() * getAdapter().getItemCount();
                } else {
                    return 0;
                }
            } else {
                return 0;
            }
        } else {
            return super.computeVerticalScrollRange();
        }
    }

    @Override
    public int computeVerticalScrollOffset() {
        if (isScrollBlockedByCarInMotion()) {
            // Simplified computeScrollOffset from ScrollbarHelper. Used when scroll is blocked
            View firstChildView = getFirstVisibleChildView();
            if (firstChildView != null) {
                return mLayoutManager.findFirstVisibleItemPosition() * firstChildView.getHeight() +
                        mOrientationHelper.getStartAfterPadding()
                        - mOrientationHelper.getDecoratedStart(firstChildView);
            } else {
                return 0;
            }
        } else {
            return super.computeVerticalScrollOffset();
        }
    }

    @Override
    public int computeVerticalScrollExtent() {
        if (isScrollBlockedByCarInMotion()) {
            // Simplified computeScrollExtent from ScrollbarHelper. Used when scroll is blocked
            View startChild = getFirstVisibleChildView();
            View endChild = getLastVisibleChildView();
            int extend = 0;
            if (startChild != null && endChild != null) {
                extend = mOrientationHelper.getDecoratedEnd(endChild)
                        - mOrientationHelper.getDecoratedStart(startChild);
            }
            return Math.min(mOrientationHelper.getTotalSpace(), extend);
        } else {
            return super.computeVerticalScrollExtent();
        }
    }

    private View getFirstVisibleChildView() {
        int startChildPosition = mLayoutManager.findFirstVisibleItemPosition();
        ViewHolder startChildHolder = findViewHolderForAdapterPosition(startChildPosition);
        if (startChildHolder != null) {
            return startChildHolder.itemView;
        } else {
            return getChildAt(0);
        }
    }

    private View getLastVisibleChildView() {
        int endChildPosition = mLayoutManager.findLastVisibleItemPosition();
        ViewHolder endChildHolder = findViewHolderForAdapterPosition(endChildPosition);
        if (endChildHolder != null) {
            return endChildHolder.itemView;
        } else {
            int startChildPosition = mLayoutManager.findFirstVisibleItemPosition();
            return getChildAt(endChildPosition - startChildPosition);
        }
    }
}
