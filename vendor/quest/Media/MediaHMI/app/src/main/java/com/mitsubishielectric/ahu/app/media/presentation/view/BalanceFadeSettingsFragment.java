/**
 * @file        BalanceFadeSettingsFragment.java
 * @brief       This file contains the implementation of BalanceFadeSettingsFragment class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Kiran
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.CommonTouchListener;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Objects;

/**
 * @brief BalanceFadeSettingsFragment class contain the implementation to show the balance/fade
 *        settings indicator to the user.
 */
public class BalanceFadeSettingsFragment extends Fragment implements
        View.OnClickListener {

    /**
     * Variable for storing balance & fade update time delay.
     */
    public static final int BALANCE_FADE_TIMER_DELAY = 250;

    /**
     * Variable for storing balance & fade sphere diameter for 7.
     */
    public static final int SPHERE_DIAMETER_7 = 105;

    /**
     * Variable for storing balance & fade sphere diameter for 10.25.
     */
    public static final int SPHERE_DIAMETER_10_25 = 105;

    /**
     * Variable for storing balance & fade sphere diameter for 8.4.
     */
    public static final int SPHERE_DIAMETER_8_4 = 81;

    /**
     * Variable for storing balance & fade sphere diameter for 10.1L.
     */
    public static final int SPHERE_DIAMETER_10_1 = 110;

    /**
     * Variable for storing balance & fade sphere diameter for 10.1P.
     */
    public static final int SPHERE_DIAMETER_10_1P = 100;

    /**
     * Maximum count of points in an axis.
     */
    public static final int MAXIMUM_UNIT_COUNT = 18;

    /**
     * Variable for storing constant for multiplying.
     */
    public static final double CONST_TWO_FIVE = 2.5;

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Parent listener object of type ISettingsView.
     */
    @Nullable
    private ISettingsView mParentListener;

    /**
     * Image view to store car background image.
     */
    private ImageView mCarBackgroundImage;

    /**
     * Image view to store center circle image.
     */
    private ImageView mCenterCircleImage;

    /**
     * Image view to store right down speaker background image.
     */
    private ImageView mRightDownSpeakerImage;

    /**
     * Image view to store left down speaker image.
     */
    private ImageView mLeftDownSpeakerImage;

    /**
     * Image view to store center axis image.
     */
    private ImageView mSettingsAxisImage;

    /**
     * Image view for balance fade.
     */
    private ImageView mBalanceFadeImage;

    /**
     * Variable for back button parent layout.
     */
    private RelativeLayout mRelativeLayoutBackButton;

    /**
     * Variable for balance and fade parent layout.
     */
    private RelativeLayout mRelativeDraggagleLayout;

    /**
     * Variable for balance and fade left arrow layout.
     */
    private RelativeLayout mRelativeLayoutArrowLeft;

    /**
     * Variable for balance and fade right arrow layout.
     */
    private RelativeLayout mRelativeLayoutArrowRight;

    /**
     * Variable for balance and fade top arrow layout.
     */
    private RelativeLayout mRelativeLayoutArrowTop;

    /**
     * Variable for balance and fade bottom arrow layout.
     */
    private RelativeLayout mRelativeLayoutArrowBottom;

    /**
     * Variable to store horizontal pixel deviation of balance/fade indicator.
     */
    private float mHorizontalDeviation;

    /**
     * Variable to store vertical pixel deviation of balance/fade indicator.
     */
    private float mVerticalDeviation;

    /**
     * Variable to store last updated balance point.
     */
    private double mLastUpdatedBalancePoint;

    /**
     * Variable to store last updated fade point.
     */
    private double mLastUpdatedFadePoint;

    /**
     * Variable to store last updated event type.
     */
    private int mLastUpdatedEventType;

    /**
     * Variable to store maximum fade Y coordinate.
     */
    private int mDraggableLayoutMaxY;

    /**
     * Variable to store maximum balance X coordinate.
     */
    private int mDraggableLayoutMaxX;

    /**
     * Variable to store minimum fade Y coordinate.
     */
    private int mDraggableLayoutMinY;

    /**
     * Variable to store minimum balance X coordinate.
     */
    private int mDraggableLayoutMinX;

    /**
     * Boolean to check isTimer finished.
     */
    private boolean mTimerFlag;

    /**
     * Boolean to check views already created or not.
     */
    private boolean mIsAllViewsCreated;

    /**
     * To identify the long press.
     */
    private boolean mTouched;

    /**
     * To hold setting status
     */
    private boolean mIsSettingAbsent;
    /**
     * To hold the time when touch id.
     */
    private int mTouchedId;

    /**
     * Variable to hold sphere center correction value.
     */
    private int mSphereCenterCorrection;

    /**
     * Variable to hold draggable layout X position center point.
     */
    private int mDraggableLayoutCenterX;

    /**
     * Variable to hold draggable layout Y position center point.
     */
    private int mDraggableLayoutCenterY;

    /**
     * Variable to hold balance center point.
     */
    private int mBalanceCenterPoint;

    /**
     * Variable to hold fade center point.
     */
    private int mFadeCenterPoint;

    /**
     * Variable to hold maximum balance point.
     */
    private int mMaxBalance;

    /**
     * Variable to hold minimum balance point.
     */
    private int mMinBalance;

    /**
     * Variable to hold maximum fade point.
     */
    private int mMaxFade;

    /**
     * Variable to hold minimum fade point.
     */
    private int mMinFade;

    /**
     * Variable to hold balance unit.
     */
    private double mBalanceUnit;

    /**
     * Variable to hold fade unit.
     */
    private double mFadeUnit;

    /**
     * Variable to save the object of Balance/Fade indicator view.
     */
    private View mBalanceFadeIndicator;

    /**
     * TextView to display balance/fade title.
     */
    private TextView mTextViewScreenTitle;

    /**
     * Handler for updating balance and fade.
     */
    private Handler mBalanceFadeHandler = new Handler();

    /**
     * To store runnable action.
     */
    private Runnable mAction;

    /**
     * To store handler.
     */
    private Handler mHandlerInstance = new Handler();

    /**
     * Variable to save Context object.
     */
    private Context mContext;

    /**
     * Variable to store buffer value.
     */
    private int mBufferValue;

    /**
     * Runnable for updating balance and fade.
     */
    private Runnable mBalancefadeRunnable = () -> {
        mTimerFlag = false;
        int balanceValue = (int)
                Math.round(((mLastUpdatedBalancePoint - mBalanceCenterPoint) / mBalanceUnit));
        int fadeValue = (int) Math.round(((mFadeCenterPoint - mLastUpdatedFadePoint) / mFadeUnit));
        TraceLog.log(Log.INFO, TAG, "mBalancefadeRunnable balanceValue: "
                + balanceValue + ", fadeValue: " + fadeValue);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_ALIGN_BAL_FADE_INDICATOR,
                new Integer[]{balanceValue, fadeValue, mLastUpdatedEventType});
        BalanceFadeValues balanceFadeValues = new BalanceFadeValues(
                mLastUpdatedEventType, balanceValue, fadeValue,
                (float) mLastUpdatedBalancePoint, (float) mLastUpdatedFadePoint);
        if (mParentListener != null) {
            mParentListener.setBalanceFadeSettings(balanceFadeValues);
        } else {
            TraceLog.log(Log.WARN, TAG, "mBalanceFadeHandler: mParentListener null object");
        }
    };

    /**
     * Variable to keep the object of OnLayoutChangeListener.
     */
    private View.OnLayoutChangeListener mOnLayoutChangeListener;

    /**
     * Variable to store global layout registration status
     */
    private boolean mIsOnLayoutChangeListenerRegistered = Constants.CONST_FALSE;

    /**
     * @brief BalanceFadeSettingsFragment Constructor.
     */
    public BalanceFadeSettingsFragment() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater :           object of LayoutInflater.
     * @param container :          object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : view object.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_balance_fade, container,
                false);
        mContext = view.getContext();
        if (MediaUtils.isSeven(mContext)) {
            mTextViewScreenTitle = view.findViewById(R.id.text_settings_item_title);
            mRelativeLayoutBackButton = view.findViewById(R.id.relative_layout_back_button);
            mRelativeLayoutBackButton.setOnClickListener(this);
        }
        mRelativeDraggagleLayout = view.findViewById(R.id.media_settings_balance_draggable_layout);
        mBalanceFadeIndicator = view.findViewById(R.id.media_settings_balance_ib_adjust);
        mBalanceFadeIndicator.setOnTouchListener(this::onBalanceFadeIndicatorTouch);
        mRelativeLayoutArrowLeft = view.findViewById(R.id.relative_layout_arrow_left);
        mRelativeLayoutArrowRight = view.findViewById(R.id.relative_layout_arrow_right);
        mRelativeLayoutArrowTop = view.findViewById(R.id.relative_layout_arrow_top);
        mRelativeLayoutArrowBottom = view.findViewById(R.id.relative_layout_arrow_bottom);
        mCarBackgroundImage = view.findViewById(R.id.image_background_car_view);
        mCenterCircleImage = view.findViewById(R.id.media_settings_balance_ib_center);
        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointOneP(mContext)) {
            mRightDownSpeakerImage = view.findViewById(R.id.image_speaker_right_down);
            mLeftDownSpeakerImage = view.findViewById(R.id.image_speaker_left_down);
        } else {
            mBalanceFadeImage = view.findViewById(R.id.image_balance_fade);
        }
        mSettingsAxisImage = view.findViewById(R.id.media_settings_axis_image);
        mCenterCircleImage.setOnClickListener(this);
        mRelativeLayoutArrowLeft.setOnClickListener(this);
        mRelativeLayoutArrowRight.setOnClickListener(this);
        mRelativeLayoutArrowTop.setOnClickListener(this);
        mRelativeLayoutArrowBottom.setOnClickListener(this);
        mRelativeLayoutArrowLeft.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                onBalanceFadeArrowButtonTouch(view, event);
            }
        });
        mRelativeLayoutArrowRight.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                onBalanceFadeArrowButtonTouch(view, event);
            }
        });
        mRelativeLayoutArrowTop.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                onBalanceFadeArrowButtonTouch(view, event);
            }
        });
        mRelativeLayoutArrowBottom.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                onBalanceFadeArrowButtonTouch(view, event);
            }
        });
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
        } else {
            TraceLog.log(Log.ERROR, TAG, "Parent is not ISettingsView");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW);
        }
        if (mParentListener != null) {
            mIsSettingAbsent = mParentListener.isSettingAbsent(Constants.SettingsId.FADE);
        }
        initSeatView(mIsSettingAbsent);
        mOnLayoutChangeListener = (View v, int left, int top, int right, int bottom,
                                   int oldLeft, int oldTop, int oldRight, int oldBottom) -> {
            if (MediaUtils.isEightPointFour(mContext)) {
                int height = mContext.getResources().getInteger(R.integer.balance_fade_layout_height);
                int width = mContext.getResources().getInteger(R.integer.balance_fade_layout_width);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BAL_FADE_LAYOUT_WIDTH_HEIGHT, new Integer[]{width, height});
                initAllVariables(mIsSettingAbsent, height, width);
            } else {
                int height = bottom - top;
                int width = right - left;
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BAL_FADE_LAYOUT_WIDTH_HEIGHT, new Integer[]{width, height});
                if (height > 0 && width > 0) {
                    boolean widthChanged = (right - left) != (oldRight - oldLeft);
                    boolean heightChanged = (bottom - top) != (oldBottom - oldTop);
                    if (widthChanged || heightChanged) {
                        initAllVariables(mIsSettingAbsent, height, width);
                    }
                }
            }
        };
        registerGlobalLayoutListener();
        mRelativeDraggagleLayout.setOnTouchListener((v, event) -> {
            if (!mTouched) {
                double balancePoint
                        = event.getX() - ((double) mBalanceFadeIndicator.getWidth() / MediaConstants.CONST_TWO);
                double fadePoint
                        = event.getY() - ((double) mBalanceFadeIndicator.getHeight() / MediaConstants.CONST_TWO);
                TraceLog.log(Log.INFO, TAG, "balancePoint: " + balancePoint);
                TraceLog.log(Log.INFO, TAG, "fadePoint: " + fadePoint);
                if (!mIsSettingAbsent) {
                    alignBalanceFadeIndicator(balancePoint, fadePoint, event.getActionMasked(),
                            false, true);
                } else {
                    //Maximum drag position for 2 seat
                    int dragMaxYPosition = (int) (getSphereDiaMeter()
                            + (mDraggableLayoutMaxY / CONST_TWO_FIVE));
                    if (dragMaxYPosition > fadePoint) {
                        alignBalanceFadeIndicator(balancePoint, fadePoint, event.getActionMasked(),
                                false, true);
                    }
                }
            }
            return false;
        });
        return view;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        registerGlobalLayoutListener();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to init the seat view background.
     * @param isSettingAbsent : boolean value represent the setting is present or not.
     */
    private void initSeatView(boolean isSettingAbsent) {
        Drawable drawable;
        Drawable axisDrawable;
        TraceLog.log(Log.INFO, TAG, "initSeatView isSettingAbsent : " + isSettingAbsent);
        if (!isSettingAbsent) {
            drawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.graphics_balance_and_fade_4_seats);
            axisDrawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.graphics_axis);
            if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointOneP(mContext)) {
                mRightDownSpeakerImage.setVisibility(View.VISIBLE);
                mLeftDownSpeakerImage.setVisibility(View.VISIBLE);
            } else {
                mBalanceFadeImage.setImageDrawable(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.graphics_sound_wave_4));
            }
            mRelativeLayoutArrowBottom.setVisibility(View.VISIBLE);
            mRelativeLayoutArrowTop.setVisibility(View.VISIBLE);
        } else {
            drawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.graphics_balance_and_fade_2_seats);
            axisDrawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.graphics_axis_2_seats);

            if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointOneP(mContext)) {
                mRightDownSpeakerImage.setVisibility(View.GONE);
                mLeftDownSpeakerImage.setVisibility(View.GONE);
            } else {
                mBalanceFadeImage.setImageDrawable(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.graphics_sound_wave_2));
            }
            mRelativeLayoutArrowBottom.setVisibility(View.GONE);
            mRelativeLayoutArrowTop.setVisibility(View.GONE);
        }
        mCarBackgroundImage.setImageDrawable(drawable);
        mSettingsAxisImage.setImageDrawable(axisDrawable);
    }

    /**
     * @brief Click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int btnId = view.getId();
        TraceLog.log(Log.INFO, TAG, "mChosenBalanceFadeButtonId :" + btnId);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_ON_CLICK_BTN_ID, btnId);
        if (btnId == R.id.relative_layout_back_button) {
            if (mParentListener != null) {
                mParentListener.onBackButtonSelected();
            } else {
                TraceLog.log(Log.WARN, TAG, "onClick: mParentListener is null");
            }
        } else if (btnId == R.id.media_settings_balance_ib_center) {
            alignBalanceFadeIndicator(mBalanceCenterPoint, mFadeCenterPoint, MotionEvent.ACTION_UP,
                    false, false);
        } else {
            TraceLog.log(Log.INFO, TAG, "onClick invalid button id" + btnId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        unRegisterGlobalLayoutListener();
        super.onDestroyView();
        TraceLog.exitLog();
    }

    /**
     * brief Method invoked during fragment onDetach.
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        super.onDetach();
        mIsAllViewsCreated = false;
        mParentListener = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Touch listeners of the class.
     * @param view : object of View.
     * @param event : object of MotionEvent.
     */
    public boolean onBalanceFadeArrowButtonTouch(View view, MotionEvent event) {
        TraceLog.entryLog();
        if (view != null && mParentListener != null) {
            view.setSoundEffectsEnabled(false);
            if (mAction == null) {
                mAction = new Runnable() {
                    @Override
                    public void run() {
                        performBalanceFadeAction(this);
                    }
                };
            }
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_1);
                    TraceLog.log(Log.INFO, TAG, "Touched");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_ON_TOUCH_TOUCHED);
                    mTouchedId = view.getId();
                    mTouched = true;
                    mHandlerInstance.postDelayed(mAction, MediaConstants.HANDLER_DELAY);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    TraceLog.log(Log.INFO, TAG, "Released");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_ON_TOUCH_RELEASED);
                    if (mTouched) {
                        BalanceFadeValues balanceFadeValue = mParentListener.getBalanceFadeSettings();
                        findButtonAction(mTouchedId, balanceFadeValue, MotionEvent.ACTION_UP);
                    } else {
                        TraceLog.log(Log.WARN, TAG, "onBalanceFadeArrowButtonTouch : mParentListener");
                    }
                    if (mHandlerInstance != null) {
                        mHandlerInstance.removeCallbacks(mAction);
                    }
                    mTouched = false;
                    break;
                default:
                    TraceLog.log(Log.WARN, TAG, "Action not handled");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_ON_TOUCH_ACTION_NOT_HANDLED);
                    break;
            }
        }

        TraceLog.exitLog();
        return false;
    }

    /**
     * @brief Method to perform balance fade action.
     * @param runnable : runnable object.
     */
    private void performBalanceFadeAction(Runnable runnable) {
        TraceLog.entryLog();
        if (mParentListener != null) {
            BalanceFadeValues balanceFadeValue = mParentListener.getBalanceFadeSettings();
            findButtonAction(mTouchedId, balanceFadeValue, MotionEvent.ACTION_UP);
            mHandlerInstance.postDelayed(runnable, MediaConstants.REPEAT_HANDLER_DELAY);
        } else {
            TraceLog.log(Log.WARN, TAG, "runnable onBalanceFadeArrowButtonTouch : mParentListener");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handles the touch of the balance fade indicator.
     * @param balanceFadeIndicator : View of the balance fade indicator which is moved.
     * @param event : Motion event.
     * @return boolean : Status of the motion action.
     */
    public boolean onBalanceFadeIndicatorTouch(View balanceFadeIndicator, MotionEvent event) {
        TraceLog.entryLog();
        if (!mTouched) {
            float balancePoint;
            float fadePoint;
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FADE_IS_SETTING_MSG, "Touch Event:"
                    + event);
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    mHorizontalDeviation = (float) ((double) balanceFadeIndicator.getX() - event.getRawX());
                    mVerticalDeviation = (float) ((double) balanceFadeIndicator.getY() - event.getRawY());
                    break;
                case MotionEvent.ACTION_MOVE:
                    balancePoint = (float) ((double) event.getRawX() + mHorizontalDeviation);
                    fadePoint = (float) ((double) event.getRawY() + mVerticalDeviation);
                    if (balancePoint > (mMinBalance - mBufferValue) && balancePoint < (mMaxBalance + mBufferValue)
                            && fadePoint > (mMinFade - mBufferValue) && fadePoint < (mMaxFade + mBufferValue)) {
                        alignBalanceFadeIndicator(balancePoint, fadePoint, MotionEvent.ACTION_MOVE,
                                false, true);
                    } else {
                        event.setAction(MotionEvent.ACTION_CANCEL);
                        Objects.requireNonNull(getActivity()).dispatchTouchEvent(event);
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    balancePoint = (float) ((double) event.getRawX() + mHorizontalDeviation);
                    fadePoint = (float) ((double) event.getRawY() + mVerticalDeviation);
                    alignBalanceFadeIndicator(balancePoint, fadePoint, MotionEvent.ACTION_UP,
                            false, true);
                    break;
                default:
                    break;
            }
            balanceFadeIndicator.getParent().requestDisallowInterceptTouchEvent(true);
        }
        TraceLog.exitLog();
        return true;
    }

    /**
     * @brief Updates the Balance fade settings value UI.
     * @param balanceFadeData : Balance/fade value that needs to be updated.
     */
    public void updateBalanceFadeSettings(BalanceFadeValues balanceFadeData) {
        TraceLog.entryLog();
        if (isAdded()) {
            float fadePoint = mFadeCenterPoint;
            float balancePoint = mBalanceCenterPoint;
            if (balanceFadeData != null) {
                if ((balanceFadeData.getBalancePixelPosition() == MediaConstants.CONST_ZERO
                        && balanceFadeData.getFadePixelPosition() == MediaConstants.CONST_ZERO)) {
                    fadePoint = mFadeCenterPoint;
                    balancePoint = mBalanceCenterPoint;
                } else {
                    fadePoint = balanceFadeData.getFadePixelPosition();
                    balancePoint = balanceFadeData.getBalancePixelPosition();
                    //Checking the maximum and minimum balance scroll region
                    if (balancePoint > mMaxBalance) {
                        balancePoint = mMaxBalance;
                    } else if (balancePoint < mMinBalance) {
                        balancePoint = mMinBalance;
                    } else {
                        TraceLog.log(Log.INFO, TAG, "updateBalanceFadeSettings balancePoint not changed");
                    }
                    //Checking the maximum and minimum fade scroll region
                    if (fadePoint > mMaxFade) {
                        fadePoint = mMaxFade;
                    } else if (fadePoint < mMinFade) {
                        fadePoint = mMinFade;
                    } else {
                        TraceLog.log(Log.INFO, TAG, "updateBalanceFadeSettings fadePoint not changed");
                    }
                }
            }
            TraceLog.log(Log.INFO, TAG, "fadePoint: " + fadePoint
                    + ", balancePoint: " + balancePoint);
            mBalanceFadeIndicator.setX(balancePoint);
            mBalanceFadeIndicator.setY(fadePoint);
            alignBalanceFadeIndicator(balancePoint, fadePoint, MotionEvent.ACTION_UP,
                    false, true);
        } else {
            TraceLog.log(Log.ERROR, TAG, "Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_NOT_ADDED_UPDATE_SETTINGS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play confirmation tone
     * @param confirmationToneType : confirmation tone type
     */
    private void playConfirmationTone(int confirmationToneType) {
        if (mParentListener != null) {
            mParentListener.playConfirmationTone(confirmationToneType);
        }
    }

    /**
     * @brief Method to identify button action based on x,y direction.
     * @param id : button id.
     * @param action : To indicate touch or release.
     */
    private void findButtonAction(int id, BalanceFadeValues balanceFadeValue, int action) {
        TraceLog.entryLog();
        if (balanceFadeValue != null) {
            double balancePoint = balanceFadeValue.getBalancePixelPosition();
            double fadePoint = balanceFadeValue.getFadePixelPosition();
            TraceLog.log(Log.INFO, TAG, "findButtonAction balancePoint: " + balancePoint + ", fadePoint: " + fadePoint);
            if (id == R.id.relative_layout_arrow_left) {
                balancePoint = balancePoint - mBalanceUnit;
            } else if (id == R.id.relative_layout_arrow_right) {
                balancePoint = balancePoint + mBalanceUnit;
            } else if (id == R.id.relative_layout_arrow_top) {
                fadePoint = fadePoint - mFadeUnit;
            } else if (id == R.id.relative_layout_arrow_bottom) {
                fadePoint = fadePoint + mFadeUnit;
            } else {
                TraceLog.log(Log.WARN, TAG, "invalid button touch listened");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_FIND_BTN_ACTION_INVALD_BTN_TOUCH);
            }
            TraceLog.log(Log.INFO, TAG, "findButtonAction balancePoint: " + balancePoint + ",fadePoint: " + fadePoint);
            alignBalanceFadeIndicator(balancePoint, fadePoint, action, true, false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Updates the UI for balance BalanceFadeSettingsFragment.
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            try {
                if (mContext != null && mTextViewScreenTitle != null) {
                    mTextViewScreenTitle.setText(MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.vf_text_balance_fade));
                }
            } catch (NoSuchFieldError nameException) {
                TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, nameException);
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_UPDATE_VIEW_EXCEPTN,
                        nameException.getMessage());
            }
            if (mParentListener != null) {
                BalanceFadeValues balanceFadeValues = mParentListener.getBalanceFadeSettings();
                if (balanceFadeValues != null) {
                    TraceLog.log(Log.INFO, TAG, "updateView balanceValue: "
                            + balanceFadeValues.getBalance() + ", fadeValue: " + balanceFadeValues.getFade());
                    TraceLog.log(Log.INFO, TAG, "updateView BalancePixelPosition: "
                            + balanceFadeValues.getBalancePixelPosition() + ", FadePixelPosition: "
                            + balanceFadeValues.getFadePixelPosition());
                    updateBalanceFadeSettings(balanceFadeValues);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "balanceFadeValues");
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "BalanceFadeSettingsFragment updateView mParentListener");
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BAL_FADE_SETTINGS_FRAG_NOT_ADDED_UPDATE_SETTINGS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Aligns the Balance/Fade indicator according to the x and y.
     * @param balancePoint : Value of the x axis - balance.
     * @param fadePoint : Value of the y axis - fade.
     * @param  arrowPressed : True if arrow pressed else false.
     */
    private void alignBalanceFadeIndicator(double balancePoint, double fadePoint, int eventType,
                                           boolean arrowPressed, boolean isFromDrag) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "alignBalanceFadeIndicator balancePoint: " + balancePoint
                + "fadePoint : " + fadePoint + ", Event: " + eventType + "isFromDrag :" + isFromDrag);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FADE_IS_SETTING_MSG,
                "alignBalanceFadeIndicator balancePoint: " + balancePoint
                + "fadePoint : " + fadePoint + ", Event: " + eventType + "isFromDrag :" + isFromDrag);
        //Checking the maximum and minimum balance scroll region
        if (balancePoint > mMaxBalance) {
            balancePoint = mMaxBalance;
        } else if (balancePoint < mMinBalance) {
            balancePoint = mMinBalance;
        } else {
            TraceLog.log(Log.INFO, TAG, "alignBalanceFadeIndicator balancePoint not changed");
        }
        //Checking the maximum and minimum fade scroll region
        if (fadePoint > mMaxFade) {
            fadePoint = mMaxFade;
        } else if (fadePoint < mMinFade) {
            fadePoint = mMinFade;
        } else {
            TraceLog.log(Log.INFO, TAG, "alignBalanceFadeIndicator fadePoint not changed");
        }
        if (eventType == MotionEvent.ACTION_UP && !arrowPressed) {
            int balanceValue = (int) Math.round(((balancePoint - mBalanceCenterPoint) / mBalanceUnit));
            int fadeValue = (int) Math.round(((mFadeCenterPoint - fadePoint) / mFadeUnit));
            if (balanceValue == Constants.DEFAULT_BALANCE_FADE_VALUE && isFromDrag) {
                balancePoint = mBalanceCenterPoint;
            }
            if (fadeValue == Constants.DEFAULT_BALANCE_FADE_VALUE && isFromDrag) {
                fadePoint = mFadeCenterPoint;
            }
        }
        TraceLog.log(Log.INFO, TAG, "alignBalanceFadeIndicator balancePoint : "
                + balancePoint + ", fadePoint : " + fadePoint + " eventType : " + eventType);
        mBalanceFadeIndicator.setX((float) balancePoint);
        mBalanceFadeIndicator.setY((float) fadePoint);
        mLastUpdatedBalancePoint = balancePoint;
        mLastUpdatedFadePoint = fadePoint;
        mLastUpdatedEventType = eventType;
        TraceLog.log(Log.INFO, TAG, "mLastUpdatedFadePoint: " + mLastUpdatedFadePoint
        );
        if (!mTimerFlag) {
            mTimerFlag = true;
            if (arrowPressed) {
                mBalanceFadeHandler.post(mBalancefadeRunnable);
            } else {
                mBalanceFadeHandler.postDelayed(mBalancefadeRunnable, BALANCE_FADE_TIMER_DELAY);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize all variables.
     * @param settingAbsent Boolean value represents the settings is present or not.
     * @param height : height.
     * @param width : width.
     */
    private void initAllVariables(boolean settingAbsent, int height, int width) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "settingAbsent: " + settingAbsent);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FADE_IS_SETTING_ABSENT, settingAbsent);
        if (height != MediaConstants.CONST_ZERO
                && width != MediaConstants.CONST_ZERO
                && mBalanceFadeIndicator.getHeight() != MediaConstants.CONST_ZERO
                && !mIsAllViewsCreated) {
            if (!settingAbsent) {
                mDraggableLayoutMaxY = height;
            } else {
                mDraggableLayoutMaxY = (int) (getSphereDiaMeter()
                        + (height / CONST_TWO_FIVE));
            }
            mDraggableLayoutMaxX = width;
            mDraggableLayoutMinX = MediaConstants.CONST_ZERO;
            mDraggableLayoutMinY = MediaConstants.CONST_ZERO;
            //Sphere center value
            mSphereCenterCorrection = mBalanceFadeIndicator.getHeight() / MediaConstants.CONST_TWO;
            //Draggable layout center X value
            mDraggableLayoutCenterX = width / MediaConstants.CONST_TWO;
            //Draggable layout center Y value
            mDraggableLayoutCenterY = height / MediaConstants.CONST_TWO;
            //Balance center point
            mBalanceCenterPoint = (mDraggableLayoutCenterX - mSphereCenterCorrection);
            //Fade center point
            mFadeCenterPoint = (mDraggableLayoutCenterY - mSphereCenterCorrection);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_BALANCE_FADE_SPHERE_CENTER_POINT,
                    new Integer[]{mBalanceCenterPoint, mFadeCenterPoint, mSphereCenterCorrection,
                        mDraggableLayoutCenterX, mDraggableLayoutCenterY});
            //Balance unit calculation
            mBalanceUnit = (double) (mDraggableLayoutMaxX - getSphereDiaMeter()) / MAXIMUM_UNIT_COUNT;
            //Fade unit calculation
            mFadeUnit = (double) (mDraggableLayoutMaxY - getSphereDiaMeter()) / MAXIMUM_UNIT_COUNT;
            TraceLog.log(Log.INFO, TAG, "mBalanceCenterPoint: " + mBalanceCenterPoint);
            TraceLog.log(Log.INFO, TAG, "mFadeCenterPoint: " + mFadeCenterPoint);
            TraceLog.log(Log.INFO, TAG, "mBalanceUnit: " + mBalanceUnit);
            TraceLog.log(Log.INFO, TAG, "mFadeUnit: " + mFadeUnit);
            //Maximum balance balance value calculation
            mMaxBalance = mDraggableLayoutMaxX - (getSphereDiaMeter() / MediaConstants.CONST_TWO)
                    - mSphereCenterCorrection;
            //Minimum balance balance value calculation
            mMinBalance = mDraggableLayoutMinX + (getSphereDiaMeter() / MediaConstants.CONST_TWO)
                    - mSphereCenterCorrection;
            //Maximum fade balance value calculation
            mMaxFade = mDraggableLayoutMaxY - (getSphereDiaMeter() / MediaConstants.CONST_TWO)
                    - mSphereCenterCorrection;
            //Minimum fade balance value calculation
            mMinFade = mDraggableLayoutMinY + (getSphereDiaMeter() / MediaConstants.CONST_TWO)
                    - mSphereCenterCorrection;
            mBufferValue = getSphereDiaMeter() / MediaConstants.CONST_TWO;
            TraceLog.log(Log.INFO, TAG, "mMaxBalance: " + mMaxBalance);
            TraceLog.log(Log.INFO, TAG, "mMinBalance: " + mMinBalance);
            TraceLog.log(Log.INFO, TAG, "mMaxFade: " + mMaxFade);
            TraceLog.log(Log.INFO, TAG, "mMinFade: " + mMinFade);
            updateView();
            mIsAllViewsCreated = true;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get sphere diameter according to device.
     * @return Int : Sphere diameter.
     */
    private int getSphereDiaMeter() {
        int diameter = SPHERE_DIAMETER_7;
        if (MediaUtils.isEightPointFour(mContext)) {
            diameter = SPHERE_DIAMETER_8_4;
        } else if (MediaUtils.isTenPointOneL(mContext)) {
            diameter = SPHERE_DIAMETER_10_1;
        } else if (MediaUtils.isTenPointTwoFive(mContext)) {
            diameter = SPHERE_DIAMETER_10_25;
        } else if (MediaUtils.isTenPointOneP(mContext)) {
            diameter = SPHERE_DIAMETER_10_1P;
        } else {
            TraceLog.log(Log.INFO, TAG, "getSphereDiaMeter invalid diameter");
        }
        TraceLog.log(Log.INFO, TAG, "SphereDiaMeter: " + diameter);
        return diameter;
    }

    /**
     * @brief Function to register globalLayout listener
     */
    private void registerGlobalLayoutListener() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BAL_FADE_FRAG_RGR_GBL_LAYOUT_LSNR,
                mIsOnLayoutChangeListenerRegistered);
        if (mOnLayoutChangeListener != null && !mIsOnLayoutChangeListenerRegistered) {
            if (mRelativeDraggagleLayout != null) {
                mRelativeDraggagleLayout.addOnLayoutChangeListener(mOnLayoutChangeListener);
            }
            mIsOnLayoutChangeListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BalFadeFrg:registerGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister globallayout listener
     */
    private void unRegisterGlobalLayoutListener() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BAL_FADE_FRAG_UN_RGR_GBL_LAYOUT_LSNR);
        if (mOnLayoutChangeListener != null) {
            if (mRelativeDraggagleLayout != null) {
                mRelativeDraggagleLayout.removeOnLayoutChangeListener(mOnLayoutChangeListener);
            }
            mIsOnLayoutChangeListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BalFadeFrg:UnregisterGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }
}