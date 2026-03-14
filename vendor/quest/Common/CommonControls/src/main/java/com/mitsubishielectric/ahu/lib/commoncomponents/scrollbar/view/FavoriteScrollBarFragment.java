/**
 * @file FavoriteScrollBarFragment.java
 * @brief This class creates a Scrollbar up and down stepper
 * implementation with scrubber. only for phone favorite screen in 8.4" and 10.1L"
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Shanoojpp
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class FavoriteScrollBarFragment extends ScrollBarFragment {


    @Override
    protected int getDecreaseStepValueByOneStep() {
        int position;
        int lastPosition;
        if (mIsGridLayoutManager) {
            lastPosition = mGridLayoutManager.findLastCompletelyVisibleItemPosition();
            if (lastPosition == RecyclerView.NO_POSITION) {
                lastPosition = mGridLayoutManager.findLastVisibleItemPosition();
                position = lastPosition;
            } else if ((lastPosition + CommonControlConstants.CONST_ONE) >= mRecyclerView.getAdapter().getItemCount()) {
                position = mRecyclerView.getAdapter().getItemCount() - CommonControlConstants.CONST_ONE;
            } else {
                position = lastPosition + CommonControlConstants.CONST_ONE;
            }
        } else {
            position = mLinearLayoutManager.findLastCompletelyVisibleItemPosition() + 1;
            if (position >= mRecyclerView.getAdapter().getItemCount()) {
                position = mRecyclerView.getAdapter().getItemCount() - 1;
            }
        }
        return position;
    }

    @Override
    public void updateUpDownVisibility(GridLayoutManager layoutManager, int listItemCount) {
        TraceLog.entryLog();
        int position = layoutManager.findFirstCompletelyVisibleItemPosition();
        int mLastVisible = layoutManager.findLastCompletelyVisibleItemPosition();
        if (isUpAndDownButtonVisible()) {
            updateVisibility(position, mLastVisible, listItemCount);
        }

        if (listItemCount <= 4) {
            hideScrollBar();
        } else {
            showScrollBar();
        }
        TraceLog.exitLog();
    }

    @Override
    public int onScrollComplete(RecyclerView recyclerView) {
        TraceLog.entryLog();
        this.mRecyclerView = recyclerView;
        int displacement = getThumbPosition(recyclerView);
        if (!mScrollBar.getTouchStatus()) {
            mScrollBar.setProgress(displacement);
            mCurrentProgress = displacement;
        }

        if (mIsTenPointOneP) {
            showScrollBar();
            setScrollbarVisibilityForTenPintOne();
        }
        TraceLog.exitLog();
        return displacement;
    }

    @Override
    public int onScrollComplete(RecyclerView recyclerView, int dy) {
        TraceLog.entryLog();
        this.mRecyclerView = recyclerView;
        int thumbPosition = 0;
        if (dy == 0) {
            thumbPosition = getThumbPosition(recyclerView);
        } else {
            mRecycleViewDy = mRecycleViewDy + dy;
            int max = recyclerView.computeVerticalScrollRange()
                    - recyclerView.computeVerticalScrollExtent();
            if (mRecycleViewDy > max) {
                mRecycleViewDy = max;
            }

            int position;
            int lastPosition;
            thumbPosition = (mRecycleViewDy * TOTAL_PROGRESS) / max;
            mLayoutManager = recyclerView.getLayoutManager();
            if (mLayoutManager instanceof GridLayoutManager) {
                mGridLayoutManager = (GridLayoutManager) mLayoutManager;
                position = mGridLayoutManager.findFirstVisibleItemPosition();
                lastPosition = mGridLayoutManager.findLastCompletelyVisibleItemPosition() + CONSTANT_ONE;
                if (position != RecyclerView.NO_POSITION) {
                    if (lastPosition == recyclerView.getAdapter().getItemCount()) {
                        thumbPosition = TOTAL_PROGRESS;
                    }
                }
            }
            if (thumbPosition < 0) {
                thumbPosition = getThumbPosition(recyclerView);
            }
        }

        if (!mScrollBar.getTouchStatus()) {
            mScrollBar.setProgress(thumbPosition);
            mCurrentProgress = thumbPosition;
        }
        if (mIsTenPointOneP) {
            showScrollBar();
            setScrollbarVisibilityForTenPintOne();
        }
        TraceLog.exitLog();
        return thumbPosition;
    }

    @Override
    protected void enableDisableUpDownButton(int buttonIndicator, boolean status) {
        TraceLog.entryLog();
        switch (buttonIndicator) {
            case CommonControlConstants.UP_BUTTON:
                mUpButtonStatus = status;
                if (!mDownButtonStatus) {
                    mDownButtonStatus = CommonControlConstants.TRUE;
                }
                if (!mSeekBarStatus) {
                    mSeekBarStatus = CommonControlConstants.TRUE;
                }
                break;
            case CommonControlConstants.DOWN_BUTTON:
                mDownButtonStatus = status;
                if (!mUpButtonStatus) {
                    mUpButtonStatus = CommonControlConstants.TRUE;
                }
                if (!mSeekBarStatus) {
                    mSeekBarStatus = CommonControlConstants.TRUE;
                }
                break;
            case CommonControlConstants.UP_DOWN_BUTTON:
                mUpButtonStatus = status;
                mDownButtonStatus = status;
                mSeekBarStatus = status;
                break;
            default:
                mUpButtonStatus = mDownButtonStatus = status;
                break;
        }

        // disable/ enable up button
        mUpButton.setBackground(mUpButtonStatus
                ? getActivity().getResources()
                .getDrawable(hmi.common.resources.R.drawable.scroll_bar_bt_bg) :
                getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.scroll_bar_bt_bg_disabled));
        mUpButton.setImageResource(mUpButtonStatus
                ? hmi.common.resources.R.drawable.ic_arrow_up_40 :
                hmi.common.resources.R.drawable.ic_arrow_up_disabled_40);

        // disable/ enable down button
        mDownButton.setBackground(mDownButtonStatus
                ? getActivity().getResources()
                .getDrawable(hmi.common.resources.R.drawable.scroll_bar_bt_bg) :
                getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.scroll_bar_bt_bg_disabled));
        mDownButton.setImageResource(mDownButtonStatus
                ? hmi.common.resources.R.drawable.ic_arrow_down_40 :
                hmi.common.resources.R.drawable.ic_arrow_down_disabled_40);

        TraceLog.exitLog();

    }

    @Override
    public int getThumbPosition(RecyclerView recyclerView) {
        int position;
        int lastPosition;
        int displacement = CONSTANT_ZERO;
        mItemCount = recyclerView.getAdapter().getItemCount();
        mLayoutManager = recyclerView.getLayoutManager();
        if (mLayoutManager instanceof GridLayoutManager) {
            mGridLayoutManager = (GridLayoutManager) mLayoutManager;
            position = mGridLayoutManager.findFirstVisibleItemPosition();
            lastPosition = mGridLayoutManager.findLastCompletelyVisibleItemPosition() + CONSTANT_ONE;
            if (lastPosition - position > mGridLayoutManager.getSpanCount()) {
                position = lastPosition - mGridLayoutManager.getSpanCount();
            }
        } else {
            mLinearLayoutManager = (LinearLayoutManager) mLayoutManager;
            position = mLinearLayoutManager.findFirstCompletelyVisibleItemPosition();
            lastPosition = mLinearLayoutManager.findLastCompletelyVisibleItemPosition() + CONSTANT_ONE;
        }
        if (position != RecyclerView.NO_POSITION) {
            if (lastPosition == recyclerView.getAdapter().getItemCount()) {
                displacement = TOTAL_PROGRESS;
            } else {
                displacement = (TOTAL_PROGRESS * position) / recyclerView.getAdapter().getItemCount();
            }
        }
        return displacement;
    }
}
