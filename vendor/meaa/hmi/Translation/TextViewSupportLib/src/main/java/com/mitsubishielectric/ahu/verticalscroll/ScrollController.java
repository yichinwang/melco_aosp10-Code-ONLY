/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package  com.mitsubishielectric.ahu.verticalscroll;

import android.annotation.SuppressLint;
import android.graphics.Rect;
import android.os.Handler;
import androidx.annotation.IntDef;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.SeekBar;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import com.mitsubishielectric.ahu.textviewsupportlib.R;

import static androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_SETTLING;
import static com.mitsubishielectric.ahu.verticalscroll.ScrollDirection.DOWN;
import static com.mitsubishielectric.ahu.verticalscroll.ScrollDirection.UP;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 *
 * @brief Scroll Controller controls VerticalScrollBar camouflage,
 * RecyclerView accepts callback from hardware scroll knobs
 */

public final class ScrollController extends RecyclerView.OnScrollListener
        implements SeekBar.OnSeekBarChangeListener {

    private static final int TIME_TO_WAIT = 5000;

    private static final double ARROW_DISABLED = 0.3;
    private static final double ARROW_ENABLED = 1.0;

    private final Handler mHandlerHideScrollBar = new Handler();
    private final RecyclerView.AdapterDataObserver mAdapterDataObserver;
    private VerticalScrollBar mScrollBar;
    private RecyclerView mRecyclerView;
    private ImageButton mArrowDown;
    private ImageButton mArrowUp;
    private boolean mScrollbarVisibility;
    private boolean mTimerStatus;
    private int mRangeRV;
    private final Rect mViewBoarders = new Rect();
    private boolean mShouldStopClick = false;
    private int mLastButtonScrolledOffset = 0;
    private int mPreservedProgress;

    private VerticalScrollBarListener mVerticalScrollBarListener;


    private Runnable mHideScrollBarRunnable = new Runnable() {
        @Override
        public void run() {
            if (mScrollbarVisibility) {
                mTimerStatus = false;
                mScrollbarVisibility = false;
                if (mScrollBar != null) {
                    mScrollBar.setVisibility(View.INVISIBLE);
                }
            }
        }
    };
    private VerticalSnapHelper mSnapHelper;
    private ScrollData mScrollData;
    private int mLastProgress;

    public ScrollController() {
        mAdapterDataObserver = new RecyclerView.AdapterDataObserver() {
            @Override
            public void onChanged() {
                showOrHideScroll();
            }

            @Override
            public void onItemRangeChanged(int positionStart, int itemCount) {
                showOrHideScroll();
            }
        };
    }

    public void clear() {
        clearSearch();
        clearArrow();
        clearRecyclerView();
        clearSnapHelper();
    }

    private void clearRecyclerView() {
        if (mRecyclerView != null) {
            mRecyclerView.getAdapter().unregisterAdapterDataObserver(mAdapterDataObserver);
            mRecyclerView.removeOnScrollListener(this);
            mRecyclerView = null;
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private void clearArrow() {
        if (mArrowUp != null) {
            mArrowUp.setOnLongClickListener(null);
            mArrowUp.setOnClickListener(null);
            mArrowUp.setOnTouchListener(null);
            mArrowUp = null;
        }

        if (mArrowDown != null) {
            mArrowDown.setOnLongClickListener(null);
            mArrowDown.setOnClickListener(null);
            mArrowDown.setOnTouchListener(null);
            mArrowDown = null;
        }
    }

    private void clearSearch() {
        if (mScrollBar != null) {
            mScrollBar.setOnSeekBarChangeListener(null);
            mScrollBar = null;
        }
    }

    public void init(ScrollData scrollData) {
        mScrollData = scrollData;
        View rootView = scrollData.getRootView();
        rootView.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            recalculateRangeRecyclerView();
        });

        initRecyclerView(scrollData.getRecyclerView());
        initArrows(rootView);
        initScrollBar(rootView.findViewById(scrollData.isUseInternalScrollBar() ?
                R.id.scroll_bar_internal : R.id.scroll_bar_external));

        showOrHideScroll();
        updateArrowViews();
    }

    private void initRecyclerView(RecyclerView recyclerView) {
        mRecyclerView = recyclerView;
        mRecyclerView.addOnScrollListener(this);
        recalculateRangeRecyclerView();
        RecyclerView.Adapter adapter = recyclerView.getAdapter();
        adapter.registerAdapterDataObserver(mAdapterDataObserver);
        mSnapHelper = new VerticalSnapHelper();
        mSnapHelper.attachToRecyclerView(mRecyclerView);
        mSnapHelper.setStartDistanceOffset(mScrollData.getStartDistanceOffset());
    }

    private void initArrows(View rootView) {
        initArrowUp(rootView.findViewById(R.id.arrow_up), new OnClickListener() {
            @Override
            public void onClick(View v, boolean isLongPress) {
                if (canScroll(UP)) {
                    scrollUp();
                    if (!isLongPress && mVerticalScrollBarListener != null) {
                        mVerticalScrollBarListener.onScrollDone();
                    }
                } else {
                    canNotScroll();
                }
            }
        });

        initArrowDown(rootView.findViewById(R.id.arrow_down), new OnClickListener() {
            @Override
            public void onClick(View v, boolean  isLongPress) {
                if (canScroll(DOWN)) {
                    scrollDown();
                    if (!isLongPress && mVerticalScrollBarListener != null) {
                        mVerticalScrollBarListener.onScrollDone();
                    }
                } else {
                    canNotScroll();
                }
            }
        });
    }

    private boolean canScroll(ScrollDirection scrollDirection) {
        boolean result = true;
        if (mVerticalScrollBarListener != null) {
            result &= mVerticalScrollBarListener.canScroll(scrollDirection);
        }
        result &= mRecyclerView.canScrollVertically(scrollDirection.get());
        return result;
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initArrowDown(ImageButton arrowDown, OnClickListener clickListener) {
        mArrowDown = arrowDown;
        mArrowDown.setOnTouchListener(new OnLongPressListener(clickListener));
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initArrowUp(ImageButton arrowUp, OnClickListener clickListener) {
        mArrowUp = arrowUp;
        mArrowUp.setOnTouchListener(new OnLongPressListener(clickListener));
    }

    private void initScrollBar(VerticalScrollBar verticalScrollBar) {
        if (mScrollData.isScrollBarDisabled()) {
            return;
        }
        mScrollBar = verticalScrollBar;
        mScrollBar.setOnSeekBarChangeListener(this);
    }

    private void showOrHideScroll() {
        int itemCount = mRecyclerView.getAdapter().getItemCount();
        boolean isAllItemsInVisibleRange = itemCount <= mScrollData.getVisibleItemForGrid();
        if (mScrollData.isContentHide()) {
            setVisibilityContent(isAllItemsInVisibleRange ? View.INVISIBLE : View.VISIBLE);
        } else {
            setVisibilityContainer(isAllItemsInVisibleRange ? View.GONE : View.VISIBLE);
            if (!mScrollData.isTimeDelayedScrollbarVisibility() && !isAllItemsInVisibleRange) {
                if (mScrollData != null) {
                    mScrollBar.setVisibility(View.VISIBLE);
                }
            }
        }

        if (mVerticalScrollBarListener != null) {
            mVerticalScrollBarListener.enableScroll(!isAllItemsInVisibleRange);
        }
    }

    private void setVisibilityContainer(@Visibility int visibility) {
        mScrollData.getScrollContainer().setVisibility(visibility);
    }

    private void setVisibilityContent(@Visibility int visibility) {
        if (mScrollBar != null) {
            mScrollBar.setVisibility(visibility);
        }
        mArrowDown.setVisibility(visibility);
        mArrowUp.setVisibility(visibility);
    }

    public void recalculateRangeRecyclerView() {
        if (mRecyclerView == null || mScrollBar == null) {
            return;
        }
        updateArrowViews();
        mRangeRV = mRecyclerView.computeVerticalScrollRange();
        mScrollBar.calculateThumbHeight(mRecyclerView.getHeight(), mRangeRV);
        calculateOffSet();
    }

    private void scrollTo(int position) {
        if (mRecyclerView != null) {
            final int extent = mRecyclerView.computeVerticalScrollExtent();
            final int range = mRecyclerView.computeVerticalScrollRange();
            final int offset = mRecyclerView.computeVerticalScrollOffset();
            final int scrollableRange = range - extent;
            final int scrollTo = scrollableRange - (int) (scrollableRange / 100f * position);
            final int scrollOffset = scrollTo - offset;

            mSnapHelper.setSnapEnabled(false);
            mRecyclerView.scrollBy(0, scrollOffset);
        }
    }

    private void sendScrollToObserver() {
        if (mScrollBar == null){
            return;
        }
        mScrollBar.setVisibility(View.VISIBLE);
        mScrollbarVisibility = true;
        mRangeRV = mRecyclerView.computeVerticalScrollRange();
        calculateOffSet();
        mScrollBar.calculateThumbHeight(mRecyclerView.getHeight(), mRangeRV);
    }

    private void calculateOffSet() {
        int offset = mRecyclerView.computeVerticalScrollOffset();
        mScrollBar.setParameters(mRangeRV, offset, mRecyclerView.computeVerticalScrollExtent());
    }

    private void timeDelayedScrollbarVisibility() {
        if (!mTimerStatus) {
            mTimerStatus = true;
        } else {
            mHandlerHideScrollBar.removeCallbacks(mHideScrollBarRunnable);
        }

        mHandlerHideScrollBar.postDelayed(mHideScrollBarRunnable, TIME_TO_WAIT);
    }

    public void scrollUp() {
        mSnapHelper.setSnapEnabled(false);
        finishButtonInitiatedScroll();
        int itemHeight = getHeightFirstVisibleItem();
        int visibleItemHeight = getVisibleHeightFirstVisibleItem();
        int scrollByY;
        if (itemHeight == visibleItemHeight) {
            scrollByY = (-itemHeight - mScrollData.getMarginItem()) * getVisibleItemsCount();
        } else {
            scrollByY = (-itemHeight - mScrollData.getMarginItem()) *
                    (getVisibleItemsCount() - 1) - itemHeight + visibleItemHeight;
        }
        mLastButtonScrolledOffset = mRecyclerView.computeVerticalScrollOffset() + scrollByY;
        mRecyclerView.smoothScrollBy(0, scrollByY);
        if (mVerticalScrollBarListener != null) {
            mVerticalScrollBarListener.onScroll(UP);
        }
    }

    public void scrollDown() {
        mSnapHelper.setSnapEnabled(false);
        finishButtonInitiatedScroll();
        int itemHeight = getHeightFirstVisibleItem();
        int visibleItemHeight = getVisibleHeightLastVisibleItem();
        int scrollByY;
        if (itemHeight == visibleItemHeight) {
            scrollByY = (itemHeight + mScrollData.getMarginItem()) * getVisibleItemsCount();
        } else {
            scrollByY = itemHeight - visibleItemHeight + mScrollData.getMarginItem() +
                    (itemHeight + mScrollData.getMarginItem()) * (getVisibleItemsCount() - 1);
        }
        mLastButtonScrolledOffset = mRecyclerView.computeVerticalScrollOffset() + scrollByY;
        mRecyclerView.smoothScrollBy(0, scrollByY);
        if (mVerticalScrollBarListener != null) {
            mVerticalScrollBarListener.onScroll(DOWN);
        }
    }

    public void snapToTargetExistingView() {
        mSnapHelper.setSnapEnabled(true);
        mSnapHelper.snapToTargetExistingViewSmoothly();
    }

    private void finishButtonInitiatedScroll() {
        if (mRecyclerView.getScrollState() == SCROLL_STATE_SETTLING) {
            mRecyclerView.stopScroll();
            int remainedOffsetY = mLastButtonScrolledOffset -
                    mRecyclerView.computeVerticalScrollOffset();
            mRecyclerView.scrollBy(0, remainedOffsetY);
        }
    }

    private int getVisibleItemsCount() {
        RecyclerView.LayoutManager layoutManager = mRecyclerView.getLayoutManager();
        return layoutManager.getHeight() / getHeightFirstVisibleItem();
    }

    private int getVisibleHeightFirstVisibleItem() {
        LinearLayoutManager layoutManager = (LinearLayoutManager) mRecyclerView.getLayoutManager();
        View firstVisibleView
                = layoutManager.findViewByPosition(layoutManager.findFirstVisibleItemPosition());
        Rect r = new Rect();
        if (firstVisibleView != null) firstVisibleView.getLocalVisibleRect(r);
        return r.bottom - r.top;
    }

    public void updateScrollBarView() {
        int originalVisibility = mScrollBar.getVisibility();
        mScrollBar.setVisibility(View.INVISIBLE);

        int height = mRecyclerView.getHeight();
        int mOffset = mRecyclerView.computeVerticalScrollOffset();
        int mExtend = mRecyclerView.computeVerticalScrollExtent();

        mScrollBar.setParameters(mRangeRV - height, mOffset, mExtend);
        mScrollBar.setVisibility(originalVisibility);
    }

    private int getVisibleHeightLastVisibleItem() {
        LinearLayoutManager layoutManager = (LinearLayoutManager) mRecyclerView.getLayoutManager();
        View lastVisibleView
                = layoutManager.findViewByPosition(layoutManager.findLastVisibleItemPosition());
        Rect r = new Rect();
        if (lastVisibleView != null) lastVisibleView.getLocalVisibleRect(r);
        return r.bottom - r.top;
    }

    private int getHeightFirstVisibleItem() {
        LinearLayoutManager layoutManager = (LinearLayoutManager) mRecyclerView.getLayoutManager();
        View firstVisibleView
                = layoutManager.findViewByPosition(layoutManager.findFirstVisibleItemPosition());
        Rect r = new Rect();
        if (firstVisibleView != null) firstVisibleView.getDrawingRect(r);
        return r.bottom - r.top;
    }

    public void updateArrowViews() {
        if (!mRecyclerView.canScrollVertically(UP.get())) {
            mArrowUp.setAlpha((float)ARROW_DISABLED);
            mArrowUp.setPressed(false);
        } else {
            mArrowUp.setAlpha((float)ARROW_ENABLED);
        }

        if (!mRecyclerView.canScrollVertically(DOWN.get())) {
            mArrowDown.setAlpha((float)ARROW_DISABLED);
            mArrowDown.setPressed(false);
        } else {
            mArrowDown.setAlpha((float)ARROW_ENABLED);
        }
    }

    private void canNotScroll(){
        if (mVerticalScrollBarListener != null) {
            mVerticalScrollBarListener.canNotScroll();
        }
    }

    @Override
    public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
        sendScrollToObserver();
        updateArrowViews();
        if (mScrollData.isTimeDelayedScrollbarVisibility()) {
            timeDelayedScrollbarVisibility();
        }
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        if (fromUser) {
            if (canScroll(DOWN) || canScroll(UP)) {
                scrollTo(progress);
                mLastProgress = progress;
            } else {
                seekBar.setProgress(mLastProgress);
                canNotScroll();
            }
        } else if(mVerticalScrollBarListener != null &&
                mVerticalScrollBarListener.positionChangedOnElementRestored() || mPreservedProgress == 0) {
            updateArrowViews();

        } else if(!canScroll(DOWN)) {
            mPreservedProgress = progress;
        }

    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
        mLastProgress = seekBar.getProgress();
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        snapToTargetExistingView();
    }

    public VerticalScrollBarListener getVerticalScrollBarListener() {
        return mVerticalScrollBarListener;
    }

    public void setVerticalScrollBarListener(VerticalScrollBarListener verticalScrollBarListener) {
        mVerticalScrollBarListener = verticalScrollBarListener;
    }

    private void clearSnapHelper() {
        if (mSnapHelper != null) {
            mSnapHelper.clear();
        }
    }

    private final class OnLongPressListener implements View.OnTouchListener {
        private static final int LONG_PRESS_INITIAL_DELAY_MILLIS = 500;
        private static final int LONG_PRESS_REPEAT_DELAY_MILLIS = 200;

        private final Handler mHandler = new Handler();
        private OnClickListener mOnClickListener;
        private View mView;
        private boolean mIsLongPress = false;
        private Runnable mRepeatRunnable = new Runnable() {
            @Override
            public void run() {
                mIsLongPress = true;
                mHandler.postDelayed(this, LONG_PRESS_REPEAT_DELAY_MILLIS);
                mOnClickListener.onClick(mView, mIsLongPress);
            }
        };

        public OnLongPressListener(OnClickListener onClickListener) {
            mOnClickListener = onClickListener;
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouch(View v, MotionEvent event) {
            v.getLocalVisibleRect(mViewBoarders);
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    mHandler.removeCallbacks(mRepeatRunnable);
                    mHandler.postDelayed(mRepeatRunnable, LONG_PRESS_INITIAL_DELAY_MILLIS);
                    mView = v;
                    setPressedState(mView);
                    if (mOnClickListener != null) {
                        mOnClickListener.onClick(mView, mIsLongPress);
                    }
                    return true;
                case MotionEvent.ACTION_MOVE:
                    mView = v;
                    if (!mViewBoarders.contains((int) event.getX(), (int) event.getY())
                            || mShouldStopClick) {
                        mShouldStopClick = true;
                        mView.setPressed(false);
                        mHandler.removeCallbacks(mRepeatRunnable);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    mHandler.removeCallbacks(mRepeatRunnable);
                    mView.setPressed(false);
                    mView = null;
                    mShouldStopClick = false;
                    mIsLongPress = false;
                    return true;
            }
            return false;
        }

        private void setPressedState (View view) {
            if (view.getId() == R.id.arrow_up) {
                mView.setPressed(mRecyclerView.canScrollVertically(UP.get()));
            } else if (view.getId() == R.id.arrow_down) {
                mView.setPressed(mRecyclerView.canScrollVertically(DOWN.get()));
            }
        }
    }

    private interface OnClickListener {
        void onClick(View v, boolean isLongPress);
    }

    @IntDef({View.VISIBLE, View.INVISIBLE, View.GONE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface Visibility {
    }

}
