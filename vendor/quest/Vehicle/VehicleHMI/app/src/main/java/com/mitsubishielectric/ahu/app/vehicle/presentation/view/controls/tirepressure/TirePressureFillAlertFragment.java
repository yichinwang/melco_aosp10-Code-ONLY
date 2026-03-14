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

import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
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
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls.VehicleTirePressureFillAlertPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class TirePressureFillAlertFragment extends Fragment implements ITirePressureFillAlertView,
        IRootUpdater, View.OnClickListener {

    /**
     * Instance of the ImageView for back button.
     */
    private ImageView mImgBtnBack;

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
     * Instance of the R1RelativeLayout for tire pressure alert view.
     */
    private ConstraintLayout mTireFillAlertView;

    /**
     * Instance of the R1ConstraintLayout for max presets reached view.
     */
    private ConstraintLayout mMaxPresetsReachedView;

    /**
     * Instance of VehicleTirePressureFillAlertPresenter.
     */
    private VehicleTirePressureFillAlertPresenter mVehicleTirePressureFillAlertPresenter =
            new VehicleTirePressureFillAlertPresenter(this);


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
        initialize();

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

        mImgBtnBack.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.IC_ARROW_BACK));

        mImgBtnBack.setOnClickListener(this);
        mRearAxlePlus.setOnClickListener(this);
        mRearAxleMinus.setOnClickListener(this);
        mFrontAxlePlus.setOnClickListener(this);
        mFrontAxleMinus.setOnClickListener(this);
        mApplySavePreset.setOnClickListener(this);
        mPresets.setOnClickListener(this);
        mMaxPresetButton.setOnClickListener(this);

        mVehicleTirePressureFillAlertPresenter.loadTirePressureValues();
        exitLog();
        return tirePressureMonitorFragmentView;
    }

    /**
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        super.onResume();
        mVehicleTirePressureFillAlertPresenter.startObserver();
        ExternalInputKeyServiceInterfaceManager.getInstance()
                .setHardKeyBackPress(VehicleHmiConstants.SettingsViewId.TIRE_PRESSURE_FILL_ALERT);

    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        mVehicleTirePressureFillAlertPresenter.stopObserver();
        ExternalInputKeyServiceInterfaceManager.getInstance().setHardKeyBackPress(
                VehicleHmiConstants.SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW);
        super.onPause();
    }

    /**
     * @brief Method to invoke onDestroy fragment
     */
    @Override
    public void onDestroy() {
        mVehicleTirePressureFillAlertPresenter.unBindService(getContext());
        super.onDestroy();
    }

    /**
     *@brief To initialize the VehicleMainPresenter class
     */
    private void initialize() {
        mVehicleTirePressureFillAlertPresenter.initialize(getContext());
    }

    /**
     * @brief Interface to update the Front axle pressure View.
     *        Interface provided by TirePressureFillAlertFragment Class to update the Front
     *        axle pressure pressure
     * @param value value of front axle pressure.
     */
    @Override
    public void updateFrontAxlePressure(String value) {
        TraceLog.log(Log.INFO, "VehicleTirePressureFillAlertFragment: ",
                "updateFrontAxlePressure(): Front Pressure:"
                        + value);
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
        TraceLog.log(Log.INFO, "VehicleTirePressureFillAlertFragment: ",
                "updateRearAxlePressure(): Rear axle Pressure:"
                        + value);
        mFrontPressureTxt.setText(value);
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
        entryLog();
        if (view.getId() == R.id.vehicle_tire_pressure_monitor_image_button_back) {
            if (mMaxPresetsReachedView.getVisibility() == View.VISIBLE) {
                showTireFillAlertView();
            } else {
                getActivity().finish();
            }
        } else if (view.getId() == R.id.button_apply_and_save_preset) {
            mVehicleTirePressureFillAlertPresenter.onApplyAndSaveSelected();
        } else if (view.getId() == R.id.button_preset || view.getId() == R.id.button_presets_max) {
            if (getActivity() != null) {
                ((TirePressureMonitorActivity) getActivity()).loadPresetsFragment();
            }
        } else if (view.getId() == R.id.button_rear_plus) {
            mVehicleTirePressureFillAlertPresenter.onRearPressureIncremented();
        } else if (view.getId() == R.id.button_rear_minus) {
            mVehicleTirePressureFillAlertPresenter.onRearPressureDecremented();
        } else if (view.getId() == R.id.button_front_plus) {
            mVehicleTirePressureFillAlertPresenter.onFrontPressureIncremented();
        } else if (view.getId() == R.id.button_front_minus) {
            mVehicleTirePressureFillAlertPresenter.onFrontPressureDecremented();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onClick: Unknown ViewId");
        }
        exitLog();
    }

    /**
     * @brief Method to update the Tire Fill alert view.
     */
    public void showTireFillAlertView() {
        mMaxPresetsReachedView.setVisibility(View.GONE);
        mTireFillAlertView.setVisibility(View.VISIBLE);
    }

}
