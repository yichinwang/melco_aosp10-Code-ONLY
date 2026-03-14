/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.data.view;

import android.content.Context;
import android.util.AttributeSet;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.lib.commonappdrawer.fragments.IDisableScrollLayoutManager;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */
public class AppsLinearLayoutManager extends LinearLayoutManager implements IDisableScrollLayoutManager {
    private OnLayoutCompletedListener mOnLayoutCompletedListener;
    private boolean mIsCanScrollVertically = true;

    public AppsLinearLayoutManager(Context context) {
        super(context);
    }

    public AppsLinearLayoutManager(Context context, int orientation, boolean reverseLayout) {
        super(context, orientation, reverseLayout);
    }

    public AppsLinearLayoutManager(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    @Override
    public boolean canScrollVertically() {
        return mIsCanScrollVertically;
    }

    @Override
    public void enableScroll(boolean isEnableScroll) {
        mIsCanScrollVertically = isEnableScroll;
    }

    @Override
    public void onLayoutCompleted(RecyclerView.State state) {
        super.onLayoutCompleted(state);
        if (mOnLayoutCompletedListener != null) {
            mOnLayoutCompletedListener.onLayoutCompleted();
        }
    }

    public void setOnLayoutCompletedListener(OnLayoutCompletedListener listener) {
        mOnLayoutCompletedListener = listener;
    }

    public interface OnLayoutCompletedListener {
        void onLayoutCompleted();
    }
}
