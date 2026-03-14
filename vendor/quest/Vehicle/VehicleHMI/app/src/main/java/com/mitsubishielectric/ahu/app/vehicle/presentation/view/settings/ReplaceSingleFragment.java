/**
 * @file TirePressureSenorPairingFragment.java
 * @brief ReplaceSingleFragment loads view for Setup All Tires Settings.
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
    TirePressureSenorPairingFragment fragment contains the tire pressure pairing setup.
 */

public class ReplaceSingleFragment extends DialogFragment implements ITirePressureSettingsView,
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
     * Instance of the TextView to show pairing successful.
     */
    private TextView mPairingSuccessfulTxt;

    /**
     * Instance of the TextView to show reinflate to proper pressure.
     */
    private TextView mReinflateProperPressureTxt;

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
     * Instance of bottom left tire image one.
     */
    private ImageView mImageViewTireBlOne;

    /**
     * Instance of bottom right tire image one.
     */
    private ImageView mImageViewTireBrOne;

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
     * Instance of constraint main layout.
     */
    private ConstraintLayout mConstarintAxlesTireView;

    /**
     * Instance of bottom right tire TextView.
     */
    private TextView mTextViewTireBrOne;

    /**
     * Instance of the TextView to show Settings Name.
     */
    private TextView mTextViewHeader;

    /**
     * Variable to store the number of axles.
     */
    private int mNumberOfAxlesValue = VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;

    /**
     * Variable to store the number of tires.
     */
    private int mNumberOfTiresValue = VehicleHmiConstants.DEFAULT_INT_VALUE_TWO;

    /**
     * Variable to store the number of tires.
     */
    private int mSelectedTiresValue;

    /**
     * Variable to store the current pressure unit.
     */
    private int mPressureUnit;

    /**
     * Variable to store the default tire pressure psi value.
     */
    private int mPsiValueFive = VehicleHmiConstants.FIVE_INDEX;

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
        mPressureUnit = VsmServiceInterfaceManager
                .getInstance().getStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE);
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
        mStartButton = mInflatedView.findViewById(R.id.button_start);
        mStartButton.setEnabled(false);
        mStartButton.setVisibility(View.VISIBLE);
        mStartButton.setText(Util.getStringResource(getContext(),
                UiResourceConstant.NEXT));
        if (mStartButton != null) {
            mStartButton.setOnClickListener(this);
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
        TraceLog.log(Log.INFO, "ReplaceSingleFrag:", "Title:" + currentTrailer);
        mTextViewHeader.setText(currentTrailer);

        mConstarintAxlesTireView = mInflatedView.findViewById(R.id.constraint_tire_axle);
        mConstarintAxlesTireView.setVisibility(View.VISIBLE);
        mNumberOfAxlesValue = VsmServiceInterfaceManager
                .getInstance().getStatus(VsmServiceInterfaceConstants.Kind.NUMBER_OF_AXLES);
        mNumberOfTiresValue = VsmServiceInterfaceManager
                .getInstance().getStatus(VsmServiceInterfaceConstants.Kind.NUMBER_OF_TIRES);

        mPairingSuccessfulTxt = mInflatedView.findViewById(R.id.text_view_pairing_successful);
        mPairingSuccessfulTxt.setVisibility(View.VISIBLE);
        mPairingSuccessfulTxt.setText(Util.getStringResource(getContext(),
                UiResourceConstant.TIRE_PRESSURE_UPDATE));
        mReinflateProperPressureTxt = mInflatedView.findViewById(R.id.text_view_reinflate_proper_pressure);
        mReinflateProperPressureTxt.setVisibility(View.INVISIBLE);
        mStartButton = mInflatedView.findViewById(R.id.button_start);
        mImageViewAxleTl = mInflatedView.findViewById(R.id.imageview_tire12_background);
        mImageViewAxleTr = mInflatedView.findViewById(R.id.imageview_tire1112_background);
        mImageViewAxleMl = mInflatedView.findViewById(R.id.imageview_tire34_background);
        mImageViewAxleMr = mInflatedView.findViewById(R.id.imageview_tire910_background);


        mImageViewTireTlOne = mInflatedView.findViewById(R.id.imageview_tire1);
        mImageViewTireTlTwo = mInflatedView.findViewById(R.id.imageview_tire2);
        mImageViewTireMlOne = mInflatedView.findViewById(R.id.imageview_tire3);
        mImageViewTireMlTwo = mInflatedView.findViewById(R.id.imageview_tire4);
        mImageViewTireBlOne = mInflatedView.findViewById(R.id.imageview_tire5);
        mImageViewTireBlTwo = mInflatedView.findViewById(R.id.imageview_tire6);
        mImageViewTireBrOne = mInflatedView.findViewById(R.id.imageview_tire7);
        mImageViewTireBrTwo = mInflatedView.findViewById(R.id.imageview_tire8);
        mImageViewTireMrOne = mInflatedView.findViewById(R.id.imageview_tire9);
        mImageViewTireMrTwo = mInflatedView.findViewById(R.id.imageview_tire10);
        mImageViewTireTrOne = mInflatedView.findViewById(R.id.imageview_tire11);
        mImageViewTireTrTwo = mInflatedView.findViewById(R.id.imageview_tire12);

        mImageViewTireTlOne.setOnClickListener(this);
        mImageViewTireTlTwo.setOnClickListener(this);
        mImageViewTireMlOne.setOnClickListener(this);
        mImageViewTireMlTwo.setOnClickListener(this);
        mImageViewTireBlOne.setOnClickListener(this);
        mImageViewTireBlTwo.setOnClickListener(this);
        mImageViewTireBrOne.setOnClickListener(this);
        mImageViewTireBrTwo.setOnClickListener(this);
        mImageViewTireMrOne.setOnClickListener(this);
        mImageViewTireMrTwo.setOnClickListener(this);
        mImageViewTireTrOne.setOnClickListener(this);
        mImageViewTireTrTwo.setOnClickListener(this);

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

        mTextViewTireTlOne.setOnClickListener(this);
        mTextViewTireTlTwo.setOnClickListener(this);
        mTextViewTireTrOne.setOnClickListener(this);
        mTextViewTireTrTwo.setOnClickListener(this);
        mTextViewTireMlOne.setOnClickListener(this);
        mTextViewTireMlTwo.setOnClickListener(this);
        mTextViewTireMrOne.setOnClickListener(this);
        mTextViewTireMrTwo.setOnClickListener(this);
        mTextViewTireBlTwo.setOnClickListener(this);
        mTextViewTireBrTwo.setOnClickListener(this);
        mTextViewTireBlOne.setOnClickListener(this);
        mTextViewTireBrOne.setOnClickListener(this);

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
            Util.dismissDialog(getFragmentManager());
        } else if (viewId == R.id.button_start) {
            if (VsmServiceInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_INFO_SPEED_VSO) > mSpeedConst) {
                Util.dismissDialog(getFragmentManager());
                mVehicleSettingsDetailPresenter
                        .setTirePressureListOnDriverDistarction(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_TYRE_PRESSURE);
            } else {
                mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                        .REPLACE_SINGLE_TIRE, mSelectedTiresValue);

                mPsiValueFive = Math.round(mUtil
                        .getConvertedTirePressureToPsI(mPsiValueFive, mPressureUnit));


                Bundle bundle = new Bundle();
                bundle.putInt(VehicleHmiConstants.VEHICLE_TIRES_BUNDLE_KEY, mNumberOfTiresValue);
                bundle.putInt(VehicleHmiConstants.VEHICLE_AXLES_BUNDLE_KEY, mNumberOfAxlesValue);
                bundle.putInt(VehicleHmiConstants.VEHICLE_SELECTED_TIRE_KEY, mSelectedTiresValue);
                bundle.putInt(VehicleHmiConstants.VEHICLE_TIRE_PRESSURE_KEY, mPsiValueFive);
                bundle.putInt(VehicleHmiConstants.VEHICLE_SCREEN_BUNDLE_KEY, VsmServiceInterfaceConstants.Kind
                        .REPLACE_SINGLE_TIRE);
                DialogFragment newFragment = new TirePressureSenorPairingFragment();
                newFragment.setArguments(bundle);
                newFragment.show(getFragmentManager(), "TAG");
            }
        } else {
            updateTireView(viewId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update axles and tire details in view.
     */
    private void updateTireView(int viewId) {
        String tireValue = null;
        if (viewId == R.id.imageview_tire1 || viewId == R.id.text_view_tire1) {
            tireValue = mTextViewTireTlOne.getText().toString();
            mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));

            mTextViewTireTlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_ACCENT_HOVER));
            mTextViewTireTlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));


            mImageViewTireTlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
        } else if (viewId == R.id.imageview_tire2 || viewId == R.id.text_view_tire2) {
            tireValue = mTextViewTireTlTwo.getText().toString();
            mImageViewTireTlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));


            mTextViewTireTlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_ACCENT_HOVER));
            mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));


            mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
        } else if (viewId == R.id.imageview_tire3 || viewId == R.id.text_view_tire3) {
            tireValue = mTextViewTireMlOne.getText().toString();
            mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));

            mTextViewTireTlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_ACCENT_HOVER));
            mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));


            mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
        } else if (viewId == R.id.imageview_tire4 || viewId == R.id.text_view_tire4) {
            tireValue = mTextViewTireMlTwo.getText().toString();
            mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));

            mTextViewTireTlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_ACCENT_HOVER));
            mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));


            mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
        } else if (viewId == R.id.imageview_tire5 || viewId == R.id.text_view_tire5) {
            tireValue = mTextViewTireBlOne.getText().toString();
            mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));

            mTextViewTireTlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_ACCENT_HOVER));
            mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));


            mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
        } else if (viewId == R.id.imageview_tire6 || viewId == R.id.text_view_tire6) {
            tireValue = mTextViewTireBlTwo.getText().toString();
            mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));

            mTextViewTireTlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_ACCENT_HOVER));
            mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));


            mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
        } else if (viewId == R.id.imageview_tire7 || viewId == R.id.text_view_tire7) {
            tireValue = mTextViewTireBrOne.getText().toString();
            mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));

            mTextViewTireTlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_ACCENT_HOVER));


            mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
        } else if (viewId == R.id.imageview_tire8 || viewId == R.id.text_view_tire8) {
            tireValue = mTextViewTireBrTwo.getText().toString();
            mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));

            mTextViewTireTlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_ACCENT_HOVER));
            mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));


            mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
        } else if (viewId == R.id.imageview_tire9 || viewId == R.id.text_view_tire9) {
            tireValue = mTextViewTireMrOne.getText().toString();
            mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));

            mTextViewTireTlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_ACCENT_HOVER));
            mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));


            mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
        } else if (viewId == R.id.imageview_tire10 || viewId == R.id.text_view_tire10) {
            tireValue = mTextViewTireMrTwo.getText().toString();
            mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));

            mTextViewTireTlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_ACCENT_HOVER));
            mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));


            mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
        } else if (viewId == R.id.imageview_tire11 || viewId == R.id.text_view_tire11) {
            tireValue = mTextViewTireTrOne.getText().toString();
            mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));

            mTextViewTireTlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_ACCENT_HOVER));
            mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));


            mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
        } else if (viewId == R.id.imageview_tire12 || viewId == R.id.text_view_tire12) {
            tireValue = mTextViewTireTrTwo.getText().toString();
            mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));

            mTextViewTireTlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_ACCENT_HOVER));
            mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));
            mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                    UiResourceConstant.COLOR_WHITE));


            mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
            mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                    UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));
        } else {
            TraceLog.log(VehicleHmiConstants.TAG, "updateTireView unknown id");
        }
        mSelectedTiresValue = Integer.parseInt(tireValue);
        mStartButton.setEnabled(true);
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
        mExternalInputKeyServiceInterfaceManager.setHardKeyBackPress(
                VehicleHmiConstants.SettingsViewId.REPLACE_SIGNGLE);
        // EIK subscription not needed for this screen
        mExternalInputKeyServiceInterfaceManager.unSubscribeExternalKeyPress();
        TraceLog.exitLog();

    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        // Flag set to false to handle EIK subscription when on SCREEN_OFF
        mData.setTrailerSettingOpened(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
        mExternalInputKeyServiceInterfaceManager.unSubScribeBackPress();
        mExternalInputKeyServiceInterfaceManager.setHardKeyBackPress(
                VehicleHmiConstants.SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW);
        mExternalInputKeyServiceInterfaceManager.subscribeExternalKeyPress();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update axles and tire details in view.
     */
    private void updateAxleTireView() {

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
            mStartButton.setEnabled(false);
        }

    }

    @Override
    public void onBackKeyPress() {
        dismiss();
    }
}