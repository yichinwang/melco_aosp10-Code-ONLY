/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.controllers;

import android.annotation.SuppressLint;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import android.view.MotionEvent;
import android.view.View;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import com.mitsubishielectric.ahu.lib.commonappdrawer.ServiceConnectionManager;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.ConstraintLayoutOuterTouch;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.adapters.BaseIteratorAdapter.CHANGE_SELECTION;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com)
 * <p>
 * This class implement iteration on item of recycler view
 * By knob control
 */

@SuppressLint("ClickableViewAccessibility")
public class ItemIteratorController implements ServiceConnectionManager.ExternalKnobInputCallback {

    private static final String TAG = ItemIteratorController.class.getSimpleName();
    private static final int EMPTY_COUNT = 0;
    public static final int UNDEFINED = -1;
    private final Handler mHandlerMainThread;
    private IteratorConfig mIteratorConfig;
    private boolean mActiveState = true;

    @Nullable
    private RecyclerView mRecyclerView;
    private int mSelectedItem;
    private View mView;
    private ConstraintLayoutOuterTouch.OnTouchDispatchedListener mOutsideAreaTouchListener;
    private int mCurrentRow = -1;

    public ItemIteratorController(@NonNull View rootView, @NonNull final RecyclerView recyclerView) {
        mHandlerMainThread = new Handler(Looper.getMainLooper());
        mSelectedItem = UNDEFINED;
        mView = rootView;
        mRecyclerView = recyclerView;
        initTouchListener();
    }

    private void moveForward() {
        subscribeTouchListener();
        GLog.i(TAG, "moveForward: ");
        updateSelectionView(mSelectedItem);
        increaseSelection();
        forceSelectView();
    }

    private void moveBackward() {
        subscribeTouchListener();
        GLog.d(TAG,"moveBackward: ");
        updateSelectionView(mSelectedItem);
        decreaseSelection();
        forceSelectView();
    }

    private void tuneKnowBrowseEnter() {
        subscribeTouchListener();
        GLog.d(TAG, "tuneKnowBrowseEnter : " + mSelectedItem);
        if (!mActiveState) return;
        if (mRecyclerView != null && mSelectedItem != UNDEFINED) {
            RecyclerView.ViewHolder viewHolder;
            viewHolder = mRecyclerView.findViewHolderForAdapterPosition(mSelectedItem);
            if (viewHolder != null && viewHolder.itemView.isEnabled()) {
                viewHolder.itemView.performClick();
            }
        }
    }

    private boolean isSkipProcess() {
        return mRecyclerView == null || mRecyclerView.getAdapter().getItemCount() == EMPTY_COUNT;
    }

    private void increaseSelection() {
        if (!mActiveState) return;
        mSelectedItem = mIteratorConfig.getSelectableItemsIterator().getNextIndex(mSelectedItem);
    }

    private void decreaseSelection() {
        if (!mActiveState) return;
        mSelectedItem = mIteratorConfig.getSelectableItemsIterator().
                getPreviousIndex(mSelectedItem);
    }

    private void forceSelectView() {
        GLog.w(TAG, "forceSelectView");
        if (isSkipProcess()) {
            return;
        }
        GLog.d(TAG, "forceSelectView: " + mSelectedItem);
        scrollIfNeeded();
        updateSelectionView(mSelectedItem);
    }

    private void scrollIfNeeded() {
        int row = (mSelectedItem / mIteratorConfig.getMaxItemInColumn());
        if (mCurrentRow != row) {
            mCurrentRow = row;
            mRecyclerView.stopScroll();
            mRecyclerView.smoothScrollToPosition(
                    mCurrentRow * mIteratorConfig.getMaxItemInColumn());
        }
    }

    @Override
    public void tuneKnobLeftRotation() {
        mHandlerMainThread.post(this::moveBackward);
    }

    @Override
    public void tuneKnobBrowserEnter() {
        mHandlerMainThread.post(this::tuneKnowBrowseEnter);
    }

    @Override
    public void tuneKnobRightRotation() {
        mHandlerMainThread.post(this::moveForward);
    }

    public void clear() {
        GLog.d(TAG,"clear:");
        unsubscribeTouchListener();
        if (mRecyclerView != null) {
            mRecyclerView.setOnTouchListener(null);
            mRecyclerView = null;
        }
        if (mView != null) {
            mView.setOnTouchListener(null);
            mView = null;
        }
    }

    private void unsubscribeOnTouchListener() {
        if (mView != null) {
            mView.setOnTouchListener(null);
        }
        if (mRecyclerView != null) {
            mRecyclerView.setOnTouchListener(null);
        }
    }

    public void unSelectAndUnsubscribe() {
        if (mSelectedItem != UNDEFINED) {
            updateSelectionView(mSelectedItem);
            mSelectedItem = UNDEFINED;
            mCurrentRow = -1;
            unsubscribeOnTouchListener();
        }
    }

    private void updateSelectionView(int position) {
        if (mRecyclerView != null) {
            RecyclerView.Adapter adapter = mRecyclerView.getAdapter();
            mRecyclerView.post(() -> adapter.notifyItemChanged(position, CHANGE_SELECTION));
        }
    }

    public int getSelected() {
        return mSelectedItem;
    }

    public void setItemIteratorConfig(IteratorConfig iteratorConfig) {
        mIteratorConfig = iteratorConfig;
    }

    public void setActiveState(boolean activeState) {
        mActiveState = activeState;
    }

    private void initTouchListener() {
        mOutsideAreaTouchListener = (event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                unSelectAndUnsubscribe();
            }
        };
    }

    private void subscribeTouchListener() {
        if (mView != null && mView instanceof ConstraintLayoutOuterTouch) {
            ((ConstraintLayoutOuterTouch)mView).setOnTouchDispatchedListener(mOutsideAreaTouchListener);
        }
    }

    private void unsubscribeTouchListener() {
        if (mView != null && mView instanceof ConstraintLayoutOuterTouch) {
            ((ConstraintLayoutOuterTouch)mView).setOnTouchDispatchedListener(null);
        }
    }

    public int getCurrentMaxColumns() {
        if (mIteratorConfig == null) return 0;
        return mIteratorConfig.getMaxItemInColumn();
    }
}


