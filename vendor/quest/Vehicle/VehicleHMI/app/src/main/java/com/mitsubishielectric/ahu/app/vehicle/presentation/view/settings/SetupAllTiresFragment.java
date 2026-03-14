/**
 * @file SetupAllTiresFragment.java
 * @brief SetupAllTiresFragment loads view for Setup All Tires Settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Rajan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.INumberPicker;
import com.mitsubishielectric.ahu.app.vehicle.common.components.NumberPicker;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.IAudioSettingsView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;

/**
 * @brief Implementation for SetupAllTiresFragment class.
 *          SetupAllTires fragment contains the tire pressure settings
 */

public class SetupAllTiresFragment extends DialogFragment implements ITirePressureSettingsView,
        View.OnClickListener, IAudioSettingsView {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = VehicleHmiConstants.TAG;

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();

    /**
     * Variable to store back button image.
     */
    private ImageView mImageViewBack;

    /**
     * Instance of next button.
     */
    private Button mButtonNext;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to store inflated view instance.
     */
    private View mInflatedView;

    /**
     * Axles Number picker
     */
    private NumberPicker mNumberOfAxles;

    /**
     * Tires Number picker
     */
    private NumberPicker mNumberOfTires;

    /**
     * Variable to store the number of axles.
     */
    private int mNumberOfAxlesValue = VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;

    /**
     * Variable to store the number of tires.
     */
    private int mNumberOfTiresValue = VehicleHmiConstants.DEFAULT_INT_VALUE_TWO;

    /**
     * Variable to store the number of axles array values.
     */
    private int[] mNumberOfAxlesArray = new int[VehicleHmiConstants.AXLES_ARRAY_SIZE];

    /**
     * Variable to store the number of tire array values.
     */
    private int[] mNumberOfTiresArray = new int[VehicleHmiConstants.DEFAULT_INT_VALUE_TWO];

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
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();

    /**
     * Instance of Data class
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
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : view object.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mInflatedView = inflater.inflate(R.layout.fragment_set_up_all_tires, container, false);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleSettingsDetailPresenter.loadNumberOfAxlesTires();
        TraceLog.exitLog();
        return mInflatedView;
    }

    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mData.setmScreenLoaded(VehicleHmiConstants.ZERO_INDEX);
    }

    /**
     * @brief - Initialize Views
     */
    private void initView() {
        TraceLog.entryLog();
        mVehicleSettingsDetailPresenter.getSettingsViewListCount();
        mImageViewBack = mInflatedView.findViewById(R.id.image_back_button);
        mButtonNext = mInflatedView.findViewById(R.id.button_next);
        mConstarintAxlesTireView = mInflatedView.findViewById(R.id.constraint_tire_axle);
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
        TraceLog.log(Log.INFO, "SetupAllTireFrag:", "Title:" + currentTrailer);
        mTextViewHeader.setText(currentTrailer);
        mImageViewAxleTl = mInflatedView.findViewById(R.id.imageview_tire12_background);
        mImageViewAxleTr = mInflatedView.findViewById(R.id.imageview_tire1112_background);
        mImageViewAxleMl = mInflatedView.findViewById(R.id.imageview_tire34_background);
        mImageViewAxleMr = mInflatedView.findViewById(R.id.imageview_tire910_background);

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
        if (mImageViewBack != null) {
            mImageViewBack.setOnClickListener(this);
        }
        if (mButtonNext != null) {
            mButtonNext.setOnClickListener(this);
        }
        mNumberOfAxles = mInflatedView.findViewById(R.id.number_picker_axles);
        mNumberOfTires = mInflatedView.findViewById(R.id.number_picker_tires);
        TraceLog.log(Log.INFO, "TirePressureGen3", "HMI Call for Tire axles : ");

        mNumberOfAxlesValue = VsmServiceInterfaceManager
                .getInstance().getStatus(VsmServiceInterfaceConstants.Kind.NUMBER_OF_AXLES);
        mNumberOfTiresValue = VsmServiceInterfaceManager
                .getInstance().getStatus(VsmServiceInterfaceConstants.Kind.NUMBER_OF_TIRES);
        mNumberOfTiresArray = numberOfTiresArray();
        TraceLog.log(Log.INFO, "TirePressureGen3", "HMI mNumberOfAxlesValue : " + mNumberOfAxlesValue);
        TraceLog.log(Log.INFO, "TirePressureGen3", "HMI mNumberOfTiresValue : " + mNumberOfTiresValue);

        if (mNumberOfAxlesArray != null
                && mNumberOfAxlesArray.length == VehicleHmiConstants.AXLES_ARRAY_SIZE) {
            mNumberOfAxles.setMinMax(mNumberOfAxlesArray);
            mNumberOfAxles.setNumberPickerCurrentValue(mNumberOfAxlesValue);
            mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                    .NUMBER_OF_AXLES, mNumberOfAxlesValue);
        }
        if (mNumberOfTiresArray != null
                && mNumberOfTiresArray.length == VehicleHmiConstants.DEFAULT_INT_VALUE_TWO) {
            mNumberOfTires.setMinMax(mNumberOfTiresArray);
            mNumberOfTires.setNumberPickerCurrentValue(mNumberOfTiresValue);
            mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                    .NUMBER_OF_TIRES, mNumberOfTiresValue);
        }
        updateAxleTireView();
        mNumberOfAxles.addPresenterListener(new INumberPicker() {
            @Override
            public void onClick() {
                mNumberOfAxlesValue = mNumberOfAxles.getNumberPickerValue();
                mNumberOfTiresArray = numberOfTiresArray();
                mNumberOfTires.setMinMax(mNumberOfTiresArray);
                mNumberOfTires.setNumberPickerCurrentValue(mNumberOfTiresArray[0]);
                mNumberOfTiresValue = mNumberOfTires.getNumberPickerValue();
                mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                        .NUMBER_OF_AXLES, mNumberOfAxlesValue);
                mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                        .NUMBER_OF_TIRES, mNumberOfTiresValue);
                updateAxleTireView();
            }

            @Override
            public void onLongClick(int value) {
            }

            @Override
            public void onLongClickRelease() {
            }

            @Override
            public void onTouch(MotionEvent event) {
            }
        });

        mNumberOfTires.addPresenterListener(new INumberPicker() {
            @Override
            public void onClick() {
                mNumberOfTiresValue = mNumberOfTires.getNumberPickerValue();
                mNumberOfAxlesValue = mNumberOfAxles.getNumberPickerValue();
                mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                        .NUMBER_OF_AXLES, mNumberOfAxlesValue);

                mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                        .NUMBER_OF_TIRES, mNumberOfTiresValue);
                updateAxleTireView();
            }

            @Override
            public void onLongClick(int value) {
            }

            @Override
            public void onLongClickRelease() {
            }

            @Override
            public void onTouch(MotionEvent event) {
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @param lstSetupAllTiresSettings : Setup All Tires Settings settings list.
     * @brief Load setup all tires settings list item
     */
    @Override
    public void loadNumberOfAxlesTires(ArrayList<SettingsListItem> lstSetupAllTiresSettings) {
        TraceLog.entryLog();
        if (lstSetupAllTiresSettings != null) {
            mNumberOfAxlesArray = lstSetupAllTiresSettings.get(VehicleHmiConstants.DEFAULT_INT_VALUE)
                    .getSettingPossibleValues();
            mNumberOfTiresArray = lstSetupAllTiresSettings
                    .get(VehicleHmiConstants.DEFAULT_INT_VALUE_ONE).getSettingPossibleValues();
        }
        initView();
        TraceLog.exitLog();
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MCHOSENAUTOPLAYID, view.getId());
        int viewId = view.getId();
        if (viewId == R.id.image_back_button) {
            Util.dismissDialog(getFragmentManager());
            mVehicleSettingsDetailPresenter.loadCurrentTrailerDetails(
                    VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE);
        } else if (viewId == R.id.button_next) {
            Bundle bundle = new Bundle();
            bundle.putInt(VehicleHmiConstants.VEHICLE_TIRES_BUNDLE_KEY, mNumberOfTiresValue);
            bundle.putInt(VehicleHmiConstants.VEHICLE_AXLES_BUNDLE_KEY, mNumberOfAxlesValue);
            bundle.putInt(VehicleHmiConstants.VEHICLE_SELECTED_TIRE_KEY, 1);
            bundle.putInt(VehicleHmiConstants.VEHICLE_SCREEN_BUNDLE_KEY, VsmServiceInterfaceConstants.Kind
                    .SET_UP_ALL_TIRES);
            DialogFragment newFragment = new TargetTirePressureKeyboard();
            newFragment.setArguments(bundle);
            newFragment.show(getFragmentManager(), "TAG");
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "SetupAllTiresFragment onclick : unknown Id");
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
        // Flag set to true to handle EIK subscription when on SCREEN_OFF
        mData.setTrailerSettingOpened(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
        mExternalInputKeyServiceInterfaceManager.subscribeBackKeyPress();
        mExternalInputKeyServiceInterfaceManager.setHardKeyBackPress(VehicleHmiConstants
                .SettingsViewId.SET_UP_ALL_TIRE);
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
        // Flag set to false to handle EIK subscription when on SCREEN_OFF
        mData.setTrailerSettingOpened(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
        mExternalInputKeyServiceInterfaceManager.unSubScribeBackPress();
        mExternalInputKeyServiceInterfaceManager.setHardKeyBackPress(VehicleHmiConstants
                .SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW);
        mExternalInputKeyServiceInterfaceManager.subscribeExternalKeyPress();
        super.onPause();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get number of tires array.
     * @return minMax : tires array.
     */
    public int[] numberOfTiresArray() {
        int[] minMax = new int[VehicleHmiConstants.DEFAULT_INT_VALUE_TWO];
        for (int index = 0; index < VehicleHmiConstants.DEFAULT_INT_VALUE_TWO; index++) {
            minMax[index] = mNumberOfAxlesValue * (VehicleHmiConstants.DEFAULT_INT_VALUE_TWO * (index + 1));
        }
        return minMax;
    }

    /**
     * @brief Method to update axles and tire details in view.
     */
    private void updateAxleTireView() {
        mConstarintAxlesTireView.setVisibility(View.VISIBLE);
        if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_ONE
                && mNumberOfTiresValue == VehicleHmiConstants.TIRE_TWO) {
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

        } else if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_ONE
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
        } else if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_TWO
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
        } else if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_TWO
                && mNumberOfTiresValue == VehicleHmiConstants.TIRE_EIGHT) {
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

        } else if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_THREE
                && mNumberOfTiresValue == VehicleHmiConstants.TIRE_SIX) {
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

        } else if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_THREE
                && mNumberOfTiresValue == VehicleHmiConstants.TIRE_TWELVE) {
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
            mConstarintAxlesTireView.setVisibility(View.INVISIBLE);
        }

    }

    @Override
    public void onBackKeyPress() {
        dismiss();
    }
}