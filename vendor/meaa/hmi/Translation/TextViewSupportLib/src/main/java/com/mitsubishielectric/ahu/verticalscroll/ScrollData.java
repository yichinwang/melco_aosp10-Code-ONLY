/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package  com.mitsubishielectric.ahu.verticalscroll;

import androidx.recyclerview.widget.RecyclerView;
import android.view.View;

/**
 * Created by sergii.muzychuk@globallogic.com on 25.06.21.
 */
public class ScrollData {

    private RecyclerView mRecyclerView;
    private View mScrollContainer;
    private View mRootView;
    private int mVisibleItemForGrid;
    private boolean mIsUseInternalScrollBar;
    private boolean mIsContentHide;
    private boolean mIsTimeDelayedScrollbarVisibility;
    private int mHeightItemWithDimens;
    private int mMarginItem;
    private boolean mDisableScrollBar;

    private int mStartDistanceOffset;

    ScrollData(View rootView, View scrollContainer, RecyclerView recyclerView,
                      int visibleItemForGrid,
                      boolean isUseInternalScrollBar,
                      boolean isContentHide,
                      boolean isTimeDelayedScrollbarVisibility,
                      int heightItemWithDimens,
                      int marginItem,
                      boolean disableScrollBar,
                      int startDistanceOffset) {
        mRootView = rootView;
        mScrollContainer = scrollContainer;
        mRecyclerView = recyclerView;
        mVisibleItemForGrid = visibleItemForGrid;
        mIsUseInternalScrollBar = isUseInternalScrollBar;
        mIsContentHide = isContentHide;
        mIsTimeDelayedScrollbarVisibility = isTimeDelayedScrollbarVisibility;
        mHeightItemWithDimens = heightItemWithDimens;
        mMarginItem = marginItem;
        mDisableScrollBar = disableScrollBar;
        mStartDistanceOffset = startDistanceOffset;
    }

    public RecyclerView getRecyclerView() {
        return mRecyclerView;
    }

    public View getRootView() {
        return mRootView;
    }

    public boolean isUseInternalScrollBar() {
        return mIsUseInternalScrollBar;
    }

    public boolean isContentHide() {
        return mIsContentHide;
    }

    public boolean isTimeDelayedScrollbarVisibility() {
        return mIsTimeDelayedScrollbarVisibility;
    }

    public int getHeightItemWithDimens() {
        return mHeightItemWithDimens;
    }

    public int getMarginItem() {
        return mMarginItem;
    }

    public View getScrollContainer() {
        return mScrollContainer;
    }

    public int getVisibleItemForGrid() {
        return mVisibleItemForGrid;
    }

    public boolean isScrollBarDisabled() {
        return mDisableScrollBar;
    }

    public int getStartDistanceOffset() {
        return mStartDistanceOffset;
    }

    public static class ScrollDataBuilder {
        private RecyclerView mRecyclerView;
        private View mScrollContainer;
        private View mRootView;
        private int mVisibleItemForGrid = 1;
        private boolean mIsUseInternalScrollBar;
        private boolean mIsContentHide;
        private boolean mIsTimeDelayedScrollbarVisibility;
        private int mHeightItemWithDimens;
        private int mMarginItem = 0;
        private boolean mDisabledScrollBar;
        private int mStartDistanceOffset;

        public ScrollDataBuilder setRecyclerView(RecyclerView recyclerView) {
            mRecyclerView = recyclerView;
            return this;
        }

        public ScrollDataBuilder setScrollContainer(View scrollContainer) {
            mScrollContainer = scrollContainer;
            return this;
        }

        public ScrollDataBuilder setRootView(View rootView) {
            mRootView = rootView;
            return this;
        }

        public ScrollDataBuilder setVisibleItemForGrid(int visibleItemForGrid) {
            mVisibleItemForGrid = visibleItemForGrid;
            return this;
        }

        public ScrollDataBuilder setIsUseInternalScrollBar(boolean isUseInternalScrollBar) {
            mIsUseInternalScrollBar = isUseInternalScrollBar;
            return this;
        }

        public ScrollDataBuilder setContentHide(boolean contentHide) {
            mIsContentHide = contentHide;
            return this;
        }

        public ScrollDataBuilder setIsTimeDelayedScrollbarVisibility(boolean timeDelayedScrollbarVisibility) {
            mIsTimeDelayedScrollbarVisibility = timeDelayedScrollbarVisibility;
            return this;
        }

        public ScrollDataBuilder setHeightItemWithDimens(int heightItemWithDimens) {
            mHeightItemWithDimens = heightItemWithDimens;
            return this;
        }

        public ScrollDataBuilder setMarginItem(int marginItem) {
            mMarginItem = marginItem;
            return this;
        }

        public ScrollDataBuilder setDisableScrollBarStatus(boolean status) {
            mDisabledScrollBar = status;
            return this;
        }

        public ScrollDataBuilder setStartDistanceOffset(int value) {
            mStartDistanceOffset = value;
            return this;
        }

        public ScrollData build() {
            if (mRootView == null || mScrollContainer == null || mRecyclerView == null) {
                throw new IllegalArgumentException();
            }
            return new ScrollData(mRootView, mScrollContainer, mRecyclerView,
                    mVisibleItemForGrid,
                    mIsUseInternalScrollBar,
                    mIsContentHide,
                    mIsTimeDelayedScrollbarVisibility,
                    mHeightItemWithDimens,
                    mMarginItem,
                    mDisabledScrollBar,
                    mStartDistanceOffset);
        }
    }
}
