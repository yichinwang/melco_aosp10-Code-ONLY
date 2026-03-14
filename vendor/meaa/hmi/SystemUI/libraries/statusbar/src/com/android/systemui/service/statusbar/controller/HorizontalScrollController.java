/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.controller;

import static com.android.systemui.service.statusbar.controller.HorizontalScrollDirection.LEFT;
import static com.android.systemui.service.statusbar.controller.HorizontalScrollDirection.RIGHT;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.SnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewTreeObserver;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.Constants;
import com.android.systemui.service.statusbar.view.utils.AudioManager;
import com.google.android.material.tabs.TabLayout;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by sergii.muzychuk@globallogic.com on 20.09.21.
 */
public class HorizontalScrollController {

    private static final String TAG = HorizontalScrollController.class.getSimpleName();

    private static final int LONG_PRESS_REPEAT_DELAY_MILLIS = 200;

    private final RecyclerView mRecyclerView;
    private final View mArrowLeft;
    private final View mArrowRight;
    private final TabLayout mTabLayout;
    private final String mDisplayType;

    private RecyclerView.OnScrollListener mScrollListener;
    private HorizontalScrollListener mHorizontalScrollListener;
    private RecyclerView.AdapterDataObserver mAdapterDataObserver;
    private ViewTreeObserver.OnScrollChangedListener mOnScrollChangedListener;
    private int mMaxShowItem;


    public HorizontalScrollController(RecyclerView recyclerView, View arrowLeft, View arrowRight, TabLayout tabLayout, int maxShowItem) {
        GLog.d(TAG, "HorizontalScrollController: ");
        mRecyclerView = recyclerView;
        mArrowLeft = arrowLeft;
        mArrowRight = arrowRight;
        mTabLayout = tabLayout;
        mDisplayType = mRecyclerView.getResources().getString(R.string.display_type);
        mMaxShowItem = maxShowItem;

        initArrowLeft();
        initArrowRight();
        initScrollListener();
        initSnapHelper();
        initAdapterDataObserver();

        initGlobalLayoutListener();
    }

    private void initGlobalLayoutListener() {
        mRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                GLog.d(TAG, "onGlobalLayout: ");
                mRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                resetInitialPosition();
            }
        });

        mOnScrollChangedListener = () -> {
            int lastPosition = getLinearLayoutManager().findLastCompletelyVisibleItemPosition();
            GLog.d(TAG, "onScrollChanged(), lastPosition: " + lastPosition);
            updateTabLayout(lastPosition);
        };

        mRecyclerView.getViewTreeObserver().addOnScrollChangedListener(mOnScrollChangedListener);
    }

    public void destroy() {
        mRecyclerView.getViewTreeObserver().removeOnScrollChangedListener(mOnScrollChangedListener);
        mOnScrollChangedListener = null;
    }

    private void initAdapterDataObserver() {
        mAdapterDataObserver = new RecyclerView.AdapterDataObserver() {
            @Override
            public void onChanged() {
                super.onChanged();
                updateVisibility();
            }
        };
    }

    private void initSnapHelper() {
        SnapHelper snapHelper;
        if (TextUtils.equals(mDisplayType, Constants.DISPLAY_TYPE_8_4_INCH)) {
            int row = mRecyclerView.getResources().getInteger(R.integer.extended_statusbar_items_row_count);
            int column = mMaxShowItem / row;
            snapHelper = new GridPagerSnapHelper(isLeftToRight());
            ((GridPagerSnapHelper) snapHelper).setRow(row).setColumn(column);
        } else {
            snapHelper = new StartSnapHelper(isLeftToRight());
        }
        snapHelper.attachToRecyclerView(mRecyclerView);
    }

    private void initArrowRight() {
        final Runnable action = new Runnable() {
            @Override
            public void run() {
                scrollRight(null);
                if (canScroll(RIGHT)) {
                    mArrowRight.postDelayed(this, LONG_PRESS_REPEAT_DELAY_MILLIS);
                }
            }
        };

        mArrowRight.setOnClickListener(v -> scrollRight(v));
        mArrowRight.setOnLongClickListener(v -> {
            mArrowRight.removeCallbacks(action);
            action.run();
            return true;
        });
    }

    private void initArrowLeft() {

        final Runnable action = new Runnable() {
            @Override
            public void run() {
                scrollLeft(null);
                if (canScroll(LEFT)) {
                    mArrowLeft.postDelayed(this, LONG_PRESS_REPEAT_DELAY_MILLIS);
                }
            }
        };
        mArrowLeft.setOnClickListener(v -> scrollLeft(v));
        mArrowLeft.setOnLongClickListener(v -> {
            mArrowLeft.removeCallbacks(action);
            action.run();
            return true;
        });
    }

    private void initScrollListener() {
        mScrollListener = new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                updateArrowViews();
            }
        };
        mRecyclerView.addOnScrollListener(mScrollListener);
    }

    private void scrollLeft(@Nullable View view) {
        if (canScroll(LEFT)) {
            GLog.d(TAG, "scrollLeft: " + view);
            if (view != null) {
                AudioManager.getInstance().playConfirmationTone();
            }
            int nextPosition;
            if (isLeftToRight()) {
                int firstPosition = getLinearLayoutManager().findFirstCompletelyVisibleItemPosition();
                if (TextUtils.equals(mDisplayType, Constants.DISPLAY_TYPE_8_4_INCH)) {
                    nextPosition = Math.max(0, firstPosition - mMaxShowItem);
                } else {
                    nextPosition = Math.max(0, firstPosition - 1);
                }
            } else {
                int lastPosition = getLinearLayoutManager().findLastCompletelyVisibleItemPosition();
                int max = mRecyclerView.getAdapter().getItemCount() - 1;
                if (TextUtils.equals(mDisplayType, Constants.DISPLAY_TYPE_8_4_INCH)) {
                    nextPosition = Math.min(max, lastPosition + mMaxShowItem);
                } else {
                    nextPosition = Math.min(max, lastPosition + 1);
                }
            }
            mRecyclerView.smoothScrollToPosition(nextPosition);
        } else {
            notifyCanNotScroll(LEFT);
        }
    }

    private void scrollRight(@Nullable View view) {
        if (canScroll(RIGHT)) {
            GLog.d(TAG, "scrollRight: " + view);
            if (view != null) {
                AudioManager.getInstance().playConfirmationTone();
            }
            int nextPosition;
            if (isLeftToRight()) {
                int lastPosition = getLinearLayoutManager().findLastCompletelyVisibleItemPosition();
                int max = mRecyclerView.getAdapter().getItemCount() - 1;
                if (TextUtils.equals(mDisplayType, Constants.DISPLAY_TYPE_8_4_INCH)) {
                    nextPosition = Math.min(max, lastPosition + mMaxShowItem);
                } else {
                    nextPosition = Math.min(max, lastPosition + 1);
                }
            } else {
                int firstPosition = getLinearLayoutManager().findFirstCompletelyVisibleItemPosition();
                if (TextUtils.equals(mDisplayType, Constants.DISPLAY_TYPE_8_4_INCH)) {
                    nextPosition = Math.max(0, firstPosition - mMaxShowItem);
                } else {
                    nextPosition = Math.max(0, firstPosition - 1);
                }
            }
            mRecyclerView.smoothScrollToPosition(nextPosition);
        } else {
            notifyCanNotScroll(RIGHT);
        }
    }

    private void notifyCanNotScroll(HorizontalScrollDirection direction) {
        GLog.d(TAG, "notifyCanNotScroll: " + direction);
        if (mHorizontalScrollListener != null) {
            mHorizontalScrollListener.canNotScroll();
        }
    }

    private boolean canScroll(HorizontalScrollDirection direction) {
        return mRecyclerView.canScrollHorizontally(direction.get());
    }

    public void updateArrowViews() {
        GLog.d(TAG, "updateArrowViews: ");
        mArrowRight.setSelected(canScroll(RIGHT));
        mArrowLeft.setSelected(canScroll(LEFT));
    }

    public void setHorizontalScrollListener(HorizontalScrollListener horizontalScrollListener) {
        mHorizontalScrollListener = horizontalScrollListener;
    }

    public void setMaxShowItem(int maxShowItem) {
        mMaxShowItem = maxShowItem;
        updateArrowViews();
        updateVisibility();
    }

    private void updateVisibility() {
        GLog.d(TAG, "updateVisibility: ");
        if (mRecyclerView.getAdapter().getItemCount() <= mMaxShowItem) {
            mArrowRight.setVisibility(View.GONE);
            mArrowLeft.setVisibility(View.GONE);
        } else {
            mArrowRight.setVisibility(View.VISIBLE);
            mArrowLeft.setVisibility(View.VISIBLE);
        }
    }

    private void updateTabLayout(int itemPosition) {
        if (TextUtils.equals(mDisplayType, Constants.DISPLAY_TYPE_7_INCH)) {
            mTabLayout.setVisibility(View.GONE);
            return;
        }
        int tabCount = mTabLayout.getTabCount();
        GLog.d(TAG, "updateTabLayout(), tabCount: " + tabCount + ", item position: " + itemPosition);
        int tabIndex = itemPosition / mMaxShowItem;
        mTabLayout.selectTab(mTabLayout.getTabAt(tabIndex));
    }

    private boolean isLeftToRight() {
        return mRecyclerView.getResources().getConfiguration()
                .getLayoutDirection() == View.LAYOUT_DIRECTION_LTR;
    }

    private LinearLayoutManager getLinearLayoutManager() {
        return (LinearLayoutManager) mRecyclerView.getLayoutManager();
    }

    public RecyclerView.AdapterDataObserver getDataObserver() {
        return mAdapterDataObserver;
    }

    public void resetInitialPosition() {

        final int initialPosition = 0;
        GLog.d(TAG, "resetInitialPosition: isLTRDirection=" + isLeftToRight()
                + ", scrollToPosition=" + initialPosition);
        mRecyclerView.scrollToPosition(initialPosition);
    }

    public interface HorizontalScrollListener {
        void canNotScroll();
    }

}
