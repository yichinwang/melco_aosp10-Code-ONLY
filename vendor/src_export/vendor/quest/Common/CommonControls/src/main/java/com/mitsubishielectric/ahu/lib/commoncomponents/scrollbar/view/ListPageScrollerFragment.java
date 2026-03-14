/**
 * @file        ListPageScrollerFragment.java
 * @brief       This class creates a Scrollbar up and down stepper implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Suhail KK
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Rect;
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
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.lib.commoncomponents.R;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Calendar;

/**
 * @brief This class creates a Scrollbar up and down stepper implementation.
 */
public class ListPageScrollerFragment extends Fragment {

    /**
     * Instance of Handler to display the popup
     */
    private static Handler sHandler = new Handler();

    /**
     * Delay between successive scrolls using up/down button
     */
    private static final int SCROLLBAR_BUTTON_TAB_DELAY = 50;

    /**
     * Minimum Height of Scrollbar thumb
     */
    private static final int LONG_PRESS_TIME_DELAY = 500;

    /**
     * Delay between successive long press using up/down button
     */
    private static final int SCROLLBAR_BUTTON_LONG_PRESS_DELAY = 200;

    /**
     * Maximum duration of single click for up/down buttons
     */
    private static final int SINGLE_CLICK_LIMIT = 50;

    /**
     * listener for recyclerView Scroll
     */
    private ScrollFragmentInteractionListener mListener;

    /**
     * Height of the visible items in the list or grid
     */
    private int mVisibleItemListHeight;

    /**
     * ImageButton For scrolling the list, one page up
     */
    private ImageButton mPageScrollUpButton;

    /**
     * ImageButtonFor scrolling the list, one page down
     */
    private ImageButton mPageScrollDownButton;

    /**
     * variable to store up/down arrow start click time
     */
    private long mStartClickTime;

    /**
     * Variable to store the up button status
     */
    private boolean mUpButtonStatus = true;

    /**
     * Variable to store the down button status
     */
    private boolean mDownButtonStatus = true;

    /**
     * Variable to store Audio manager object
     */
    private AudioManager mAudioManager;

    /**
     * Instance of RelativeLayout to manage letter Picker movement
     */
    private RelativeLayout mLetterPickerLayout;

    /**
     * Instance of PopupWindow to show letter Picker popupview
     */
    private PopupWindow mPopupWindow = null;

    /**
     * Instance of View to show letter Picker popupview
     */
    private View mPopupView;

    /**
     * Text view for displaying letter picker text
     */
    private TextView mLetterPickerText;

    private RecyclerView mRecyclerView;

    private int mLetterPopupXOffset;

    private int mLetterPopupYOffset;

    /**
     * Boolean value to save true/false for enable/disable letter popup
     */
    private boolean mLetterPopupVisibility;

    /**
     * Instance of ConstraintLayout to show letter Picker popupview
     */
    private ConstraintLayout mRelativeLayout;

    /**
     * holding the context
     */
    private Context mContext;

    /**
     * Value identify touch movement outside up button
     */
    private boolean mIsUpButtonTouchMoveOutside = false;

    /**
     * Value identify touch movement outside down button
     */
    private boolean mIsDownButtonTouchMoveOutside = false;


    /**
     * Variable for ListPagerFragment add  callback
     */
    private IListPageScrollerAddListener mListpagerAddCallback;

    /**
     * @brief Runnable to hide scrollbar visibility
     */
    private final Runnable mHideLetterPopupRunnable = () -> {
        if (mLetterPopupVisibility) {
            mLetterPickerLayout.setVisibility(View.INVISIBLE);
        }
    };

    /**
     * @brief This function is called while the fragment loaded in the parent fragment
     * @param inflater : To inflate views from this fragment
     * @param container : Instance of ViewGroup
     * @param savedInstanceState : To restore a previous state
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_list_page_scroller, container, false);
        mPageScrollUpButton = view.findViewById(R.id.image_page_scroll_up);
        mPageScrollDownButton = view.findViewById(R.id.image_page_scroll_down);
        mAudioManager = (AudioManager) getActivity().getSystemService(Context.AUDIO_SERVICE);
        mContext = view.getContext();
        LayoutInflater layoutInflater = (LayoutInflater) getContext()
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        mPopupView = layoutInflater.inflate(R.layout.letter_popup, null);
        mLetterPickerLayout = mPopupView.findViewById(R.id.relative_layout_letter_popup);
        mLetterPickerText = mPopupView.findViewById(R.id.tv_letter_popup_text);
        mRelativeLayout = view.findViewById(R.id.relative_layout_list_page_scroller);
        addClickListener();
        return view;
    }

    /**
     * @brief Fragment life cycle method
     * @param view inflated view
     * @param savedInstanceState Bundle
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (null != mListpagerAddCallback) {
            mListpagerAddCallback.onListPageScrollerAdded();
        }
    }

    /**
     * @param x  : x coordinate of popupview.
     * @param y  : y coordinate of popupview.
     * @brief This Function to display letter popup
     */
    public void setLetterPopUpPosition(final int x, final int y, RecyclerView recyclerView) {
        TraceLog.entryLog();
        int height = 100;
        if (mPopupWindow == null) {
            mPopupWindow = new PopupWindow();
            mPopupWindow.setContentView(mPopupView);
            mPopupWindow.setHeight(height);
            mPopupWindow.setWidth(height);
            mPopupWindow.setOutsideTouchable(true);
            mPopupWindow.setFocusable(false);
            mPopupWindow.setTouchable(false);
            mLetterPopupXOffset = x;
            mLetterPopupYOffset = y;
            mRecyclerView = recyclerView;
            TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                    " Letter popup position set X:" + mLetterPopupXOffset + " Y: " + mLetterPopupYOffset);
        }
        TraceLog.exitLog();
    }

    /**
     * @param enableLetterPopup   : indicting to enable or disable popup
     * @brief Function enable or
     */
    public void enableLetterPopup(boolean enableLetterPopup) {
        TraceLog.entryLog();
        mLetterPopupVisibility = enableLetterPopup;
        TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                " Letter popup enable status : " + enableLetterPopup);
        if (mLetterPickerLayout != null) {
            if (mLetterPopupVisibility) {
                mLetterPickerLayout.setVisibility(View.VISIBLE);
            } else {
                mLetterPickerLayout.setVisibility(View.INVISIBLE);
            }
        }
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
                mRelativeLayout.post(() -> {
                    mPopupWindow.dismiss();
                    mPopupWindow.showAtLocation(mRelativeLayout, Gravity.NO_GRAVITY,
                            mLetterPopupXOffset, mLetterPopupYOffset);
                });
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

    /**
     * @param letterPopupText   : To set letter picker
     * @brief Function to display letter picker text value
     */
    public void updateLetterPopUp(String letterPopupText) {
        TraceLog.entryLog();
        addLetterPopup();
        String letter;
        if (mLetterPopupVisibility && letterPopupText != null
                && !TextUtils.isEmpty(letterPopupText)) {
            if (Character.isDigit(letterPopupText.charAt(0))
                    || Character.isLetter(letterPopupText.charAt(0))) {
                letter = letterPopupText.toUpperCase();
            } else {
                letter = "!#;";
            }
            mLetterPickerText.setText(letter);
            TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                    "Showing Letter popup Alphabet : " + letterPopupText);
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
        sHandler.removeCallbacks(mHideLetterPopupRunnable);
        sHandler.postDelayed(mHideLetterPopupRunnable, 1000);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to display letter picker text value
     */
    private void updateLetterPopUp() {
        TraceLog.entryLog();
        int position;
        if (mRecyclerView != null) {
            RecyclerView.LayoutManager layoutManager = mRecyclerView.getLayoutManager();
            if (layoutManager instanceof GridLayoutManager) {
                position = ((GridLayoutManager) layoutManager).findFirstVisibleItemPosition();
            } else {
                position = ((LinearLayoutManager) layoutManager).findFirstVisibleItemPosition();
            }

            if (mPopupWindow != null && mLetterPopupVisibility && position != -1) {
                FastScrollRecyclerView.SectionedAdapter sectionedAdapter =
                        (FastScrollRecyclerView.SectionedAdapter) mRecyclerView.getAdapter();
                String popupText = sectionedAdapter.getSectionName(position);
                TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                        "Updating Letter popup Position : " + position + " Text : " + popupText);
                if (popupText != null) {
                    updateLetterPopUp(popupText);
                }
            } else {
                TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                        " popup window NULL or RV position INVALID");
            }
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                    " Recycle view object is NULL");
        }
        TraceLog.exitLog();
    }

    @Override
    public void onResume() {
        super.onResume();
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

    /**
     * @brief : initialize the visible height of the view.(View containing the list)
     * @param layoutWidth : visible height of the ListView, RecyclerView or GridView
     */
    public void initialize(int layoutWidth) {
        mVisibleItemListHeight = layoutWidth;
    }

    /**
     * @brief Function to initialize OnScrollFragmentInteractionListener instance
     * @param listener : Instance of OnScrollFragmentInteractionListener
     */
    public void addScrollFragmentInteractionListener(ScrollFragmentInteractionListener listener) {
        mListener = listener;
    }

    /**
     * @brief : This interface must be implemented by activities that contain this
     *        fragment to allow an interaction in this fragment to be communicated
     *        to the activity and potentially other fragments contained in that
     *        activity.
     */
    public interface ScrollFragmentInteractionListener {

        /**
         * @brief This function scrolls RecycleView when scrollbar thumb is dragged
         * @param position : Position offset for vertical scroll.
         */
        void onScrollDone(int position);

        default void onFastScrollInitiated(boolean isFastScrolling) {

        }

        default void onButtonClick(int buttonId) {

        }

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
     * @brief : Function to handle the scroll functionality
     */
    private void addClickListener() {
        increaseButtonHandle();
        decreaseButtonHandle();
    }

    /**
     * @brief : Function to handle the up button functionality
     */
    @SuppressLint("ClickableViewAccessibility")
    private void increaseButtonHandle() {

        mPageScrollUpButton.setOnClickListener(v -> {
            if (mListener != null) {
                mListener.onScrollDone(-mVisibleItemListHeight);
                mListener.onButtonClick(CommonControlConstants.UP_BUTTON);
            }

        });

        mPageScrollUpButton.setOnTouchListener(new View.OnTouchListener() {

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
                    if (!mIsUpButtonTouchMoveOutside) {
                        mListener.onScrollDone(-mVisibleItemListHeight);
                        mListener.onButtonClick(CommonControlConstants.UP_BUTTON);
                        mListener.onFastScrollInitiated(true);
                        updateLetterPopUp();
                    } else {
                        mListener.onFastScrollInitiated(false);
                    }
                    if (mShowScrollBarHandler != null) {
                        mShowScrollBarHandler.postDelayed(this, SCROLLBAR_BUTTON_LONG_PRESS_DELAY);
                    }
                }
            };

            /**
             * @brief : Called when a touch event is dispatched to a view. This allows listeners to
             *        get a chance to respond before the target view.
             * @param increaseButtonView : The view the touch event has been dispatched to.
             * @param  event : The MotionEvent object containing full information about the event.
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
                                mPageScrollUpButton.playSoundEffect(android.view.SoundEffectConstants
                                        .getContantForFocusDirection(View.FOCUS_DOWN));
                            } else {
                                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                            }
                            mStartClickTime = Calendar.getInstance().getTimeInMillis();
                            mShowScrollBarHandler = new Handler();
                            mShowScrollBarHandler.postDelayed(mAction, LONG_PRESS_TIME_DELAY);
                            break;
                        case MotionEvent.ACTION_UP:
                            mIsUpButtonTouchMoveOutside = false;
                            long clickDurationOnActionUp = Calendar.getInstance().getTimeInMillis()
                                    - mStartClickTime;
                            if (clickDurationOnActionUp < LONG_PRESS_TIME_DELAY) {
                                //Handle onclick if needed
                            }
                            mShowScrollBarHandler.removeCallbacks(mAction);
                            mShowScrollBarHandler = null;
                            if(mListener != null) {
                                mListener.onFastScrollInitiated(false);
                            }
                            break;
                        case MotionEvent.ACTION_MOVE:
                            if (!isViewInBounds(x, y, increaseButtonView)) {
                                mIsUpButtonTouchMoveOutside = true;
                            }
                            break;
                        case MotionEvent.ACTION_CANCEL:
                            mIsUpButtonTouchMoveOutside = false;
                            if (mShowScrollBarHandler == null) {
                                touchEventReturn = true;
                            } else {
                                mShowScrollBarHandler.removeCallbacks(mAction);
                                mShowScrollBarHandler = null;
                                if(mListener != null) {
                                    mListener.onFastScrollInitiated(false);
                                }
                            }
                            break;
                        default:
                            break;
                    }
                return touchEventReturn;
            }
        });

    }

    /**
     * @brief : Function to handle the down button functionality
     */
    @SuppressLint("ClickableViewAccessibility")
    private void decreaseButtonHandle() {

        mPageScrollDownButton.setOnClickListener(v -> {
            if (mListener != null) {
                mListener.onScrollDone(mVisibleItemListHeight);
                mListener.onButtonClick(CommonControlConstants.DOWN_BUTTON);
            }

        });

        mPageScrollDownButton.setOnTouchListener(new View.OnTouchListener() {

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
                    if (!mIsDownButtonTouchMoveOutside) {
                        mListener.onScrollDone(mVisibleItemListHeight);
                        mListener.onButtonClick(CommonControlConstants.DOWN_BUTTON);
                        mListener.onFastScrollInitiated(true);
                        updateLetterPopUp();
                    } else {
                        mListener.onFastScrollInitiated(false);
                    }
                    if (mShowScrollBarHandler != null) {
                        mShowScrollBarHandler.postDelayed(this, SCROLLBAR_BUTTON_LONG_PRESS_DELAY);
                    }
                }
            };

            /**
             * @brief : Called when a touch event is dispatched to a view. This allows listeners to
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
                                mPageScrollDownButton.playSoundEffect(android.view.SoundEffectConstants
                                        .getContantForFocusDirection(View.FOCUS_DOWN));
                            } else {
                                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                            }
                            mStartClickTime = Calendar.getInstance().getTimeInMillis();
                            mShowScrollBarHandler = new Handler();
                            mShowScrollBarHandler.postDelayed(mAction, LONG_PRESS_TIME_DELAY);
                            break;
                        case MotionEvent.ACTION_UP:
                            mIsDownButtonTouchMoveOutside = false;
                            long clickDurationOnActionUp = Calendar.getInstance().getTimeInMillis()
                                    - mStartClickTime;
                            if (clickDurationOnActionUp < LONG_PRESS_TIME_DELAY) {
                                //Handle onclick if needed
                            }
                            mShowScrollBarHandler.removeCallbacks(mAction);
                            mShowScrollBarHandler = null;
                            if(mListener != null) {
                                mListener.onFastScrollInitiated(false);
                            }
                            break;
                        case MotionEvent.ACTION_MOVE:
                            if (!isViewInBounds(x, y, decreaseButtonView)) {
                                mIsDownButtonTouchMoveOutside = true;
                            }
                            break;
                        case MotionEvent.ACTION_CANCEL:
                            mIsDownButtonTouchMoveOutside = false;
                            if (mShowScrollBarHandler == null) {
                                touchEventReturn = true;
                            } else {
                                mShowScrollBarHandler.removeCallbacks(mAction);
                                mShowScrollBarHandler = null;
                                if(mListener != null) {
                                    mListener.onFastScrollInitiated(false);
                                }
                            }

                        break;
                    default:
                        break;
                }
                return touchEventReturn;
            }
        });
    }

    /**
     * @brief : Hide the scroll up and down button when all items are visible and show otherwise.
     * @param visibility :true -visible else invisible
     */
    public void changeScrollUpAndDownButtonsVisibility(boolean visibility) {
        if (visibility) {
            mPageScrollDownButton.setVisibility(View.VISIBLE);
            mPageScrollUpButton.setVisibility(View.VISIBLE);

        } else {
            mPageScrollDownButton.setVisibility(View.INVISIBLE);
            mPageScrollUpButton.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * @brief : Function to enable / disable the scrollbar up/down button
     *          Call this method when the layout manager for RecyclerView is Linear Layout.
     * @param layoutManager : Linear layout manager for RecyclerView
     * @param listItemCount : Total line item in the list
     */
    public void updateUpDownVisibility(LinearLayoutManager layoutManager, int
            listItemCount) {
        int position = layoutManager.findFirstCompletelyVisibleItemPosition();
        int mLastVisible = layoutManager.findLastCompletelyVisibleItemPosition();
        if (isUpAndDownButtonVisible()) {
            updateVisibility(position, mLastVisible, listItemCount);
        }
    }

    /**
     * @brief : Function to enable / disable the scrollbar up / down button.
     *          Call this method when the layout manager for RecyclerView is Gridlayout.
     * @param layoutManager : Grid layout manager for RecyclerView
     * @param listItemCount : Total line item in the list
     */
    public void updateUpDownVisibility(GridLayoutManager layoutManager, int
            listItemCount) {
        int position = layoutManager.findFirstCompletelyVisibleItemPosition();
        int mLastVisible = layoutManager.findLastCompletelyVisibleItemPosition();
        if (isUpAndDownButtonVisible()) {
            updateVisibility(position, mLastVisible, listItemCount);
        }
    }

    /**
     * @brief : Function to enable / disable the scrollbar up/down button.
     * @param firstFullyVisiblePosition : Position of the first fully visible line item in the
     *                                  RecyclerView
     * @param lastFullyVisiblePosition  : Position of the last fully visible line item in the
     *                                  RecyclerView
     * @param listItemCount             :Total line item in the RecyclerView
     */
    private void updateVisibility(int firstFullyVisiblePosition, int lastFullyVisiblePosition, int
            listItemCount) {
        enableDisableUpDownButton(CommonControlConstants.UP_BUTTON, firstFullyVisiblePosition
                == CommonControlConstants.INDEX_ZERO ? CommonControlConstants.FALSE : CommonControlConstants.TRUE);
        enableDisableUpDownButton(CommonControlConstants.DOWN_BUTTON, lastFullyVisiblePosition
                == (listItemCount - 1) ? CommonControlConstants.FALSE : CommonControlConstants.TRUE);
    }

    /**
     * @brief : Function to disable / enable the scrollbar up/down button based the value of
     *          buttonIndicator.
     * @param buttonIndicator : To identify which button has to enable or disable
     *                        1 -Up button,2-Down button, Else-Both up and down button.
     * @param status : Enable/disable the up/down button.True-Enable, false-Disable
     */
    public void enableDisableUpDownButton(int buttonIndicator, boolean status) {
        switch (buttonIndicator) {
            case CommonControlConstants.UP_BUTTON:
                mUpButtonStatus = status;
                break;
            case CommonControlConstants.DOWN_BUTTON:
                mDownButtonStatus = status;
                break;
            default :
                mUpButtonStatus = mDownButtonStatus = status;
                break;
        }

        mPageScrollUpButton.setBackground(mUpButtonStatus
                ? getActivity().getResources()
                .getDrawable(hmi.common.resources.R.drawable.scroll_bar_bt_bg) :
                getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.scroll_bar_bt_bg_disabled));
        mPageScrollUpButton.setImageResource(mUpButtonStatus
                ? hmi.common.resources.R.drawable.ic_arrow_up_40 :
                hmi.common.resources.R.drawable.ic_arrow_up_disabled_40);

        mPageScrollDownButton.setBackground(mDownButtonStatus
                ? getActivity().getResources()
                .getDrawable(hmi.common.resources.R.drawable.scroll_bar_bt_bg) :
                getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.scroll_bar_bt_bg_disabled));
        mPageScrollDownButton.setImageResource(mDownButtonStatus
                ? hmi.common.resources.R.drawable.ic_arrow_down_40 :
                hmi.common.resources.R.drawable.ic_arrow_down_disabled_40);

        if (!mUpButtonStatus || !mDownButtonStatus) {
            mListener.onFastScrollInitiated(false);
        }

    }

    /**
     * @brief : Check both up and down button visible
     * @return : True-Both up and down button visible,false-Otherwise
     */
    private boolean isUpAndDownButtonVisible() {
        return mPageScrollDownButton.getVisibility() == View.VISIBLE
                && mPageScrollUpButton
                .getVisibility() == View.VISIBLE;
    }

    /**
     * @brief : Register for ListPager addListener
     * @param iListPageScrollerAddListener : ListPager Add Listener
     */
    public void setListPagerAddListener(IListPageScrollerAddListener iListPageScrollerAddListener) {
        mListpagerAddCallback = iListPageScrollerAddListener;
    }

    /**
     * @brief Callback interface for ListpageScrollerfragment add.
     */
    public interface IListPageScrollerAddListener {
        /**
         * @brief This method will be called when the ListpageScrollerfragment view has created.
         */
        void onListPageScrollerAdded();
    }
}
