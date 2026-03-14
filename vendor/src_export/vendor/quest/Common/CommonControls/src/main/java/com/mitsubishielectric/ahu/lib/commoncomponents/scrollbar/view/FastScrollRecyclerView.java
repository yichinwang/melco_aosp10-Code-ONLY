/**
 * @file        FastScrollRecyclerView.java
 * @brief       This class is to RecyclerView that support fast scroll and letter pop up.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Suhail KK
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Typeface;

import android.util.AttributeSet;
import android.util.Log;
import android.util.SparseIntArray;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.lib.commoncomponents.R;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * This class is to RecyclerView that support fast scroll and letter pop up.
 */
public class FastScrollRecyclerView extends RecyclerView implements RecyclerView.OnItemTouchListener {
    /**
     * Page limit for showing the letter pop up.If total number of pages in the recycler view
     * exceeds this variable, letter pop up will show.
     */
    public static final int DEFAULT_PAGE_LIMIT_FOR_LETTER_POPUP = 10;
    /**
     * Tag  that store Class name
     */
    private static final String TAG = "FastScrollRecyclerView";
    /**
     * Fast scroller that is part of the FastScrollRecyclerView
     */
    private FastScroller mScrollbar;
    /**
     * Flag to keep the whether fast scroll property is enable or disabled
     */
    private boolean mFastScrollEnabled = true;
    /**
     * Store how many pages are available in the FastScrollRecyclerView
     */
    private int  mPageCount;
    /**
     * To keep track of a single line item of RecyclerView
     */
    private ScrollPositionState mScrollPosState = new ScrollPositionState();
    /**
     * X - Co-Ordinate while scrolling down the list
     */
    private int mDownX;
    /**
     * Y -Co-Ordinate while Scrolling down the list.
     */
    private int mDownY;
    /**
     * Previous Down Y Co-Ordinate
     */
    private int mLastY;
    /**
     * Keep track the Scroll Co-Ordinates
     */
    private SparseIntArray mScrollOffsets;
    /**
     * Scroll offset invalidator
     */
    private ScrollOffsetInvalidator mScrollOffsetInvalidator;
    /**
     * Scroll state change listener
     */
    private OnFastScrollStateChangeListener mStateChangeListener;
    /**
     * Flag to check whether page count is initialized or not
     */
    private boolean mPageCountInitialized = false;

    /**
     * @brief : Constructor
     * @param context : Application context
     */
    public FastScrollRecyclerView(Context context) {
        this(context, null);
    }

    /**
     * @brief : Constructor
     * @param context : Application context
     * @param attrs : Attributes
     */
    public FastScrollRecyclerView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    /**
     * @brief : Constructor
     * @param context : Application context
     * @param attrs : Attributes
     * @param defStyleAttr : def style attributes
     */
    public FastScrollRecyclerView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        TypedArray typedArray = context.getTheme().obtainStyledAttributes(
                attrs, R.styleable.FastScrollRecyclerView, 0, 0);
        try {
            mFastScrollEnabled = typedArray.getBoolean(R.styleable.FastScrollRecyclerView_fastScrollThumbEnabled, true);
        } finally {
            typedArray.recycle();
        }

        mScrollbar = new FastScroller(context, this, attrs);
        mScrollOffsetInvalidator = new ScrollOffsetInvalidator();
        mScrollOffsets = new SparseIntArray();
    }

    /**
     * @brief : Get scrollbar width
     * @return : int -Scroll bar width
     */
    public int getScrollBarWidth() {
        return mScrollbar.getWidth();
    }

    /**
     * @brief : To get Scrollbar thumb height
     * @return : int - Scrollbar thumb height
     */
    public int getScrollBarThumbHeight() {
        return mScrollbar.getThumbHeight();
    }

    /**
     * @brief : To get pageCount in the list
     * @return : int - Page Count
     */
    public int getPageCount() {
        return mPageCount;
    }

    /**
     * @brief : Setter for letter pop up page limit.
     * @param pageLimit : If total page in the list is > pageLimit, letter pop up will show.
     */
    public void setLetterPopupPageLimit(int pageLimit) {
        mScrollbar.setLetterPopupPageLimit(pageLimit);
    }

    /**
     * @brief : Setter for Scrollbar page count initialization status.
     * @param status : True-Initialized, False-Otherwise
     */
    public void setScrollBarPageCountInitStatus(boolean status) {
        this.mPageCountInitialized = status;
    }

    /**
     * @brief : Setter for Scrollbar page count initialization status.
     * @return : boolean. True-Initialized, False- Otherwise
     */
    public boolean getScrollBarPageCountInitStatus() {
        return this.mPageCountInitialized;
    }

    /**
     * @brief : Finalize inflating a view from XML.  This is called as the last phase
     *          of inflation, after all child views have been added.
     */
    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        addOnItemTouchListener(this);
    }


    /**
     * @brief : Set FastScrollRecyclerView Adapter
     * @param adapter : FastScrollRecyclerView adapter
     */
    @Override
    public void setAdapter(Adapter adapter) {
        if (getAdapter() != null) {
            getAdapter().unregisterAdapterDataObserver(mScrollOffsetInvalidator);
        }

        if (adapter != null) {
            adapter.registerAdapterDataObserver(mScrollOffsetInvalidator);
        }
        super.setAdapter(adapter);
    }

    /**
     * @brief : Calculate the page count of the fast scroll recycler view
     * @param adapter : fastScroll recycler view height
     */
    public void calculatePageCount(Adapter adapter) {
        if (adapter != null && getHeight() > 0 && !mPageCountInitialized) {
            TraceLog.log(Log.WARN, TAG, "getItemCount Item Count : " + adapter.getItemCount());
            mPageCountInitialized = true;
            double pageCount;
            getCurScrollState(mScrollPosState);
            int availableScrollHeight = getPaddingTop()  +  adapter.getItemCount() * mScrollPosState
                    .mRowHeight + getPaddingBottom();
            mPageCount = (int) (((double) availableScrollHeight / (double) getHeight()) + .5);
            pageCount = ((double) availableScrollHeight / (double) getHeight());
            Resources resources = getResources();
            int mThumbHeight;
            mThumbHeight = (int) (getHeight() / pageCount);
            mThumbHeight = (mThumbHeight < Utils.toPixels(resources, FastScroller.SCROLLBAR_THUMB_HEIGHT) ? Utils
                    .toPixels(resources, FastScroller.SCROLLBAR_THUMB_HEIGHT) : mThumbHeight);
            mScrollbar.setThumbHeight(mThumbHeight);
        }
    }

    /**
     * @brief : We intercept the touch handling only to support fast scrolling when initiated from
     *          the scroll bar.  Otherwise, we fall back to the default RecyclerView touch handling.
     */
    @Override
    public boolean onInterceptTouchEvent(RecyclerView rv, MotionEvent ev) {
        return handleTouchEvent(ev);
    }

    /**
     * @brief : Touch event for fast fast scroll.
     * @param rv : Recycler view
     * @param ev : Motion event
     */
    @Override
    public void onTouchEvent(RecyclerView rv, MotionEvent ev) {
        handleTouchEvent(ev);
    }

    /**
     * @brief : Method to check fast scrolling action is being performed by recyclerView.
     * @return true if the recycler view is started fast-scrolling other wise false.
     */
    public boolean isDragging() {
        return mScrollbar.isDragging();
    }

    /**
     * @brief : Handles the touch event and determines whether to show the fast scroller (or
     *          updates it if it is already showing).
     */
    private boolean handleTouchEvent(MotionEvent ev) {
        int action = ev.getAction();
        int x = (int) ev.getX();
        int y = (int) ev.getY();

        switch (action) {
            case MotionEvent.ACTION_DOWN:
                // Keep track of the down positions
                mDownX = x;
                mDownY = mLastY = y;
                mScrollbar.handleTouchEvent(ev, mDownX, mDownY, mLastY, mStateChangeListener);
                break;
            case MotionEvent.ACTION_MOVE:
                mLastY = y;
                mScrollbar.handleTouchEvent(ev, mDownX, mDownY, mLastY, mStateChangeListener);
                break;
            case MotionEvent.ACTION_UP:
                mScrollbar.handleTouchEvent(ev, mDownX, mDownY, mLastY, mStateChangeListener);
                break;
            case MotionEvent.ACTION_CANCEL:
                mScrollbar.handleTouchEvent(ev, mDownX, mDownY, mLastY, mStateChangeListener);
                break;
            default:
                //do nothing
        }
        return mScrollbar.isDragging();
    }

    /**
     * @brief : Called when a request for disallow intercept touch event occur.
     * @param disallowIntercept : boolean value for intercept touch event.
     */
    @Override
    public void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) {
        // Overridden method. No functionality as per current scope
    }

    /**
     * @brief : Returns the available scroll height:
     *          AvailableScrollHeight = Total height of the all items - last page height
     * @param yOffset the offset from the top of the recycler view to start tracking.
     */
    protected int getAvailableScrollHeight(int adapterHeight, int yOffset) {
        int visibleHeight = getHeight();
        int scrollHeight = getPaddingTop() + yOffset + adapterHeight + getPaddingBottom();
        return scrollHeight - visibleHeight;
    }

    /**
     * @brief : AvailableScrollBarHeight = Total height of the visible view - thumb height
     * @return : int -Returns the available scroll bar height
     */
    protected int getAvailableScrollBarHeight() {
        int visibleHeight = getHeight();
        return visibleHeight - mScrollbar.getThumbHeight();
    }

    /**
     * @brief : Draw the Scroll bar track, scrubber and letter popup
     * @param canvas : canvas
     */
    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);
        if (mFastScrollEnabled) {
            onUpdateScrollbar();
            mScrollbar.draw(canvas);
        }
    }

    /**
     * @brief : Updates the scrollbar thumb offset to match the visible scroll of the recycler
     *          view.  It does this by mapping the available scroll area of the recycler view to
     *          the available space for the scroll bar.
     * @param scrollPosState : The current scroll position
     * @param rowCount : The number of rows, used to calculate the total scroll height (assumes that
     */
    protected void updateThumbPosition(ScrollPositionState scrollPosState, int rowCount) {
        int availableScrollHeight;
        int availableScrollBarHeight;
        int scrolledPastHeight;

        if (getAdapter() instanceof MeasurableAdapter) {
            availableScrollHeight = getAvailableScrollHeight(calculateAdapterHeight(), 0);
            scrolledPastHeight = calculateScrollDistanceToPosition(scrollPosState.mRowIndex);
        } else {
            availableScrollHeight = getAvailableScrollHeight(rowCount * scrollPosState.mRowHeight, 0);
            scrolledPastHeight = scrollPosState.mRowIndex * scrollPosState.mRowHeight;
        }

        availableScrollBarHeight = getAvailableScrollBarHeight();

        // Only show the scrollbar if there is height to be scrolled
        if (availableScrollHeight <= 0) {
            mScrollbar.setThumbPosition(-1, -1);
            return;
        }

        // Calculate the current scroll position, the scrollY of the recycler view accounts for the
        // view padding, while the scrollBarY is drawn right up to the background padding (ignoring
        // padding)
        int scrollY = Math.min(availableScrollHeight, getPaddingTop()
                + scrolledPastHeight - scrollPosState.mRowTopOffset);

        int scrollBarY = (int) (((double) scrollY / availableScrollHeight) * availableScrollBarHeight);

        // Calculate the position and size of the scroll bar
        int scrollBarX;
        if (Utils.isRtl(getResources())) {
            scrollBarX = 0;
        } else {
            scrollBarX = getWidth() - mScrollbar.getWidth();
        }
        mScrollbar.setThumbPosition(scrollBarX, scrollBarY);
    }

    /**
     * @brief : Maps the touch (from 0..1) to the adapter position that should be visible.
     * @Return : String - Scroll positions text
     */
    public String scrollToPositionAtProgress(double touchFraction) {
        String retnValue;
        int itemCount = getAdapter().getItemCount();
        if (itemCount == 0) {
            retnValue = "";
        } else {
            int spanCount = 1;
            int rowCount = itemCount;
            if (getLayoutManager() instanceof GridLayoutManager) {
                spanCount = ((GridLayoutManager) getLayoutManager()).getSpanCount();
                rowCount = (int) Math.ceil((double) rowCount / spanCount);
            }

            // Stop the scroller if it is scrolling
            stopScroll();

            getCurScrollState(mScrollPosState);

            double itemPos;
            int availableScrollHeight;

            int scrollPosition;
            int scrollOffset;

            if (getAdapter() instanceof MeasurableAdapter) {
                itemPos = findItemPosition(touchFraction);
                availableScrollHeight = getAvailableScrollHeight(calculateAdapterHeight(), 0);
                int passedHeight = (int) (availableScrollHeight * touchFraction);
                scrollPosition = findMeasureAdapterFirstVisiblePosition(passedHeight);
                scrollOffset = calculateScrollDistanceToPosition(scrollPosition) - passedHeight;
            } else {
                itemPos = findItemPosition(touchFraction);
                availableScrollHeight = getAvailableScrollHeight(rowCount * mScrollPosState.mRowHeight, 0);

                //The exact position of our desired item
                int exactItemPos = (int) (availableScrollHeight * touchFraction);

                //The offset used here is kind of hard to explain.
                //If the position we wish to scroll to is, say, position 10.5, we scroll to position 10,
                //and then offset by 0.5 * rowHeight. This is how we achieve smooth scrolling.
                scrollPosition = spanCount * exactItemPos / mScrollPosState.mRowHeight;
                scrollOffset = -(exactItemPos % mScrollPosState.mRowHeight);
            }

            LinearLayoutManager layoutManager = ((LinearLayoutManager) getLayoutManager());
            layoutManager.scrollToPositionWithOffset(scrollPosition, scrollOffset);

            if (!(getAdapter() instanceof SectionedAdapter)) {
                retnValue = "";
            } else {
                int posInt = (int) ((touchFraction == 1) ? (getAdapter().getItemCount() - 1) : itemPos);
                SectionedAdapter sectionedAdapter = (SectionedAdapter) getAdapter();
                retnValue = sectionedAdapter.getSectionName(posInt);
            }
        }
        return retnValue;
    }

    /**
     * @brief : get the First visible position of the item in the Recycler View list
     * @param passedHeight : Height
     * @return : int - First visible position
     */
    @SuppressWarnings("unchecked")
    private int findMeasureAdapterFirstVisiblePosition(int passedHeight) {
        int position = 0;
        boolean found = false;
        if (getAdapter() instanceof MeasurableAdapter) {
            MeasurableAdapter measurableAdapter = (MeasurableAdapter) getAdapter();
            for (int i = 0; i < getAdapter().getItemCount(); i++) {

                int top = calculateScrollDistanceToPosition(i);
                int bottom = top + measurableAdapter.getViewTypeHeight(this,
                        findViewHolderForAdapterPosition(i), getAdapter().getItemViewType(i));
                if (i == getAdapter().getItemCount() - 1) {
                    if (passedHeight >= top && passedHeight <= bottom) {
                        position = i;
                        found = true;
                    }
                } else {
                    if (passedHeight >= top && passedHeight < bottom) {
                        position = i;
                        found = true;
                    }
                }
            }
            if (found) {
                return position;
            } else {
                int low = calculateScrollDistanceToPosition(0);
                int height = calculateScrollDistanceToPosition(getAdapter().getItemCount() - 1)
                        + measurableAdapter.getViewTypeHeight(this,
                        findViewHolderForAdapterPosition(getAdapter().getItemCount() - 1),
                        getAdapter().getItemViewType(getAdapter().getItemCount() - 1));
                throw new IllegalStateException(String.format("Invalid passed height: %d, [low: %d, height: %d]",
                        passedHeight, low, height));
            }
        } else {
            throw new IllegalStateException("findMeasureAdapterFirstVisiblePosition() should only be "
                    + "called where the RecyclerView.Adapter is an instance of MeasurableAdapter");
        }

    }

    /**
     * @brief : Get the position of the item in the Recyclerview
     * @param touchFraction : Touch position
     * @return : float - position of the line item
     */
    @SuppressWarnings("unchecked")
    private double findItemPosition(double touchFraction) {
        double position = 0;
        boolean found = false;
        if (getAdapter() instanceof MeasurableAdapter) {
            MeasurableAdapter measurer = (MeasurableAdapter) getAdapter();
            int viewTop = (int) (touchFraction * calculateAdapterHeight());

            for (int i = 0; i < getAdapter().getItemCount(); i++) {
                int top = calculateScrollDistanceToPosition(i);
                int bottom = top + measurer.getViewTypeHeight(this,
                        findViewHolderForAdapterPosition(i), getAdapter().getItemViewType(i));
                if (i == getAdapter().getItemCount() - 1) {
                    if (viewTop >= top && viewTop <= bottom) {
                        position = i;
                        found = true;
                        break;
                    }
                } else {
                    if (viewTop >= top && viewTop < bottom) {
                        position = i;
                        found = true;
                        break;
                    }
                }
            }

            // Should never happen
            Log.w(TAG, "Failed to find a view at the provided scroll fraction (" + touchFraction + ")");
            if (!found) {
                position = touchFraction * getAdapter().getItemCount();
            }
        } else {
            position = getAdapter().getItemCount() * touchFraction;
        }
        return position;
    }

    /**
     * @brief : Updates the bounds for the scrollbar.
     */
    public void onUpdateScrollbar() {

        if (getAdapter() != null) {
            int rowCount = getAdapter().getItemCount();
            if (getLayoutManager() instanceof GridLayoutManager) {
                int spanCount = ((GridLayoutManager) getLayoutManager()).getSpanCount();
                rowCount = (int) Math.ceil((double) rowCount / spanCount);
            }
            // Skip early if, there are no items.
            if (rowCount == 0) {
                mScrollbar.setThumbPosition(-1, -1);
            } else {
                // Skip early if, there no child laid out in the container.
                getCurScrollState(mScrollPosState);
                if (mScrollPosState.mRowIndex < 0) {
                    mScrollbar.setThumbPosition(-1, -1);
                } else {
                    updateThumbPosition(mScrollPosState, rowCount);
                }
            }
        }
    }

    /**
     * @brief : Returns the current scroll state of the apps rows.
     */
    @SuppressWarnings("unchecked")
    private void getCurScrollState(ScrollPositionState stateOut) {
        stateOut.mRowIndex = -1;
        stateOut.mRowTopOffset = -1;
        stateOut.mRowHeight = -1;

        if (getAdapter() != null) {
            int itemCount = getAdapter().getItemCount();

            // Return early if there are no items, or no children.
            if (itemCount == 0 || getChildCount() == 0) {
                return;
            }

            View child = getChildAt(0);

            stateOut.mRowIndex = getChildAdapterPosition(child);
            if (getLayoutManager() instanceof GridLayoutManager) {
                stateOut.mRowIndex = stateOut.mRowIndex / ((GridLayoutManager) getLayoutManager()).getSpanCount();
            }
            if (getAdapter() instanceof MeasurableAdapter) {
                stateOut.mRowTopOffset = getLayoutManager().getDecoratedTop(child);
                stateOut.mRowHeight = ((MeasurableAdapter) getAdapter()).getViewTypeHeight(this,
                        findViewHolderForAdapterPosition(stateOut.mRowIndex), getAdapter()
                                .getItemViewType(stateOut.mRowIndex));
            } else {
                stateOut.mRowTopOffset = getLayoutManager().getDecoratedTop(child);
                stateOut.mRowHeight = child.getHeight() + getLayoutManager().getTopDecorationHeight(child)
                        + getLayoutManager().getBottomDecorationHeight(child);
            }
        }
    }

    /**
     * Calculates the total height of all views above a position in the recycler view. This method
     * should only be called when the attached adapter implements {@link MeasurableAdapter}.
     * @param adapterIndex : The index in the adapter to find the total height above the
     *                       corresponding view
     * @return : int -The total height of all views above {@code adapterIndex} in pixels
     */
    @SuppressWarnings("unchecked")
    private int calculateScrollDistanceToPosition(int adapterIndex) {
        int totalHeight = 0;
        if (!(getAdapter() instanceof MeasurableAdapter)) {
            throw new IllegalStateException("calculateScrollDistanceToPosition() should only be "
                    + "called where the RecyclerView.Adapter is an instance of MeasurableAdapter");
        }

        if (mScrollOffsets.indexOfKey(adapterIndex) >= 0) {
            totalHeight = mScrollOffsets.get(adapterIndex);
        } else {
            MeasurableAdapter measurer = (MeasurableAdapter) getAdapter();

            for (int i = 0; i < adapterIndex; i++) {
                mScrollOffsets.put(i, totalHeight);
                int viewType = getAdapter().getItemViewType(i);
                totalHeight += measurer.getViewTypeHeight(this, findViewHolderForAdapterPosition(i), viewType);
            }
            mScrollOffsets.put(adapterIndex, totalHeight);
        }
        return totalHeight;
    }

    /**
     * @brief : Calculates the total height of the recycler view. This method should only be called
     *           when the attached adapter implements {@link MeasurableAdapter}.
     * @return : int- The total height of all rows in the RecyclerView
     */
    private int calculateAdapterHeight() {
        if (!(getAdapter() instanceof MeasurableAdapter)) {
            throw new IllegalStateException("calculateAdapterHeight() should only be called where the "
                    + "RecyclerView.Adapter is an instance of MeasurableAdapter");
        }
        return calculateScrollDistanceToPosition(getAdapter().getItemCount());
    }

    /**
     * @brief : To show scrollbar
     */
    public void showScrollbar() {
        mScrollbar.show();
    }

    /**
     * @brief : Set fast scroll thumb color
     * @param color : thumb color
     */
    public void setThumbColor(@ColorInt int color) {
        mScrollbar.setThumbColor(color);
    }

    /**
     * @brief : Set track coor
     * @param color : Track color
     */
    public void setTrackColor(@ColorInt int color) {
        mScrollbar.setTrackColor(color);
    }

    /**
     * @brief : Set letter pop up background color
     * @param color : Color
     */
    public void setPopupBgColor(@ColorInt int color) {
        mScrollbar.setPopupBgColor(color);
    }

    /**
     * @brief : Set Letter pop up text color
     * @param color : color
     */
    public void setPopupTextColor(@ColorInt int color) {
        mScrollbar.setPopupTextColor(color);
    }

    /**
     * @brief : Set letter pop up text size
     * @param textSize : text size
     */
    public void setPopupTextSize(int textSize) {
        mScrollbar.setPopupTextSize(textSize);
    }

    /**
     * @brief : Set letter pop up type face
     * @param typeface : typeface
     */
    public void setPopUpTypeface(Typeface typeface) {
        mScrollbar.setPopupTypeface(typeface);
    }

    /**
     * @brief : Set letter pop up background size.
     * @param size : Letter pop up background size
     */
    public void setPopupBackgroundSize(int size) {
        mScrollbar.setPopupBackgroundSize(size);
    }

    /**
     * @brief : Set auto hide delay
     * @param hideDelay : auto hide delay
     */
    public void setAutoHideDelay(int hideDelay) {
        mScrollbar.setAutoHideDelay(hideDelay);
    }

    /**
     * @brief : Flag to know weather auto hide is enabled or not
     * @param autoHideEnabled : flag for auto hide enabled or not
     */
    public void setAutoHideEnabled(boolean autoHideEnabled) {
        mScrollbar.setAutoHideEnabled(autoHideEnabled);
    }

    /**
     * @brief : Register for fast scroll auto hide Change listener
     * @param stateChangeListener :fast scroll state change listener
     */
    public void setOnFastScrollStateChangeListener(OnFastScrollStateChangeListener stateChangeListener) {
        mStateChangeListener = stateChangeListener;
    }

    /**
     * @brief : For registering Fast scroll State change listener
     * @param stateChangeListener : fast scroll State change listener
     */
    public void setStateChangeListener(OnFastScrollStateChangeListener stateChangeListener) {
        setOnFastScrollStateChangeListener(stateChangeListener);
    }

    /**
     * @brief : Set Letter pop up enabled or not
     * @param letterPopupEnabled : true-Enable , false-Disable
     */
    public void setLetterPopupEnabled(boolean letterPopupEnabled) {
        mScrollbar.setLetterPopupEnabled(letterPopupEnabled);
    }

    /**
     * @brief : Set thumb inactive color
     * @param color : inactive color for thumb
     */
    public void setThumbInactiveColor(@ColorInt int color) {
        mScrollbar.setThumbInactiveColor(color);
    }

    /**
     * @brief : Getter for thumb inactive color
     * @param allowInactiveColor : thumb inactive color
     */
    public void allowThumbInactiveColor(boolean allowInactiveColor) {
        mScrollbar.enableThumbInactiveColor(allowInactiveColor);
    }

    /**
     * @brief : Setter for fast scroll is enabled or not
     * @param fastScrollEnabled : is fast scroll enabled or not
     */
    public void setFastScrollEnabled(boolean fastScrollEnabled) {
        mFastScrollEnabled = fastScrollEnabled;
    }

    /**
     * @brief : @brief : Set the FastScroll Popup position. This is either
     *          {@link FastScroller.FastScrollerPopupPosition#ADJACENT},
     *          meaning the popup moves adjacent to the FastScroll thumb, or
     *          {@link FastScroller.FastScrollerPopupPosition#CENTER},
     *          meaning the popup is static and centered within the RecyclerView.
     * @param popupPosition : sfdf
     */
    public void setPopupPosition(@FastScroller.FastScrollerPopupPosition int popupPosition) {
        mScrollbar.setPopupPosition(popupPosition);
    }

    /**
     * @brief : API to show letter popup
     * @param popupText : popup text
     */
    public void updateLetterPopup(String popupText) {
        TraceLog.log(Log.INFO, TAG, "Letter popup text : " + popupText);
        mScrollbar.showLetterPopup(popupText);

    }

    /**
     * @brief : API to Hide letter popup
     */
    public void notifyExternalFastScrollFinished(boolean isFastScrollFinished) {
        if (isFastScrollFinished) {
            mScrollbar.hideLetterPopup();
        }
    }

    /**
     * @brief : Interface for letter pop up call back when fast scrolling the fastScrollRecyclerView
     */
    public interface SectionedAdapter {

        /**
         * @brief : Get the letter, that has to be displayed on the letter popup
         * @param position : position on the list
         * @return : String- Letter that has to be displayed on the letter pop up
         */
        @NonNull
        String getSectionName(int position);
    }

    /**
     * @brief : FastScrollRecyclerView by default assumes that all items in a RecyclerView will have
     *          ItemViews with the same heights so that the total height of all views in the
     *          RecyclerView can be calculated. If your list uses different view heights, then
     *          make your adapter implement this interface.
     */
    public interface MeasurableAdapter<T extends ViewHolder> {
        /**
         * @brief : Gets the height of a specific view type, including item decorations
         * @param recyclerView : The recyclerView that this item view will be placed in
         * @param viewHolder : The viewHolder that corresponds to this item view
         * @param viewType : The view type to get the height of
         * @return : int -The height of a single view for the given view type in pixels
         */
        int getViewTypeHeight(RecyclerView recyclerView, @Nullable T viewHolder, int viewType);
    }

    /**
     * @brief :The current scroll state of the recycler view.  We use this in onUpdateScrollbar()
     *         and scrollToPositionAtProgress() to determine the scroll position of the recycler
     *         view so that we can calculate what the scroll bar looks like, and where to jump to
     *         from the fast scroller.
     */
    public static class ScrollPositionState {

        /**
         * The index of the first visible row
         */
        int mRowIndex;
        /**
         * The offset of the first visible row
         */
        int mRowTopOffset;
        /**
         * The height of a given row (they are currently all the same height)
         */
        int mRowHeight;
    }

    /**
     * @brief : Scroll offset invalidator
     */
    private class ScrollOffsetInvalidator extends AdapterDataObserver {
        private void invalidateAllScrollOffsets() {
            mScrollOffsets.clear();
        }

        @Override
        public void onChanged() {
            invalidateAllScrollOffsets();
        }

        @Override
        public void onItemRangeChanged(int positionStart, int itemCount) {
            invalidateAllScrollOffsets();
        }

        @Override
        public void onItemRangeChanged(int positionStart, int itemCount, Object payload) {
            invalidateAllScrollOffsets();
        }

        @Override
        public void onItemRangeInserted(int positionStart, int itemCount) {
            invalidateAllScrollOffsets();
        }

        @Override
        public void onItemRangeRemoved(int positionStart, int itemCount) {
            invalidateAllScrollOffsets();
        }

        @Override
        public void onItemRangeMoved(int fromPosition, int toPosition, int itemCount) {
            invalidateAllScrollOffsets();
        }
    }
}
