/**
 * @file TirePressureFillAlertFragment.java
 * @brief TirePressureFillAlertFragment contains tire Pressure Monitor alert implementations.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Merlin Thomas
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.tirepressure;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.TirePressureMonitorActivity;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls.VehicleTirePressureFillAlertPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

public class TirePressureFillAlertWlFragment extends Fragment implements ITirePressureFillAlertWlView,
        IRootUpdater, View.OnClickListener, View.OnLongClickListener, View.OnTouchListener {

    /**
     * Instance of the ImageView for back button.
     */
    private ImageView mImgBtnBack;

    /**
     * Rear left tire image
     */
    private ImageView mRearLeftTireImg;

    /**
     * Rear right tire image.
     */
    private ImageView mRearRightTireImage;

    /**
     * Instance of the R1ImageButton for front axle pressure increase.
     */
    private ImageButton mFrontAxlePlus;

    /**
     * Instance of the R1ImageButton for rear axle pressure increase.
     */
    private ImageButton mRearAxlePlus;

    /**
     * Instance of the R1ImageButton for rear axle pressure decrease.
     */
    private ImageButton mFrontAxleMinus;

    /**
     * Instance of the R1ImageButton for rear axle pressure decrease.
     */
    private ImageButton mRearAxleMinus;

    /**
     * Instance of the TextView to show rear axle pressure.
     */
    private TextView mRearPressureTxt;

    /**
     * Instance of the TextView to show front axle pressure.
     */
    private TextView mFrontPressureTxt;

    /**
     * Instance of the TextView to show front right axle pressure.
     */
    private TextView mFrontRightPressureTxt;

    /**
     * Instance of the TextView to show front left axle pressure.
     */
    private TextView mFrontLeftPressureTxt;

    /**
     * Instance of the TextView to show rear right axle pressure.
     */
    private TextView mRearRightPressureTxt;

    /**
     * Instance of the TextView to show rear left axle pressure.
     */
    private TextView mRearLeftPressureTxt;

    /**
     * Instance of the TextView to show maximum preset reached.
     */
    private TextView mMaxPresetReachedTxt;

    /**
     * Instance of the TextView to show STFA title.
     */
    private TextView mHeaderTxt;

    /**
     * Instance of the R1Button for apply and save preset.
     */
    private Button mApplySavePreset;

    /**
     * Instance of the R1Button for apply and save preset.
     */
    private Button mPresets;

    /**
     * Instance of the R1Button for Presets.
     */
    private Button mMaxPresetButton;

    /**
     * Instance of the R1ConstraintLayout for tire pressure alert view.
     */
    private ConstraintLayout mTireFillAlertView;

    /**
     * Front tire image
     */
    private ImageView mFrontLeftTireImg;

    /**
     * Rear tire image.
     */
    private ImageView mFrontRightTireImage;

    /**
     * Rear tire image.
     */
    private TextView mTextFrontLeftHi;

    /**
     * Rear tire image.
     */
    private TextView mTireFrontRightHi;

    /**
     * Rear tire image.
     */
    private TextView mTireRearLeftHi;

    /**
     * Rear tire image.
     */
    private TextView mTireRearRightHi;

    /**
     * Rear tire image.
     */
    private ConstraintLayout mHiContainerFrontLeft;

    /**
     * Rear tire container.
     */
    private ConstraintLayout mHiContainerFrontRight;

    /**
     * Rear tire container.
     */
    private ConstraintLayout mHiContainerRearLeft;

    /**
     * Rear tire container.
     */
    private ConstraintLayout mHiContainerRearRight;

    /**
     * Instance of the R1ConstraintLayout for max presets reached view.
     */
    private ConstraintLayout mMaxPresetsReachedView;

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();

    /**
     * Variable to store DualRearWheel status.
     */
    private int mDualRearWheelStatus = VehicleHmiConstants.DualRearWheel.PRESENT;

    /**
     * Variable to store highlight status of rear wheel.
     */
    private boolean mIsHighlightRearWheel;

    /**
     * Instance of VehicleTirePressureFillAlertPresenter.
     */
    private VehicleTirePressureFillAlertPresenter mVehicleTirePressureFillAlertPresenter =
            new VehicleTirePressureFillAlertPresenter(this);

    /**
     * Instance of boolean to check Rear Pressure auto increment.
     */
    private boolean mRearPressureAutoIncrement = false;

    /**
     * Instance of boolean to check Rear Pressure auto decrement.
     */
    private boolean mRearPressureAutoDecrement = false;

    /**
     * Instance of boolean to check Front Pressure auto increment.
     */
    private boolean mFrontPressureAutoIncrement = false;

    /**
     * Instance of boolean to check Front Pressure auto decrement.
     */
    private boolean mFrontPressureAutoDecrement = false;

    /**
     * Variable is to hold a boolean value to determine view is initialized or not.
     */
    private boolean mIsInitializedViews = false;

    /**
     * Handler instance for Pressure text.
     */
    private Handler mPressureTextHandler = new Handler();

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store Tire pressure Runnable.
     */
    Runnable mPressureTextUpdateRunnable = () -> {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "TPFAWL PressureTextUpdater");
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "TPFAWL mRearPressureAutoIncrement : "
                + mRearPressureAutoIncrement + " mRearPressureAutoDecrement : " + mRearPressureAutoDecrement
                + " mFrontPressureAutoIncrement : " + mFrontPressureAutoIncrement + " mFrontPressureAutoDecrement : "
                + mFrontPressureAutoDecrement);
        if (mRearPressureAutoIncrement) {
            rearPressureAutoIncrementForWl();
        } else if (mRearPressureAutoDecrement) {
            rearPressureAutoDecrementForWl();
        } else if (mFrontPressureAutoIncrement) {
            frontPressureAutoIncrementForWl();
        } else if (mFrontPressureAutoDecrement) {
            frontPressureAutoDecrementForWl();
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "TPFAWL invalid Pressure value");
        }
        TraceLog.exitLog();
    };


    /**
     * @brief Method invokes when view is created.
     *
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return TirePressureFillAlertFragment.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        entryLog();
        // View to inflate the layout for this fragment
        View tirePressureMonitorFragmentView = inflater.inflate(R.layout.fragment_tire_pressure_monitor_alert,
                container, false);

        mRearLeftTireImg = tirePressureMonitorFragmentView.findViewById(
                R.id.tire_rear_left);
        mRearRightTireImage = tirePressureMonitorFragmentView.findViewById(
                R.id.tire_rear_right);

        initialize();
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);

        mImgBtnBack = tirePressureMonitorFragmentView.findViewById(R.id
                .vehicle_tire_pressure_monitor_image_button_back);
        mFrontAxlePlus = tirePressureMonitorFragmentView.findViewById(R.id
                .button_front_plus);
        mRearAxlePlus = tirePressureMonitorFragmentView.findViewById(R.id
                .button_rear_plus);
        mFrontAxleMinus = tirePressureMonitorFragmentView.findViewById(R.id
                .button_front_minus);
        mRearAxleMinus = tirePressureMonitorFragmentView.findViewById(R.id
                .button_rear_minus);
        mRearPressureTxt = tirePressureMonitorFragmentView.findViewById(R.id
                .text_rear_pressure);
        mFrontPressureTxt = tirePressureMonitorFragmentView.findViewById(R.id
                .text_front_pressure);
        mFrontRightPressureTxt = tirePressureMonitorFragmentView.findViewById(R.id
                .tire_pressure_text_front_right);
        mFrontLeftPressureTxt = tirePressureMonitorFragmentView.findViewById(R.id
                .tire_pressure_text_front_left);
        mRearRightPressureTxt = tirePressureMonitorFragmentView.findViewById(R.id
                .tire_pressure_text_rear_right);
        mRearLeftPressureTxt = tirePressureMonitorFragmentView.findViewById(R.id
                .tire_pressure_text_rear_left);
        mApplySavePreset = tirePressureMonitorFragmentView.findViewById(R.id
                .button_apply_and_save_preset);
        mPresets = tirePressureMonitorFragmentView.findViewById(R.id
                .button_preset);
        mMaxPresetButton = tirePressureMonitorFragmentView.findViewById(R.id
                .button_presets_max);
        mTireFillAlertView = tirePressureMonitorFragmentView.findViewById(R.id
                .tire_fill_alert_container);
        mMaxPresetsReachedView = tirePressureMonitorFragmentView.findViewById(R.id
                .tire_pressure_presets_max_reached_container);
        mMaxPresetReachedTxt = tirePressureMonitorFragmentView.findViewById(R.id
                .tv_tire_pressure_presets_max_reached);
        mHeaderTxt = tirePressureMonitorFragmentView.findViewById(R.id
                .text_view_tire_pressure_monitor_header);

        mImgBtnBack.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.IC_ARROW_BACK));
        mFrontAxlePlus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.IC_PLUS_64));
        mFrontAxleMinus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.IC_MINUS_64));
        mRearAxlePlus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.IC_PLUS_64));
        mRearAxleMinus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.IC_MINUS_64));

        updateViewInitialization(tirePressureMonitorFragmentView);

        mImgBtnBack.setOnClickListener(this);
        mRearAxlePlus.setOnClickListener(this);
        mRearAxleMinus.setOnClickListener(this);
        mRearAxlePlus.setOnLongClickListener(this);
        mRearAxleMinus.setOnLongClickListener(this);
        mRearAxlePlus.setOnTouchListener(this);
        mRearAxleMinus.setOnTouchListener(this);
        mFrontAxlePlus.setOnClickListener(this);
        mFrontAxleMinus.setOnClickListener(this);
        mFrontAxlePlus.setOnLongClickListener(this);
        mFrontAxleMinus.setOnLongClickListener(this);
        mFrontAxlePlus.setOnTouchListener(this);
        mFrontAxleMinus.setOnTouchListener(this);
        mApplySavePreset.setOnClickListener(this);
        mPresets.setOnClickListener(this);
        mMaxPresetButton.setOnClickListener(this);
        initAxleButtons();

        mExternalInputKeyServiceInterfaceManager.setHardKeyBackPress(
                VehicleHmiConstants.SettingsViewId.TIRE_PRESSURE_FILL_ALERT);
        mIsInitializedViews = true;
        //mVehicleTirePressureFillAlertPresenter.loadRearTireImageForWl();
        exitLog();
        return tirePressureMonitorFragmentView;
    }

    /**
     *@brief To initialize the VehicleMainPresenter class
     */
    private void initialize() {
        TraceLog.log(Log.INFO, "VehicleTireFillalertWlFragment: ",
                "initialize(): service binding");
        mVehicleTirePressureFillAlertPresenter.initialize(getContext());
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    /**
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        super.onResume();
        refreshText();
        Data.getInstance().setStfaDdResumed(true);
        mExternalInputKeyServiceInterfaceManager.subscribeBackKeyPress();
        mVehicleTirePressureFillAlertPresenter.startObserver();
        initAxleButtons();
        mVehicleTirePressureFillAlertPresenter.loadTirePressureValuesForWl();
    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        Data.getInstance().setStfaDdResumed(false);
        removeCallback();
        mRearPressureAutoIncrement = false;
        mRearPressureAutoDecrement = false;
        mFrontPressureAutoIncrement = false;
        mFrontPressureAutoDecrement = false;
        mExternalInputKeyServiceInterfaceManager.unSubScribeBackPress();
        int popupStatus = mVehicleTirePressureFillAlertPresenter.getStatus(VsmServiceInterfaceConstants
                .Kind.DD_POPUP_STATUS);
        if (popupStatus != VsmServiceInterfaceConstants.JudgmentState.RESTRICTED) {
            mVehicleTirePressureFillAlertPresenter.stopObserver();
        }
        super.onPause();
    }

    /**
     * @brief Method to invoke onDestroy fragment
     */
    @Override
    public void onDestroy() {
        mExternalInputKeyServiceInterfaceManager.unSubScribeBackPress();
        mExternalInputKeyServiceInterfaceManager.setHardKeyBackPress(VehicleHmiConstants
                .SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW);
        mVehicleTirePressureFillAlertPresenter.unBindService(getContext());
        super.onDestroy();
    }

    /**
     * @breif Method to update the wl initialization.
     */
    public void updateViewInitialization(View view) {
        mFrontLeftTireImg = view.findViewById(R.id.tire_front_left);
        mFrontRightTireImage = view.findViewById(R.id.tire_front_right);
        mTextFrontLeftHi = view.findViewById(R.id.tire_pressure_text_front_left_hi);
        mTireFrontRightHi = view.findViewById(R.id.tire_pressure_text_front_right_hi);
        mTireRearLeftHi = view.findViewById(R.id.tire_pressure_text_rear_left_hi);
        mTireRearRightHi = view.findViewById(R.id.tire_pressure_text_rear_right_hi);

        mHiContainerFrontLeft = view.findViewById(R.id.container_front_left_hi);
        mHiContainerFrontRight = view.findViewById(R.id.container_front_right_hi);
        mHiContainerRearLeft = view.findViewById(R.id.container_rear_left_hi);
        mHiContainerRearRight = view.findViewById(R.id.container_rear_right_hi);
    }

    /**
     * @brief Interface to update the Front axle pressure View.
     *        Interface provided by TirePressureFillAlertFragment Class to update the Front
     *        axle pressure pressure
     * @param value value of front axle pressure.
     */
    @Override
    public void updateFrontAxlePressure(String value) {
        mFrontPressureTxt.setText(value);
        mFrontLeftPressureTxt.setText(value);
        mFrontRightPressureTxt.setText(value);
    }

    /**
     * @brief Interface to update the Rear axle pressure View.
     *        Interface provided by TirePressureFillAlertFragment Class to update the Rear
     *        axle pressure pressure
     * @param value value of front axle pressure.
     */
    @Override
    public void updateRearAxlePressure(String value) {
        mRearPressureTxt.setText(value);
        mRearLeftPressureTxt.setText(value);
        mRearRightPressureTxt.setText(value);
    }

    /**
     * @brief Interface to update RootView.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onRootViewUpdate: ");
    }

    /**
     * @brief Interface to update the Presets pressure view when maximum presets reached.
     *        Interface provided by TirePressureFillAlertFragment Class to update the maximum presets view
     */
    @Override
    public void loadMaximumPresetsReachedView() {
        mMaxPresetsReachedView.setVisibility(View.VISIBLE);
        mTireFillAlertView.setVisibility(View.GONE);
    }

    /**
     * Called when a view has been clicked.
     *
     * @param view The view that was clicked.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (view.getId() == R.id.vehicle_tire_pressure_monitor_image_button_back) {
            if (mMaxPresetsReachedView.getVisibility() == View.VISIBLE) {
                showTireFillAlertView();
            } else if (getActivity() != null) {
                getActivity().finish();
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onClick");
            }
        } else if (view.getId() == R.id.button_apply_and_save_preset) {
            mVehicleTirePressureFillAlertPresenter.onApplyAndSaveSelected();
        } else if (view.getId() == R.id.button_preset || view.getId() == R.id.button_presets_max) {
            if (getActivity() != null) {
                ((TirePressureMonitorActivity) getActivity()).loadPresetsFragment();
            }
        } else if (view.getId() == R.id.button_rear_plus) {
            mVehicleTirePressureFillAlertPresenter.onRearPressureIncrementedForWl();
        } else if (view.getId() == R.id.button_rear_minus) {
            mVehicleTirePressureFillAlertPresenter.onRearPressureDecrementedForWl();
        } else if (view.getId() == R.id.button_front_plus) {
            mVehicleTirePressureFillAlertPresenter.onFrontPressureIncrementedForWl();
        } else if (view.getId() == R.id.button_front_minus) {
            mVehicleTirePressureFillAlertPresenter.onFrontPressureDecrementedForWl();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onClick: Unknown ViewId");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the Tire Fill alert view.
     */
    public void showTireFillAlertView() {
        mMaxPresetsReachedView.setVisibility(View.GONE);
        mTireFillAlertView.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to update the front axle highLilted.
     * @param value Is highLilted or not.
     */
    @Override
    public void updateFrontPressureViewForWl(String value) {
        TraceLog.log(Log.INFO, "VehicleTirePressureFillAlertWLFragment: ",
                "updateFrontPressureViewForWl(): Front Pressure:" + value);
        mFrontPressureTxt.setText(String.valueOf(value));
        mFrontLeftPressureTxt.setText(String.valueOf(value));
        mFrontRightPressureTxt.setText(String.valueOf(value));
        mTextFrontLeftHi.setText(String.valueOf(value));
        mTireFrontRightHi.setText(String.valueOf(value));

        highListenerFrontAxle(true);
        mFrontLeftPressureTxt.setVisibility(View.GONE);
        mFrontRightPressureTxt.setVisibility(View.GONE);
        mHiContainerRearLeft.setVisibility(View.GONE);
        mHiContainerRearRight.setVisibility(View.GONE);

        mRearLeftPressureTxt.setVisibility(View.VISIBLE);
        mRearRightPressureTxt.setVisibility(View.VISIBLE);
        mHiContainerFrontLeft.setVisibility(View.VISIBLE);
        mHiContainerFrontRight.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to update the front axle highLilted.
     * @param value Is highLilted or not.
     */
    @Override
    public void updateRearPressureViewForWl(String value) {
        mRearPressureTxt.setText(String.valueOf(value));
        mRearLeftPressureTxt.setText(String.valueOf(value));
        mRearRightPressureTxt.setText(String.valueOf(value));
        mTireRearLeftHi.setText(String.valueOf(value));
        mTireRearRightHi.setText(String.valueOf(value));

        highListenerFrontAxle(false);
        mRearLeftPressureTxt.setVisibility(View.GONE);
        mRearRightPressureTxt.setVisibility(View.GONE);
        mHiContainerFrontLeft.setVisibility(View.GONE);
        mHiContainerFrontRight.setVisibility(View.GONE);

        mFrontLeftPressureTxt.setVisibility(View.VISIBLE);
        mFrontRightPressureTxt.setVisibility(View.VISIBLE);
        mHiContainerRearLeft.setVisibility(View.VISIBLE);
        mHiContainerRearRight.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Method to update the front axle highLilted.
     * @param isHighLilted Is highLilted or not.
     */
    private void highListenerFrontAxle(boolean isHighLilted) {
        if (isHighLilted) {
            mFrontLeftTireImg.setBackground(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.GRAPHICS_STFA_TIRE_HIGHLIGHT));
            mFrontRightTireImage.setBackground(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.GRAPHICS_STFA_TIRE_HIGHLIGHT));
            if (mDualRearWheelStatus == VehicleHmiConstants.DualRearWheel.ABSENT) {
                mRearLeftTireImg.setBackground(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_STFA_TIRE));
                mRearRightTireImage.setBackground(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_STFA_TIRE));
            } else {
                mRearLeftTireImg.setBackground(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_STFA_DUAL_TIRE));
                mRearRightTireImage.setBackground(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_STFA_DUAL_TIRE));
            }
        } else {
            mFrontLeftTireImg.setBackground(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.GRAPHICS_STFA_TIRE));
            mFrontRightTireImage.setBackground(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.GRAPHICS_STFA_TIRE));
            if (mDualRearWheelStatus == VehicleHmiConstants.DualRearWheel.ABSENT) {
                mRearLeftTireImg.setBackground(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_STFA_TIRE_HIGHLIGHT));
                mRearRightTireImage.setBackground(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_STFA_TIRE_HIGHLIGHT));
            } else {
                mRearLeftTireImg.setBackground(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_STFA_DUAL_TIRE_HIGHLIGHT));
                mRearRightTireImage.setBackground(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_STFA_DUAL_TIRE_HIGHLIGHT));
            }
        }
    }

    /**
     * @brief Method to update Vehicle graphic according to DualRearWheel status.
     * @param dualRearWheelStatus DualRearWheel status
     */
    @Override
    public void updateDualRearWheelStatus(int dualRearWheelStatus) {
        entryLog();
        if (dualRearWheelStatus == VehicleHmiConstants.DualRearWheel.ABSENT) {
            mDualRearWheelStatus = VehicleHmiConstants.DualRearWheel.ABSENT;
            if (mIsHighlightRearWheel) {
                if (null != mRearLeftTireImg) {
                    mRearLeftTireImg.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.GRAPHICS_STFA_TIRE_HIGHLIGHT));
                }
                if (null != mRearRightTireImage) {
                    mRearRightTireImage.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.GRAPHICS_STFA_TIRE_HIGHLIGHT));
                }
            } else {
                if (null != mRearLeftTireImg) {
                    mRearLeftTireImg.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.GRAPHICS_STFA_TIRE));
                }
                if (null != mRearRightTireImage) {
                    mRearRightTireImage.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.GRAPHICS_STFA_TIRE));
                }
            }
        } else if (dualRearWheelStatus == VehicleHmiConstants.DualRearWheel.PRESENT) {
            mDualRearWheelStatus = VehicleHmiConstants.DualRearWheel.PRESENT;
            if (mIsHighlightRearWheel) {
                if (null != mRearLeftTireImg) {
                    mRearLeftTireImg.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.GRAPHICS_STFA_DUAL_TIRE_HIGHLIGHT));
                }
                if (null != mRearRightTireImage) {
                    mRearRightTireImage.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.GRAPHICS_STFA_DUAL_TIRE_HIGHLIGHT));
                }
            } else {
                if (null != mRearLeftTireImg) {
                    mRearLeftTireImg.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.GRAPHICS_STFA_DUAL_TIRE));
                }
                if (null != mRearRightTireImage) {
                    mRearRightTireImage.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.GRAPHICS_STFA_DUAL_TIRE));
                }
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Invalid DualRearWheel status - "
                    + dualRearWheelStatus);
        }
        exitLog();
    }

    @Override
    public void onBackKeyPress() {
        if (mMaxPresetsReachedView.getVisibility() == View.VISIBLE) {
            showTireFillAlertView();
        } else if (getActivity() != null) {
            getActivity().finish();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onClick");
        }
    }

    @Override
    public boolean onLongClick(View view) {
        TraceLog.entryLog();
        mVehicleTirePressureFillAlertPresenter.setPlacardTirePressure();
        removeCallback();
        if (view.getId() == R.id.button_rear_plus) {
            mRearPressureAutoIncrement = true;
            mPressureTextHandler.postDelayed(mPressureTextUpdateRunnable, 500);
        } else if (view.getId() == R.id.button_rear_minus) {
            mRearPressureAutoDecrement = true;
            mPressureTextHandler.postDelayed(mPressureTextUpdateRunnable, 500);
        } else if (view.getId() == R.id.button_front_plus) {
            mFrontPressureAutoIncrement = true;
            mPressureTextHandler.postDelayed(mPressureTextUpdateRunnable, 500);
        } else if (view.getId() == R.id.button_front_minus) {
            mFrontPressureAutoDecrement = true;
            mPressureTextHandler.postDelayed(mPressureTextUpdateRunnable, 500);
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "onLongClick: Unknown ViewId");
        }
        TraceLog.exitLog();
        return false;
    }

    @Override
    public boolean onTouch(View view, MotionEvent event) {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onTouch");
        if ((event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL)) {
            if (view.getId() == R.id.button_rear_plus) {
                mRearPressureAutoIncrement = false;
            } else if (view.getId() == R.id.button_rear_minus) {
                mRearPressureAutoDecrement = false;
            } else if (view.getId() == R.id.button_front_plus) {
                mFrontPressureAutoIncrement = false;
            } else if (view.getId() == R.id.button_front_minus) {
                mFrontPressureAutoDecrement = false;
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onTouch: Unknown ViewId");
            }
            removeCallback();
        }
        return false;
    }

    /**
     * @brief: Method used Auto Increment Rear Pressure.
     */
    private void rearPressureAutoIncrementForWl() {
        TraceLog.entryLog();
        mVehicleTirePressureFillAlertPresenter.onRearPressureAutoIncrementedForWl();
        mPressureTextHandler.postDelayed(mPressureTextUpdateRunnable, 100);
        TraceLog.exitLog();
    }

    /**
     * @brief: Method used Auto Decrement Rear Pressure.
     */
    private void rearPressureAutoDecrementForWl() {
        TraceLog.entryLog();
        mVehicleTirePressureFillAlertPresenter.onRearPressureAutoDecrementedForWl();
        mPressureTextHandler.postDelayed(mPressureTextUpdateRunnable, 100);
        TraceLog.exitLog();
    }

    /**
     * @brief: Method used Auto Increment Front Pressure.
     */
    private void frontPressureAutoIncrementForWl() {
        TraceLog.entryLog();
        mVehicleTirePressureFillAlertPresenter.onFrontPressureAutoIncrementedForWl();
        mPressureTextHandler.postDelayed(mPressureTextUpdateRunnable, 100);
        TraceLog.exitLog();
    }

    /**
     * @brief: Method used Auto Decrement Front Pressure.
     */
    private void frontPressureAutoDecrementForWl() {
        TraceLog.entryLog();
        mVehicleTirePressureFillAlertPresenter.onFrontPressureAutoDecrementedForWl();
        mPressureTextHandler.postDelayed(mPressureTextUpdateRunnable, 100);
        TraceLog.exitLog();
    }

    /**
     * @brief: Method used to remove callback.
     */
    private void removeCallback() {
        TraceLog.entryLog();
        mPressureTextHandler.removeCallbacks(mPressureTextUpdateRunnable);
        TraceLog.exitLog();
    }

    /**
     * @brief: Method used to remove callback.
     */
    @Override
    public void initAxleButtons() {
        TraceLog.entryLog();

        mVehicleTirePressureFillAlertPresenter.setButtonVisibility();
        mFrontAxlePlus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.IC_PLUS_64_DISABLED));
        mFrontAxleMinus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.IC_MINUS_64));
        mRearAxlePlus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.IC_PLUS_64_DISABLED));
        mRearAxleMinus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.IC_MINUS_64));
        mFrontAxlePlus.setSoundEffectsEnabled(VehicleHmiConstants
                .CONSTANT_BOOLEAN_FALSE);
        mFrontAxleMinus.setSoundEffectsEnabled(VehicleHmiConstants
                .CONSTANT_BOOLEAN_TRUE);
        mRearAxlePlus.setSoundEffectsEnabled(VehicleHmiConstants
                .CONSTANT_BOOLEAN_FALSE);
        mRearAxleMinus.setSoundEffectsEnabled(VehicleHmiConstants
                .CONSTANT_BOOLEAN_TRUE);

        mFrontAxlePlus.setBackground(null);
        mRearAxlePlus.setBackground(null);
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used to do actions on service connected.
     */
    @Override
    public void onServiceConnected() {
        if (isAdded()) {
            TraceLog.log(Log.INFO, "TirePressureFillAlertWlFrag: ",
                    "onServiceConnected()..is added :: true");
            if (mVehicleTirePressureFillAlertPresenter != null && mIsInitializedViews) {
                mVehicleTirePressureFillAlertPresenter.loadTirePressureValuesForWl();
            }
        }
    }

    /**
     * @brief: Method used to update Front Axle Visibility.
     */
    @Override
    public void updateFrontAxleVisibility(boolean enablePlus, boolean enableMinus) {
        TraceLog.entryLog();
        if (!enablePlus) {
            mFrontPressureAutoIncrement = false;
            mFrontAxlePlus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.IC_PLUS_64_DISABLED));
            mFrontAxlePlus.setBackground(null);
            mFrontAxlePlus.setSoundEffectsEnabled(VehicleHmiConstants
                    .CONSTANT_BOOLEAN_FALSE);
            //Play rejection tone when disabled
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        } else {
            mFrontAxlePlus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.IC_PLUS_64));
            mFrontAxlePlus.setBackground(getContext().getResources().getDrawable(
                    hmi.common.resources.R.drawable.app_bt_1_bg, null));
            mFrontAxlePlus.setSoundEffectsEnabled(VehicleHmiConstants
                    .CONSTANT_BOOLEAN_TRUE);
        }
        if (!enableMinus) {
            mFrontPressureAutoDecrement = false;
            mFrontAxleMinus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.IC_MINUS_64_DISABLED));
            mFrontAxleMinus.setBackground(null);
            mFrontAxleMinus.setSoundEffectsEnabled(VehicleHmiConstants
                    .CONSTANT_BOOLEAN_FALSE);
            //Play rejection tone when disabled
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        } else {

            mFrontAxleMinus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.IC_MINUS_64));
            mFrontAxleMinus.setBackground(getContext().getResources().getDrawable(
                    hmi.common.resources.R.drawable.app_bt_1_bg, null));
            mFrontAxleMinus.setSoundEffectsEnabled(VehicleHmiConstants
                    .CONSTANT_BOOLEAN_TRUE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief: Method used to update Rear Axle Visibility.
     */
    @Override
    public void updateRearAxleVisibility(boolean enablePlus, boolean enableMinus) {
        TraceLog.entryLog();
        if (!enablePlus) {
            mRearPressureAutoIncrement = false;
            mRearAxlePlus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.IC_PLUS_64_DISABLED));
            mRearAxlePlus.setBackground(null);
            mRearAxlePlus.setSoundEffectsEnabled(VehicleHmiConstants
                    .CONSTANT_BOOLEAN_FALSE);
            //Play rejection tone when disabled
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        } else {
            mRearAxlePlus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.IC_PLUS_64));
            mRearAxlePlus.setBackground(getContext().getResources().getDrawable(
                    hmi.common.resources.R.drawable.app_bt_1_bg, null));
            mRearAxlePlus.setSoundEffectsEnabled(VehicleHmiConstants
                    .CONSTANT_BOOLEAN_TRUE);
        }
        if (!enableMinus) {
            mRearPressureAutoDecrement = false;
            mRearAxleMinus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.IC_MINUS_64_DISABLED));
            mRearAxleMinus.setBackground(null);
            mRearAxleMinus.setSoundEffectsEnabled(VehicleHmiConstants
                    .CONSTANT_BOOLEAN_FALSE);
            //Play rejection tone when disabled
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        } else {

            mRearAxleMinus.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.IC_MINUS_64));
            mRearAxleMinus.setBackground(getContext().getResources().getDrawable(
                    hmi.common.resources.R.drawable.app_bt_1_bg, null));
            mRearAxleMinus.setSoundEffectsEnabled(VehicleHmiConstants
                    .CONSTANT_BOOLEAN_TRUE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used to trigger dd popup.
     */
    @Override
    public void updateDdChangeForStfa() {
        TraceLog.entryLog();
        if (Data.getInstance().getStfaDdResumed()) {
            mVehicleTirePressureFillAlertPresenter
                    .showDdPopupForStfa(VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT,
                            VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used to finish the activity state.
     */
    @Override
    public void actionOnDdPopupclose() {
        TraceLog.entryLog();
        mVehicleTirePressureFillAlertPresenter
                .dismissDdPopupForStfa(VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT_CLOSE,
                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
        mVehicleTirePressureFillAlertPresenter.stopObserver();
        if (getActivity() != null) {
            getActivity().finish();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to refresh text. Used to reflect language change.
     */
    private void refreshText() {
        if (getContext() != null) {
            if (mMaxPresetButton != null) {
                mMaxPresetButton
                        .setText(Util.getStringResource(getContext(), UiResourceConstant.STFA_PRESET_BTN));
            }
            if (mPresets != null) {
                mPresets.setText(Util.getStringResource(getContext(), UiResourceConstant.STFA_PRESET_BTN));
            }
            if (mMaxPresetReachedTxt != null) {
                mMaxPresetReachedTxt
                        .setText(Util.getStringResource(getContext(), UiResourceConstant.STFA_MAX_PRESET_REACHED));
            }
            if (mApplySavePreset != null) {
                mApplySavePreset.setText(Util.getStringResource(getContext(), UiResourceConstant.STFA_APPLY_SAVE_BTN));
            }
            if (mHeaderTxt != null) {
                mHeaderTxt.setText(Util.getStringResource(getContext(), UiResourceConstant.STFA_HEADER_TXT));
            }
        }
    }
}
