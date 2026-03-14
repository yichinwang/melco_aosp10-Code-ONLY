/**
 * @file ClimateRearOffPage.java
 * @brief ClimateFrontOffFragment loads climate rear off fragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.rear;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomLinearLayout;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomRelativeLayout;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomSegmentProgress;
import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.SegmentProgress;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear.ClimateRearOffPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear.IClimateRearOffPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief ClimateFrontOffFragment loads view for Climate rear off properties.
 */
public class ClimateRearOffPage extends Fragment implements IClimateRearOffPage, IBasePager,
        View.OnTouchListener, ITouchUpdater {

    /**
     * Instance of ITouchToneListener
     */
    ITouchToneListener mToneListener;

    /**
     * Instance of Fragment
     */
    Fragment mParentFragment;

    /**
     * Instance of the button.
     */
    private View mClimateMaxDefToggleRl;

    /**
     * Instance of the text.
     */
    private TextView mClimateMaxDefText;

    /**
     * Instance of the img.
     */
    private ImageView mClimateMaxDefImg;

    /**
     * Instance of the button.
     */
    private View mClimateRearDefToggleRl;

    /**
     * Instance of the text.
     */
    private TextView mClimateRearDefText;

    /**
     * Instance of the img.
     */
    private ImageView mClimateRearDefImg;

    /**
     * Instance of the CustomReltivelayout.
     */
    private CustomRelativeLayout mRearOffModeContainer;

    /**
     * Instance of the CustomReltivelayout.
     */
    private CustomRelativeLayout mRearBlowerSpeed;

    /**
     * Instance of the CustomReltivelayout.
     */
    private CustomRelativeLayout mRearLeftTempContainer;

    /**
     * Instance of the CustomReltivelayout.
     */
    private CustomRelativeLayout mRearRightTempContainer;

    /**
     * Instance of the lock rear layout.
     */
    private CustomLinearLayout mClimateLockRear;

    /**
     * Instance of the lock rear layout.
     */
    private CustomSegmentProgress mBlowerFanProgress;

    /**
     * Instance of the text for rear lock.
     */
    private TextView mClimateRearLockText;

    /**
     * Instance of the image for rear lock.
     */
    private ImageView mClimateRearLockImage;

    /**
     * Instance of the Relative layout for max defrost.
     */
    private CustomRelativeLayout mRelativeMaxDefrsot;

    /**
     * Instance of the Relative layout for max defrost.
     */
    private CustomRelativeLayout mClimateToggleOn;

    /**
     * Instance of the Relative layout for max defrost.
     */
    private CustomRelativeLayout mRelativeRearDefrost;

    /**
     * Instance of the notifier.
     */
    private IClimateRearOffPresenter mPresenterNotifier;

    /**
     * Instance of action tracker.
     */
    private boolean mActionDown = false;

    /**
     * Instance of the log utility.
     */
    private ScreenConfig mScrConfig;

    /**
     * Instance of the Util class
     */
    private IUtil mUtil;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);

    /**
     * @breif Default constructor.
     */
    public ClimateRearOffPage() {
        mScrConfig = ScreenConfig.getInstance();
        mUtil = Util.getInstance();
    }

    /**
     * @brief Method returns the instance of this class.
     * @return: fragment
     */
    public static ClimateRearOffPage newInstance() {
        TraceLog.entryLog();
        Bundle args = new Bundle();
        ClimateRearOffPage fragment = new ClimateRearOffPage();
        fragment.setArguments(args);

        TraceLog.exitLog();
        return fragment;
    }

    /**
     * @biref Method will get called on the fragment page creation.
     * @param savedInstanceState Data bundle instance of the activity.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onCreate(savedInstanceState);
        initPresenter();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to init presenter instance.
     */
    @Override
    public void initPresenter() {
        TraceLog.entryLog();
        mPresenterNotifier = new ClimateRearOffPresenter(getContext(), this,
                this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when view is created
     * @param inflater : LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return mFrontOffFragmentView : view.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return inflater.inflate(R.layout.fragment_rear_off_page, container, false);
    }

    /**
     * @brief Method invokes when view is created
     * @param view : Current view instance of the fragment.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TraceLog.entryLog();
        intiView(view);
        setTextValues();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to init the xml layout instance.
     */
    private void intiView(View view) {
        TraceLog.entryLog();
        mToneListener = null;
        mParentFragment = getParentFragment();
        mToneListener = (ITouchToneListener) mParentFragment;

        mClimateToggleOn = view.findViewById(R.id.climate_toggle_on);
        mClimateToggleOn.setOnTouchListener(this);
        mClimateToggleOn.setOnTouchToneListener(mToneListener);

        mRelativeMaxDefrsot = view.findViewById(R.id.relative_max_defrsot);
        mRelativeMaxDefrsot.setOnTouchListener(this);
        mRelativeMaxDefrsot.setOnTouchToneListener(mToneListener);

        mRelativeRearDefrost = view.findViewById(R.id.relative_rear_defrost);
        mRelativeRearDefrost.setOnTouchListener(this);
        mRelativeRearDefrost.setOnTouchToneListener(mToneListener);

        mClimateMaxDefToggleRl = view.findViewById(R.id.relative_max_defrsot);
        mClimateMaxDefText = view.findViewById(R.id.button_max_defrost);
        mClimateMaxDefImg = view.findViewById(R.id.img_max_defrost);

        if (mScrConfig.isSevenInch()) {
            TraceLog.log(Log.INFO, TAG, "RU Rear");
            mLogUtility.info(Constants.LOG_CLIMATE_REAR_OFF_PAGE, "RU Rear");
            mClimateLockRear = view.findViewById(R.id.relative_lock_rear);
            mClimateRearLockText = view.findViewById(R.id.text_lock_rear);
            mClimateRearLockImage = view.findViewById(R.id.image_lock_rear);
            mClimateLockRear.setOnTouchListener(this);
            mClimateLockRear.setOnTouchToneListener(mToneListener);

            mBlowerFanProgress = view.findViewById(R.id.blower_fan_progress);

            mBlowerFanProgress.setOnTouchToneListener(mToneListener);

        }

        mClimateRearDefToggleRl = view.findViewById(R.id.relative_rear_defrost);
        mClimateRearDefText = view.findViewById(R.id.button_rear_defrost);
        mClimateRearDefImg = view.findViewById(R.id.img_rear_defrost);

        if (mScrConfig.isEightPointFour() || mScrConfig.isTenPointOne()) {
            mRearOffModeContainer = view.findViewById(R.id.rear_off_mode_container);
            mRearOffModeContainer.setOnTouchListener(this);
            mRearOffModeContainer.setOnTouchToneListener(mToneListener);


            mRearBlowerSpeed = view.findViewById(R.id.rear_blower_speed);
            mRearBlowerSpeed.setOnTouchListener(this);
            mRearBlowerSpeed.setOnTouchToneListener(mToneListener);

            if (mPresenterNotifier.getLeftTempState()) {
                mRearLeftTempContainer = view.findViewById(R.id.rear_left_temp_container);
                mRearLeftTempContainer.setOnTouchListener(this);
                mRearLeftTempContainer.setOnTouchToneListener(mToneListener);
            }

            if (mPresenterNotifier.getRightTempState()) {
                mRearRightTempContainer = view.findViewById(R.id.rear_right_temp_container);
                mRearRightTempContainer.setOnTouchListener(this);
                mRearRightTempContainer.setOnTouchToneListener(mToneListener);
            }
            mPresenterNotifier.collectWlDetails();
        } else {
            disableBlower(view);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to init the xml layout instance.
     */
    @Override
    public void onResume() {
        super.onResume();
        mPresenterNotifier.start();
        mPresenterNotifier.updateInitialStatus();
    }

    /**
     * @breif Method to init the xml layout instance.
     */
    @Override
    public void onPause() {
        mPresenterNotifier.stop();
        super.onPause();
    }

    /**
     * @breif Method gets called on the touch of the view attached to the listener,
     *        and handel the user touch in and touch up event, When touch in Method sends a
     *        press status to the Service and on touch up it sends not pressed status to the
     *        service.
     * @param v : Currently touched view.
     * @param event : Touch event related to the user action.
     * @return boolean : event.
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        TraceLog.entryLog();
        int i = event.getAction();
        if (i == MotionEvent.ACTION_DOWN) {
            mActionDown = true;
            v.setPressed(true);
            mPresenterNotifier.onViewTouchEvent(v.getId(), mActionDown);
        } else if ((i == MotionEvent.ACTION_UP
                || i == MotionEvent.ACTION_CANCEL) && mActionDown) {
            mActionDown = false;
            v.setPressed(false);
            mPresenterNotifier.onViewTouchEvent(v.getId(), mActionDown);
        }  else {
            TraceLog.log(Log.DEBUG, TAG, "ACTION - not the expected");
        }

        TraceLog.exitLog();
        return true;
    }

    /**
     * @brief Method to compose pressed request with feature.
     * @param featureId : clicked feature id
     * @param status : status.
     */
    @Override
    public void updateTouchQueue(int featureId, int status) {
        TraceLog.entryLog();
        if (featureId == R.id.relative_max_defrsot) {
            mPresenterNotifier.setMaxDefrostViewChanged(status);
        } else if (featureId == R.id.relative_rear_defrost) {
            mPresenterNotifier.setRearDefrostViewChanged(status);
        } else if (featureId == R.id.climate_toggle_on || featureId == R.id.rear_blower_speed
                || featureId == R.id.rear_off_mode_container
                || featureId == R.id.rear_left_temp_container
                || featureId == R.id.rear_right_temp_container) {
            mPresenterNotifier.setClimateStatusViewChanged(status);
        } else if (featureId == R.id.relative_lock_rear) {
            TraceLog.log(Log.INFO, TAG, "lock status");
            mPresenterNotifier.setLockState(status);
        } else {
            TraceLog.log(Log.WARN, TAG, "Value not recognized");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update rear defrost view
     *        Interface provided by Climate Front Base Fragment Class to update rear defrost view.
     */
    @Override
    public void updateMaxDefrostView(int colorId, boolean statusMaxDefrost) {
        TraceLog.entryLog();
        mClimateMaxDefText.setTextColor(colorId);
        if (mClimateMaxDefImg != null) {
            mClimateMaxDefImg.setColorFilter(colorId);
            if (statusMaxDefrost) {
                mClimateMaxDefImg.setSelected(true);
            } else {
                mClimateMaxDefImg.setSelected(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update rear defrost view
     *        Interface provided by Climate Front Base Fragment Class to update rear defrost view.
     */
    @Override
    public void updateRearDefrostView(int colorId, boolean statusRearDefrost) {
        TraceLog.entryLog();
        mClimateRearDefText.setTextColor(colorId);
        if (mClimateRearDefImg != null) {
            mClimateRearDefImg.setColorFilter(colorId);
            if (statusRearDefrost) {
                mClimateRearDefImg.setSelected(true);
            } else {
                mClimateRearDefImg.setSelected(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to update rear defrost view
     *        Interface provided by Climate Front Base Fragment Class to update max defrost view.
     */
    @Override
    public void showMaxDefrostView() {
        if (isAdded() && ! mScrConfig.isEightPointFour() && !(mUtil.isPnetArchitecture() && mScrConfig.isSevenInch())) {
            mClimateMaxDefToggleRl.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Interface to update rear defrost view
     *        Interface provided by Climate Front Base Fragment Class to update max defrost view.
     */
    @Override
    public void hideMaxDefrostView() {
        if (isAdded()) {
            mClimateMaxDefToggleRl.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Interface to update rear defrost view
     *        Interface provided by Climate Front Base Fragment Class to update rear defrost view.
     */
    @Override
    public void showRearDefrostView() {
        if (isAdded() && ! mScrConfig.isEightPointFour()
                && !(mUtil.isPnetArchitecture() && mScrConfig.isSevenInch())) {
            mClimateRearDefToggleRl.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Interface to update rear defrost view
     *        Interface provided by Climate Front Base Fragment Class to update rear defrost view.
     */
    @Override
    public void hideRearDefrostView() {
        if (isAdded() && (mUtil.isPnetArchitecture() && mScrConfig.isSevenInch())) {
            mClimateRearDefToggleRl.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Interface to update lock status view
     *        Interface provided by Climate Front Base Fragment Class to update lock status view.
     * @param color : color for text
     * @param statusRearLock status of max defrost
     */
    @Override
    public void updateRearLockView(int color, boolean statusRearLock) {
        TraceLog.entryLog();
        TraceLog.log(Constants.TAG, "rear off lock status " + statusRearLock);
        if (isAdded() && (mUtil.isPnetArchitecture() && mScrConfig.isSevenInch())) {
            mClimateRearLockText.setTextColor(color);
            if (statusRearLock) {
                mClimateRearLockText.setSelected(true);
                mClimateRearLockText.setText(Util.getStringResource(getContext(), ResourceConstants
                            .CLIMATE_REAR_UNLOCK));
                mClimateRearLockImage.setImageDrawable(Util.getDrawableResource(getContext(), ResourceConstants
                        .IC_LOCK_56));
            } else {
                mClimateRearLockText.setSelected(false);
                mClimateRearLockText.setText(Util.getStringResource(getContext(), ResourceConstants
                            .CLIMATE_REAR_LOCK));
                mClimateRearLockImage.setImageDrawable(Util.getDrawableResource(getContext(), ResourceConstants
                        .IC_UNLOCK_56));

            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to show rear lock view
     */
    @Override
    public void showRearLockView() {
        TraceLog.entryLog();
        if (isAdded() && (mUtil.isPnetArchitecture() && mScrConfig.isSevenInch() && mClimateLockRear != null)) {
            mClimateLockRear.setVisibility(View.VISIBLE);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to update hide rear lock view
     */
    @Override
    public void hideRearLockView() {
        TraceLog.entryLog();
        if (isAdded() && (mUtil.isPnetArchitecture() && mScrConfig.isSevenInch() && mClimateLockRear != null)) {
            mClimateLockRear.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the wl screen extra feature details.
     * @param isAvailable Feature is available or not.
     * @param status Current feature status.
     */
    @Override
    public void updateWlSyncFeature(boolean isAvailable, int status) {
        if (isAdded()) {
            TextView mSync = getView().findViewById(R.id.button_sync);
            mSync.setVisibility(isAvailable ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * @brief Method to update the wl screen extra feature details.
     * @param isAvailable Feature is available or not.
     * @param status Current feature status.
     */
    @Override
    public void updateWlBlowerFeature(boolean isAvailable, int status) {
        if (isAdded()) {
            CustomSegmentProgress mSegmentProgress = getView().findViewById(R.id.rear_blower_fan_progress);
            if (isAvailable) {
                mSegmentProgress.setVisibility(View.VISIBLE);
                mSegmentProgress.setCurrentSelected(status, false);
            } else {
                mSegmentProgress.setVisibility(View.GONE);
            }
        }
    }

    /**
     * @brief Method to update the wl screen extra feature details.
     * @param isAvailable Feature is available or not.
     * @param status Current feature status.
     */
    @Override
    public void updateWlAutoFeature(boolean isAvailable, int status) {
        if (isAdded()) {
            TextView mAuto = getView().findViewById(R.id.rear_auto_btn);
            mAuto.setVisibility(isAvailable ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * @brief Method to update the wl screen extra feature details.
     * @param isAvailable Feature is available or not.
     * @param status Current feature status.
     */
    @Override
    public void updateWlRecirculationFeature(boolean isAvailable, int status) {
        if (isAdded()) {
            ImageButton mRecric = getView().findViewById(R.id.button_RecirculateAir);
            mRecric.setVisibility(View.GONE);
        }
    }

    /**
     * @breif Method get called on page selected.
     */
    @Override
    public void onPageSelected() {
        if (mPresenterNotifier != null) {
            mPresenterNotifier.updateInitialStatus();
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "ClimateRearOffPage onPageSelected error");
        }
    }

    /**
     * @breif Method get called on page un-selected.
     */
    @Override
    public void onPageUnSelected() {
    }

    /**
     * @breif Method gets called on page destroyed.
     */
    @Override
    public void onDestroy() {
        mPresenterNotifier.stop();
        super.onDestroy();
    }

    /**
     * @brief : Set value for textView
     */
    private void setTextValues() {
        if (mScrConfig.isTenPointOne() || mScrConfig.isTenPointTwoFive()
                || mScrConfig.isEightPointFour()) {
            mClimateRearDefText.setText(Util.getStringResource(getContext(), ResourceConstants
                    .CLIMATE_OFF_REAR));
            mClimateMaxDefText.setText(Util.getStringResource(getContext(), ResourceConstants
                    .CLIMATE_OFF_MAX));
        } else {
            mClimateRearDefText.setText(Util.getStringResource(getContext(), ResourceConstants
                    .REAR_DEFROST_BUTTON));
            mClimateMaxDefText.setText(Util.getStringResource(getContext(), ResourceConstants
                    .MAX_DEFROST_BUTTON));
        }
    }

    /**
     * @brief Method to update the seven inch screen extra feature details.
     * @param view : Object of view.
     */
    private void disableBlower(View view) {
        if (isAdded()) {
            SegmentProgress mSegmentProgress = view.findViewById(R.id.blower_fan_progress);
            mSegmentProgress.setVisibility(View.VISIBLE);
            mSegmentProgress.setCurrentSelected(0, false);
            mSegmentProgress.setDisabledView();
            mSegmentProgress.setEnabled(false);
            TraceLog.log(Log.INFO, TAG, " disableBlower");
            mLogUtility.info(Constants.LOG_CLIMATE_REAR_OFF_PAGE, "disableBlower");

        } else  {
            TraceLog.log(Log.INFO, TAG, " not added");
            mLogUtility.info(Constants.LOG_CLIMATE_REAR_OFF_PAGE, " not added");
        }
    }
}