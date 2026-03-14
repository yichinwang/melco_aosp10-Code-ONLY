/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.controller;

import android.annotation.SuppressLint;
import android.view.MotionEvent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.systemui.service.statusbar.view.OutsideAreaFrameLayout;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com)
 * <p>
 * This class implement iteration on item of recycler view
 * By knob control
 */

@SuppressLint("ClickableViewAccessibility")
public class ItemIteratorController {

    private static final String TAG = ItemIteratorController.class.getSimpleName();
    public static final int UNDEFINED = -1;
    public static final String CHANGE_FOCUS = "_change_focus_";
    public static final String CHANGE_SELECTION = "_change_selection_";
    public static final String CHANGE_TEMP = "_change_temp_";

    @Nullable
    private RecyclerView mRecyclerView;
    private int mFocusedIndex;
    private int mSelectedIndex;
    private OutsideAreaFrameLayout mRootView;
    private OutsideAreaFrameLayout.OnTouchDispatchedListener mOutsideAreaTouchListener;
    private CanNotScrollListener mCanNotScrollListener;
    private SelectableItemsIterator mItemsIterator;
    private boolean mIsReverseDirection = false;
    private int mScrollOffset;

    public ItemIteratorController(@NonNull OutsideAreaFrameLayout outsideAreaView, @NonNull final RecyclerView recyclerView) {
        mFocusedIndex = UNDEFINED;
        mSelectedIndex = UNDEFINED;
        mRootView = outsideAreaView;
        mRecyclerView = recyclerView;
        mScrollOffset = 0;
        initTouchListener();

        mItemsIterator = new SelectableItemsIterator() {
            @Override
            public int getNextIndex(int currentIndex) {
                if (currentIndex == UNDEFINED) {
                    return 0;
                }
                if (mRecyclerView != null && mRecyclerView.getAdapter() != null) {
                    return Math.min(mRecyclerView.getAdapter().getItemCount() - 1, currentIndex + 1);
                }
                return 0;
            }

            @Override
            public int getPreviousIndex(int currentIndex) {
                return Math.max(currentIndex - 1, 0);
            }
        };
    }

    public ItemIteratorController(@NonNull OutsideAreaFrameLayout outsideAreaView, @NonNull final RecyclerView recyclerView,
            SelectableItemsIterator selectableItemsIterator, boolean isReverseDirection) {
        this(outsideAreaView, recyclerView);
        mItemsIterator = selectableItemsIterator;
        mIsReverseDirection = isReverseDirection;
    }

    public void setScrollOffset(int scrollOffset) {
        mScrollOffset = scrollOffset;
    }

    private void initTouchListener() {
        mOutsideAreaTouchListener = (event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                unSelectAndUnsubscribe();
            }
        };
    }

    private void moveRightUI() {
        moveDirection(HorizontalScrollDirection.RIGHT);
    }

    private void moveLeftUI() {
        moveDirection(HorizontalScrollDirection.LEFT);
    }

    private void moveDirection(HorizontalScrollDirection direction) {
        GLog.d(TAG,"moveDirectionUI: " + direction);
        subscribeAllListener();
        int newSelection = getNewFocusedIndex(direction);
        if (newSelection != mFocusedIndex) {
            int oldSelection = mFocusedIndex;
            mFocusedIndex = newSelection;
            updateFocusedView(oldSelection);
            if (mRecyclerView != null) {
                scrollIfNeeded();
            }
            updateFocusedView(mFocusedIndex);
        }
    }

    private void tuneKnowBrowseEnter() {
        if (mFocusedIndex < 0) {
            GLog.d(TAG, "tuneKnowBrowseEnter: invalid index=" + mFocusedIndex);
            return;
        }
        boolean isClickable = mItemsIterator.isClickableIndex(mFocusedIndex);
        GLog.d(TAG, "tuneKnowBrowseEnter : " + mFocusedIndex + ",isClickable=" + isClickable);
        if (mRecyclerView != null && mFocusedIndex != UNDEFINED && isClickable) {
            RecyclerView.ViewHolder viewHolder;
            viewHolder = mRecyclerView.findViewHolderForAdapterPosition(mFocusedIndex);
            mSelectedIndex = mFocusedIndex;
            mFocusedIndex = UNDEFINED;
            if (viewHolder != null && viewHolder.itemView.isEnabled()) {
                updateSelectedView(mSelectedIndex);
                viewHolder.itemView.performClick();
            }
        }
    }

    private void tuneKnobReleaseEnter() {
        if (mSelectedIndex < 0) {
            GLog.d(TAG, "tuneKnobReleaseEnter: invalid index=" + mSelectedIndex);
            return;
        }
        unSelect();
    }

    private void notifyCanNotScroll() {
        GLog.d(TAG, "notifyCanNotScroll: ");
        if (mCanNotScrollListener != null) {
            mCanNotScrollListener.canNotScroll();
        }
    }

    private int getNewFocusedIndex(HorizontalScrollDirection direction) {
        int newSelection;
        if (mFocusedIndex == UNDEFINED) {
            newSelection = mItemsIterator.getNextIndex(mFocusedIndex);
        } else {
            boolean isNext = (direction == HorizontalScrollDirection.RIGHT && !mIsReverseDirection)
                    || (direction == HorizontalScrollDirection.LEFT && mIsReverseDirection);
            if (isNext) {
                newSelection = mItemsIterator.getNextIndex(mFocusedIndex);
            } else {
                newSelection = mItemsIterator.getPreviousIndex(mFocusedIndex);
            }
        }
        if (newSelection == mFocusedIndex) {
            notifyCanNotScroll();
        }
        return newSelection;
    }

    private void subscribeAllListener() {
        if (mFocusedIndex != UNDEFINED) {
            return;
        }
        if (mRootView != null) {
            mRootView.setOnTouchDispatchedListener(mOutsideAreaTouchListener);
        }
    }

    private void scrollIfNeeded() {
        final RecyclerView.LayoutManager layoutManager = mRecyclerView.getLayoutManager();
        int minPosition;
        int maxPosition;
        if (layoutManager instanceof LinearLayoutManager) {
            final LinearLayoutManager linearLayoutManager = (LinearLayoutManager) layoutManager;
            minPosition = linearLayoutManager.findFirstCompletelyVisibleItemPosition();
            maxPosition = linearLayoutManager.findLastCompletelyVisibleItemPosition();
            if (mFocusedIndex < minPosition) {
                mRecyclerView.stopScroll();
                mRecyclerView.smoothScrollToPosition(mFocusedIndex - mScrollOffset);
            } else if (maxPosition < mFocusedIndex){
                mRecyclerView.stopScroll();
                mRecyclerView.smoothScrollToPosition(mFocusedIndex + mScrollOffset);
            }
        }
    }

    public void clear() {
        GLog.d(TAG,"clear:");
        unsubscribeAllListener();
        mRecyclerView = null;
        mRootView = null;
    }

    private void unsubscribeAllListener() {
        if (mRootView != null) {
            mRootView.setOnTouchDispatchedListener(null);
        }
    }

    public void unSelectAndUnsubscribe() {
        GLog.d(TAG, "unSelectAndUnsubscribe,mFocusedIndex=" + mFocusedIndex
                + ",mSelectedIndex=" + mSelectedIndex);
        unFocus();
        unSelect();
        unsubscribeAllListener();
    }

    private void unFocus() {
        GLog.d(TAG,"unFocus:" + mFocusedIndex);
        if (mFocusedIndex != UNDEFINED) {
            final int oldFocusedItem = mFocusedIndex;
            mFocusedIndex = UNDEFINED;
            updateFocusedView(oldFocusedItem);
        }
    }

    private void unSelect() {
        GLog.d(TAG,"unSelect:" + mSelectedIndex);
        if (mSelectedIndex != UNDEFINED) {
            final int oldSelectedItem = mSelectedIndex;
            mSelectedIndex = UNDEFINED;
            updateSelectedView(oldSelectedItem);
        }
    }

    private void updateFocusedView(int position) {
        if (mRecyclerView != null) {
            RecyclerView.Adapter adapter = mRecyclerView.getAdapter();
            adapter.notifyItemChanged(position, CHANGE_FOCUS);
        }
    }

    private void updateSelectedView(int position) {
        if (mRecyclerView != null) {
            RecyclerView.Adapter adapter = mRecyclerView.getAdapter();
            adapter.notifyItemChanged(position, CHANGE_SELECTION);
        }
    }

    public boolean isFocused(int position) {
        return mFocusedIndex == position;
    }

    public boolean isSelected(int position) {
        return mSelectedIndex == position;
    }

    public void moveRight() {
        mRootView.post(this::moveRightUI);
    }

    public void moveLeft() {
        mRootView.post(this::moveLeftUI);
    }

    public void pressEnter() {
        mRootView.post(this::tuneKnowBrowseEnter);
    }

    public void releaseEnter() {
        mRootView.post(this::tuneKnobReleaseEnter);
    }

    public void setCanNotScrollListener(CanNotScrollListener canNotScrollListener) {
        mCanNotScrollListener = canNotScrollListener;
    }

    public interface CanNotScrollListener {
        void canNotScroll();
    }

    public interface SelectableItemsIterator {
        int getNextIndex(int currentIndex);

        int getPreviousIndex(int currentIndex);

        default boolean isClickableIndex(int index) {
            return true;
        }
    }
}


