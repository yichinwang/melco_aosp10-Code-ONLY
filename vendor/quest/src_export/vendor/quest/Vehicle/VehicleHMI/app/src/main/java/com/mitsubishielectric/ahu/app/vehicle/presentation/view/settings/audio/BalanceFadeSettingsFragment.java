/**
 * @file BalanceFadeSettingsFragment.java
 * @brief BalanceFadeSettingsFragment loads view for Balance/Fade Setting.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.Objects;


/**
 * @brief BalanceFadeSettingsFragment class contain the implementation to show the balance/fade
   settings indicator to the user.
 */
public class BalanceFadeSettingsFragment extends Fragment implements View.OnClickListener,
        IAudioSettingsView, IRootUpdater {

    /**
     * Variable for storing balance & fade update time delay.
     */
    public static final int BALANCE_FADE_TIMER_DELAY = 250;

    /**
     * Variable for storing balance & fade 7" screen sphere diameter.
     */
    public static final int SPHERE_DIAMETER_7 = 105;

    /**
     * Variable for storing balance & fade 8.4" screen sphere diameter.
     */
    public static final int SPHERE_DIAMETER_8_4 = 80;

    /**
     * Variable for storing balance & fade 10.1L" screen sphere diameter.
     */
    public static final int SPHERE_DIAMETER_10_1 = 110;

    /**
     * Variable for storing balance & fade 10.25" sphere diameter.
     */
    public static final int SPHERE_DIAMETER_10_25 = 105;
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
    private static final String TAG = VehicleHmiConstants.TAG;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to store back button image.
     */
    private ImageView mBtnBackButton;

    /**
     * Variable for Screen Size
     */
    private int mScreenSize;

    /**
     * Variable for Fade Status
     */
    private int mFadeStatus;

    /**
     * Variable for balance and fade parent layout
     */
    private RelativeLayout mRelativeLayoutBalanceFade;

    /**
     * Variable to store horizontal pixel deviation of balance/fade indicator.
     */
    private double mHorizontalDeviation;

    /**
     * Variable to store vertical pixel deviation of balance/fade indicator.
     */
    private double mVerticalDeviation;

    /**
     * Variable to save the object of Balance/Fade indicator view.
     */
    private View mBalanceFadeIndicator;

    /**
     * TextView to display balance/fade title.
     */
    private TextView mTextViewScreenTitle;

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
     * Boolean to check globallayoutlistener status.
     */
    private boolean mIsGlobalLayoutListenerAdded;

    /**
     * Boolean to check views already created or not.
     */
    private boolean mIsAllViewsCreated;

    /**
     * To identify the long press.
     */
    private boolean mTouched;

    /**
     * To identify click.
     */
    private boolean mIsUserInteracted = false;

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
    private int mBalanceUnit;

    /**
     * Variable to hold fade unit.
     */
    private int mFadeUnit;

    /**
     * Image view for balance fade.
     */
    private ImageView mBalanceFadeImage;
    /**
     * Variable to save Context object.
     */
    private Context mContext;

    /**
     * Variable for balance and fade left arrow layout
     */
    private RelativeLayout mRelativeLayoutArrowLeft;

    /**
     * Variable for balance and fade right arrow layout
     */
    private RelativeLayout mRelativeLayoutArrowRight;

    /**
     * Variable for balance and fade top arrow layout
     */
    private RelativeLayout mRelativeLayoutArrowTop;

    /**
     * Variable for balance and fade bottom arrow layout
     */
    private RelativeLayout mRelativeLayoutArrowBottom;

    /**
     * Image view to store car background image.
     */
    private ImageView mCarBackgroundImage;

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
     * Image view to store center circle image.
     */
    private ImageView mCenterCircleImage;

    /**
     * Variable to store buffer value.
     */
    private int mBufferValue;

    /**
     * To store runnable action.
     */
    private Runnable mAction;

    /**
     * To store handler.
     */
    private Handler mHandlerInstance = new Handler();

    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(null, this);
    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();
    /**
     * Handler for updating balance and fade.
     */
    private Handler mBalanceFadeHandler = new Handler();

    /**
     * Runnable for updating balance and fade.
     */
    private Runnable mBalancefadeRunnable = () -> {

        mTimerFlag = false;

        int balanceValue = (int)
                ((mLastUpdatedBalancePoint - mBalanceCenterPoint) / mBalanceUnit);
        int fadeValue = (int) ((mFadeCenterPoint - mLastUpdatedFadePoint) / mFadeUnit);

        TraceLog.log(Log.INFO, "BAL", "Balance: " + balanceValue + ", Fade: " + fadeValue
                + ", Event: " + mLastUpdatedEventType);

        TraceLog.log(Log.INFO, "BAL", "BalancePoint: " + mLastUpdatedBalancePoint + ", "
                + "FadePoint: " + mLastUpdatedFadePoint);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_BALANCE_FADED,
                new Integer[]{(int) mLastUpdatedBalancePoint, (int) mLastUpdatedFadePoint, mLastUpdatedEventType});
        mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                .BALANCE_FADE_BALANCE_AXIS_POINT, (int) mLastUpdatedBalancePoint);
        mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                .BALANCE_FADE_FADE_AXIS_POINT, (int) mLastUpdatedFadePoint);
        mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                .BALANCE_FADE_BALANCE, balanceValue);
        mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                .BALANCE_FADE_FADE, fadeValue);

    };

    /**
     * Variable to keep the object of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mOnGlobalLayoutListener;

    /**
     * Handler variable for update the user action completion flag
     */
    private Handler mUserActionHandler = new Handler();

    /**
     * Runnable variable for update the user action completion flag
     */
    private Runnable mUserActionRunnable;

    /**
     * @param savedInstanceState Bundle instance
     * @brief : Fragment lifecycle method
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    /**
     * @param inflater           :           object of LayoutInflater.
     * @param container          :          object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : view object.
     * @brief Fragment life cycle method onCreateView.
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
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mTextViewScreenTitle = view.findViewById(R.id.text_settings_item_title);
        mBtnBackButton = view.findViewById(R.id.image_back_button);
        mRelativeLayoutBalanceFade = view.findViewById(R.id.media_settings_balance_draggable_layout);
        mBalanceFadeIndicator = view.findViewById(R.id.media_settings_balance_ib_adjust);
        mBalanceFadeIndicator.setOnTouchListener(this::onBalanceFadeIndicatorTouch);
        if (mBtnBackButton != null) {
            mBtnBackButton.setOnClickListener(this);
        }
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        mFadeStatus = mVehicleSettingsDetailPresenter.getFadeStatusValue();

        mRelativeLayoutArrowLeft = view.findViewById(R.id.relative_layout_arrow_left);
        mRelativeLayoutArrowRight = view.findViewById(R.id.relative_layout_arrow_right);
        mRelativeLayoutArrowTop = view.findViewById(R.id.relative_layout_arrow_top);
        mRelativeLayoutArrowBottom = view.findViewById(R.id.relative_layout_arrow_bottom);

        mCarBackgroundImage = view.findViewById(R.id.image_background_car_view);

        if (ScreenResolution.getInstance(mContext).getScreenSize()
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P
                || ScreenResolution.getInstance(mContext).getScreenSize()
                == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            mRightDownSpeakerImage = view.findViewById(R.id.image_speaker_right_down);
            mLeftDownSpeakerImage = view.findViewById(R.id.image_speaker_left_down);
        } else {
            mBalanceFadeImage = view.findViewById(R.id.image_balance_fade);
        }

        mSettingsAxisImage = view.findViewById(R.id.media_settings_axis_image);
        mCenterCircleImage = view.findViewById(R.id.media_settings_balance_ib_center);
        mCenterCircleImage.setOnClickListener(this);

        mRelativeLayoutArrowLeft.setOnClickListener(this);
        mRelativeLayoutArrowRight.setOnClickListener(this);
        mRelativeLayoutArrowTop.setOnClickListener(this);
        mRelativeLayoutArrowBottom.setOnClickListener(this);

        mRelativeLayoutArrowLeft.setOnTouchListener(this::onArrowTouch);
        mRelativeLayoutArrowRight.setOnTouchListener(this::onArrowTouch);
        mRelativeLayoutArrowTop.setOnTouchListener(this::onArrowTouch);
        mRelativeLayoutArrowBottom.setOnTouchListener(this::onArrowTouch);

        Drawable drawable;
        Drawable axisDrawable;
        TraceLog.log(Log.INFO, "STRADA", "Seater: " + mFadeStatus);
        if (mFadeStatus == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            drawable = Utils.getDrawableResource(getContext(),
                    UiResourceConstant.GRAPHICS_BALANCE_AND_FADE_4_SEATS);
            axisDrawable = Utils.getDrawableResource(getContext(),
                    UiResourceConstant.GRAPHICS_AXIS_4_SEATS);

            if (ScreenResolution.getInstance(mContext).getScreenSize()
                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P
                    || ScreenResolution.getInstance(mContext).getScreenSize()
                    == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                mRightDownSpeakerImage.setVisibility(View.VISIBLE);
                mLeftDownSpeakerImage.setVisibility(View.VISIBLE);
            } else {
                mBalanceFadeImage.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_SOUND_WAVE_4));
            }
            mRelativeLayoutArrowBottom.setVisibility(View.VISIBLE);
            mRelativeLayoutArrowTop.setVisibility(View.VISIBLE);
        } else {
            drawable = Utils.getDrawableResource(getContext(),
                    UiResourceConstant.GRAPHICS_BALANCE_AND_FADE_2_SEATS);
            axisDrawable = Utils.getDrawableResource(getContext(),
                    UiResourceConstant.GRAPHICS_AXIS_2_SEATS);

            if (null == axisDrawable) {
                axisDrawable = Utils.getDrawableResource(getContext(),
                        UiResourceConstant.GRAPHICS_AXIS_2_SEATS);
            }

            if (ScreenResolution.getInstance(mContext).getScreenSize() == CommonControlConstants
                    .ScreenSize.TEN_POINT_ONE_P
                    || ScreenResolution.getInstance(mContext).getScreenSize() == CommonControlConstants
                            .ScreenSize.SEVEN_INCH) {
                mRightDownSpeakerImage.setVisibility(View.GONE);
                mLeftDownSpeakerImage.setVisibility(View.GONE);
            } else {
                mBalanceFadeImage.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_SOUND_WAVE_2));
            }
            mRelativeLayoutArrowBottom.setVisibility(View.GONE);
            mRelativeLayoutArrowTop.setVisibility(View.GONE);
        }

        mCarBackgroundImage.setImageDrawable(drawable);
        mSettingsAxisImage.setImageDrawable(axisDrawable);

        mOnGlobalLayoutListener = () -> initAllVariables();
        mRelativeLayoutBalanceFade.getViewTreeObserver().addOnGlobalLayoutListener(mOnGlobalLayoutListener);
        mBalanceFadeIndicator.getViewTreeObserver().addOnGlobalLayoutListener(mOnGlobalLayoutListener);
        mIsGlobalLayoutListenerAdded = true;
        mRelativeLayoutBalanceFade.setOnTouchListener((v, event) -> {
            if (!mTouched) {
                double balancePoint
                        = event.getX() - ((double) mBalanceFadeIndicator.getWidth()
                        / VehicleHmiConstants.CONST_VALUE_TWO);
                double fadePoint
                        = event.getY() - ((double) mBalanceFadeIndicator.getHeight()
                        / VehicleHmiConstants.CONST_VALUE_TWO);

                TraceLog.log(Log.INFO, TAG, " balancePoint: " + balancePoint
                        + " fadePoint: " + fadePoint);

                if (mFadeStatus == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                    alignBalanceFadeIndicator(balancePoint, fadePoint, event.getActionMasked(), false, true);
                } else {
                    //Maximum drag position for 2 seat
                    int dragMaxYPosition = (int) (getSphereDiameter()
                            + (mRelativeLayoutBalanceFade.getHeight() / CONST_TWO_FIVE));
                    if (dragMaxYPosition > fadePoint) {
                        alignBalanceFadeIndicator(balancePoint, fadePoint, event.getActionMasked(), false, true);
                    }
                }

            }
            return false;
        });

        return view;
    }

    /**
     * @param view : object of View.
     * @brief Click listeners of the class.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int btnId = view.getId();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MCHOSENSPEEDADJUSTEDVOLUMEID, btnId);
        if (btnId == R.id.image_back_button) {
            subscribeExternalKeyListner();
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mVehicleSettingsDetailPresenter.setBackButtonPressed();
            }
            mVehicleSettingsDetailPresenter.updateView();
        } else if (btnId == R.id.media_settings_balance_ib_center) {
            alignBalanceFadeIndicator(mBalanceCenterPoint, mFadeCenterPoint, MotionEvent.ACTION_UP, false, false);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onClick: Unknown ButtonId");
        }
        TraceLog.exitLog();
    }

    /**
     * brief Method invoked during fragment onDetach
     */
    @Override
    public void onDetach() {
        super.onDetach();
        mIsAllViewsCreated = false;
    }

    /**
     * @param balanceFadeLayout : View of the balance fade layout which is touched.
     * @param event             : Motion event.
     * @return boolean : Status of the motion action.
     * @brief Handles the touch of the balance fade layout.
     */
    public boolean onBalanceFadeIndicatorTouch(View balanceFadeLayout, MotionEvent event) {
        TraceLog.entryLog();

        if (!mTouched) {
            float balancePoint;
            float fadePoint;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    mHorizontalDeviation = (float) ((double) balanceFadeLayout.getX() - event.getRawX());
                    mVerticalDeviation = (float) ((double) balanceFadeLayout.getY() - event.getRawY());
                    break;
                case MotionEvent.ACTION_MOVE:
                    balancePoint = (float) ((double) event.getRawX() + mHorizontalDeviation);
                    fadePoint = (float) ((double) event.getRawY() + mVerticalDeviation);
                    if (balancePoint > (mMinBalance - mBufferValue) && balancePoint < (mMaxBalance + mBufferValue)
                            && fadePoint > (mMinFade - mBufferValue) && fadePoint < (mMaxFade + mBufferValue)) {
                        alignBalanceFadeIndicator(balancePoint, fadePoint, MotionEvent.ACTION_MOVE, false, true);
                    } else {
                        event.setAction(MotionEvent.ACTION_CANCEL);
                        Objects.requireNonNull(getActivity()).dispatchTouchEvent(event);
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    balancePoint = (float) ((double) event.getRawX() + mHorizontalDeviation);
                    fadePoint = (float) ((double) event.getRawY() + mVerticalDeviation);
                    alignBalanceFadeIndicator(balancePoint, fadePoint, MotionEvent.ACTION_UP, false, true);
                    break;
                default:
                    break;
            }

            balanceFadeLayout.getParent().requestDisallowInterceptTouchEvent(true);
        }
        TraceLog.exitLog();
        return true;
    }

    /**
     * @param balanceFadeLayout : View of the balance fade layout which is touched.
     * @param event             : Motion event.
     * @return boolean : Status of the motion action.
     * @brief Handles the touch of the balance fade layout.
     */
    public boolean onArrowTouch(View balanceFadeLayout, MotionEvent event) {
        mIsUserInteracted = true;
        TraceLog.entryLog();
        if (mAction == null) {
            mAction = new Runnable() {
                @Override
                public void run() {
                    mIsUserInteracted = true;
                    findButtonAction(mTouchedId, event.getActionMasked());
                    mHandlerInstance.postDelayed(this, VehicleHmiConstants.REPEAT_HANDLER_DELAY);
                }
            };
        }
        if (balanceFadeLayout.getId() == R.id.image_back_button) {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    mVehicleSettingsDetailPresenter.setBackButtonPressed();
                }
                mVehicleSettingsDetailPresenter.updateView();
            }
        } else {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TOUCHED);
                    mTouchedId = balanceFadeLayout.getId();
                    mTouched = true;
                    mHandlerInstance.postDelayed(mAction, VehicleHmiConstants.HANDLER_DELAY);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_RELEASED);
                    if (mTouched) {
                        findButtonAction(mTouchedId, event.getActionMasked());
                    }
                    if (mHandlerInstance != null) {
                        mHandlerInstance.removeCallbacks(mAction);
                    }
                    mUserActionHandler.removeCallbacks(mUserActionRunnable);
                    mUserActionHandler.postDelayed(mUserActionRunnable = () -> {
                        mIsUserInteracted = false;
                        mUserActionHandler.removeCallbacks(mUserActionRunnable);
                    }, 800);
                    mTouched = false;
                    break;
                default:
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_EVENT_ACTION_NOT_HANDLED);
                    break;
            }
        }
        TraceLog.exitLog();
        return false;
    }

    /**
     * @param id : button id.
     * @brief Method to identify button action based on arrow buttons.
     */
    private void findButtonAction(int id, int eventType) {
        TraceLog.entryLog();
        double fadePoint = mBalanceFadeIndicator.getY();
        double balancePoint = mBalanceFadeIndicator.getX();
        if (id == R.id.relative_layout_arrow_left) {
            balancePoint = balancePoint - mBalanceUnit;
        } else if (id == R.id.relative_layout_arrow_right) {
            balancePoint = balancePoint + mBalanceUnit;
        } else if (id == R.id.relative_layout_arrow_top) {
            fadePoint = fadePoint - mFadeUnit;
        } else if (id == R.id.relative_layout_arrow_bottom) {
            fadePoint = fadePoint + mFadeUnit;
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL);
        }

        alignBalanceFadeIndicator(balancePoint, fadePoint, eventType, true, false);
        TraceLog.exitLog();
    }

    /**
     * @brief Updates the UI for balance BalanceFadeSettingsFragment.
     */
    private void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (!(mScreenSize
                    == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR || mScreenSize
                    == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH || mScreenSize
                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE || mScreenSize
                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P)) {
                mTextViewScreenTitle.setText(Utils
                        .getStringResource(getContext(),
                                UiResourceConstant.BALANCE_FADE));
            }

            int balanceAxis = mVehicleSettingsDetailPresenter.getAudioSettings(
                    VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE_AXIS_POINT);
            int fadeAxis = mVehicleSettingsDetailPresenter.getAudioSettings(
                    VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE_AXIS_POINT);

            int balancePoint = mVehicleSettingsDetailPresenter.getAudioSettings(
                    VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE);
            int fadePoint = mVehicleSettingsDetailPresenter.getAudioSettings(
                    VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE);

            TraceLog.log(Log.INFO, "BAL", "balanceAxis: " + balanceAxis + ", fadeAxis: " + fadeAxis
                    + "balancePoint: " + balancePoint + ", fadePoint: " + fadePoint);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_BAL_FADE_AXIS_VALUES,
                    "balanceAxis: " + balanceAxis + ", fadeAxis: " + fadeAxis);
            updateBalanceFadeSettings(balanceAxis, fadeAxis);
        } else {
            TraceLog.log(Log.WARN, TAG, "Fragment is not added to activity");
        }
        TraceLog.exitLog();
    }

    /**
     * @param balancePoint : Value of the x axis - balance.
     * @param fadePoint    : Value of the y axis - fade.
     * @brief Aligns the Balance/Fade indicator according to the x and y.
     */
    private void alignBalanceFadeIndicator(double balancePoint, double fadePoint, int eventType,
                                           boolean arrowPressed, boolean isFromDrag) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "fadePoint: " + fadePoint + ", balancePoint: " + balancePoint
                + ", Event: " + eventType + "isFromDrag :" + isFromDrag);
        //Checking the maximum and minimum balance scroll region
        if (balancePoint > mMaxBalance) {
            balancePoint = mMaxBalance;
        } else if (balancePoint < mMinBalance) {
            balancePoint = mMinBalance;
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "alignBalanceFadeIndicator: Balance Scroll");
        }
        //Checking the maximum and minimum fade scroll region
        if (fadePoint > mMaxFade) {
            fadePoint = mMaxFade;
        } else if (fadePoint < mMinFade) {
            fadePoint = mMinFade;
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "alignBalanceFadeIndicator: Fade Scroll");
        }
        if (eventType == MotionEvent.ACTION_UP && !arrowPressed) {
            int balanceValue = (int) ((balancePoint - mBalanceCenterPoint) / mBalanceUnit);
            int fadeValue = (int) ((mFadeCenterPoint - fadePoint) / mFadeUnit);
            if (balanceValue == VehicleHmiConstants.DEFAULT_BALANCE_FADE_VALUE && isFromDrag) {
                balancePoint = mBalanceCenterPoint;
            }
            if (fadeValue == VehicleHmiConstants.DEFAULT_BALANCE_FADE_VALUE && isFromDrag) {
                fadePoint = mFadeCenterPoint;
            }
        }
        mBalanceFadeIndicator.setY((float) fadePoint);
        mBalanceFadeIndicator.setX((float) balancePoint);

        TraceLog.log(Log.INFO, TAG, "balance-Point: " + balancePoint + ", fade-Point: " + fadePoint);
        mLastUpdatedBalancePoint = balancePoint;
        mLastUpdatedFadePoint = fadePoint;
        mLastUpdatedEventType = eventType;
        if (!mTimerFlag) {
            mTimerFlag = true;
            mBalanceFadeHandler.postDelayed(mBalancefadeRunnable, BALANCE_FADE_TIMER_DELAY);
        }
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_BAL_FADE_POINT_VALUES,
                new Integer[]{(int) mLastUpdatedBalancePoint, (int) mLastUpdatedFadePoint, mLastUpdatedEventType});
        TraceLog.exitLog();
    }


    /**
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mVehicleSettingsDetailPresenter.startObserver();
        unSubscribeExternalKeyListner();
        if (!mIsGlobalLayoutListenerAdded) {
            mRelativeLayoutBalanceFade.getViewTreeObserver().addOnGlobalLayoutListener(mOnGlobalLayoutListener);
            mBalanceFadeIndicator.getViewTreeObserver().addOnGlobalLayoutListener(mOnGlobalLayoutListener);
            mIsGlobalLayoutListenerAdded = true;
        }
        ExternalInputKeyServiceInterfaceManager.getInstance().setHardKeyBackPress(VehicleHmiConstants
                .SettingsViewId.BALANCE_FADE);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        mVehicleSettingsDetailPresenter.stopObserver();
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            if (mExternalInputKeyServiceInterfaceManager != null) {
                mExternalInputKeyServiceInterfaceManager.setHardKeyBackPress(VehicleHmiConstants
                        .SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW);
            }
        }
        if (mRelativeLayoutBalanceFade != null) {
            mRelativeLayoutBalanceFade.getViewTreeObserver().removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
        }
        if (mBalanceFadeIndicator != null) {
            mBalanceFadeIndicator.getViewTreeObserver().removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
        }
        mIsGlobalLayoutListenerAdded = false;
        TraceLog.exitLog();
        super.onPause();
    }

    /**
     * @param id    : Property Id
     * @param value : Updated value.
     * @brief Method to update the value when notify called from service.
     */
    @Override
    public void updateAudioSettingValue(int id, int value) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (!mIsUserInteracted) {
                updateView();
            }
        }
        TraceLog.exitLog();
    }

    @Override
    public void onBackKeyPress() {
        Log.d("BAL_FADE", "OnBack press");
        subscribeExternalKeyListner();
    }

    /**
     * @param balanceAxis : Balance Axis Value
     * @param fadeAxis    : Fade Axis Value
     * @brief Updates the Balance fade settings value UI.
     */
    public void updateBalanceFadeSettings(int balanceAxis, int fadeAxis) {
        TraceLog.entryLog();
        if (isAdded()) {

            float fadePoint;
            float balancePoint;

            if (balanceAxis != VehicleHmiConstants.ZERO_VALUE && fadeAxis != VehicleHmiConstants.ZERO_VALUE) {
                fadePoint = fadeAxis;
                balancePoint = balanceAxis;

                //Checking the maximum and minimum balance scroll region
                if (balancePoint > mMaxBalance) {
                    balancePoint = mMaxBalance;
                } else if (balancePoint < mMinBalance) {
                    balancePoint = mMinBalance;
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "updateBalanceFadeSettings: Balance Scroll");
                }
                //Checking the maximum and minimum fade scroll region
                if (fadePoint > mMaxFade) {
                    fadePoint = mMaxFade;
                } else if (fadePoint < mMinFade) {
                    fadePoint = mMinFade;
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "updateBalanceFadeSettings: Fade Scroll");
                }
            } else {
                fadePoint = mFadeCenterPoint;
                balancePoint = mBalanceCenterPoint;
            }

            mBalanceFadeIndicator.setX(balancePoint);
            mBalanceFadeIndicator.setY(fadePoint);
            alignBalanceFadeIndicator(balancePoint, fadePoint, MotionEvent.ACTION_UP,
                    false, true);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UPDATE_BALANCE_FADE_FRAGMENT_NOT_ADDED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize all variables.
     */
    private void initAllVariables() {
        TraceLog.entryLog();
        if (mRelativeLayoutBalanceFade.getHeight() != VehicleHmiConstants.ZERO_VALUE
                && mRelativeLayoutBalanceFade.getWidth() != VehicleHmiConstants.ZERO_VALUE
                && mBalanceFadeIndicator.getHeight() != VehicleHmiConstants.ZERO_VALUE
                && !mIsAllViewsCreated) {

            if (mFadeStatus == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
                mDraggableLayoutMaxY = (mRelativeLayoutBalanceFade.getHeight());
            } else {
                mDraggableLayoutMaxY = (int) (getSphereDiameter()
                        + (mRelativeLayoutBalanceFade.getHeight() / CONST_TWO_FIVE));
            }
            mDraggableLayoutMaxX = (mRelativeLayoutBalanceFade.getWidth());
            mDraggableLayoutMinX = VehicleHmiConstants.ZERO_VALUE;
            mDraggableLayoutMinY = VehicleHmiConstants.ZERO_VALUE;
            //Sphere center value
            mSphereCenterCorrection = mBalanceFadeIndicator.getHeight() / VehicleHmiConstants.CONST_VALUE_TWO;
            //Draggable layout center X value
            mDraggableLayoutCenterX = mRelativeLayoutBalanceFade.getWidth() / VehicleHmiConstants.CONST_VALUE_TWO;
            //Draggable layout center Y value
            mDraggableLayoutCenterY = mRelativeLayoutBalanceFade.getHeight() / VehicleHmiConstants.CONST_VALUE_TWO;
            //Balance center point
            mBalanceCenterPoint = (mDraggableLayoutCenterX - mSphereCenterCorrection);
            //Fade center point
            mFadeCenterPoint = (mDraggableLayoutCenterY - mSphereCenterCorrection);
            //Balance unit calculation
            mBalanceUnit = (mDraggableLayoutMaxX - getSphereDiameter()) / MAXIMUM_UNIT_COUNT;
            //Fade unit calculation
            mFadeUnit = (mDraggableLayoutMaxY - getSphereDiameter()) / MAXIMUM_UNIT_COUNT;
            TraceLog.log(Log.INFO, TAG, "mBalanceCenterPoint: " + mBalanceCenterPoint);
            TraceLog.log(Log.INFO, TAG, "mFadeCenterPoint: " + mFadeCenterPoint);
            TraceLog.log(Log.INFO, TAG, "mBalanceUnit: " + mBalanceUnit);
            TraceLog.log(Log.INFO, TAG, "mFadeUnit: " + mFadeUnit);
            //Maximum balance balance value calculation
            mMaxBalance = mDraggableLayoutMaxX - (getSphereDiameter() / VehicleHmiConstants.CONST_VALUE_TWO)
                    - mSphereCenterCorrection;
            //Minimum balance balance value calculation
            mMinBalance = mDraggableLayoutMinX + (getSphereDiameter() / VehicleHmiConstants.CONST_VALUE_TWO)
                    - mSphereCenterCorrection;
            //Maximum fade balance value calculation
            mMaxFade = mDraggableLayoutMaxY - (getSphereDiameter() / VehicleHmiConstants.CONST_VALUE_TWO)
                    - mSphereCenterCorrection;
            //Minimum fade balance value calculation
            mMinFade = mDraggableLayoutMinY + (getSphereDiameter() / VehicleHmiConstants.CONST_VALUE_TWO)
                    - mSphereCenterCorrection;
            mBufferValue = getSphereDiameter() / VehicleHmiConstants.CONST_VALUE_TWO;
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
     * @return Int : Sphere diameter.
     * @brief Method to get sphere diameter according to device.
     */
    private int getSphereDiameter() {
        int diameter = SPHERE_DIAMETER_7;
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            diameter = SPHERE_DIAMETER_8_4;
        } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            diameter = SPHERE_DIAMETER_10_1;
        } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            diameter = SPHERE_DIAMETER_10_1P;
        } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            diameter = SPHERE_DIAMETER_10_25;
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "getSphereDiameter: Unknown Screen Size");
        }
        return diameter;
    }

    /**
     * @param context : Context instance
     * @brief Method to set Root Updater to BaseActivity.
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BaseActivity) {
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }
    }

    /**
     * @brief Method to update root view.
     */
    @Override
    public void onRootViewUpdate() {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED, "RootView Updated");
    }

    /**
     * @brief Invokes the onDestroy method
     */
    @Override
    public void onDestroy() {
        mVehicleSettingsDetailPresenter = null;
        mLoggerInstance = null;
        mContext = null;
        mOnGlobalLayoutListener = null;
        super.onDestroy();
    }
    /**
     *@brief Method to unsubscribe tune knob
     */

    private void unSubscribeExternalKeyListner() {
        TraceLog.entryLog();
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            if (mExternalInputKeyServiceInterfaceManager != null) {
                mExternalInputKeyServiceInterfaceManager.unSubscribeExternalKeyPress();
                mExternalInputKeyServiceInterfaceManager.subscribeBackKeyPress();
            }
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "unsubscribed external key manager");
        }
        TraceLog.exitLog();
    }
    /**
     *@brief Method to subscribe tune knob
     */

    private void subscribeExternalKeyListner() {
        TraceLog.entryLog();
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            if (mExternalInputKeyServiceInterfaceManager != null) {
                mExternalInputKeyServiceInterfaceManager.subscribeExternalKeyPress();
                mExternalInputKeyServiceInterfaceManager.unSubScribeBackPress();
            }
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "subscribed external key manager");
        }
        TraceLog.exitLog();
    }
}
