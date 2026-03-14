/**
 * @file        ScrollBarFragment.java
 * @brief       This class creates a Scrollbar up and down stepper
 *               implementation with scrubber.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shanoojpp
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view;

import static com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants.TAG;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;
import android.graphics.drawable.shapes.RectShape;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.lib.commoncomponents.R;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlLoggerConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.notification.CommonPopUpWindow;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Calendar;

public class ScrollBarFragment extends Fragment {

    /**
     * Constant value 1
     */
    static final int CONSTANT_ONE = 1;

    /**
     * Constant value 2
     */
    static final int CONSTANT_TWO = 2;

    /**
     * Constant value 0
     */
    static final int CONSTANT_ZERO = 1;

    /**
     * Total progress of seek bar
     */
    static final int TOTAL_PROGRESS = 100;

    /**
     * Integer value to store default padding value.
     * By default the vertical seek bar internally using some padding value.
     * Because of this additional empty space is displaying.
     * To avoid this we are using PADDING_DEFAULT as 0.
     */
    private static final int PADDING_DEFAULT = 0;

    /**
     * Move Thump to Some delta position down initially
     */
    private static final int DELTA_OFFSET = 1;

    /**
     * Default Displacement for thumb
     */
    private static final int DEFAULT_OFFSET = 0;

    /**
     * Instance of Handler to display the scroll bar
     */
    private static Handler sHandler = new Handler();

    /**
     * Instance of Handler to display the scroll bar
     */
    private static Handler sScrollBarHandler = new Handler();

    /**
     * Waiting time before scrollbar visibility is turned off
     */
    private static int sTimeToWait = 5000;

    /**
     * Minimum Height of Scrollbar thumb
     */
    private static final int SCROLL_BAR_MINIMUM_HEIGHT = 40;

    /**
     * Intrinsic Height of Scrollbar thumb
     */
    private static final int SCROLL_BAR_INTRINSIC_HEIGHT = 50;

    /**
     * Scrollbar thumb offset used for aligning thumb with scrollbar boundary
     */
    private static final int SCROLL_BAR_THUMB_OFFSET = 0;

    /**
     * Scroll bar up/down button long press time delay
     */
    private static final int LONG_PRESS_TIME_DELAY = 500;

    /**
     * List item count in a page
     */
    private static final int DISPLAYED_ITEM_COUNT = 4;

    /**
     * Instance of VerticalSeekBar to display the scroll bar
     */
    VerticalSeekBar mScrollBar;

    /**
     * Instance of ImageButton to manage the up buttons
     */
    ImageButton mUpButton;

    /**
     * Instance of ImageButton to manage the down buttons
     */
    ImageButton mDownButton;

    /**
     * Variable to store the up button status
     */
    boolean mUpButtonStatus = true;

    /**
     * Variable to store the up button status
     */
    boolean mSeekBarStatus = true;

    /**
     * Variable to store the down button status
     */
    boolean mDownButtonStatus = true;

    /**
     * Integer value to store the current progress value for thumb
     */
    int mCurrentProgress = 0;

    RecyclerView mRecyclerView;

    LinearLayoutManager mLinearLayoutManager;

    GridLayoutManager mGridLayoutManager;

    boolean mIsGridLayoutManager;

    RecyclerView.LayoutManager mLayoutManager;

    int mItemCount;

    /**
     * boolean value to identify 10.1P variant
     */
    boolean mIsTenPointOneP = false;

    /**
     * Value to store  recycle view dy value
     */
    int mRecycleViewDy = 0;

    boolean mUpButtonLongPressed = false;

    boolean mDownButtonLongPressed = false;

    /**
     * Total progress of seek bar
     */
    private int mSeekBarProgress;

    /**
     * Instance of ShapeDrawable to display the scroll bar thump
     */
    private ShapeDrawable mThumb;

    /**
     * Variable to store the scrollbar is on the top or bottom.
     */
    private boolean mIsTopBottomReached;

    /**
     * Instance of RelativeLayout to manage letter Picker movement
     */
    private RelativeLayout mLetterPickerLayout;

    /**
     * Text view for displaying letter picker text
     */
    private TextView mLetterPickerText;

    /**
     * Instance of OnScrollFragmentInteractionListener
     */
    private ScrollBarFragment.ScrollFragmentInteractionListener mListener;

    /**
     * Scroll height of thumb for single up/down click
     */
    private int mThumpScrollHeight = 0;

    /**
     * Delay between successive scrolls using up/down button
     */
    private int mScrollbarButtonTapDelay = 200;

    /**
     * Boolean value to store Scrollbar Visibility
     */
    private boolean mScrollbarVisibility;

    /**
     * Boolean value to store timer status
     */
    private boolean mTimerStatus;
    /**
     * @brief Runnable to hide scrollbar visibility
     */
    private final Runnable mHideScrollBarRunnable = () -> {
        mTimerStatus = false;
        mScrollbarVisibility = false;
        mScrollBar.setVisibility(View.INVISIBLE);
    };
    /**
     * To store list item height
     */
    private int mListItemHeight = 0;

    /**
     * Variable to store list item count for long press.
     */
    private int mLongPressListItemCount = 4;

    /**
     * Integer value to stores number of items to be displayed.
     */
    private int mVisibileItemCount = CommonControlConstants.VISIBLE_ITEM_COUNT;

    /**
     * variable to store up/down arrow start click time
     */
    private long mStartClickTime;

    /**
     * variable to store letter popup space from the scroll bar
     */
    private int mLetterPopupMargin = 24;

    /**
     * Boolean value to save true/false for enable/disable letter popup
     */
    private boolean mLetterPopupVisibility;
    /**
     * @brief Runnable to hide scrollbar visibility
     */
    private final Runnable mHideLetterPopupRunnable = () -> {
        TraceLog.log(TAG, "mHideLetterPopupRunnable letter popup enabled : " + mLetterPopupVisibility);
        if (mLetterPopupVisibility) {
            mLetterPickerLayout.setVisibility(View.INVISIBLE);
        }
    };

    /**
     * Logger instance
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to store Audio manager object
     */
    private AudioManager mAudioManager;

    /**
     * Instance of ConstraintLayout to show letter Picker popupview
     */
    private ConstraintLayout mRelativeLayout;

    /**
     * Instance of RelativeLayout to show letter Picker popupview
     */
    private RelativeLayout mRelativeLayoutPopup;

    /**
     * Instance of PopupWindow to show letter Picker popupview
     */
    private PopupWindow mPopupWindow = null;

    /**
     * Instance of View to show letter Picker popupview
     */
    private View mPopupView;

    private int mLetterPopupXOffset;

    private int mLetterPopupYOffset;

    /**
     * holding the context
     */
    private Context mContext;

    /**
     * Integer value to store popupWidth
     */
    private int mPopupWidth;

    /**
     * Integer value to store popupHeight
     */
    private int mPopupHeight;

    /**
     * Value to identify the thumb shape
     */
    private boolean mIsThumbRoundRect = false;

    /**
     * Value to store letter popup position
     */
    private int mPreviousLetterPopupPosition;

    /**
     * Value show in letter popup in case of letter popup
     */
    private String mSpecialChars = "!#;";

    /**
     * Value identify whether progress reach bottom
     */
    private boolean mIsTotalProgressReached = false;

    /**
     * Value identify touch movement outside up button
     */
    private boolean mIsUpButtonTouchMoveOutside = false;

    /**
     * Value identify touch movement outside down button
     */
    private boolean mIsDownButtonTouchMoveOutside = false;

    /**
     * Scroll fragment constructor
     */
    public ScrollBarFragment() {
        mLoggerInstance = LogUtility.getLogInstance();
    }

    /**
     * @param listener : Instance of OnScrollFragmentInteractionListener
     * @brief Function to initailize OnScrollFragmentInteractionListener instance
     */
    public void addScrollFragmentInteractionListener(ScrollBarFragment.ScrollFragmentInteractionListener listener) {
        mListener = listener;
    }

    /**
     * @param inflater           : To inflate views from this fragment
     * @param container          : Instance of ViewGroup
     * @param savedInstanceState : To restore a previous state
     * @return View : Return the View for the fragment's UI, or null.
     * @brief This function is called while the fragment loaded in the parent fragment
     */
    @SuppressLint("ClickableViewAccessibility")
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        View view = inflater.inflate(R.layout.fragment_scroll, container, false);
        mScrollBar = view.findViewById(R.id.seekbar_vertical_scroll);
        mUpButton = view.findViewById(R.id.image_up_arrow);
        mDownButton = view.findViewById(R.id.image_down_arrow);
        mAudioManager = (AudioManager) getActivity().getSystemService(Context.AUDIO_SERVICE);
        mContext = view.getContext();

        int thumbShape = mContext.getResources().getInteger(hmi.common.resources
                .R.integer.integer_master_scroll_bar_slider_bg_corner_default);
        if (thumbShape == CommonControlConstants.CONST_ONE) {
            mIsThumbRoundRect = true;
            mThumb = new ShapeDrawable(new OvalShape());
        } else {
            mIsThumbRoundRect = false;
            mThumb = new ShapeDrawable(new RectShape());
        }

        if (ScreenResolution.getInstance(mContext).getScreenSize()
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            mIsTenPointOneP = true;
        } else {
            mIsTenPointOneP = false;
        }
        mThumb.getPaint().setColor(mContext.getResources().getColor(hmi.common
                .resources.R.color.color_scroll_bar_slider_active_bg_grad_start));
        mRelativeLayout = view.findViewById(R.id.relative_layout_scroll);
        LayoutInflater layoutInflater = (LayoutInflater) getContext()
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        mPopupView = layoutInflater.inflate(R.layout.letter_popup, null);
        mLetterPickerLayout = mPopupView.findViewById(R.id.relative_layout_letter_popup);
        mLetterPickerText = mPopupView.findViewById(R.id.tv_letter_popup_text);
        scrollAction();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This function is called while the fragment loaded in the parent fragment
     */
    public int calculateRecycleViewRange(double numberOfColumns, int itemHeight) {
        int mRecycleViewRange = 0;
        if (mRecyclerView != null) {
            RecyclerView.Adapter adapter = mRecyclerView.getAdapter();
            if (adapter != null) {
                double columnCount = (double) adapter.getItemCount() / numberOfColumns;
                double columnCountRounded = Math.ceil(columnCount);
                final int range = (int) columnCountRounded * itemHeight;
                mRecycleViewRange = range == 0 ? 1 : range;
            } else {
                TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                        "calculateRecycleViewRange Adapter Null");
            }
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                    "calculateRecycleViewRange Recycle view Null");
        }
        return mRecycleViewRange;

    }

    /**
     * @brief This Function to display letter popup
     */
    public void setLetterPopUpWindow() {
        TraceLog.entryLog();
        mPopupWindow = CommonPopUpWindow.getInstance();
        mPopupWindow.setContentView(mPopupView);
        mPopupWindow.setHeight((int) mContext.getResources().getDimension(R.dimen.popup_height));
        mPopupWindow.setWidth((int) mContext.getResources().getDimension(R.dimen.popup_width));
        mPopupWindow.setOutsideTouchable(true);
        mPopupWindow.setFocusable(false);
        mPopupWindow.setTouchable(false);
        TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                " Letter popup position set X:" + mLetterPopupXOffset + " Y: " + mLetterPopupYOffset);
        TraceLog.exitLog();
    }

    /**
     * @brief This Function to add popup window to screen
     */
    private void addLetterPopup() {
        TraceLog.entryLog();
        if (mPopupWindow != null && mLetterPopupVisibility) {
            if (!mPopupWindow.isShowing()) {
                TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                        "Added Letter popup to window");
                calculateXAndYPosition();
                if (mPopupView.getParent() != null) {
                    ((ViewGroup) mPopupView.getParent()).removeView(mPopupView); // <- fix
                }
                mPopupWindow.dismiss();
                if (mRelativeLayout != null) {
                    mRelativeLayout.post(() -> mPopupWindow.showAtLocation(mRelativeLayout,
                            Gravity.NO_GRAVITY, mLetterPopupXOffset, mLetterPopupYOffset));
                    TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                            "Letter popup showing at X : " + mLetterPopupXOffset + ""
                                    + " Y : " + mLetterPopupYOffset);
                }
            }
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                    "Letter popup not added to window");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This Function to remove popup window from screen
     */
    private void removeLetterPopupIfShowing() {
        if (mPopupWindow != null) {
            mPopupWindow.dismiss();
        }
    }

    private void calculateXAndYPosition() {
        TraceLog.entryLog();
        int[] location = new int[2];
        if (mScrollBar != null) {
            mScrollBar.getLocationInWindow(location);
            int x = location[0];
            int y = location[1];
            int thumbPosition = (mScrollBar.getMeasuredHeight())
                    * mScrollBar.getProgress() / mScrollBar.getMax();
            Configuration config = getResources().getConfiguration();
            if (config.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
                //in Right To Left layout
                mLetterPopupXOffset = x + (mLetterPopupMargin);
            } else {
                mLetterPopupXOffset = x - (mLetterPickerLayout.getWidth() + mLetterPopupMargin);
            }
            if (mScrollBar.getTouchStatus()) {
                mLetterPopupYOffset = y + thumbPosition - ((mLetterPickerLayout.getHeight() / 2)
                        - (mScrollBar.getThumb().getIntrinsicWidth() / 2));
                if (mLetterPopupYOffset > y && mLetterPopupYOffset < ((y + mScrollBar.getHeight())
                        - mLetterPickerLayout.getHeight())) {
                    mPreviousLetterPopupPosition = mLetterPopupYOffset;
                } else {
                    mLetterPopupYOffset = mPreviousLetterPopupPosition;
                }

            } else {
                Rect thumbRect = mScrollBar.getSeekBarThumb().getBounds();
                mLetterPopupYOffset = y + thumbRect.left - ((mLetterPickerLayout.getHeight() / 2)
                        - (mScrollBar.getThumb().getIntrinsicWidth() / 2));
                if (mLetterPopupYOffset < y) {
                    mLetterPopupYOffset = y;
                } else {
                    if (mLetterPopupYOffset > (y + mScrollBar.getHeight()
                            - mLetterPickerLayout.getHeight())) {
                        mLetterPopupYOffset = (y + mScrollBar.getHeight()
                                - mLetterPickerLayout.getHeight());
                    }
                }
            }
        } else {
            TraceLog.log(CommonControlConstants.TAG, "Scrollbar Object NUll");
        }
        TraceLog.exitLog();
    }

    private int calculatePageCount() {
        return mItemCount / mVisibileItemCount;
    }

    /**
     * @param letterPopupText : To set letter picker
     * @brief Function to display letter picker text value
     */
    public void updateLetterPopUp(String letterPopupText) {
        TraceLog.entryLog();
        addLetterPopup();
        String letter;
        TraceLog.log(Log.WARN, TAG, "updateLetterPopUp letter popup enabled : " + mLetterPopupVisibility);
        TraceLog.log(Log.WARN, TAG, "updateLetterPopUp RecycleView page count : " + calculatePageCount());
        TraceLog.log(Log.WARN, TAG, "updateLetterPopUp Letter popup Text to show : " + letterPopupText);
        if (mLetterPopupVisibility && calculatePageCount() > 10
                && letterPopupText != null
                && !TextUtils.isEmpty(letterPopupText)) {
            if (Character.isDigit(letterPopupText.charAt(0))
                    || Character.isLetter(letterPopupText.charAt(0))) {
                letter = letterPopupText.toUpperCase();
            } else {
                letter = mSpecialChars;
            }
            mLetterPickerText.setText(letter);
            TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                    "Showing Letter popup Alphabet : " + letterPopupText);

            if (mPopupView != null && mLetterPickerText != null && isAdded()) {
                // Calculating thumb position to display letter popup view
                calculateXAndYPosition();
                mPopupWindow.update(mLetterPopupXOffset, mLetterPopupYOffset, -1, -1);
                mLetterPickerLayout.setVisibility(View.VISIBLE);

            }
        } else {
            if (mPopupView != null && mLetterPickerText != null && isAdded()) {
                mLetterPickerLayout.setVisibility(View.INVISIBLE);
            }
        }

        sHandler.removeCallbacks(mHideLetterPopupRunnable);
        sHandler.postDelayed(mHideLetterPopupRunnable, 1000);
        TraceLog.exitLog();
    }

    /**
     * @param position : recycle view position
     * @brief Function to display letter picker text value
     */
    private void updateLetterPopUp(int position) {
        TraceLog.entryLog();
        if (mRecyclerView != null && mPopupWindow != null && mLetterPopupVisibility) {
            FastScrollRecyclerView.SectionedAdapter sectionedAdapter =
                    (FastScrollRecyclerView.SectionedAdapter) mRecyclerView.getAdapter();
            String popupText = sectionedAdapter.getSectionName(position);
            TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                    "Updating Letter popup Position : " + position + " Text : " + popupText);
            if (popupText != null) {
                updateLetterPopUp(popupText);
            }
        }
        TraceLog.exitLog();
    }

    public void hideLetterPopup(boolean showLetterPopup) {
        removeLetterPopupIfShowing();
    }

    /**
     * @param enableLetterPopup : indicting to enable or disable popup
     * @brief Function enable or
     */
    public void enableLetterPopup(boolean enableLetterPopup) {
        TraceLog.entryLog();
        mLetterPopupVisibility = enableLetterPopup;
        //CACDF-143317 fix
        if (!mLetterPopupVisibility) {
            removeLetterPopupIfShowing();
        }
        setLetterPopUpWindow();
        TraceLog.exitLog();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mLetterPopupVisibility) {
            calculateXAndYPosition();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        removeLetterPopupIfShowing();
        mIsUpButtonTouchMoveOutside = false;
        mIsDownButtonTouchMoveOutside = false;
    }

    @Override
    public void onStop() {
        super.onStop();
        removeLetterPopupIfShowing();
        mIsUpButtonTouchMoveOutside = false;
        mIsDownButtonTouchMoveOutside = false;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        removeLetterPopupIfShowing();
    }

    /**
     * @param itemHeight   : Height of list
     * @param scrollOffset : To set progress of scroll bar
     * @brief This function is called while the fragment loaded in the parent fragment
     */
    public void initialize(int itemHeight, int scrollOffset, RecyclerView recyclerView) {
        TraceLog.entryLog();
        mRecyclerView = recyclerView;
        if (mRecyclerView != null && mRecyclerView.getAdapter() != null) {
            mLayoutManager = recyclerView.getLayoutManager();
            int numberOfColumns = 1;
            if (mLayoutManager instanceof GridLayoutManager) {
                numberOfColumns = ((GridLayoutManager) mLayoutManager).getSpanCount();
                mIsGridLayoutManager = true;
                mGridLayoutManager = (GridLayoutManager) mLayoutManager;
                int lastVisiblePosiiton = mGridLayoutManager.findLastVisibleItemPosition();
                int firstVisiblePosition = mGridLayoutManager.findFirstVisibleItemPosition();
                mVisibileItemCount = ((lastVisiblePosiiton - firstVisiblePosition) + 1) / numberOfColumns;
            } else {
                mIsGridLayoutManager = false;
                mLinearLayoutManager = (LinearLayoutManager) mLayoutManager;
                int lastVisiblePosiiton = mLinearLayoutManager.findLastCompletelyVisibleItemPosition();
                int firstVisiblePosition = mLinearLayoutManager.findFirstVisibleItemPosition();
                mVisibileItemCount = ((lastVisiblePosiiton - firstVisiblePosition) + 1);
            }
            mItemCount = mRecyclerView.getAdapter().getItemCount();
            int scrollBarHeight = mScrollBar.getHeight();
            float displayedItemCount = 0;
            int thumbHeight;

            thumbHeight = (mRecyclerView.getHeight() * mScrollBar.getHeight())
                    / calculateRecycleViewRange(numberOfColumns, itemHeight);
            if (thumbHeight > mScrollBar.getHeight()) {
                thumbHeight = mScrollBar.getHeight() - SCROLL_BAR_MINIMUM_HEIGHT;
            } else if (thumbHeight <= SCROLL_BAR_MINIMUM_HEIGHT) {
                thumbHeight = SCROLL_BAR_MINIMUM_HEIGHT;
            } else {
                TraceLog.log(Log.INFO, TAG, "Thumb Height" + thumbHeight);
            }
            mLoggerInstance.debug(CommonControlLoggerConstants.SCROLL_FRAGMENT_SCROLL_POSITION,
                    new Float[]{(float) scrollBarHeight, displayedItemCount, (float) thumbHeight});


            mThumb.setIntrinsicHeight(SCROLL_BAR_INTRINSIC_HEIGHT);
            mThumb.setIntrinsicWidth(thumbHeight);

            mScrollBar.setThumb(mThumb);
            mScrollBar.setThumbOffset(SCROLL_BAR_THUMB_OFFSET);
            if (itemHeight > 0) {
                mThumpScrollHeight = itemHeight * mVisibileItemCount;
                mListItemHeight = mThumpScrollHeight;
            }
            if (scrollOffset == DEFAULT_OFFSET) {
                mScrollBar.setProgress(DELTA_OFFSET);
                mScrollBar.setProgress(DEFAULT_OFFSET);
                mCurrentProgress = 0;
            }
            mScrollBar.setPadding(PADDING_DEFAULT, PADDING_DEFAULT, PADDING_DEFAULT, PADDING_DEFAULT);

            if (mIsTenPointOneP) {
                showScrollBar();
                setScrollbarVisibilityForTenPintOne();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param scrollOffset : To set progress of scroll bar
     * @brief This function is to set the scroll bar progress value.
     */
    public void setProgressValue(int scrollOffset) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setProgressValue: " + scrollOffset);
        if (mScrollBar != null && !mScrollBar.getTouchStatus()) {
            mScrollBar.setProgress(scrollOffset);
        } else {
            TraceLog.log(Log.WARN, TAG, "mScrollBar is null or tuch state ");
        }
        TraceLog.exitLog();
    }

    /**
     * @param recyclerView : To set progress of scroll bar
     * @brief This function is to set the scroll bar progress.
     */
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

    /**
     * @brief This function is to set the scroll bar progress.
     */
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

    /**
     * @brief This function is to get scroll bar thumb.
     */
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

    /**
     * @brief Shows hidden scrollbar or extends visible period for next mTimeToWait milliseconds
     */
    public void setScrollbarVisibility() {
        TraceLog.entryLog();
        if (!mTimerStatus) {
            mTimerStatus = true;
            sHandler.postDelayed(mHideScrollBarRunnable, sTimeToWait);
        } else {
            sHandler.removeCallbacks(mHideScrollBarRunnable);
            sHandler.postDelayed(mHideScrollBarRunnable, sTimeToWait);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Shows hidden scrollbar or extends visible period for next mTimeToWait milliseconds
     */
    public void setScrollbarVisibilityForTenPintOne() {
        TraceLog.entryLog();
        if (mIsTenPointOneP) {
            if (mScrollbarVisibility) {
                mScrollBar.setVisibility(View.VISIBLE);
            } else {
                sScrollBarHandler.removeCallbacks(mHideScrollBarRunnable);
                sScrollBarHandler.postDelayed(mHideScrollBarRunnable, sTimeToWait);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to hide scrollbar
     */
    public void hideScrollBar() {
        TraceLog.entryLog();
        mTimerStatus = false;
        mScrollbarVisibility = false;
        mScrollBar.setVisibility(View.GONE);
        if (mLetterPopupVisibility) {
            mLetterPickerLayout.setVisibility(View.INVISIBLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show scrollbar
     */
    public void showScrollBar() {
        TraceLog.entryLog();
        mTimerStatus = false;
        mScrollbarVisibility = false;
        mScrollBar.setVisibility(View.VISIBLE);
        TraceLog.exitLog();
    }

    /**
     * @param itemCount : Visible item count
     * @brief Method to set visible item count
     */
    public void setVisibleRows(int itemCount) {
        TraceLog.entryLog();
        mVisibileItemCount = itemCount;
        TraceLog.exitLog();
    }

    protected int getIncreaseStepValue() {
        int position = CommonControlConstants.BANK_SCROLLER_INDEX_RESET;
        if (mIsGridLayoutManager) {
            int firstPosition = mGridLayoutManager.findFirstCompletelyVisibleItemPosition();
            if (firstPosition == RecyclerView.NO_POSITION) {
                firstPosition = mGridLayoutManager.findFirstVisibleItemPosition();
                position = firstPosition;
            } else {
                position = firstPosition - findGridLayoutManagerVisibleItemCount(mGridLayoutManager);
            }
            if (position < 0) {
                position = 0;
            }
        } else {
            if (mLinearLayoutManager != null) {
                position = mLinearLayoutManager.findFirstCompletelyVisibleItemPosition()
                        - findLinerLayoutManagerVisibleItemCount(mLinearLayoutManager);
                if (position <= 0) {
                    position = 0;
                    mScrollBar.setProgress(0);
                }
            }
        }
        if (mUpButtonLongPressed) {
            //updateLetterPopUp(position);
        }
        return position;
    }


    /**
     * @brief This method find x and y points of a view
     * @param view : view.
     * @return point : points of view.
     */
    public Point getCoordinateOfView(View view) {
        int[] location = new int[2];
        view.getLocationInWindow(location);
        int x = location[0];
        int y = location[1];
        return new Point(x, y);
    }

    /**
     * @param x : x vale of the view location.
     * @param y : y value of the view location.
     * @return : id of the view were drag stop.
     * @brief : Method to check view position.
     */
    private boolean isViewInBounds(int x, int y, View view) {
        TraceLog.entryLog();
        boolean insideView = false;
        Rect outRect = new Rect();
        int[] location = new int[2];
        view.getDrawingRect(outRect);
        view.getLocationOnScreen(location);
        outRect.offset(location[0], location[1]);
        if (outRect.contains(x, y)) {
            insideView = true;
        }
        TraceLog.exitLog();
        return insideView;
    }

    /**
     * @brief Function to handle the up button functionality
     */
    @SuppressLint("ClickableViewAccessibility")
    private void increaseButtonHandle() {
        TraceLog.entryLog();

        mUpButton.setOnClickListener(v -> {
            mListener.onScrollDone(getIncreaseStepValue());
            mListener.onScrollDone(getIncreaseStepValue(), mUpButtonLongPressed, false);
        });

        mUpButton.setOnTouchListener(new View.OnTouchListener() {

            /**
             * Handler used for setting scrollbar visibility
             */
            private Handler mShowScrollBarHandler;

            /**
             * Runnable for setting scrollbar visibility
             */
            private Runnable mAction = new Runnable() {
                @Override
                public void run() {
                    mScrollbarVisibility = true;
                    findScrollbarStepValue();
                    mUpButtonLongPressed = true;
                    if (!mIsUpButtonTouchMoveOutside) {
                        mListener.onScrollDone(getIncreaseStepValue());
                        mListener.onScrollDone(getIncreaseStepValue(), mUpButtonLongPressed, false);
                        mListener.onFastScrollInitiatedFromScrollBar(true);
                    }
                    if (mShowScrollBarHandler != null) {
                        mShowScrollBarHandler.postDelayed(this, mScrollbarButtonTapDelay);
                    }
                }
            };

            /**
             * @brief Called when a touch event is dispatched to a view. This allows listeners to
             *        get a chance to respond before the target view.
             * @param increaseButtonView : The view the touch event has been dispatched to.
             * @param event : The MotionEvent object containing full information about the event.
             * @return boolean : True if the listener has consumed the event, false otherwise.
             */
            @Override
            public boolean onTouch(View increaseButtonView, MotionEvent event) {
                boolean touchEventReturn = false;
                int x = (int) event.getRawX();
                int y = (int) event.getRawY();
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        if (mUpButtonStatus) {
                            mScrollbarVisibility = true;
                        } else {
                            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                            mScrollbarVisibility = false;
                        }
                        setScrollbarVisibilityForTenPintOne();
                        mStartClickTime = Calendar.getInstance().getTimeInMillis();
                        mShowScrollBarHandler = new Handler();
                        mShowScrollBarHandler.postDelayed(mAction, LONG_PRESS_TIME_DELAY);
                        break;
                    case MotionEvent.ACTION_UP:
                        mListener.onFastScrollInitiatedFromScrollBar(false);
                        mScrollbarVisibility = false;
                        mIsUpButtonTouchMoveOutside = false;
                        mThumpScrollHeight = mListItemHeight;
                        mLongPressListItemCount = DISPLAYED_ITEM_COUNT;
                        long clickDurationOnActionUp = Calendar.getInstance().getTimeInMillis()
                                - mStartClickTime;
                        if (clickDurationOnActionUp < LONG_PRESS_TIME_DELAY) {
                            // we can handle normal click event here also
                        }
                        mUpButtonLongPressed = false;
                        mShowScrollBarHandler.removeCallbacks(mAction);
                        mShowScrollBarHandler = null;
                        mUpButton.playSoundEffect(android.view.SoundEffectConstants
                                .getContantForFocusDirection(View.FOCUS_DOWN));
                        setScrollbarVisibilityForTenPintOne();
                        break;
                    case MotionEvent.ACTION_MOVE:
                        if (!isViewInBounds(x, y, increaseButtonView)) {
                            mIsUpButtonTouchMoveOutside = true;
                        }
                        break;
                    case MotionEvent.ACTION_CANCEL:
                        mListener.onFastScrollInitiatedFromScrollBar(false);
                        mScrollbarVisibility = false;
                        mIsUpButtonTouchMoveOutside = false;
                        mThumpScrollHeight = mListItemHeight;
                        mLongPressListItemCount = DISPLAYED_ITEM_COUNT;
                        if (mShowScrollBarHandler == null) {
                            touchEventReturn = true;
                        } else {
                            mUpButtonLongPressed = false;
                            mShowScrollBarHandler.removeCallbacks(mAction);
                            mShowScrollBarHandler = null;
                        }
                        setScrollbarVisibilityForTenPintOne();
                        break;
                    default:
                        mLoggerInstance.warn(CommonControlLoggerConstants
                                .SCROLL_FRAGMENT_INVALID_TOUCH_EVENT_FOR_INCREASE_BUTTON);
                        break;
                }
                return touchEventReturn;
            }
        });
        TraceLog.exitLog();
    }

    int findLinerLayoutManagerVisibleItemCount(LinearLayoutManager layoutManager) {
        return ((layoutManager.findLastCompletelyVisibleItemPosition()
                - layoutManager.findFirstCompletelyVisibleItemPosition()) + 1);
    }

    int findGridLayoutManagerVisibleItemCount(GridLayoutManager layoutManager) {
        int lastVisiblePosiiton = layoutManager.findLastCompletelyVisibleItemPosition();
        int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
        return ((lastVisiblePosiiton - firstVisiblePosition) + 1);
    }

    private int getDecreaseStepValue() {
        int position = CommonControlConstants.BANK_SCROLLER_INDEX_RESET;
        if (mIsGridLayoutManager) {
            position = mGridLayoutManager.findLastVisibleItemPosition()
                    + findGridLayoutManagerVisibleItemCount(mGridLayoutManager);
            if (position >= mRecyclerView.getAdapter().getItemCount()) {
                position = mRecyclerView.getAdapter().getItemCount() - 1;
            }
        } else {
            if (mLinearLayoutManager != null) {
                position = mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        + findLinerLayoutManagerVisibleItemCount(mLinearLayoutManager);
                if (position >= mRecyclerView.getAdapter().getItemCount()) {
                    position = mRecyclerView.getAdapter().getItemCount() - 1;
                    setProgressValue(TOTAL_PROGRESS);
                }
            }
        }
        if (mDownButtonLongPressed) {
            //updateLetterPopUp(position);
        }
        return position;
    }

    protected int getDecreaseStepValueByOneStep() {
        int position = CommonControlConstants.BANK_SCROLLER_INDEX_RESET;
        if (mIsGridLayoutManager) {
            position = mGridLayoutManager.findLastCompletelyVisibleItemPosition() + 1;
            if (position >= mRecyclerView.getAdapter().getItemCount()) {
                position = mRecyclerView.getAdapter().getItemCount() - 1;
            }
        } else {
            if (mLinearLayoutManager != null) {
                position = mLinearLayoutManager.findLastCompletelyVisibleItemPosition() + 1;
                if (position >= mRecyclerView.getAdapter().getItemCount()) {
                    position = mRecyclerView.getAdapter().getItemCount() - 1;
                    setProgressValue(TOTAL_PROGRESS);
                }
            }
        }
        if (mDownButtonLongPressed) {
            //updateLetterPopUp(position);
        }
        return position;
    }

    /**
     * @brief Function to handle the down button functionality
     */
    @SuppressLint("ClickableViewAccessibility")
    private void decreaseButtonHandle() {
        TraceLog.entryLog();

        mDownButton.setOnClickListener(v -> {
            if (mDownButtonStatus) {
                mListener.onScrollDone(getDecreaseStepValue());
                mListener.onScrollDone(getDecreaseStepValueByOneStep(), mDownButtonLongPressed, false);
            }
        });

        mDownButton.setOnTouchListener(new View.OnTouchListener() {

            /**
             * Handler used for setting scrollbar visibility
             */
            private Handler mShowScrollBarHandler;

            /**
             * Runnable for setting scrollbar visibility
             */
            private Runnable mAction = new Runnable() {
                @Override
                public void run() {
                    mScrollbarVisibility = true;
                    findScrollbarStepValue();
                    mDownButtonLongPressed = true;
                    if (!mIsDownButtonTouchMoveOutside) {
                        mListener.onScrollDone(getDecreaseStepValue());
                        mListener.onScrollDone(getDecreaseStepValueByOneStep(), mDownButtonLongPressed, false);
                        mListener.onFastScrollInitiatedFromScrollBar(true);
                    }
                    if (mShowScrollBarHandler != null) {
                        mShowScrollBarHandler.postDelayed(this, mScrollbarButtonTapDelay);
                    }
                }
            };

            /**
             * @brief Called when a touch event is dispatched to a view. This allows listeners to
             *        get a chance to respond before the target view.
             * @param decreaseButtonView : The view the touch event has been dispatched to.
             * @param event : The MotionEvent object containing full information about the event.
             * @return boolean : True if the listener has consumed the event, false otherwise.
             */
            @Override
            public boolean onTouch(View decreaseButtonView, MotionEvent event) {
                boolean touchEventReturn = false;
                int x = (int) event.getRawX();
                int y = (int) event.getRawY();
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        if (mDownButtonStatus) {
                            mScrollbarVisibility = true;
                        } else {
                            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                            mScrollbarVisibility = false;
                        }
                        addLetterPopup();
                        setScrollbarVisibilityForTenPintOne();
                        mStartClickTime = Calendar.getInstance().getTimeInMillis();
                        mShowScrollBarHandler = new Handler();
                        mShowScrollBarHandler.postDelayed(mAction, LONG_PRESS_TIME_DELAY);
                        break;
                    case MotionEvent.ACTION_UP:
                        mScrollbarVisibility = false;
                        mIsDownButtonTouchMoveOutside = false;
                        mListener.onFastScrollInitiatedFromScrollBar(false);
                        mThumpScrollHeight = mListItemHeight;
                        mLongPressListItemCount = DISPLAYED_ITEM_COUNT;
                        long clickDurationOnActionUp = Calendar.getInstance().getTimeInMillis()
                                - mStartClickTime;
                        if (clickDurationOnActionUp < LONG_PRESS_TIME_DELAY) {
                            // we can handle normal click event here also
                        }
                        mDownButtonLongPressed = false;
                        mShowScrollBarHandler.removeCallbacks(mAction);
                        mShowScrollBarHandler = null;
                        mDownButton.playSoundEffect(android.view.SoundEffectConstants
                                .getContantForFocusDirection(View.FOCUS_DOWN));
                        setScrollbarVisibilityForTenPintOne();
                        break;
                    case MotionEvent.ACTION_MOVE:
                        if (!isViewInBounds(x, y, decreaseButtonView)) {
                            mIsDownButtonTouchMoveOutside = true;
                        }
                        break;
                    case MotionEvent.ACTION_CANCEL:
                        mListener.onFastScrollInitiatedFromScrollBar(false);
                        mScrollbarVisibility = false;
                        mIsDownButtonTouchMoveOutside = false;
                        mThumpScrollHeight = mListItemHeight;
                        mLongPressListItemCount = DISPLAYED_ITEM_COUNT;
                        if (mShowScrollBarHandler == null) {
                            touchEventReturn = true;
                        } else {
                            mDownButtonLongPressed = false;
                            mShowScrollBarHandler.removeCallbacks(mAction);
                            mShowScrollBarHandler = null;
                        }
                        setScrollbarVisibilityForTenPintOne();
                        break;
                    default:
                        mLoggerInstance.warn(CommonControlLoggerConstants
                                .SCROLL_FRAGMENT_INVALID_TOUCH_EVENT_FOR_DECREASE_BUTTON);
                        break;
                }
                return touchEventReturn;
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Function to handle the scroll functionality
     */
    @SuppressLint("ClickableViewAccessibility")
    private void scrollAction() {
        TraceLog.entryLog();
        increaseButtonHandle();
        decreaseButtonHandle();

        mScrollBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {

            /**
             * @brief Notification that the progress level has changed. Clients can use the from
             *        User parameter to distinguish user-initiated changes from those that occurred programmatically.
             * @param seekBar : The SeekBar whose progress has changed
             * @param progress : The current progress level.
             * @param fromUser : True if the progress change was initiated by the user.
             */
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                mSeekBarProgress = progress;
                if (mScrollBar.getTouchStatus()) {
                    int position = (progress * mRecyclerView.getAdapter().getItemCount()) / TOTAL_PROGRESS;

                    if (position == mRecyclerView.getAdapter().getItemCount()) {
                        updateLetterPopUp(position - CONSTANT_ONE);
                    } else {
                        updateLetterPopUp(position);
                    }
                    if (!mIsGridLayoutManager) {
                        if (mIsTotalProgressReached && progress < TOTAL_PROGRESS)  {
                            mListener.onScrollDone(getIncreaseStepValue());
                            mListener.onScrollDone(getIncreaseStepValue(), mUpButtonLongPressed, false);
                            mIsTotalProgressReached = false;
                        } else if (progress == TOTAL_PROGRESS) {
                            mIsTotalProgressReached = true;
                            mListener.onScrollDone(mRecyclerView.getAdapter().getItemCount() - CONSTANT_ONE);
                            mListener.onScrollDone(mRecyclerView.getAdapter().getItemCount() - CONSTANT_ONE,
                                    false, true);

                        } else {
                                mListener.onScrollDone(position);
                                mListener.onScrollDone(position, false, true);
                        }
                    } else {
                        if (progress == TOTAL_PROGRESS) {
                            mListener.onScrollDone(mRecyclerView.getAdapter().getItemCount() - CONSTANT_ONE);
                            mListener.onScrollDone(mRecyclerView.getAdapter().getItemCount() - CONSTANT_ONE,
                                    false, true);
                        } else {
                            mListener.onScrollDone(position);
                            mListener.onScrollDone(position, false, true);
                        }
                    }
                    if (position == 0) {
                        if (mIsGridLayoutManager) {
                            updateUpDownVisibility((GridLayoutManager) mRecyclerView.getLayoutManager(),
                                    mRecyclerView.getAdapter().getItemCount());
                        }
                    }
                } else {
                    mScrollBar.progressUpdate(progress);
                }
                if (progress != 0) {
                    if (mLetterPopupVisibility) {
                        //mLetterPickerLayout.setVisibility(View.VISIBLE);
                    }
                    mScrollbarVisibility = true;
                }
                mCurrentProgress = progress;
            }

            /**
             * @brief Notification that the user has started a touch gesture. Clients may want
             *        to use this to disable advancing the seekbar.
             * @param seekBar : The SeekBar in which the touch gesture began
             */
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // Nothing to perform
            }

            /**
             * @brief Notification that the user has finished a touch gesture. Clients may want
             *        to use this to re-enable advancing the seekbar.
             * @param seekBar : The SeekBar in which the touch gesture began
             */
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // Nothing to perform
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Function to find step value for the scroll bar
     */
    private void findScrollbarStepValue() {
        TraceLog.entryLog();
        long actionTimeDiff = Calendar.getInstance().getTimeInMillis()
                - mStartClickTime;

        if (actionTimeDiff > LONG_PRESS_TIME_DELAY) {
            mThumpScrollHeight = mListItemHeight * mLongPressListItemCount;
            mStartClickTime = Calendar.getInstance().getTimeInMillis();
            mLongPressListItemCount = mLongPressListItemCount + DISPLAYED_ITEM_COUNT;
        }
        TraceLog.exitLog();
    }


    /**
     * @param layoutManager : Linear layout manager for RecyclerView
     * @param listItemCount : Total line item in the list
     * @brief : Function to enable / disable the scrollbar up/down button
     *          Call this method when the layout manager for RecyclerView is Linear Layout.
     */
    public void updateUpDownVisibility(LinearLayoutManager layoutManager, int
            listItemCount) {
        TraceLog.entryLog();
        int position = layoutManager.findFirstCompletelyVisibleItemPosition();
        int mLastVisible = layoutManager.findLastCompletelyVisibleItemPosition();
        if (isUpAndDownButtonVisible()) {
            updateVisibility(position, mLastVisible, listItemCount);
        }
        TraceLog.exitLog();
    }

    /**
     * @param layoutManager : Grid layout manager for RecyclerView
     * @param listItemCount : Total line item in the list
     * @brief : Function to enable / disable the scrollbar up / down button.
     *          Call this method when the layout manager for RecyclerView is Gridlayout.
     */
    public void updateUpDownVisibility(GridLayoutManager layoutManager, int
            listItemCount) {
        TraceLog.entryLog();
        int position = layoutManager.findFirstCompletelyVisibleItemPosition();
        int mLastVisible = layoutManager.findLastCompletelyVisibleItemPosition();
        if (isUpAndDownButtonVisible()) {
            updateVisibility(position, mLastVisible, listItemCount);
        }
        TraceLog.exitLog();
    }

    /**
     * @return : True-Both up and down button visible,false-Otherwise
     * @brief : Check both up and down button visible
     */
    boolean isUpAndDownButtonVisible() {
        TraceLog.entryLog();
        boolean visibilityStatus = false;
        if (mDownButton != null && mUpButton != null) {
            visibilityStatus = mDownButton.getVisibility() == View.VISIBLE
                    && mUpButton
                    .getVisibility() == View.VISIBLE;
        }

        TraceLog.exitLog();
        return visibilityStatus;
    }

    /**
     * @param firstFullyVisiblePosition : Position of the first fully visible line item in the
     *                                  RecyclerView
     * @param lastFullyVisiblePosition  : Position of the last fully visible line item in the
     *                                  RecyclerView
     * @param listItemCount             :Total line item in the RecyclerView
     * @brief : Function to enable / disable the scrollbar up/down button.
     */
    void updateVisibility(int firstFullyVisiblePosition, int lastFullyVisiblePosition, int
            listItemCount) {
        TraceLog.entryLog();
        if (firstFullyVisiblePosition == CommonControlConstants.INDEX_ZERO
                && lastFullyVisiblePosition == (listItemCount - 1)) {
            enableDisableUpDownButton(CommonControlConstants.UP_DOWN_BUTTON, CommonControlConstants
                    .FALSE);
        } else if (firstFullyVisiblePosition == CommonControlConstants.INDEX_ZERO) {
            mIsTopBottomReached = CommonControlConstants.TRUE;
            enableDisableUpDownButton(CommonControlConstants.UP_BUTTON, CommonControlConstants
                    .FALSE);

        } else if (lastFullyVisiblePosition == (listItemCount - 1)) {
            mIsTopBottomReached = CommonControlConstants.TRUE;
            enableDisableUpDownButton(CommonControlConstants.DOWN_BUTTON, CommonControlConstants
                    .FALSE);


        } else if (mIsTopBottomReached) {
            mIsTopBottomReached = CommonControlConstants.FALSE;
            enableDisableUpDownButton(CommonControlConstants.UP_AND_DOWN_BUTTON,
                    CommonControlConstants.TRUE);

        } else {
            TraceLog.log(Log.INFO, TAG, "updateVisibility : Invalid condition");
        }
        TraceLog.exitLog();
    }


    /**
     * @param buttonIndicator : To identify which button has to enable or disable
     *                        1 -Up button,2-Down button, Else-Both up and down button.
     * @param status          : Enable/disable the up/down button.True-Enable, false-Disable
     * @brief : Function to disable / enable the scrollbar up/down button based the value of
     *          buttonIndicator.
     */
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
        if (mSeekBarStatus) {
            showScrollBar();
        } else {
            hideScrollBar();
        }
        // disable/ enable up button
        if (mContext != null) {
            mUpButton.setBackground(mUpButtonStatus
                    ? mContext.getResources()
                    .getDrawable(hmi.common.resources.R.drawable.scroll_bar_bt_bg) :
                    mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.scroll_bar_bt_bg_disabled));
            mUpButton.setImageResource(mUpButtonStatus
                    ? hmi.common.resources.R.drawable.ic_arrow_up_40 :
                    hmi.common.resources.R.drawable.ic_arrow_up_disabled_40);

            // disable/ enable down button
            mDownButton.setBackground(mDownButtonStatus
                    ? mContext.getResources()
                    .getDrawable(hmi.common.resources.R.drawable.scroll_bar_bt_bg) :
                    mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.scroll_bar_bt_bg_disabled));
            mDownButton.setImageResource(mDownButtonStatus
                    ? hmi.common.resources.R.drawable.ic_arrow_down_40 :
                    hmi.common.resources.R.drawable.ic_arrow_down_disabled_40);
        } else {
            TraceLog.log(Log.INFO, CommonControlConstants.TAG, "Scroll bar update button CONTEXT null");
        }

        //Disable button click sound
        if (mUpButtonStatus) {
            mUpButton.setSoundEffectsEnabled(true);
        } else {
            mUpButton.setSoundEffectsEnabled(false);
        }

        if (mDownButtonStatus) {
            mDownButton.setSoundEffectsEnabled(true);
        } else {
            mDownButton.setSoundEffectsEnabled(false);
        }

        TraceLog.exitLog();
    }

    /**
     * @param visibility :true -visible else invisible
     * @brief : Hide the scroll up and down button when all items are visible and show otherwise.
     */
    public void changeScrollUpAndDownButtonsVisibility(boolean visibility) {
        TraceLog.entryLog();
        if (visibility) {
            mDownButton.setVisibility(View.VISIBLE);
            mUpButton.setVisibility(View.VISIBLE);
            mScrollBar.setVisibility(View.VISIBLE);
        } else {
            mDownButton.setVisibility(View.INVISIBLE);
            mUpButton.setVisibility(View.INVISIBLE);
            mScrollBar.setVisibility(View.INVISIBLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface must be implemented by activities that contain this
     *          fragment to allow an interaction in this fragment to be communicated
     *          to the activity and potentially other fragments contained in that
     *          activity.
     */
    public interface ScrollFragmentInteractionListener {
        /**
         * @param position : Position offset for vertical scroll.
         * @brief This function scrolls RecycleView when scrollbar thumb is dragged
         */
        void onScrollDone(int position);

        /**
         * @param position    : Position offset for vertical scroll.
         * @param isLongPress - indicate the long press on up/down button
         * @brief This function scrolls RecycleView when scrollbar thumb
         *          is dragged and indicate the long press
         */
        default void onScrollDone(int position, boolean isLongPress, boolean isThumbDragging) {

        }

        default void onFastScrollInitiatedFromScrollBar(boolean isFastScrolling) {

        }
    }

}