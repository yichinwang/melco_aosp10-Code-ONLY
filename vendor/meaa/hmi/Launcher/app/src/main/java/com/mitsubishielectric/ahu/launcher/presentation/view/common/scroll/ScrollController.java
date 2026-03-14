/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll;

import androidx.annotation.NonNull;
import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RectShape;
import android.os.Handler;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.SeekBar;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import static com.mitsubishielectric.ahu.launcher.presentation.LauncherApp.getContext;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 10/03/20.
 *
 * Scroll Controller controls VerticalScrollBar camouflage,
 * RecyclerView accepts callback from hardware scroll knobs
 */

public class ScrollController extends RecyclerView.OnScrollListener {

    private static final String TAG = ScrollController.class.getSimpleName();

    private static final int TIME_TO_WAIT = 5000;
    private static final int SCROLL_BAR_THUMB_OFFSET = 0;
    private static final int SCROLL_BAR_THUMB_WIDTH = 8;
    private final static float INTERPOLATOR_FACTOR = 0.5F;

    private static final int DIRECTION_UP = -1;
    private static final int DIRECTION_DOWN = 1;

    private static final float ARROW_DISABLED = 0.3F;
    private static final float ARROW_ENABLED = 1.0F;

    private final ShapeDrawable mThumb = new ShapeDrawable(new RectShape());
    private final Handler mHandlerHideScrollBar = new Handler();
    private RecyclerView.AdapterDataObserver mAdapterDataObserver;
    private GridLayoutManager mGridLayoutManager;
    private LinearLayoutManager mLinearLayoutManager;
    private VerticalScrollBar mScrollBar;
    private RecyclerView mRecyclerView;
    private ImageView mArrowDown;
    private ImageView mArrowUp;

    private boolean mScrollbarVisibility;
    private int mRangeRV;
    private int mHeightItemWithDimens;
    private int mMarginItem;
    private int mVisibleCount;
    private Runnable mHideScrollBarRunnable;
    private ViewTreeObserver.OnGlobalLayoutListener mTreeObserveListener;
    private SeekBar.OnSeekBarChangeListener mSeekBarChangeListener;

    ScrollController() {
        initDataObserver();
        initRunnable();
        initTreeObserve();
        initSeekBarChangeListener();
    }

    private void initDataObserver() {
        mAdapterDataObserver = new RecyclerView.AdapterDataObserver() {

            @Override
            public void onChanged() {
                super.onChanged();
                refresh();
            }

            @Override
            public void onItemRangeRemoved(int positionStart, int itemCount) {
                super.onItemRangeRemoved(positionStart, itemCount);
                refresh();
            }

            @Override
            public void onItemRangeChanged(int positionStart, int itemCount) {
                super.onItemRangeChanged(positionStart, itemCount);
                refresh();
            }

            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {
                super.onItemRangeInserted(positionStart, itemCount);
                refresh();
            }
        };
    }

    private void refresh() {
        new Handler().post(() -> {
            GLog.d(TAG, "refresh: ");
            showOrHideScrollBar();
            if (!isAllItemsVisible()) {
                recalculateRangeRecyclerView();
                updateParams();
            }
        });
    }

    private void recalculateRangeRecyclerView() {
        if (mRecyclerView == null) {
            return;
        }

        RecyclerView.Adapter adapter = mRecyclerView.getAdapter();
        int numberOfColumns = mGridLayoutManager != null ? mGridLayoutManager.getSpanCount() : 1;
        int colCountRounded = (adapter.getItemCount() + numberOfColumns - 1) / numberOfColumns;
        final int range = colCountRounded * (mHeightItemWithDimens + mMarginItem);
        mRangeRV = (range == 0) ? 1 : range;
    }

    private void updateParams() {
        int originalVisibility = mScrollBar.getVisibility();
        mScrollBar.setVisibility(View.INVISIBLE);
        mThumb.setIntrinsicWidth(calcThumbHeight());
        int height = mRecyclerView.getHeight();
        int mOffset = mRecyclerView.computeVerticalScrollOffset();
        GLog.d(TAG, "updateParams: recycler height: " + height + "; mOffset: " + mOffset + "; mRangeRV: " + mRangeRV);
        mScrollBar.setParameters(mRangeRV - height, mOffset);
        mScrollBar.setVisibility(originalVisibility);
    }

    private int calcThumbHeight() {
        int thumbHeight = (mRecyclerView.getHeight() * mScrollBar.getHeight()) / mRangeRV;
        return Math.min(thumbHeight, mScrollBar.getHeight());
    }

    private void initRunnable() {
        mHideScrollBarRunnable = () -> {
            if (mScrollbarVisibility) {
                mScrollbarVisibility = false;
                if (mScrollBar != null) {
                    mScrollBar.setVisibility(View.INVISIBLE);
                }
            }
        };
    }

    private void initTreeObserve() {
        mTreeObserveListener = () -> {
            if (mRecyclerView != null) {
                recalculateRangeRecyclerView();
                updateParams();

                mThumb.setIntrinsicHeight(SCROLL_BAR_THUMB_WIDTH);
                mThumb.getPaint().setColor(Color.WHITE);
                mScrollBar.setThumb(mThumb);
                mScrollBar.setThumbOffset(SCROLL_BAR_THUMB_OFFSET);
            }
            mScrollBar.getViewTreeObserver().removeOnGlobalLayoutListener(mTreeObserveListener);
        };
    }

    private void initSeekBarChangeListener() {
        mSeekBarChangeListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    scrollTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
//                Do nothing
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
//                Do nothing
            }
        };
    }

    private void scrollTo(int position) {
        if (mRecyclerView != null) {
            final int extent = mRecyclerView.computeVerticalScrollExtent();
            final int range = mRecyclerView.computeVerticalScrollRange();
            final int offset = mRecyclerView.computeVerticalScrollOffset();
            final int scrollableRange = range - extent;
            final int scrollTo = scrollableRange - (int) ((float)scrollableRange / mScrollBar.getMax() * position);
            final int scrollOffset = scrollTo - offset;

            mRecyclerView.scrollBy(0, scrollOffset);
        }
    }

    void clear() {
        mGridLayoutManager = null;
        mLinearLayoutManager = null;
        mTreeObserveListener = null;
        clearScrollBar();
        clearArrows();
        clearRecyclerView();
    }

    private void clearScrollBar() {
        if (mScrollBar != null) {
            mScrollBar.setOnSeekBarChangeListener(null);
            mScrollBar = null;
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private void clearArrows() {
        clearView(mArrowUp);
        clearView(mArrowDown);
    }

    private void clearView(ImageView button) {
        if (button != null) {
            button.setOnLongClickListener(null);
            button.setOnClickListener(null);
            button.setOnTouchListener(null);
        }
    }

    private void clearRecyclerView() {
        if (mRecyclerView != null) {
            mRecyclerView.getAdapter().unregisterAdapterDataObserver(mAdapterDataObserver);
            mRecyclerView.removeOnScrollListener(this);
            mRecyclerView = null;
        }
    }

    void setRecyclerView(@NonNull RecyclerView recyclerView) {
        mRecyclerView = recyclerView;
        mRecyclerView.addOnScrollListener(this);
        RecyclerView.LayoutManager layoutManager = recyclerView.getLayoutManager();
        initLayoutManager(layoutManager);
        if (recyclerView.getAdapter() != null) {
            recyclerView.getAdapter().registerAdapterDataObserver(mAdapterDataObserver);
        }
    }

    private void initLayoutManager(RecyclerView.LayoutManager layoutManager) {
        if (layoutManager instanceof GridLayoutManager) {
            mGridLayoutManager = (GridLayoutManager) layoutManager;
            mLinearLayoutManager = null;
        } else {
            mLinearLayoutManager = (LinearLayoutManager) layoutManager;
            mGridLayoutManager = null;
        }
    }

    void setScrollView(@NonNull ArrowScrollView arrowScrollView) {
        boolean isUseInternalScrollBar = getContext().getResources()
                .getBoolean(hmi.common.resources.R.bool.use_internal_scroll_bar);
        arrowScrollView.useInternalScrollBar(isUseInternalScrollBar);
        initArrowUp(arrowScrollView.getArrowUp());
        initArrowDown(arrowScrollView.getArrowDown());
        populateScrollBar(arrowScrollView.getScrollBar());

        showOrHideScrollBar();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initArrowUp(ImageView arrowUp) {
        mArrowUp = arrowUp;
        mArrowUp.setOnClickListener(v -> scrollUp());

        mArrowUp.setOnLongClickListener(v -> {
            fastScrollUp();
            return true;
        });

        mArrowUp.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    mRecyclerView.stopScroll();
                    scrollUp();
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initArrowDown(ImageView arrowDown) {
        mArrowDown = arrowDown;
        mArrowDown.setOnClickListener(v -> scrollDown());

        mArrowDown.setOnLongClickListener(v -> {
            fastScrollDown();
            return true;
        });

        mArrowDown.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    mRecyclerView.stopScroll();
                    scrollDown();
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    private void scrollUp() {
        int itemHeight = mHeightItemWithDimens;
        int visibleItemHeight = getVisibleHeightFirstVisibleItem();
        if (itemHeight == visibleItemHeight) {
            mRecyclerView.smoothScrollBy(0, -itemHeight - mMarginItem);
        } else {
            mRecyclerView.smoothScrollBy(0, visibleItemHeight - itemHeight - mMarginItem);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private void fastScrollUp() {
        if (mRecyclerView != null) {
            mRecyclerView.smoothScrollBy(0, -mRangeRV, new DecelerateInterpolator(INTERPOLATOR_FACTOR));
        }
    }

    private void scrollDown() {
        mRecyclerView.smoothScrollBy(0, getVisibleHeightFirstVisibleItem() + mMarginItem);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void fastScrollDown() {
        if (mRecyclerView != null) {
            mRecyclerView.smoothScrollBy(0, mRangeRV, new DecelerateInterpolator(INTERPOLATOR_FACTOR));
        }
    }

    private int getVisibleHeightFirstVisibleItem() {
        View firstVisibleView = mGridLayoutManager != null ?
                mGridLayoutManager.findViewByPosition((mGridLayoutManager).findFirstVisibleItemPosition()) :
                mLinearLayoutManager.findViewByPosition((mLinearLayoutManager).findFirstVisibleItemPosition());
        Rect r = new Rect();
        if (firstVisibleView != null) {
            firstVisibleView.getLocalVisibleRect(r);
        }
        return r.bottom - r.top;
    }

    private void populateScrollBar(VerticalScrollBar verticalScrollBar) {
        mScrollBar = verticalScrollBar;
        mScrollBar.setOnSeekBarChangeListener(mSeekBarChangeListener);
        mScrollBar.getViewTreeObserver().addOnGlobalLayoutListener(mTreeObserveListener);
    }

    private void showOrHideScrollBar() {
        if (mScrollBar == null || mArrowUp == null || mArrowDown == null) {
            return;
        }

        if (isAllItemsVisible()) {
            hide();
        } else {
            show();
        }
    }

    private boolean isAllItemsVisible() {
        if (mRecyclerView == null) {
            return true;
        }
        int itemCount = mRecyclerView.getAdapter().getItemCount();
        return itemCount <= mVisibleCount;
    }

    private void show() {
        mArrowDown.setVisibility(View.VISIBLE);
        mArrowUp.setVisibility(View.VISIBLE);
        if (mScrollbarVisibility) {
            mScrollBar.setVisibility(View.VISIBLE);
        }
    }

    private void hide() {
        mArrowDown.setVisibility(View.GONE);
        mArrowUp.setVisibility(View.GONE);
        mScrollBar.setVisibility(View.INVISIBLE);
    }

    void setRVItemParams(int visibleCount, int heightItemWithDimens, int marginItem) {
        mVisibleCount = visibleCount;
        mHeightItemWithDimens = heightItemWithDimens;
        mMarginItem = marginItem;
        recalculateRangeRecyclerView();
    }

    @Override
    public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
        sendScrollToObserver();
        updateArrowViews();
    }

    private void sendScrollToObserver() {
        if (!isAllItemsVisible()) {
            mScrollBar.setOffset(mRecyclerView.computeVerticalScrollOffset());
            setScrollbarVisibility();
        }
    }

    private void setScrollbarVisibility() {
        GLog.d(TAG, "setScrollbarVisibility: ");
        mScrollBar.setVisibility(View.VISIBLE);
        mScrollbarVisibility = true;
        mHandlerHideScrollBar.removeCallbacks(mHideScrollBarRunnable);
        mHandlerHideScrollBar.postDelayed(mHideScrollBarRunnable, TIME_TO_WAIT);
    }

    private void updateArrowViews() {
        if (!mRecyclerView.canScrollVertically(DIRECTION_UP)) {
            mArrowUp.setAlpha(ARROW_DISABLED);
            mArrowDown.setAlpha(ARROW_ENABLED);
        } else if (!mRecyclerView.canScrollVertically(DIRECTION_DOWN)) {
            mArrowDown.setAlpha(ARROW_DISABLED);
            mArrowUp.setAlpha(ARROW_ENABLED);
        } else {
            mArrowUp.setAlpha(ARROW_ENABLED);
            mArrowDown.setAlpha(ARROW_ENABLED);
        }
    }
}
