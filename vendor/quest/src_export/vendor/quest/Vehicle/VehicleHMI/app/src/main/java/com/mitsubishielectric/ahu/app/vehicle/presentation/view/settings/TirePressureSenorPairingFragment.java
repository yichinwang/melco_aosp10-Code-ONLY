/**
 * @file TirePressureSenorPairingFragment.java
 * @brief TirePressureSenorPairingFragment loads view for Setup All Tires Settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Rajan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import android.widget.ImageView;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief Implementation for TirePressureSenorPairingFragment class.
   TirePressureSenorPairingFragment fragment contains the sensor pairing setup.
 */
public class TirePressureSenorPairingFragment extends DialogFragment implements ITirePressureSettingsView,
        View.OnClickListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = VehicleHmiConstants.TAG;

    /**
     * Variable to store back button image.
     */
    private ImageView mImageViewBack;

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to store inflated view instance.
     */
    private View mInflatedView;

    /**
     * Instance of the TextView to show pairing.
     */
    private TextView mPairingTxt;

    /**
     * Instance of the TextView to show start pairing.
     */
    private TextView mStartPairingTxt;

    /**
     * Instance of the TextView to show start pairing.
     */
    private TextView mReplaceStartPairingTxt;

    /**
     * Instance of the Start button.
     */
    private Button mStartButton;

    /**
     * Instance of left axle image.
     */
    private ImageView mImageViewAxleTl;

    /**
     * Instance of top right axle image.
     */
    private ImageView mImageViewAxleTr;

    /**
     * Instance of middle left axle image.
     */
    private ImageView mImageViewAxleMl;

    /**
     * Instance of middle right axle image.
     */
    private ImageView mImageViewAxleMr;

    /**
     * Instance of left left axle image.
     */
    private ImageView mImageViewAxleBl;

    /**
     * Instance of bottom right axle image.
     */
    private ImageView mImageViewAxleBr;

    /**
     * Instance of bottom right tire image one.
     */
    private ImageView mImageViewTireBrOne;

    /**
     * Instance of top left tire image.
     */
    private ImageView mImageViewTireTlOne;

    /**
     * Instance of top left tire image.
     */
    private ImageView mImageViewTireTlTwo;

    /**
     * Instance of top right tire image.
     */
    private ImageView mImageViewTireTrOne;

    /**
     * Instance of top right tire image.
     */
    private ImageView mImageViewTireTrTwo;

    /**
     * Instance of middle left tire image.
     */
    private ImageView mImageViewTireMlOne;

    /**
     * Instance of middle left tire image.
     */
    private ImageView mImageViewTireMlTwo;

    /**
     * Instance of middle right tire image.
     */
    private ImageView mImageViewTireMrOne;

    /**
     * Instance of middle right tire image.
     */
    private ImageView mImageViewTireMrTwo;

    /**
     * Instance of bottom left tire image.
     */
    private ImageView mImageViewTireBlTwo;

    /**
     * Instance of bottom right tire image.
     */
    private ImageView mImageViewTireBrTwo;

    /**
     * Instance of top left tire TextView.
     */
    private TextView mTextViewTireTlOne;

    /**
     * Instance of top left tire TextView.
     */
    private TextView mTextViewTireTlTwo;

    /**
     * Instance of top right tire TextView.
     */
    private TextView mTextViewTireTrOne;

    /**
     * Instance of top right tire TextView.
     */
    private TextView mTextViewTireTrTwo;

    /**
     * Instance of middle left tire TextView.
     */
    private TextView mTextViewTireMlOne;

    /**
     * Instance of middle left tire TextView.
     */
    private TextView mTextViewTireMlTwo;

    /**
     * Instance of middle right tire TextView.
     */
    private TextView mTextViewTireMrOne;

    /**
     * Instance of middle right tire TextView.
     */
    private TextView mTextViewTireMrTwo;

    /**
     * Instance of bottom left tire TextView.
     */
    private TextView mTextViewTireBlTwo;

    /**
     * Instance of bottom right tire TextView.
     */
    private TextView mTextViewTireBrTwo;

    /**
     * Instance of bottom left tire TextView.
     */
    private TextView mTextViewTireBlOne;

    /**
     * Instance of bottom left tire image one.
     */
    private ImageView mImageViewTireBlOne;

    /**
     * Instance of bottom right tire TextView.
     */
    private TextView mTextViewTireBrOne;

    /**
     * Instance of the TextView to show Settings Name.
     */
    private TextView mTextViewHeader;

    /**
     * Instance of constraint main layout.
     */
    private ConstraintLayout mConstarintAxlesTireView;

    /**
     * Variable to store the number of axles.
     */
    private int mNumberOfAxlesValue = VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;

    /**
     * Variable to store the number of tires.
     */
    private int mNumberOfTiresValue = VehicleHmiConstants.DEFAULT_INT_VALUE_TWO;

    /**
     * Variable to store the screen identification value.
     */
    private int mScreenIdentification;

    /**
     * Variable to store tire pressure value
     */
    private String mTirePressureValue = VehicleHmiConstants.CONSTANT_PSI;

    /**
     * Variable to store the selected tire value.
     */
    private int mSelectedTire;

    /**
     * Variable to store the current pressure unit string value.
     */
    private String mPressureUnitTxt = VehicleHmiConstants.UNIT_PSI;

    /**
     * Variable to store the current pressure unit.
     */
    private int mPressureUnit;

    /**
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();

    /**
     * constant for speed.
     */
    private double mSpeedConst;

    /**
     * Instance for Data class
     */
    private Data mData = Data.getInstance();

    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(this);

    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        if (getDialog() == null) {
            return;
        }
        int width = ViewGroup.LayoutParams.MATCH_PARENT;
        int height = ViewGroup.LayoutParams.MATCH_PARENT;
        getDialog().getWindow().setLayout(width, height);
        getDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        TraceLog.exitLog();
    }

    /**
     * @param inflater           : object of LayoutInflater.
     * @param container          : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : view object.
     * @brief Fragment life cycle method onCreateView.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        mInflatedView = inflater.inflate(R.layout.fragment_set_up_tire_pressure_pairing, container, false);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mSpeedConst = Util.getSpeedConstant();
        initView();
        TraceLog.exitLog();
        return mInflatedView;
    }

    /**
     * @brief - Initialize Views
     */
    private void initView() {
        TraceLog.entryLog();
        mImageViewBack = mInflatedView.findViewById(R.id.image_back_button);
        if (mImageViewBack != null) {
            mImageViewBack.setOnClickListener(this);
        }

        mConstarintAxlesTireView = mInflatedView.findViewById(R.id.constraint_tire_axle);
        mConstarintAxlesTireView.setVisibility(View.VISIBLE);
        mPairingTxt = mInflatedView.findViewById(R.id.text_view_pairing);
        mPairingTxt.setVisibility(View.VISIBLE);
        mStartPairingTxt = mInflatedView.findViewById(R.id.text_view_press_start_pairing);
        mReplaceStartPairingTxt = mInflatedView.findViewById(R.id.replace_start_pairing);
        mStartPairingTxt.setVisibility(View.VISIBLE);
        mStartButton = mInflatedView.findViewById(R.id.button_start);
        mStartButton.setVisibility(View.VISIBLE);
        if (mStartButton != null) {
            mStartButton.setOnClickListener(this);
        }

        mPressureUnit = VsmServiceInterfaceManager
                .getInstance().getStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE);
        if (mUtil.isPnetArchitecture()) {
            if (mPressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                mTirePressureValue = VehicleHmiConstants.CONSTANT_PSI;
                mPressureUnitTxt = VehicleHmiConstants.UNIT_PSI;
            } else if (mPressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                mTirePressureValue = VehicleHmiConstants.CONSTANT_KPA;
                mPressureUnitTxt = VehicleHmiConstants.UNIT_KPA;
            } else if (mPressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_TWO) {
                mTirePressureValue = VehicleHmiConstants.CONSTANT_BAR;
                mPressureUnitTxt = VehicleHmiConstants.UNIT_BAR;
            } else {
                TraceLog.log(VehicleHmiConstants.TAG, "mPressureUnit : " + mPressureUnit);
            }
        } else {
            if (mPressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                mTirePressureValue = VehicleHmiConstants.CONSTANT_KPA;
                mPressureUnitTxt = VehicleHmiConstants.UNIT_KPA;
            } else if (mPressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                mTirePressureValue = VehicleHmiConstants.CONSTANT_PSI;
                mPressureUnitTxt = VehicleHmiConstants.UNIT_PSI;
            } else if (mPressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_TWO) {
                mTirePressureValue = VehicleHmiConstants.CONSTANT_BAR;
                mPressureUnitTxt = VehicleHmiConstants.UNIT_BAR;
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TARGET_TIRE_PRESSURE_UNIT, mPressureUnit);
            }
        }

        Bundle bundleArgs = getArguments();
        if (null != bundleArgs) {
            mNumberOfAxlesValue = bundleArgs.getInt(VehicleHmiConstants.VEHICLE_AXLES_BUNDLE_KEY);
            mNumberOfTiresValue = bundleArgs.getInt(VehicleHmiConstants.VEHICLE_TIRES_BUNDLE_KEY);
            mScreenIdentification = bundleArgs.getInt(VehicleHmiConstants.VEHICLE_SCREEN_BUNDLE_KEY);
            mSelectedTire = bundleArgs.getInt(VehicleHmiConstants.VEHICLE_SELECTED_TIRE_KEY);
            String replacePsiValue = mPairingTxt.getText().toString();
            if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE) {
                mPairingTxt.setText((Util.getStringResource(getContext(),
                        UiResourceConstant.TIRE_PRESSURE_REPLACE))
                        .replace("%1$s", (mTirePressureValue + " " + mPressureUnitTxt)));
                mReplaceStartPairingTxt.setVisibility(View.VISIBLE);
                mStartPairingTxt.setVisibility(View.GONE);
            } else {
                mReplaceStartPairingTxt.setVisibility(View.GONE);
                mStartPairingTxt.setVisibility(View.VISIBLE);
                mPairingTxt.setText(replacePsiValue.replace("%1$s", (mTirePressureValue + " " + mPressureUnitTxt)));
            }
        }
        mTextViewHeader = mInflatedView.findViewById(R.id.text_settings_item_title);

        String currentTrailer = new Util().getCurrentTrailerStringFromTrailerValue(getContext(),
                Util.getStoredTrailerNumber(getContext(), VehicleHmiConstants.PREFS_KEY_TRAILER_NUMBER));
        if (!currentTrailer.equals("")) {
            currentTrailer = currentTrailer + " | " + Util.getStringResource(getContext(),
                    UiResourceConstant.TIRE_PRESSURE);
        } else {
            currentTrailer = Util.getStringResource(getContext(),
                    UiResourceConstant.TIRE_PRESSURE);
        }
        TraceLog.log(Log.INFO, "TirePressureMonitorSetupFrag:", "Title:" + currentTrailer);
        mTextViewHeader.setText(currentTrailer);
        mImageViewAxleTl = mInflatedView.findViewById(R.id.imageview_tire12_background);
        mImageViewAxleTr = mInflatedView.findViewById(R.id.imageview_tire1112_background);
        mImageViewAxleMl = mInflatedView.findViewById(R.id.imageview_tire34_background);
        mImageViewAxleMr = mInflatedView.findViewById(R.id.imageview_tire910_background);
        mImageViewAxleBl = mInflatedView.findViewById(R.id.imageview_tire56_background);
        mImageViewAxleBr = mInflatedView.findViewById(R.id.imageview_tire78_background);

        mImageViewTireBlOne = mInflatedView.findViewById(R.id.imageview_tire5);
        mImageViewTireTlOne = mInflatedView.findViewById(R.id.imageview_tire1);
        mImageViewTireTlTwo = mInflatedView.findViewById(R.id.imageview_tire2);
        mImageViewTireTrOne = mInflatedView.findViewById(R.id.imageview_tire11);
        mImageViewTireTrTwo = mInflatedView.findViewById(R.id.imageview_tire12);
        mImageViewTireMlOne = mInflatedView.findViewById(R.id.imageview_tire3);
        mImageViewTireMlTwo = mInflatedView.findViewById(R.id.imageview_tire4);
        mImageViewTireMrOne = mInflatedView.findViewById(R.id.imageview_tire9);
        mImageViewTireMrTwo = mInflatedView.findViewById(R.id.imageview_tire10);
        mImageViewTireBlTwo = mInflatedView.findViewById(R.id.imageview_tire6);
        mImageViewTireBrTwo = mInflatedView.findViewById(R.id.imageview_tire8);
        mImageViewTireBrOne = mInflatedView.findViewById(R.id.imageview_tire7);


        mTextViewTireTlOne = mInflatedView.findViewById(R.id.text_view_tire1);
        mTextViewTireTlTwo = mInflatedView.findViewById(R.id.text_view_tire2);
        mTextViewTireTrOne = mInflatedView.findViewById(R.id.text_view_tire11);
        mTextViewTireTrTwo = mInflatedView.findViewById(R.id.text_view_tire12);
        mTextViewTireMlOne = mInflatedView.findViewById(R.id.text_view_tire3);
        mTextViewTireMlTwo = mInflatedView.findViewById(R.id.text_view_tire4);
        mTextViewTireMrOne = mInflatedView.findViewById(R.id.text_view_tire9);
        mTextViewTireMrTwo = mInflatedView.findViewById(R.id.text_view_tire10);
        mTextViewTireBlTwo = mInflatedView.findViewById(R.id.text_view_tire6);
        mTextViewTireBrTwo = mInflatedView.findViewById(R.id.text_view_tire8);
        mTextViewTireBlOne = mInflatedView.findViewById(R.id.text_view_tire5);
        mTextViewTireBrOne = mInflatedView.findViewById(R.id.text_view_tire7);

        mImageViewAxleTl.setVisibility(View.INVISIBLE);
        mImageViewAxleTr.setVisibility(View.INVISIBLE);
        mImageViewAxleMl.setVisibility(View.INVISIBLE);
        mImageViewAxleMr.setVisibility(View.INVISIBLE);

        mImageViewTireTlOne.setVisibility(View.INVISIBLE);
        mImageViewTireTlTwo.setVisibility(View.INVISIBLE);
        mImageViewTireTrOne.setVisibility(View.INVISIBLE);
        mImageViewTireTrTwo.setVisibility(View.INVISIBLE);
        mImageViewTireMlOne.setVisibility(View.INVISIBLE);
        mImageViewTireMlTwo.setVisibility(View.INVISIBLE);
        mImageViewTireMrOne.setVisibility(View.INVISIBLE);
        mImageViewTireMrTwo.setVisibility(View.INVISIBLE);
        mImageViewTireBlTwo.setVisibility(View.INVISIBLE);
        mImageViewTireBrTwo.setVisibility(View.INVISIBLE);

        mTextViewTireTlOne.setVisibility(View.INVISIBLE);
        mTextViewTireTlTwo.setVisibility(View.INVISIBLE);
        mTextViewTireTrOne.setVisibility(View.INVISIBLE);
        mTextViewTireTrTwo.setVisibility(View.INVISIBLE);
        mTextViewTireMlOne.setVisibility(View.INVISIBLE);
        mTextViewTireMlTwo.setVisibility(View.INVISIBLE);
        mTextViewTireMrOne.setVisibility(View.INVISIBLE);
        mTextViewTireMrTwo.setVisibility(View.INVISIBLE);
        mTextViewTireBlTwo.setVisibility(View.INVISIBLE);
        mTextViewTireBrTwo.setVisibility(View.INVISIBLE);
        updateAxleTireView();
        TraceLog.exitLog();
    }

    /**
     * @param view : object of View.
     * @brief Setting click listeners of the class.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MCHOSENAUTOPLAYID, view.getId());
        int viewId = view.getId();
        if (viewId == R.id.image_back_button) {
            //dismiss();
            Util.dismissDialog(getFragmentManager());
        } else if (viewId == R.id.button_start) {
            if (VsmServiceInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants
                    .Kind.VEHICLE_INFO_SPEED_VSO) > mSpeedConst) {
                Util.dismissDialog(getFragmentManager());
                mVehicleSettingsDetailPresenter
                        .setTirePressureListOnDriverDistarction(VsmServiceInterfaceConstants
                                .Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE);
            } else {
                if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE) {
                    mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                            .PROGRAM_SINGLE_TPM, mSelectedTire);
                } else {
                    mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                            .START_TPM_PROGRAMMING, VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                }
                Bundle bundle = new Bundle();
                bundle.putInt(VehicleHmiConstants.VEHICLE_TIRES_BUNDLE_KEY, mNumberOfTiresValue);
                bundle.putInt(VehicleHmiConstants.VEHICLE_AXLES_BUNDLE_KEY, mNumberOfAxlesValue);
                bundle.putInt(VehicleHmiConstants.VEHICLE_SELECTED_TIRE_KEY, mSelectedTire);
                bundle.putInt(VehicleHmiConstants.VEHICLE_SCREEN_BUNDLE_KEY, mScreenIdentification);
                bundle.putString(VehicleHmiConstants.VEHICLE_TIRE_PRESSURE_KEY, mTirePressureValue);
                bundle.putString(VehicleHmiConstants.CURRENT_UNIT, mPressureUnitTxt);
                DialogFragment newFragment = new TirePressureMonitorSetupFragment();
                newFragment.setArguments(bundle);
                newFragment.show(getFragmentManager(), "TAG");
            }
        } else {
            TraceLog.log(VehicleHmiConstants.TAG, "TPSensorPairing unknown view");
        }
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
        // Flag set to true to handle EIK subscription when on SCREEN_OFF
        mData.setTrailerSettingOpened(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        mExternalInputKeyServiceInterfaceManager.setHardKeyBackPress(VehicleHmiConstants
                .SettingsViewId.TIRE_PRESSURE_SENSOR);
        mExternalInputKeyServiceInterfaceManager.subscribeBackKeyPress();
        // EIK subscription not needed for this screen
        mExternalInputKeyServiceInterfaceManager.unSubscribeExternalKeyPress();
        TraceLog.exitLog();

    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        mVehicleSettingsDetailPresenter.stopObserver();
        mExternalInputKeyServiceInterfaceManager.unSubScribeBackPress();
        mExternalInputKeyServiceInterfaceManager.setHardKeyBackPress(VehicleHmiConstants
                .SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW);
        super.onPause();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update axles and tire details in view.
     */
    private void updateAxleTireView() {

        if (mNumberOfTiresValue == VehicleHmiConstants.TIRE_TWO) {
            mImageViewAxleTl.setVisibility(View.INVISIBLE);
            mImageViewAxleTr.setVisibility(View.INVISIBLE);
            mImageViewAxleMl.setVisibility(View.INVISIBLE);
            mImageViewAxleMr.setVisibility(View.INVISIBLE);
            mImageViewTireTlOne.setVisibility(View.INVISIBLE);
            mImageViewTireTlTwo.setVisibility(View.INVISIBLE);
            mImageViewTireTrOne.setVisibility(View.INVISIBLE);
            mImageViewTireTrTwo.setVisibility(View.INVISIBLE);
            mImageViewTireMlOne.setVisibility(View.INVISIBLE);
            mImageViewTireMlTwo.setVisibility(View.INVISIBLE);
            mImageViewTireMrOne.setVisibility(View.INVISIBLE);
            mImageViewTireMrTwo.setVisibility(View.INVISIBLE);
            mImageViewTireBlTwo.setVisibility(View.INVISIBLE);
            mImageViewTireBrTwo.setVisibility(View.INVISIBLE);
            mTextViewTireTlOne.setVisibility(View.INVISIBLE);
            mTextViewTireTlTwo.setVisibility(View.INVISIBLE);
            mTextViewTireTrOne.setVisibility(View.INVISIBLE);
            mTextViewTireTrTwo.setVisibility(View.INVISIBLE);
            mTextViewTireMlOne.setVisibility(View.INVISIBLE);
            mTextViewTireMlTwo.setVisibility(View.INVISIBLE);
            mTextViewTireMrOne.setVisibility(View.INVISIBLE);
            mTextViewTireMrTwo.setVisibility(View.INVISIBLE);
            mTextViewTireBlTwo.setVisibility(View.INVISIBLE);
            mTextViewTireBrTwo.setVisibility(View.INVISIBLE);
            mTextViewTireBlOne.setText(Integer.toString(VehicleHmiConstants.TIRE_ONE));
            mTextViewTireBrOne.setText(Integer.toString(VehicleHmiConstants.TIRE_TWO));

        } else if (mNumberOfAxlesValue == VehicleHmiConstants.TIRE_ONE
                && mNumberOfTiresValue == VehicleHmiConstants.TIRE_FOUR) {
            mImageViewTireBlTwo.setVisibility(View.VISIBLE);
            mImageViewTireBrTwo.setVisibility(View.VISIBLE);
            mTextViewTireBlTwo.setVisibility(View.VISIBLE);
            mTextViewTireBrTwo.setVisibility(View.VISIBLE);
            mImageViewAxleTl.setVisibility(View.INVISIBLE);
            mImageViewAxleTr.setVisibility(View.INVISIBLE);
            mImageViewAxleMl.setVisibility(View.INVISIBLE);
            mImageViewAxleMr.setVisibility(View.INVISIBLE);
            mImageViewTireTlOne.setVisibility(View.INVISIBLE);
            mImageViewTireTlTwo.setVisibility(View.INVISIBLE);
            mImageViewTireTrOne.setVisibility(View.INVISIBLE);
            mImageViewTireTrTwo.setVisibility(View.INVISIBLE);
            mImageViewTireMlOne.setVisibility(View.INVISIBLE);
            mImageViewTireMlTwo.setVisibility(View.INVISIBLE);
            mImageViewTireMrOne.setVisibility(View.INVISIBLE);
            mImageViewTireMrTwo.setVisibility(View.INVISIBLE);
            mTextViewTireTlOne.setVisibility(View.INVISIBLE);
            mTextViewTireTlTwo.setVisibility(View.INVISIBLE);
            mTextViewTireTrOne.setVisibility(View.INVISIBLE);
            mTextViewTireTrTwo.setVisibility(View.INVISIBLE);
            mTextViewTireMlOne.setVisibility(View.INVISIBLE);
            mTextViewTireMlTwo.setVisibility(View.INVISIBLE);
            mTextViewTireMrOne.setVisibility(View.INVISIBLE);
            mTextViewTireMrTwo.setVisibility(View.INVISIBLE);
            mTextViewTireBlOne.setText(Integer.toString(VehicleHmiConstants.TIRE_ONE));
            mTextViewTireBlTwo.setText(Integer.toString(VehicleHmiConstants.TIRE_TWO));
            mTextViewTireBrOne.setText(Integer.toString(VehicleHmiConstants.TIRE_THREE));
            mTextViewTireBrTwo.setText(Integer.toString(VehicleHmiConstants.TIRE_FOUR));
        } else if (mNumberOfAxlesValue == VehicleHmiConstants.TIRE_TWO
                && mNumberOfTiresValue == VehicleHmiConstants.TIRE_FOUR) {
            mImageViewAxleMl.setVisibility(View.VISIBLE);
            mImageViewAxleMr.setVisibility(View.VISIBLE);
            mImageViewTireMlOne.setVisibility(View.VISIBLE);
            mImageViewTireMrOne.setVisibility(View.VISIBLE);
            mTextViewTireMlOne.setVisibility(View.VISIBLE);
            mTextViewTireMrOne.setVisibility(View.VISIBLE);

            mImageViewAxleTl.setVisibility(View.INVISIBLE);
            mImageViewAxleTr.setVisibility(View.INVISIBLE);
            mImageViewTireTlOne.setVisibility(View.INVISIBLE);
            mImageViewTireTlTwo.setVisibility(View.INVISIBLE);
            mImageViewTireTrOne.setVisibility(View.INVISIBLE);
            mImageViewTireTrTwo.setVisibility(View.INVISIBLE);
            mImageViewTireMlTwo.setVisibility(View.INVISIBLE);
            mImageViewTireMrTwo.setVisibility(View.INVISIBLE);
            mImageViewTireBlTwo.setVisibility(View.INVISIBLE);
            mImageViewTireBrTwo.setVisibility(View.INVISIBLE);
            mTextViewTireTlOne.setVisibility(View.INVISIBLE);
            mTextViewTireTlTwo.setVisibility(View.INVISIBLE);
            mTextViewTireTrOne.setVisibility(View.INVISIBLE);
            mTextViewTireTrTwo.setVisibility(View.INVISIBLE);
            mTextViewTireMlTwo.setVisibility(View.INVISIBLE);
            mTextViewTireMrTwo.setVisibility(View.INVISIBLE);
            mTextViewTireBlTwo.setVisibility(View.INVISIBLE);
            mTextViewTireBrTwo.setVisibility(View.INVISIBLE);

            mTextViewTireMlOne.setText(Integer.toString(VehicleHmiConstants.TIRE_ONE));
            mTextViewTireBlOne.setText(Integer.toString(VehicleHmiConstants.TIRE_TWO));
            mTextViewTireBrOne.setText(Integer.toString(VehicleHmiConstants.TIRE_THREE));
            mTextViewTireMrOne.setText(Integer.toString(VehicleHmiConstants.TIRE_FOUR));
        } else if (mNumberOfTiresValue == VehicleHmiConstants.TIRE_EIGHT) {
            mImageViewAxleMl.setVisibility(View.VISIBLE);
            mImageViewAxleMr.setVisibility(View.VISIBLE);
            mImageViewTireMlOne.setVisibility(View.VISIBLE);
            mImageViewTireMlTwo.setVisibility(View.VISIBLE);
            mImageViewTireMrOne.setVisibility(View.VISIBLE);
            mImageViewTireMrTwo.setVisibility(View.VISIBLE);
            mImageViewTireBlTwo.setVisibility(View.VISIBLE);
            mImageViewTireBrTwo.setVisibility(View.VISIBLE);
            mTextViewTireMlOne.setVisibility(View.VISIBLE);
            mTextViewTireMlTwo.setVisibility(View.VISIBLE);
            mTextViewTireMrOne.setVisibility(View.VISIBLE);
            mTextViewTireMrTwo.setVisibility(View.VISIBLE);
            mTextViewTireBlTwo.setVisibility(View.VISIBLE);
            mTextViewTireBrTwo.setVisibility(View.VISIBLE);

            mImageViewAxleTl.setVisibility(View.INVISIBLE);
            mImageViewAxleTr.setVisibility(View.INVISIBLE);
            mImageViewTireTlOne.setVisibility(View.INVISIBLE);
            mImageViewTireTlTwo.setVisibility(View.INVISIBLE);
            mImageViewTireTrOne.setVisibility(View.INVISIBLE);
            mImageViewTireTrTwo.setVisibility(View.INVISIBLE);
            mTextViewTireTlOne.setVisibility(View.INVISIBLE);
            mTextViewTireTlTwo.setVisibility(View.INVISIBLE);
            mTextViewTireTrOne.setVisibility(View.INVISIBLE);
            mTextViewTireTrTwo.setVisibility(View.INVISIBLE);

            mTextViewTireMlOne.setText(Integer.toString(VehicleHmiConstants.TIRE_ONE));
            mTextViewTireMlTwo.setText(Integer.toString(VehicleHmiConstants.TIRE_TWO));
            mTextViewTireBlOne.setText(Integer.toString(VehicleHmiConstants.TIRE_THREE));
            mTextViewTireBlTwo.setText(Integer.toString(VehicleHmiConstants.TIRE_FOUR));
            mTextViewTireBrOne.setText(Integer.toString(VehicleHmiConstants.TIRE_FIVE));
            mTextViewTireBrTwo.setText(Integer.toString(VehicleHmiConstants.TIRE_SIX));
            mTextViewTireMrOne.setText(Integer.toString(VehicleHmiConstants.TIRE_SEVEN));
            mTextViewTireMrTwo.setText(Integer.toString(VehicleHmiConstants.TIRE_EIGHT));

        } else if (mNumberOfTiresValue == VehicleHmiConstants.TIRE_SIX) {
            mImageViewAxleMl.setVisibility(View.VISIBLE);
            mImageViewAxleMr.setVisibility(View.VISIBLE);
            mImageViewAxleTl.setVisibility(View.VISIBLE);
            mImageViewAxleTr.setVisibility(View.VISIBLE);
            mImageViewTireTlOne.setVisibility(View.VISIBLE);
            mImageViewTireTrOne.setVisibility(View.VISIBLE);
            mImageViewTireMlOne.setVisibility(View.VISIBLE);
            mImageViewTireMrOne.setVisibility(View.VISIBLE);
            mTextViewTireTlOne.setVisibility(View.VISIBLE);
            mTextViewTireTrOne.setVisibility(View.VISIBLE);
            mTextViewTireMlOne.setVisibility(View.VISIBLE);
            mTextViewTireMrOne.setVisibility(View.VISIBLE);

            mImageViewTireMrTwo.setVisibility(View.INVISIBLE);
            mImageViewTireBlTwo.setVisibility(View.INVISIBLE);
            mImageViewTireBrTwo.setVisibility(View.INVISIBLE);
            mImageViewTireTlTwo.setVisibility(View.INVISIBLE);
            mImageViewTireTrTwo.setVisibility(View.INVISIBLE);
            mImageViewTireMlTwo.setVisibility(View.INVISIBLE);
            mTextViewTireMrTwo.setVisibility(View.INVISIBLE);
            mTextViewTireBlTwo.setVisibility(View.INVISIBLE);
            mTextViewTireBrTwo.setVisibility(View.INVISIBLE);
            mTextViewTireTlTwo.setVisibility(View.INVISIBLE);
            mTextViewTireTrTwo.setVisibility(View.INVISIBLE);
            mTextViewTireMlTwo.setVisibility(View.INVISIBLE);

            mTextViewTireTlOne.setText(Integer.toString(VehicleHmiConstants.TIRE_ONE));
            mTextViewTireMlOne.setText(Integer.toString(VehicleHmiConstants.TIRE_TWO));
            mTextViewTireBlOne.setText(Integer.toString(VehicleHmiConstants.TIRE_THREE));
            mTextViewTireBrOne.setText(Integer.toString(VehicleHmiConstants.TIRE_FOUR));
            mTextViewTireMrOne.setText(Integer.toString(VehicleHmiConstants.TIRE_FIVE));
            mTextViewTireTrOne.setText(Integer.toString(VehicleHmiConstants.TIRE_SIX));

        } else if (mNumberOfTiresValue == VehicleHmiConstants.TIRE_TWELVE) {
            mImageViewAxleMl.setVisibility(View.VISIBLE);
            mImageViewAxleMr.setVisibility(View.VISIBLE);
            mImageViewAxleTl.setVisibility(View.VISIBLE);
            mImageViewAxleTr.setVisibility(View.VISIBLE);
            mImageViewTireTlOne.setVisibility(View.VISIBLE);
            mImageViewTireTrOne.setVisibility(View.VISIBLE);
            mImageViewTireMlOne.setVisibility(View.VISIBLE);
            mImageViewTireMrOne.setVisibility(View.VISIBLE);
            mImageViewTireMrTwo.setVisibility(View.VISIBLE);
            mImageViewTireBlTwo.setVisibility(View.VISIBLE);
            mImageViewTireBrTwo.setVisibility(View.VISIBLE);
            mImageViewTireTlTwo.setVisibility(View.VISIBLE);
            mImageViewTireTrTwo.setVisibility(View.VISIBLE);
            mImageViewTireMlTwo.setVisibility(View.VISIBLE);
            mTextViewTireTlOne.setVisibility(View.VISIBLE);
            mTextViewTireTrOne.setVisibility(View.VISIBLE);
            mTextViewTireMlOne.setVisibility(View.VISIBLE);
            mTextViewTireMrOne.setVisibility(View.VISIBLE);
            mTextViewTireMrTwo.setVisibility(View.VISIBLE);
            mTextViewTireBlTwo.setVisibility(View.VISIBLE);
            mTextViewTireBrTwo.setVisibility(View.VISIBLE);
            mTextViewTireTlTwo.setVisibility(View.VISIBLE);
            mTextViewTireTrTwo.setVisibility(View.VISIBLE);
            mTextViewTireMlTwo.setVisibility(View.VISIBLE);

            mTextViewTireTlOne.setText(Integer.toString(VehicleHmiConstants.TIRE_ONE));
            mTextViewTireTlTwo.setText(Integer.toString(VehicleHmiConstants.TIRE_TWO));
            mTextViewTireMlOne.setText(Integer.toString(VehicleHmiConstants.TIRE_THREE));
            mTextViewTireMlTwo.setText(Integer.toString(VehicleHmiConstants.TIRE_FOUR));
            mTextViewTireBlOne.setText(Integer.toString(VehicleHmiConstants.TIRE_FIVE));
            mTextViewTireBlTwo.setText(Integer.toString(VehicleHmiConstants.TIRE_SIX));
            mTextViewTireBrOne.setText(Integer.toString(VehicleHmiConstants.TIRE_SEVEN));
            mTextViewTireBrTwo.setText(Integer.toString(VehicleHmiConstants.TIRE_EIGHT));
            mTextViewTireMrOne.setText(Integer.toString(VehicleHmiConstants.TIRE_NINE));
            mTextViewTireMrTwo.setText(Integer.toString(VehicleHmiConstants.TIRE_TEN));
            mTextViewTireTrOne.setText(Integer.toString(VehicleHmiConstants.TIRE_ELEVEN));
            mTextViewTireTrTwo.setText(Integer.toString(VehicleHmiConstants.TIRE_TWELVE));
        } else {
            TraceLog.log("TPSensorPairing ", "mNumberOfTiresValue : " + mNumberOfTiresValue);
        }
        if (mScreenIdentification != VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
            updateCurrentPairingTire();
        }
    }

    private void updateCurrentPairingTire() {
        if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_ONE
                && mNumberOfTiresValue == VehicleHmiConstants.TIRE_TWO) {
            if (mSelectedTire == VehicleHmiConstants.TIRE_ONE) {
                mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_TWO) {
                mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else {
                TraceLog.log("updateCurrentPairingTire ", "mSelectedTire : " + mSelectedTire);
            }
        } else if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_ONE
                && mNumberOfTiresValue == VehicleHmiConstants.TIRE_FOUR) {
            if (mSelectedTire == VehicleHmiConstants.TIRE_ONE) {
                mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_TWO) {
                mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_THREE) {
                mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_FOUR) {
                mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else {
                TraceLog.log("updateCurrentPairingTire ", "mSelectedTire : " + mSelectedTire);
            }
        } else if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_TWO
                && mNumberOfTiresValue == VehicleHmiConstants.TIRE_FOUR) {
            if (mSelectedTire == VehicleHmiConstants.TIRE_ONE) {
                mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_TWO) {
                mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_THREE) {
                mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_FOUR) {
                mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else {
                TraceLog.log("updateCurrentPairingTire ", "mSelectedTire : " + mSelectedTire);
            }
        } else if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_TWO
                && mNumberOfTiresValue == VehicleHmiConstants.TIRE_EIGHT) {
            if (mSelectedTire == VehicleHmiConstants.TIRE_ONE) {
                mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_TWO) {
                mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_THREE) {
                mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_FOUR) {
                mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_FIVE) {
                mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_SIX) {
                mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_SEVEN) {
                mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_EIGHT) {
                mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else {
                TraceLog.log("updateCurrentPairingTire ", "mSelectedTire : " + mSelectedTire);
            }
        } else if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_THREE
                && mNumberOfTiresValue == VehicleHmiConstants.TIRE_SIX) {
            if (mSelectedTire == VehicleHmiConstants.TIRE_ONE) {
                mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleTl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireTlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_TWO) {
                mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_THREE) {
                mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_FOUR) {
                mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_FIVE) {
                mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_SIX) {
                mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleTr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else {
                TraceLog.log("updateCurrentPairingTire ", "mSelectedTire : " + mSelectedTire);
            }
        } else if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_THREE
                && mNumberOfTiresValue == VehicleHmiConstants.TIRE_TWELVE) {
            if (mSelectedTire == VehicleHmiConstants.TIRE_ONE) {
                mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleTl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireTlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_TWO) {
                mImageViewTireTlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleTl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireTlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_THREE) {
                mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_FOUR) {
                mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_FIVE) {
                mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_SIX) {
                mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_SEVEN) {
                mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_EIGHT) {
                mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_NINE) {
                mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_TEN) {
                mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_ELEVEN) {
                mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleTr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_TWELVE) {
                mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleTr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else {
                TraceLog.log("updateCurrentPairingTire ", "mSelectedTire : " + mSelectedTire);
            }
        } else {
            TraceLog.log("updateCurrentPairingTire ", "mNumberOfAxlesValue : " + mNumberOfAxlesValue);
            TraceLog.log("updateCurrentPairingTire ", "mNumberOfTiresValue : " + mNumberOfTiresValue);
        }
    }

    @Override
    public void onBackKeyPress() {

    }
}