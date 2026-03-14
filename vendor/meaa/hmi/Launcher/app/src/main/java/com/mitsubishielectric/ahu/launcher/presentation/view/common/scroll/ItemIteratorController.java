/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll;

import android.annotation.SuppressLint;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Locale;

/**
 * Created by Veronika Antonenko (veronika.antonenko@globallogic.com)
 * <p>
 * This class implements iteration on item of recycler view
 * By knob control
 */

@SuppressLint("ClickableViewAccessibility")
public class ItemIteratorController {

    private static final String TAG = ItemIteratorController.class.getSimpleName();
    public static final int UNDEFINED = -1;
    public static final String CHANGE_SELECTION = "_change_selection_";
    private static final int IDLE_STATE_COUNT_ON_SMOOTH_SCROLL = 2;
    private int mSelectedItem;

    @Nullable
    private RecyclerView mRecyclerView;
    private View mView;
    private RecyclerView.SimpleOnItemTouchListener mTouchListener;
    private CanNotScrollListener mCanNotScrollListener;
    private RecyclerView.OnScrollListener mOnScrollListener;
    private int mInnerIdleStateCount;
    private SelectableItemsIterator mItemsIterator;
    private boolean mIsScrollEnabled = true;

    public ItemIteratorController(@NonNull View rootView, @NonNull final RecyclerView recyclerView) {
        mSelectedItem = UNDEFINED;
        mView = rootView;
        mRecyclerView = recyclerView;
        initScrollListener();
        initTouchListener();
        mItemsIterator = new SelectableItemsIterator() {
            @Override
            public int getNextIndex(int currentIndex) {
                if (mSelectedItem == UNDEFINED) {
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

    public ItemIteratorController(@NonNull View rootView, @NonNull final RecyclerView recyclerView,
                                  SelectableItemsIterator itemsIterator) {
        this(rootView, recyclerView);
        mItemsIterator = itemsIterator;
    }

    public void setScrollEnabled(boolean isEnabled) {
        mIsScrollEnabled = isEnabled;
    }

    private void initTouchListener() {
        mTouchListener = new RecyclerView.SimpleOnItemTouchListener() {
            @Override
            public boolean onInterceptTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
                unselectAndUnsubscribe();
                return false;
            }
        };
    }

    private void initScrollListener() {
        mOnScrollListener = new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (mIsScrollEnabled) {
                    GLog.d(TAG, String.format(Locale.US,
                            "onScrollStateChanged: newState = %d; mIsInnerIdleStateCount = %d",
                            newState, mInnerIdleStateCount));
                    if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                        if (mInnerIdleStateCount > 0) {
                            --mInnerIdleStateCount;
                        }
                    } else if (mInnerIdleStateCount == 0) {
                        unselectAndUnsubscribe();
                    } else {
                        //do nothing - SonarCube requirement to keep "else" branch
                    }
                }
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
        if (mRecyclerView == null) {
            return;
        }
        if (mIsScrollEnabled) {
            if (mInnerIdleStateCount == IDLE_STATE_COUNT_ON_SMOOTH_SCROLL) {
                GLog.d(TAG, "moveDirectionUI: SKIP; mInnerIdleStateCount: "
                        + mInnerIdleStateCount);
                return;
            }
        } else if (mRecyclerView.getScrollState() != RecyclerView.SCROLL_STATE_IDLE) {
            return;
        }
        mRecyclerView.stopScroll();
        subscribeAllListeners();
        int newSelection = getNewSelectionIndex(direction);
        if (newSelection != mSelectedItem) {
            int oldSelection = mSelectedItem;
            mSelectedItem = newSelection;
            updateSelectionView(oldSelection);
            if (mIsScrollEnabled && isNeedScroll()) {
                mInnerIdleStateCount = IDLE_STATE_COUNT_ON_SMOOTH_SCROLL;
                mRecyclerView.smoothScrollToPosition(mSelectedItem);
            }
            updateSelectionView(mSelectedItem);
        } else {
            notifyCanNotScroll();
        }
    }

    private void tuneKnobBrowseEnter() {
        GLog.d(TAG, "tuneKnobBrowseEnter : " + mSelectedItem);
        if (mRecyclerView != null && mSelectedItem != UNDEFINED) {
            RecyclerView.ViewHolder viewHolder;
            viewHolder = mRecyclerView.findViewHolderForAdapterPosition(mSelectedItem);
            if (viewHolder != null && viewHolder.itemView.isEnabled()) {
                viewHolder.itemView.performClick();
            }
        }
    }

    private void notifyCanNotScroll() {
        GLog.d(TAG, "notifyCanNotScroll: ");
        if (mCanNotScrollListener != null) {
            mCanNotScrollListener.canNotScroll();
        }
    }

    private int getNewSelectionIndex(HorizontalScrollDirection direction) {
        int newSelection = mSelectedItem;
        if (direction == HorizontalScrollDirection.LEFT) {
            newSelection = mItemsIterator.getPreviousIndex(mSelectedItem);
        } else if (direction == HorizontalScrollDirection.RIGHT) {
            newSelection = mItemsIterator.getNextIndex(mSelectedItem);
        } else {
            notifyCanNotScroll();
        }
        return newSelection;
    }

    private void subscribeAllListeners() {
        if (mSelectedItem != UNDEFINED) {
            return;
        }
        if (mRecyclerView != null) {
            mRecyclerView.addOnScrollListener(mOnScrollListener);
            mRecyclerView.addOnItemTouchListener(mTouchListener);
        }
    }

    private boolean isNeedScroll() {
        if (mRecyclerView == null) {
            return false;
        }
        final RecyclerView.LayoutManager layoutManager = mRecyclerView.getLayoutManager();
        if (layoutManager instanceof LinearLayoutManager) {
            final LinearLayoutManager linearLayoutManager = (LinearLayoutManager) layoutManager;
            final int minPosition = linearLayoutManager.findFirstCompletelyVisibleItemPosition();
            final int maxPosition = linearLayoutManager.findLastCompletelyVisibleItemPosition();

            return mSelectedItem < minPosition || maxPosition < mSelectedItem;
        }
        return false;
    }

    public void clear() {
        GLog.d(TAG, "clear:");
        if (mRecyclerView != null) {
            mRecyclerView.removeOnItemTouchListener(mTouchListener);
            mRecyclerView = null;
        }
        if (mView != null) {
            mView.setOnTouchListener(null);
            mView = null;
        }
    }

    private void unsubscribeAllListener() {
        if (mView != null) {
            mView.setOnTouchListener(null);
        }
        if (mRecyclerView != null) {
            mRecyclerView.setOnTouchListener(null);
            mRecyclerView.removeOnScrollListener(mOnScrollListener);
        }
    }

    public void unselectAndUnsubscribe() {
        if (mSelectedItem != UNDEFINED) {
            final int oldSelectedItem = mSelectedItem;
            mSelectedItem = UNDEFINED;
            unsubscribeAllListener();
            updateSelectionView(oldSelectedItem);
        }
    }

    private void updateSelectionView(int position) {
        if (mRecyclerView != null) {
            RecyclerView.Adapter adapter = mRecyclerView.getAdapter();
            adapter.notifyItemChanged(position, CHANGE_SELECTION);
        }
    }

    public boolean isSelected(int position) {
        return mSelectedItem == position;
    }

    public void moveRight() {
        mView.post(this::moveRightUI);
    }

    public void moveLeft() {
        mView.post(this::moveLeftUI);
    }

    public void pressEnter() {
        mView.post(this::tuneKnobBrowseEnter);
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
    }
}
