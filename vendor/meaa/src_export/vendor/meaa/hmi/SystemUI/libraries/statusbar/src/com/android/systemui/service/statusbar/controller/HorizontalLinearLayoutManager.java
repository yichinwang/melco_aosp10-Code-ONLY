/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.controller;

import android.content.Context;
import android.graphics.PointF;
import android.util.DisplayMetrics;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSmoothScroller;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 *
 * @hide
 */
public final class HorizontalLinearLayoutManager extends LinearLayoutManager {

    private static final float SCROLL_DURATIONS_MS = 500f;

    public HorizontalLinearLayoutManager(Context context) {
        super(context, RecyclerView.HORIZONTAL, false);
    }

    @Override
    public void smoothScrollToPosition(RecyclerView recyclerView, RecyclerView.State state,
                                       int position) {
        final RecyclerView.SmoothScroller smoothScroller = new
                HorizontalSmoothScroller(recyclerView.getContext(), recyclerView);
        smoothScroller.setTargetPosition(position);
        startSmoothScroll(smoothScroller);
    }

    private class HorizontalSmoothScroller extends LinearSmoothScroller {
        private final RecyclerView mRecyclerView;

        public HorizontalSmoothScroller(Context context, RecyclerView recyclerView) {
            super(context);
            mRecyclerView = recyclerView;
        }

        @Override
        protected float calculateSpeedPerPixel(DisplayMetrics displayMetrics) {
            return SCROLL_DURATIONS_MS / mRecyclerView.computeHorizontalScrollRange();
        }

        @Override
        public PointF computeScrollVectorForPosition(int targetPosition) {
            return HorizontalLinearLayoutManager.this
                    .computeScrollVectorForPosition(targetPosition);
        }

        @Override
        protected int getVerticalSnapPreference() {
            return SNAP_TO_START;
        }
    }
}