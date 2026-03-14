/**
 * @file ScrollFragment.java
 * @brief This class creates a Scrollbar implementation.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *          ALL RIGHTS RESERVED
 * @author Akhil Mukund
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view;

import static com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants.TAG;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RoundRectShape;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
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
import android.widget.SeekBar.OnSeekBarChangeListener;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.mitsubishielectric.ahu.lib.commoncomponents.R;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlLoggerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Calendar;


/**
 * @brief This class creates a Scrollbar implementation.
 */
public class ScrollFragment extends Fragment {

    /**
     * Minimum Height of Scrollbar thumb
     */
    private static final int SCROLL_BAR_MINIMUM_HEIGHT = 20;

    /**
     * Maximum Height of Scrollbar thumb
     */
    private static final int SCROLL_BAR_MAXIMUM_HEIGHT = 500;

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
     * Integer value to store default padding value.
     * By default the vertical seek bar internally using some padding value.
     * Because of this additional empty space is displaying.
     * To avoid this we are using PADDING_DEFAULT as 0.
     */
    private static final int PADDING_DEFAULT = 0;

    /**
     * Instance of Handler to display the scroll bar
     */
    private static Handler sHandler = new Handler();

    /**
     * Waiting time before scrollbar visibility is turned off
     */
    private static int sTimeToWait = 5000;

    /**
     * Move Thump to Some delta position down initially
     */
    private static final int DELTA_OFFSET = 1;

    /**
     * Default Displacement for thumb
     */
    private static final int DEFAULT_OFFSET = 0;

    /**
     * Instance of ShapeDrawable to display the scroll bar thump
     */
    private ShapeDrawable mThumb = new ShapeDrawable(new RoundRectShape(new float[]{50, 50, 50, 50,
        50, 50, 50, 50, 50}, null, new float[] {50, 50, 50, 50, 50, 50, 50, 50, 50}));

    /**
     * Variable to store the scrollbar is on the top or bottom.
     */
    private boolean mIsTopBottomReached;


    /**
     * Instance of VerticalSeekBar to display the scroll bar
     */
    private VerticalSeekBar mScrollBar;

    /**
     * Instance of ImageButton to manage the up buttons
     */
    private ImageButton mUpButton;

    /**
     * Instance of ImageButton to manage the down buttons
     */
    private ImageButton mDownButton;

    /**
     * Variable to store the up button status
     */
    private boolean mUpButtonStatus = true;

    /**
     * Variable to store the up button status
     */
    private boolean mSeekBarStatus = true;

    /**
     * Variable to store the down button status
     */
    private boolean mDownButtonStatus = true;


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
    private ScrollFragmentInteractionListener mListener;

    /**
     * Integer value to store the current progress value for thumb
     */
    private int mCurrentProgress = 0;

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
     * Boolean value to save true/false for enable/disable letter popup
     */
    private boolean mLetterPopupVisibility;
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
    private PopupWindow mPopupWindow;

    /**
     * Instance of View to show letter Picker popupview
     */
    private View mPopupView;
    /**
     * holding the context
     */
    private Context mContext;


    /**
     * @brief Runnable to hide scrollbar visibility
     */
    private final Runnable mHideScrollBarRunnable  = () -> {
        if (mScrollbarVisibility) {
            mTimerStatus = false;
            mScrollbarVisibility = false;
            if (mLetterPopupVisibility) {
                mLetterPickerLayout.setVisibility(View.INVISIBLE);
            }
        }
    };

    /**
     * Integer value to store popupWidth
     */
    private int mPopupWidth;

    /**
     * Integer value to store popupHeight
     */
    private int mPopupHeight;

    /**
     * Scroll fragment constructor
     */
    public ScrollFragment() {
        mLoggerInstance = LogUtility.getLogInstance();
    }

    /**
     * @param listener : Instance of OnScrollFragmentInteractionListener
     * @brief Function to initailize OnScrollFragmentInteractionListener instance
     */
    public void addScrollFragmentInteractionListener(ScrollFragmentInteractionListener listener) {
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
        if (mContext != null) {
            mThumb.getPaint().setColor(mContext.getResources().getColor(hmi.common
                    .resources.R.color.color_scroll_bar_slider_active_bg_grad_start));
        }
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
     * @param x  : x coordinate of popupview.
     * @param y  : y coordinate of popupview.
     * @brief This Function to display letter popup
     */
    public void setLetterPopUpPosition(final int x, final int y) {
        mPopupWindow = new PopupWindow();
        mPopupWindow.setContentView(mPopupView);
        mPopupWindow.setHeight(100);
        mPopupWindow.setWidth(100);
        mPopupWindow.setOutsideTouchable(true);
        mPopupWindow.setFocusable(false);
        mPopupWindow.setTouchable(false);

        if (mPopupWindow != null && !mPopupWindow.isShowing()) {
            mRelativeLayout.post(() -> mPopupWindow.showAtLocation(mRelativeLayout, Gravity.NO_GRAVITY,
                    x, y));
        }
    }

    /**
     * @param letterPopupText   : To set letter picker
     * @param letterPopupEnable : Boolean value to enable or disable letter picker
     * @brief Function to display letter picker text value
     */
    public void updateLetterPopUp(String letterPopupText, boolean letterPopupEnable) {
        TraceLog.entryLog();
        mLetterPopupVisibility = letterPopupEnable;
        if (mLetterPopupVisibility) {
            mLetterPickerText.setText(letterPopupText);
            if (mPopupView != null && mLetterPickerText != null && isAdded()) {
                mLetterPickerText.post(() -> {
                    mLetterPickerLayout.setVisibility(View.VISIBLE);
                });
            }
        } else {
            if (mPopupView != null && mLetterPickerText != null && isAdded()) {
                mLetterPickerText.post(() -> {
                    mLetterPickerLayout.setVisibility(View.INVISIBLE);
                });
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param max          : Maximum range of scroll bar based on list item count.
     * @param itemHeight   : Height of list
     * @param scrollOffset : To set progress of scroll bar
     * @param itemCount    : Total list item count
     * @brief This function is called while the fragment loaded in the parent fragment
     */

    public void initialize(int max, int itemHeight, int scrollOffset, int itemCount,
                           LinearLayoutManager linearLayoutManager) {
        TraceLog.entryLog();
        if (linearLayoutManager != null) {
            int lastVisiblePosiiton = linearLayoutManager.findLastCompletelyVisibleItemPosition();
            int firstVisiblePosition = linearLayoutManager.findFirstVisibleItemPosition();
            mVisibileItemCount = ((lastVisiblePosiiton - firstVisiblePosition) + 1);
        }
        initialize(max, itemHeight, scrollOffset, itemCount);
        TraceLog.exitLog();
    }


    /**
     * @param max          : Maximum range of scroll bar based on list item count.
     * @param itemHeight   : Height of list
     * @param scrollOffset : To set progress of scroll bar
     * @param itemCount    : Total list item count
     * @brief This function is called while the fragment loaded in the parent fragment
     */
    public void initialize(int max, int itemHeight, int scrollOffset, int itemCount,
                           GridLayoutManager gridLayoutManager) {
        TraceLog.entryLog();
        if (gridLayoutManager != null) {
            int spanCount = gridLayoutManager.getSpanCount();
            int lastVisiblePosiiton = gridLayoutManager.findLastVisibleItemPosition();
            int firstVisiblePosition = gridLayoutManager.findFirstVisibleItemPosition();
            mVisibileItemCount = ((lastVisiblePosiiton - firstVisiblePosition) + 1) / spanCount;
        }
        initialize(max, itemHeight, scrollOffset, itemCount);
        TraceLog.exitLog();
    }

    /**
     * @param max          : Maximum range of scroll bar based on list item count.
     * @param itemHeight   : Height of list
     * @param scrollOffset : To set progress of scroll bar
     * @param itemCount    : Total list item count
     * @brief This function is called while the fragment loaded in the parent fragment
     */
    public void initialize(int max, int itemHeight, int scrollOffset, int itemCount) {
        TraceLog.entryLog();
        int scrollBarHeight = mScrollBar.getHeight();
        float displayedItemCount = 0;
        int thumbHeight;
        if (itemHeight != 0 && itemCount != 0) {
            displayedItemCount = (float) ((double) scrollBarHeight / itemHeight);
            thumbHeight = (int) (scrollBarHeight * displayedItemCount) / itemCount;
        } else {
            thumbHeight = SCROLL_BAR_MAXIMUM_HEIGHT;
        }
        mLoggerInstance.debug(CommonControlLoggerConstants.SCROLL_FRAGMENT_SCROLL_POSITION,
                new Float[]{(float) scrollBarHeight, displayedItemCount, (float) thumbHeight});
        // setting minimum and maximum limit for scrollbar thumb
        if (thumbHeight <= SCROLL_BAR_MINIMUM_HEIGHT) {
            thumbHeight = SCROLL_BAR_MINIMUM_HEIGHT;
        } else if (thumbHeight >= SCROLL_BAR_MAXIMUM_HEIGHT) {
            thumbHeight = SCROLL_BAR_MAXIMUM_HEIGHT;
        } else {
            TraceLog.log(Log.INFO, TAG, "Thumb Height" + thumbHeight);
        }
        mThumb.setIntrinsicHeight(SCROLL_BAR_INTRINSIC_HEIGHT);
        mThumb.setIntrinsicWidth(thumbHeight);
        mScrollBar.setMax(max);
        mScrollBar.setThumb(mThumb);
        mScrollBar.setThumbOffset(SCROLL_BAR_THUMB_OFFSET);
        if (itemHeight > 0) {
            mThumpScrollHeight = itemHeight * mVisibileItemCount;
            mListItemHeight = mThumpScrollHeight;
        }
        if (scrollOffset == DEFAULT_OFFSET) {
            mScrollBar.setProgress(DELTA_OFFSET);
        } else {
            mScrollBar.setProgress(scrollOffset);
        }
        mScrollBar.setPadding(PADDING_DEFAULT, PADDING_DEFAULT, PADDING_DEFAULT, PADDING_DEFAULT);
        TraceLog.exitLog();
    }

    /**
     * @param displacement : To set progress of scroll bar
     * @brief This function is to set the scroll bar progress.
     */
    public void onScrollComplete(int displacement) {
        TraceLog.entryLog();
        mScrollBar.setProgress(displacement);
        TraceLog.exitLog();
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
     * @brief Method to hide scrollbar
     */
    public void hideScrollBar() {
        TraceLog.entryLog();
        mTimerStatus = false;
        mScrollbarVisibility = false;
        mScrollBar.setVisibility(View.INVISIBLE);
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

    /**
     * @brief Function to handle the up button functionality
     */
    @SuppressLint("ClickableViewAccessibility")
    private void increaseButtonHandle() {
        TraceLog.entryLog();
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
                    mListener.onScrollDone(-mThumpScrollHeight);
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
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        if (mUpButtonStatus) {
                            mUpButton.playSoundEffect(android.view.SoundEffectConstants
                                    .getContantForFocusDirection(View.FOCUS_DOWN));
                            mScrollbarVisibility = false;
                        } else {
                            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                        }

                        if (mLetterPopupVisibility) {
                            mLetterPickerLayout.setVisibility(View.VISIBLE);
                        }
                        mStartClickTime = Calendar.getInstance().getTimeInMillis();
                        mShowScrollBarHandler = new Handler();
                        mShowScrollBarHandler.postDelayed(mAction, LONG_PRESS_TIME_DELAY);
                        break;
                    case MotionEvent.ACTION_UP:
                        mScrollbarVisibility = true;
                        mThumpScrollHeight = mListItemHeight;
                        mLongPressListItemCount = DISPLAYED_ITEM_COUNT;
                        long clickDurationOnActionUp = Calendar.getInstance().getTimeInMillis()
                                - mStartClickTime;
                        if (clickDurationOnActionUp < LONG_PRESS_TIME_DELAY) {
                            mListener.onScrollDone(-mThumpScrollHeight);
                        }
                        mShowScrollBarHandler.removeCallbacks(mAction);
                        mShowScrollBarHandler = null;
                        mUpButton.playSoundEffect(android.view.SoundEffectConstants
                                .getContantForFocusDirection(View.FOCUS_DOWN));
                        break;
                    case MotionEvent.ACTION_CANCEL:
                        mScrollbarVisibility = true;
                        mThumpScrollHeight = mListItemHeight;
                        mLongPressListItemCount = DISPLAYED_ITEM_COUNT;
                        if (mShowScrollBarHandler == null) {
                            touchEventReturn = true;
                        } else {
                            mShowScrollBarHandler.removeCallbacks(mAction);
                            mShowScrollBarHandler = null;
                        }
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

    /**
     * @brief Function to handle the down button functionality
     */
    @SuppressLint("ClickableViewAccessibility")
    private void decreaseButtonHandle() {
        TraceLog.entryLog();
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
                    mListener.onScrollDone(mThumpScrollHeight);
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
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        if (mDownButtonStatus) {
                            mDownButton.playSoundEffect(android.view.SoundEffectConstants
                                    .getContantForFocusDirection(View.FOCUS_DOWN));
                            mScrollbarVisibility = false;
                        } else {
                            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                        }

                        if (mLetterPopupVisibility) {
                            mLetterPickerLayout.setVisibility(View.VISIBLE);
                        }
                        mStartClickTime = Calendar.getInstance().getTimeInMillis();
                        mShowScrollBarHandler = new Handler();
                        mShowScrollBarHandler.postDelayed(mAction, LONG_PRESS_TIME_DELAY);
                        break;
                    case MotionEvent.ACTION_UP:
                        mScrollbarVisibility = true;
                        mThumpScrollHeight = mListItemHeight;
                        mLongPressListItemCount = DISPLAYED_ITEM_COUNT;
                        long clickDurationOnActionUp = Calendar.getInstance().getTimeInMillis()
                                - mStartClickTime;
                        if (clickDurationOnActionUp < LONG_PRESS_TIME_DELAY) {
                            mListener.onScrollDone(mThumpScrollHeight);
                        }
                        mShowScrollBarHandler.removeCallbacks(mAction);
                        mShowScrollBarHandler = null;
                        mDownButton.playSoundEffect(android.view.SoundEffectConstants
                                .getContantForFocusDirection(View.FOCUS_DOWN));
                        break;
                    case MotionEvent.ACTION_CANCEL:
                        mScrollbarVisibility = true;
                        mThumpScrollHeight = mListItemHeight;
                        mLongPressListItemCount = DISPLAYED_ITEM_COUNT;
                        if (mShowScrollBarHandler == null) {
                            touchEventReturn = true;
                        } else {
                            mShowScrollBarHandler.removeCallbacks(mAction);
                            mShowScrollBarHandler = null;
                        }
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
    private void scrollAction() {
        TraceLog.entryLog();
        increaseButtonHandle();
        decreaseButtonHandle();
        mScrollBar.setOnSeekBarChangeListener(new OnSeekBarChangeListener() {

            /**
             * @brief Notification that the progress level has changed. Clients can use the from
             *        User parameter to distinguish user-initiated changes from those that occurred programmatically.
             * @param seekBar : The SeekBar whose progress has changed
             * @param progress : The current progress level.
             * @param fromUser : True if the progress change was initiated by the user.
             */
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (mScrollBar.getTouchStatus()) {
                    int displacement;
                    displacement = progress - mCurrentProgress;
                    mListener.onScrollDone(displacement);
                } else {
                    mScrollBar.progressUpdate(progress);
                }
                if (progress != 0) {
                    if (mLetterPopupVisibility) {
                        mLetterPickerLayout.setVisibility(View.VISIBLE);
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
    private boolean isUpAndDownButtonVisible() {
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
    private void updateVisibility(int firstFullyVisiblePosition, int lastFullyVisiblePosition, int
            listItemCount) {
        TraceLog.entryLog();
        if (firstFullyVisiblePosition == CommonControlConstants.INDEX_ZERO && mUpButtonStatus
                && lastFullyVisiblePosition == (listItemCount - 1) && mDownButtonStatus) {
            enableDisableUpDownButton(CommonControlConstants.UP_DOWN_BUTTON, CommonControlConstants
                    .FALSE);
        } else if (firstFullyVisiblePosition == CommonControlConstants.INDEX_ZERO && mUpButtonStatus) {
            mIsTopBottomReached = CommonControlConstants.TRUE;
            enableDisableUpDownButton(CommonControlConstants.UP_BUTTON, CommonControlConstants
                    .FALSE);

        } else if (lastFullyVisiblePosition == (listItemCount - 1) && mDownButtonStatus) {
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
    private void enableDisableUpDownButton(int buttonIndicator, boolean status) {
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
        mUpButton.setBackground(mUpButtonStatus
                ? getActivity().getResources()
                .getDrawable(hmi.common.resources.R.drawable.scroll_bar_bt_bg) :
                getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.scroll_bar_bt_bg_disabled));
        mUpButton.setImageResource(mUpButtonStatus
                ? hmi.common.resources.R.drawable.ic_arrow_up_40 :
                hmi.common.resources.R.drawable.ic_arrow_up_disabled_40);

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
    }

}