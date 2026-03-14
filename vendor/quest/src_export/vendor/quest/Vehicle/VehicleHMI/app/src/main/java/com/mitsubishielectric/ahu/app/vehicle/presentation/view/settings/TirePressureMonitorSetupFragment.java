/**
 * @file TirePressureSenorPairingFragment.java
 * @brief TirePressureMonitorSetupFragment loads view for Setup All Tires Settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Rajan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;

import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Timer;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.List;

/**
 * @brief Implementation for TirePressureSenorPairingFragment class.
   TirePressureSenorPairingFragment fragment contains the tire pressure pairing setup.
 */
public class TirePressureMonitorSetupFragment extends DialogFragment implements ITirePressureSettingsView,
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
     * Instance of the TextView to show tire pressure pairing successful.
     */
    private TextView mTirePairingSuccessfulTxt;

    /**
     * Instance of the TextView to show reinflate to proper pressure.
     */
    private TextView mReinflateProperPressureTxt;

    /**
     * Instance of the finish button.
     */
    private Button mFinishButton;

    /**
     * Instance of the Start button.
     */
    private Button mStartButton;

    /**
     * Instance of the Restart button.
     */
    private Button mRetryButton;

    /**
     * Instance of the TextView to show pairing.
     */
    private TextView mPairingTxt;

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
     * Instance of left left axle image.
     */
    private ImageView mImageViewAxleBl;

    /**
     * Instance of bottom right axle image.
     */
    private ImageView mImageViewAxleBr;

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
     * Instance of middle right tire image two.
     */
    private ImageView mImageViewTireMrTwo;

    /**
     * Instance of bottom left tire image one.
     */
    private ImageView mImageViewTireBlOne;

    /**
     * Instance of bottom left tire image.
     */
    private ImageView mImageViewTireBlTwo;

    /**
     * Instance of bottom right tire image one.
     */
    private ImageView mImageViewTireBrOne;

    /**
     * Instance of bottom right tire image two.
     */
    private ImageView mImageViewTireBrTwo;

    /**
     * Instance of pairing success image view one.
     */
    private ImageView mImageViewSuccessTlOne;

    /**
     * Instance of pairing success image view two.
     */
    private ImageView mImageViewSuccessTlTwo;

    /**
     * Instance of pairing success image view three.
     */
    private ImageView mImageViewSuccessMlOne;

    /**
     * Instance of pairing success image view four.
     */
    private ImageView mImageViewSuccessMlTwo;

    /**
     * Instance of pairing success image view five.
     */
    private ImageView mImageViewSuccessBlOne;

    /**
     * Instance of pairing success image view six.
     */
    private ImageView mImageViewSuccessBlTwo;

    /**
     * Instance of pairing success image view seven.
     */
    private ImageView mImageViewSuccessBrOne;

    /**
     * Instance of pairing success image view eight.
     */
    private ImageView mImageViewSuccessBrTwo;

    /**
     * Instance of pairing success image view nine.
     */
    private ImageView mImageViewSuccessMrOne;

    /**
     * Instance of pairing success image view ten.
     */
    private ImageView mImageViewSuccessMrTwo;

    /**
     * Instance of pairing success image view eleven.
     */
    private ImageView mImageViewSuccessTrOne;

    /**
     * Instance of pairing success image view twelve.
     */
    private ImageView mImageViewSuccessTrTwo;

    /**
     * Instance of TL image View.
     */
    private ImageView mImageViewT;

    /**
     * Instance of ML image View.
     */
    private ImageView mImageViewMl;

    /**
     * Instance of BL image View.
     */
    private ImageView mImageViewBl;

    /**
     * Instance of Middle image View.
     */
    private ImageView mImageViewMiddle;

    /**
     * Instance of BR image View.
     */
    private ImageView mImageViewBr;

    /**
     * Instance of MR image View.
     */
    private ImageView mImageViewMr;

    /**
     * Instance of TR image View.
     */
    private ImageView mImageViewTr;

    /**
     * Instance of Animation AxleTL.
     */
    private AnimationDrawable mAxleTl;

    /**
     * Instance of Animation AxleML.
     */
    private AnimationDrawable mAxleMl;

    /**
     * Instance of Animation AxleBL.
     */
    private AnimationDrawable mAxleBl;

    /**
     * Instance of Animation Axlemiddle.
     */
    private AnimationDrawable mAxleMiddle;

    /**
     * Instance of Animation AxleBR.
     */
    private AnimationDrawable mAxleBr;

    /**
     * Instance of Animation AxleMR.
     */
    private AnimationDrawable mAxleMr;

    /**
     * Instance of Animation axleTR.
     */
    private AnimationDrawable mAxleTr;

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
     * Variable to store the selected tire value.
     */
    private int mSelectedTire;

    /**
     * Variable to store the pairing success text.
     */
    private String mTirePairingSuccess;

    /**
     * Variable to store the selected tire value.
     */
    private boolean mTpmProgramCompleted;

    /**
     * Variable to store tire pressure value
     */
    private String mTirePressureValue = VehicleHmiConstants.CONSTANT_PSI;

    /**
     * Variable to store the current pressure unit string value.
     */
    private String mPressureUnitTxt = VehicleHmiConstants.UNIT_PSI;

    /**
     * Variable to hold status of stop tpm send
     */
    private boolean mIsNotStopTpmSignalSend;

    /**
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();

    /**
     * Instance for Data class
     */
    private Data mData = Data.getInstance();

    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(this);

    /**
     * Member variable to hold the instance of timer
     */
    private Timer mMiddleArrowTimer = new Timer(VehicleHmiConstants.THREE_SEC) {
        @Override
        public void onTimerStopped() {
            TraceLog.entryLog();
            mAxleMiddle.stop();
            mImageViewMiddle.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_PAIRING_RIGHT));
            mImageViewBr.setVisibility(View.VISIBLE);
            mAxleBr.start();
            TraceLog.exitLog();
        }
    };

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
        initView();
        TraceLog.exitLog();
        return mInflatedView;
    }


    /**
     * @brief - Initialize Views
     */
    private void initView() {
        TraceLog.entryLog();
        animationview();
        mImageViewBack = mInflatedView.findViewById(R.id.image_back_button);
        if (mImageViewBack != null) {
            mImageViewBack.setOnClickListener(this);
        }
        mIsNotStopTpmSignalSend = false;
        mConstarintAxlesTireView = mInflatedView.findViewById(R.id.constraint_tire_axle);
        mConstarintAxlesTireView.setVisibility(View.VISIBLE);
        mFinishButton = mInflatedView.findViewById(R.id.button_finish);
        mRetryButton = mInflatedView.findViewById(R.id.button_retry);
        mStartButton = mInflatedView.findViewById(R.id.button_start);
        mStartButton.setVisibility(View.GONE);
        mStartButton.setText(Util.getStringResource(getContext(),
                UiResourceConstant.FINISH));
        mRetryButton.setText(Util.getStringResource(getContext(),
                UiResourceConstant.TIRE_PRESSURE_RETRY));
        mTirePairingSuccess = Util.getStringResource(getContext(),
                UiResourceConstant.TIRE_PRESSURE_SINGLE_PAIRING_COMPLETE);
        mRetryButton.setVisibility(View.INVISIBLE);
        mFinishButton.setVisibility(View.INVISIBLE);
        if (mStartButton != null) {
            mStartButton.setOnClickListener(this);
        }
        if (mFinishButton != null) {
            mFinishButton.setOnClickListener(this);
        }
        if (mRetryButton != null) {
            mRetryButton.setOnClickListener(this);
        }
        mPairingTxt = mInflatedView.findViewById(R.id.text_view_pairing);
        mPairingTxt.setVisibility(View.VISIBLE);
        Bundle bundleArgs = getArguments();
        if (null != bundleArgs) {
            mNumberOfAxlesValue = bundleArgs.getInt(VehicleHmiConstants.VEHICLE_AXLES_BUNDLE_KEY);
            mNumberOfTiresValue = bundleArgs.getInt(VehicleHmiConstants.VEHICLE_TIRES_BUNDLE_KEY);
            mScreenIdentification = bundleArgs.getInt(VehicleHmiConstants.VEHICLE_SCREEN_BUNDLE_KEY);
            mSelectedTire = bundleArgs.getInt(VehicleHmiConstants.VEHICLE_SELECTED_TIRE_KEY);
            mTirePressureValue = bundleArgs.getString(VehicleHmiConstants.VEHICLE_TIRE_PRESSURE_KEY);
            mPressureUnitTxt = bundleArgs.getString(VehicleHmiConstants.CURRENT_UNIT);
            String replacePsiValue = mPairingTxt.getText().toString();
            if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE) {
                mPairingTxt.setText((Util.getStringResource(getContext(),
                        UiResourceConstant.TIRE_PRESSURE_REPLACE))
                        .replace("%1$s", (mTirePressureValue + " " + mPressureUnitTxt)));
            } else if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                mPairingTxt.setText((Util.getStringResource(getContext(),
                        UiResourceConstant.TIRE_PRESSURE_REPLACE))
                        .replace("%1$s", (mTirePressureValue + " " + mPressureUnitTxt)));
                if ((mNumberOfAxlesValue == VehicleHmiConstants.AXLE_ONE
                        && mNumberOfTiresValue == VehicleHmiConstants.TIRE_TWO)
                        || (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_ONE
                        && mNumberOfTiresValue == VehicleHmiConstants.TIRE_FOUR)) {
                    mImageViewBl.setVisibility(View.VISIBLE);
                    mAxleBl.start();
                } else if ((mNumberOfAxlesValue == VehicleHmiConstants.AXLE_TWO
                        && mNumberOfTiresValue == VehicleHmiConstants.TIRE_FOUR)
                        || (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_TWO
                        && mNumberOfTiresValue == VehicleHmiConstants.TIRE_EIGHT)) {
                    mImageViewMl.setVisibility(View.VISIBLE);
                    mAxleMl.start();
                } else if ((mNumberOfAxlesValue == VehicleHmiConstants.AXLE_THREE
                        && mNumberOfTiresValue == VehicleHmiConstants.TIRE_SIX)
                        || (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_THREE
                        && mNumberOfTiresValue == VehicleHmiConstants.TIRE_TWELVE)) {
                    mImageViewT.setVisibility(View.VISIBLE);
                    mAxleTl.start();
                } else {
                    TraceLog.log("SET_UP_ALL_TIRES", "INVALID_COMBINATION");
                }
            } else {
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
        TraceLog.log(Log.INFO, "TirePressureMonitorFrag:", "Title:" + currentTrailer);
        mTextViewHeader.setText(currentTrailer);
        mPairingSuccessfulTxt = mInflatedView.findViewById(R.id.text_view_pairing_successful);
        mTirePairingSuccessfulTxt = mInflatedView.findViewById(R.id.text_view_tire_number_update);
        mReinflateProperPressureTxt = mInflatedView.findViewById(R.id.text_view_reinflate_proper_pressure);

        mImageViewAxleTl = mInflatedView.findViewById(R.id.imageview_tire12_background);
        mImageViewAxleMl = mInflatedView.findViewById(R.id.imageview_tire34_background);
        mImageViewAxleBl = mInflatedView.findViewById(R.id.imageview_tire56_background);
        mImageViewAxleBr = mInflatedView.findViewById(R.id.imageview_tire78_background);
        mImageViewAxleMr = mInflatedView.findViewById(R.id.imageview_tire910_background);
        mImageViewAxleTr = mInflatedView.findViewById(R.id.imageview_tire1112_background);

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

        mImageViewSuccessTlOne = mInflatedView.findViewById(R.id.pairing_success_tire1);
        mImageViewSuccessTlTwo = mInflatedView.findViewById(R.id.pairing_success_tire2);
        mImageViewSuccessMlOne = mInflatedView.findViewById(R.id.pairing_success_tire3);
        mImageViewSuccessMlTwo = mInflatedView.findViewById(R.id.pairing_success_tire4);
        mImageViewSuccessBlOne = mInflatedView.findViewById(R.id.pairing_success_tire5);
        mImageViewSuccessBlTwo = mInflatedView.findViewById(R.id.pairing_success_tire6);
        mImageViewSuccessBrOne = mInflatedView.findViewById(R.id.pairing_success_tire7);
        mImageViewSuccessBrTwo = mInflatedView.findViewById(R.id.pairing_success_tire8);
        mImageViewSuccessMrOne = mInflatedView.findViewById(R.id.pairing_success_tire9);
        mImageViewSuccessMrTwo = mInflatedView.findViewById(R.id.pairing_success_tire10);
        mImageViewSuccessTrOne = mInflatedView.findViewById(R.id.pairing_success_tire11);
        mImageViewSuccessTrTwo = mInflatedView.findViewById(R.id.pairing_success_tire12);

        mTextViewTireTlOne = mInflatedView.findViewById(R.id.text_view_tire1);
        mTextViewTireTlTwo = mInflatedView.findViewById(R.id.text_view_tire2);
        mTextViewTireMlOne = mInflatedView.findViewById(R.id.text_view_tire3);
        mTextViewTireMlTwo = mInflatedView.findViewById(R.id.text_view_tire4);
        mTextViewTireBlOne = mInflatedView.findViewById(R.id.text_view_tire5);
        mTextViewTireBlTwo = mInflatedView.findViewById(R.id.text_view_tire6);
        mTextViewTireBrOne = mInflatedView.findViewById(R.id.text_view_tire7);
        mTextViewTireBrTwo = mInflatedView.findViewById(R.id.text_view_tire8);
        mTextViewTireMrOne = mInflatedView.findViewById(R.id.text_view_tire9);
        mTextViewTireMrTwo = mInflatedView.findViewById(R.id.text_view_tire10);
        mTextViewTireTrOne = mInflatedView.findViewById(R.id.text_view_tire11);
        mTextViewTireTrTwo = mInflatedView.findViewById(R.id.text_view_tire12);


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
     * @brief - Initialize AnimationViews
     */
    private void animationview() {
        TraceLog.entryLog();
        mImageViewT = mInflatedView.findViewById(R.id.trailer_pairing_image);
        mImageViewMl = mInflatedView.findViewById(R.id.trailer_pairing_image_2);
        mImageViewBl = mInflatedView.findViewById(R.id.trailer_pairing_image_3);
        mImageViewMiddle = mInflatedView.findViewById(R.id.trailer_pairing_image_4);
        mImageViewBr = mInflatedView.findViewById(R.id.trailer_pairing_image_5);
        mImageViewMr = mInflatedView.findViewById(R.id.trailer_pairing_image_6);
        mImageViewTr = mInflatedView.findViewById(R.id.trailer_pairing_image_7);
        animationImageviews();
        TraceLog.exitLog();
    }

    /**
     * @brief - Initialize AnimationImageViews
     */
    private void animationImageviews() {
        TraceLog.entryLog();
        mImageViewT.setBackgroundResource(R.drawable.progress_down_animation);
        mImageViewMl.setBackgroundResource(R.drawable.progress_down_animation);
        mImageViewBl.setBackgroundResource(R.drawable.progress_down_animation);
        mImageViewMiddle.setBackgroundResource(R.drawable.progress_right_animation);
        mImageViewBr.setBackgroundResource(R.drawable.progress_up_animation);
        mImageViewMr.setBackgroundResource(R.drawable.progress_up_animation);
        mImageViewTr.setBackgroundResource(R.drawable.progress_up_animation);
        mAxleTl = (AnimationDrawable) mImageViewT.getBackground();
        mAxleMl = (AnimationDrawable) mImageViewMl.getBackground();
        mAxleBl = (AnimationDrawable) mImageViewBl.getBackground();
        mAxleMiddle = (AnimationDrawable) mImageViewMiddle.getBackground();
        mAxleBr = (AnimationDrawable) mImageViewBr.getBackground();
        mAxleMr = (AnimationDrawable) mImageViewMr.getBackground();
        mAxleTr = (AnimationDrawable) mImageViewTr.getBackground();
        TraceLog.exitLog();
    }

    /**
     * @brief - Method to Set ImageViews null
     */
    private void animationImageviewnull() {
        TraceLog.entryLog();
        mImageViewT.setBackground(null);
        mImageViewT.setImageDrawable(null);
        mImageViewMl.setBackground(null);
        mImageViewMl.setImageDrawable(null);
        mImageViewBl.setBackground(null);
        mImageViewBl.setImageDrawable(null);
        mImageViewMiddle.setBackground(null);
        mImageViewMiddle.setImageDrawable(null);
        mImageViewBr.setBackground(null);
        mImageViewBr.setImageDrawable(null);
        mImageViewMr.setBackground(null);
        mImageViewMr.setImageDrawable(null);
        mImageViewTr.setBackground(null);
        mImageViewTr.setImageDrawable(null);
        TraceLog.exitLog();
    }

    /**
     * @param manager object of fragment manager
     * @brief Dismiss all DialogFragments added to given FragmentManager and child fragments
     */
    public void dismissAllDialogs(FragmentManager manager) {
        List<Fragment> fragments = manager.getFragments();
        if (fragments == null) {
            return;
        }
        for (Fragment fragment : fragments) {
            if (fragment instanceof DialogFragment) {
                DialogFragment dialogFragment = (DialogFragment) fragment;
                dialogFragment.dismissAllowingStateLoss();
            }
            FragmentManager childFragmentManager = fragment.getChildFragmentManager();
            if (childFragmentManager != null) {
                dismissAllDialogs(childFragmentManager);
            }
        }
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
            if (mTpmProgramCompleted) {
                Util.dismissDialog(getFragmentManager());
            } else {
                mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                        .STOP_TPM_PROGRAMMING, VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                Util.dismissDialog(getFragmentManager());
            }
        } else if (viewId == R.id.button_finish) {
            Util.dismissDialog(getFragmentManager());
        } else if (viewId == R.id.button_retry) {
            if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE) {
                DialogFragment newFragment = new ReplaceSingleFragment();
                newFragment.show(getFragmentManager(), "ReplaceSingleFragment");
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        dismiss();
                    }
                }, 500);
            } else {
                retryPairingProcess();
                animationImageviewnull();
                animationImageviews();
                if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                    mIsNotStopTpmSignalSend = false;
                    mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                            .START_TPM_PROGRAMMING, VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                    if ((mNumberOfAxlesValue == VehicleHmiConstants.AXLE_ONE
                            && mNumberOfTiresValue == VehicleHmiConstants.TIRE_TWO)
                            || (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_ONE
                            && mNumberOfTiresValue == VehicleHmiConstants.TIRE_FOUR)) {
                        mImageViewBl.setVisibility(View.VISIBLE);
                        mAxleBl.start();
                    } else if ((mNumberOfAxlesValue == VehicleHmiConstants.AXLE_TWO
                            && mNumberOfTiresValue == VehicleHmiConstants.TIRE_FOUR)
                            || (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_TWO
                            && mNumberOfTiresValue == VehicleHmiConstants.TIRE_EIGHT)) {
                        mImageViewMl.setVisibility(View.VISIBLE);
                        mAxleMl.start();
                    } else if ((mNumberOfAxlesValue == VehicleHmiConstants.AXLE_THREE
                            && mNumberOfTiresValue == VehicleHmiConstants.TIRE_SIX)
                            || (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_THREE
                            && mNumberOfTiresValue == VehicleHmiConstants.TIRE_TWELVE)) {
                        mImageViewT.setVisibility(View.VISIBLE);
                        mAxleTl.start();
                    } else {
                        TraceLog.log("SET_UP_ALL_TIRES", "INVALID_COMBINATION");
                    }
                }
                mRetryButton.setVisibility(View.INVISIBLE);
                mFinishButton.setVisibility(View.INVISIBLE);
                mStartButton.setVisibility(View.GONE);
                mReinflateProperPressureTxt.setVisibility(View.GONE);
                mPairingSuccessfulTxt.setVisibility(View.GONE);
                mTirePairingSuccessfulTxt.setVisibility(View.GONE);
            }
        } else if (viewId == R.id.button_start) {
            if (mTpmProgramCompleted) {
                Util.dismissDialog(getFragmentManager());
            } else {
                mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                        .STOP_TPM_PROGRAMMING, VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                Util.dismissDialog(getFragmentManager());
            }
        } else {
            TraceLog.log(VehicleHmiConstants.TAG, "unknown viewId");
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
        mExternalInputKeyServiceInterfaceManager.subscribeBackKeyPress();
        mExternalInputKeyServiceInterfaceManager.setHardKeyBackPress(
                VehicleHmiConstants.SettingsViewId.TIRE_PRESSURE_MONITOR);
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
     * @brief Method for TPM pairing retry process.
     */
    private void retryPairingProcess() {
        mPairingTxt.setVisibility(View.VISIBLE);
        mImageViewSuccessTlOne.setVisibility(View.GONE);
        mImageViewSuccessTlTwo.setVisibility(View.GONE);
        mImageViewSuccessMlOne.setVisibility(View.GONE);
        mImageViewSuccessMlTwo.setVisibility(View.GONE);
        mImageViewSuccessBlOne.setVisibility(View.GONE);
        mImageViewSuccessBlTwo.setVisibility(View.GONE);
        mImageViewSuccessBrOne.setVisibility(View.GONE);
        mImageViewSuccessBrTwo.setVisibility(View.GONE);
        mImageViewSuccessMrOne.setVisibility(View.GONE);
        mImageViewSuccessMrTwo.setVisibility(View.GONE);
        mImageViewSuccessTrOne.setVisibility(View.GONE);
        mImageViewSuccessTrTwo.setVisibility(View.GONE);


        mTextViewTireTlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                UiResourceConstant.COLOR_WHITE));
        mTextViewTireTlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                UiResourceConstant.COLOR_WHITE));
        mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                UiResourceConstant.COLOR_WHITE));
        mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                UiResourceConstant.COLOR_WHITE));
        mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                UiResourceConstant.COLOR_WHITE));
        mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                UiResourceConstant.COLOR_WHITE));
        mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                UiResourceConstant.COLOR_WHITE));
        mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                UiResourceConstant.COLOR_WHITE));
        mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                UiResourceConstant.COLOR_WHITE));
        mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                UiResourceConstant.COLOR_WHITE));
        mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                UiResourceConstant.COLOR_WHITE));
        mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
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
        mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_TIRE_DEFAULT));

        mImageViewAxleTl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_BG_LEFT));
        mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_BG_LEFT));
        mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_BG_LEFT));
        mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_BG_RIGHT));
        mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_BG_RIGHT));
        mImageViewAxleTr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_BG_RIGHT));


        updateAxleTireView();
    }

    /**
     * @brief Method for TPM pairing completed process.
     */
    private void tpmProgramCompleted() {
        mFinishButton.setEnabled(false);
        mRetryButton.setVisibility(View.INVISIBLE);
        mFinishButton.setVisibility(View.INVISIBLE);
        mStartButton.setVisibility(View.VISIBLE);
        mReinflateProperPressureTxt.setVisibility(View.VISIBLE);
        mPairingSuccessfulTxt.setVisibility(View.GONE);
        mTirePairingSuccessfulTxt.setVisibility(View.VISIBLE);
        mReinflateProperPressureTxt.setText(Util.getStringResource(getContext(),
                UiResourceConstant.REINFLATE_TRAILER));
        String replacePsiValue = mPairingTxt.getText().toString();
        if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
            mPairingTxt.setText((Util.getStringResource(getContext(),
                    UiResourceConstant.TIRE_PRESSURE_REPLACE))
                    .replace("%1$s", (mTirePressureValue + " " + mPressureUnitTxt)));
            mTirePairingSuccessfulTxt.setText(Util.getStringResource(getContext(),
                    UiResourceConstant.TIRE_PRESSURE_MONITOR_SETUP));
        } else {
            mIsNotStopTpmSignalSend = true;
            TraceLog.log(Log.WARN, "TirePressureMonitor", mTirePressureValue + " " + mPressureUnitTxt);
            mTirePairingSuccessfulTxt.setText(Util.getStringResource(getContext(),
                    UiResourceConstant.TIRE_PRESSURE_MONITOR_SETUP_REPLACE));
            mPairingTxt.setText(replacePsiValue.replace("%1$s", (mTirePressureValue + " " + mPressureUnitTxt)));
        }
    }

    /**
     * @param id    : Property id.
     * @param value : Updated value.
     * @brief Method to update tire pressure settings.
     */
    @Override
    public void notifyTirePressurePairingUpdate(int id, int value) {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_PRESSURE_MONITOR_SET_UP_ID_VALUE, new Integer[]{id, value});
        if (id == VsmServiceInterfaceConstants.Kind.TPM_PROGRAM_COMPLETE && value == 1) {
            mPairingTxt.setVisibility(View.GONE);
            mTpmProgramCompleted = true;
            mIsNotStopTpmSignalSend = true;
            mImageViewT.setVisibility(View.INVISIBLE);
            mImageViewMl.setVisibility(View.INVISIBLE);
            mImageViewBl.setVisibility(View.INVISIBLE);
            mImageViewMiddle.setVisibility(View.INVISIBLE);

            mImageViewBr.setVisibility(View.INVISIBLE);
            mImageViewMr.setVisibility(View.INVISIBLE);
            mImageViewTr.setVisibility(View.INVISIBLE);
            //$TPM_Programming_Complete$ = TRUE (0x1) message from the TTPM module
            //HU shall reset the $Start_TPM_Programming$ CAN message back to the default value of FALSE (0x0)
            mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                    .START_TPM_PROGRAMMING, VehicleHmiConstants.DEFAULT_INT_VALUE);

            tpmProgramCompleted();
        } else if (id == VsmServiceInterfaceConstants.Kind.TPM_PROGRAM_NOT_COMPLETE && value == 1) {
            mPairingTxt.setVisibility(View.GONE);
            mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                    .STOP_TPM_PROGRAMMING, VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
            /*//#VC16-7-43#
            mVehicleSettingsDetailPresenter.updateTirePressure(
                    VsmServiceInterfaceConstants.Kind.START_TPM_PROGRAMMING, VehicleHmiConstants.DEFAULT_INT_VALUE);*/
            mVehicleSettingsDetailPresenter.updateTirePressure(
                    VsmServiceInterfaceConstants.Kind.PROGRAM_SINGLE_TPM_RESET, VehicleHmiConstants.DEFAULT_INT_VALUE);
            mTpmProgramCompleted = false;
            mIsNotStopTpmSignalSend = true;
            mReinflateProperPressureTxt.setVisibility(View.VISIBLE);
            mPairingSuccessfulTxt.setVisibility(View.INVISIBLE);
            mTirePairingSuccessfulTxt.setVisibility(View.VISIBLE);
            mImageViewT.setVisibility(View.INVISIBLE);
            mImageViewMl.setVisibility(View.INVISIBLE);
            mImageViewBl.setVisibility(View.INVISIBLE);
            mImageViewMiddle.setVisibility(View.INVISIBLE);
            mImageViewBr.setVisibility(View.INVISIBLE);
            mImageViewMr.setVisibility(View.INVISIBLE);
            mImageViewTr.setVisibility(View.INVISIBLE);
            mReinflateProperPressureTxt.setText(Util.getStringResource(getContext(),
                    UiResourceConstant.TIRE_PRESSURE_RETRY_START));
            mTirePairingSuccessfulTxt.setText(Util.getStringResource(getContext(),
                    UiResourceConstant.TIRE_PRESSURE_UNSUCCESS));
            mRetryButton.setVisibility(View.VISIBLE);
            mFinishButton.setEnabled(true);
            mFinishButton.setVisibility(View.VISIBLE);
            mStartButton.setVisibility(View.INVISIBLE);
        } else if (id == VsmServiceInterfaceConstants.Kind.PROGRAM_SINGLE_TPM && value >= 1) {
            mPairingTxt.setVisibility(View.GONE);
            mPairingSuccessfulTxt.setVisibility(View.VISIBLE);
            mTirePairingSuccessfulTxt.setVisibility(View.GONE);
            if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_ONE
                    && mNumberOfTiresValue == VehicleHmiConstants.TIRE_TWO) {
                if (value == VehicleHmiConstants.TIRE_ONE) {
                    mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    mImageViewSuccessBlOne.setVisibility(View.VISIBLE);
                    mTextViewTireBlOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleBl.isRunning()) {
                            mAxleBl.stop();
                            mImageViewBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_DOWN));
                            mImageViewMiddle.setVisibility(View.VISIBLE);
                            mAxleMiddle.start();
                            mMiddleArrowTimer.start();
                        }
                        mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                        mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("1");
                } else if (value == VehicleHmiConstants.TIRE_TWO) {
                    updateAxleOneTireTwoBackground();
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleBr.isRunning()) {
                            mAxleBr.stop();
                            mImageViewBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_UP));
                        }
                    }
                    updatePairingText("2");
                } else {
                    TraceLog.log(Log.INFO, "TPM :", "value : " + value);
                }
            } else if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_ONE
                    && mNumberOfTiresValue == VehicleHmiConstants.TIRE_FOUR) {
                if (value == VehicleHmiConstants.TIRE_ONE) {
                    mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewSuccessBlOne.setVisibility(View.VISIBLE);
                    mTextViewTireBlOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                        mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    } else {
                        mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    }
                    updatePairingText("1");
                } else if (value == VehicleHmiConstants.TIRE_TWO) {
                    mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    mImageViewSuccessBlTwo.setVisibility(View.VISIBLE);
                    mTextViewTireBlTwo.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleBl.isRunning()) {
                            mAxleBl.stop();
                            mImageViewBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_DOWN));
                            mImageViewMiddle.setVisibility(View.VISIBLE);
                            mAxleMiddle.start();
                            mMiddleArrowTimer.start();
                        }
                        mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                        mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("2");
                } else if (value == VehicleHmiConstants.TIRE_THREE) {
                    mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewSuccessBrOne.setVisibility(View.VISIBLE);
                    mTextViewTireBrOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    } else {
                        mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
                    }
                    updatePairingText("3");
                } else if (value == VehicleHmiConstants.TIRE_FOUR) {
                    updateAxleOneTireFourBackground();
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleBr.isRunning()) {
                            mAxleBr.stop();
                            mImageViewBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_UP));
                        }
                    }
                    updatePairingText("4");
                } else {
                    TraceLog.log(Log.INFO, "TPM :", "value : " + value);
                }
            } else if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_TWO
                    && mNumberOfTiresValue == VehicleHmiConstants.TIRE_FOUR) {
                if (value == VehicleHmiConstants.TIRE_ONE) {
                    mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    mImageViewSuccessMlOne.setVisibility(View.VISIBLE);
                    mTextViewTireMlOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleMl.isRunning()) {
                            mAxleMl.stop();
                            mImageViewMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_DOWN));
                            mImageViewBl.setVisibility(View.VISIBLE);
                            mAxleBl.start();
                        }
                        mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                        mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("1");
                } else if (value == VehicleHmiConstants.TIRE_TWO) {
                    mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    mImageViewSuccessBlOne.setVisibility(View.VISIBLE);
                    mTextViewTireBlOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleBl.isRunning()) {
                            mAxleBl.stop();
                            mImageViewBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_DOWN));
                            mImageViewMiddle.setVisibility(View.VISIBLE);
                            mAxleMiddle.start();
                            mMiddleArrowTimer.start();
                        }
                        mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                        mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("2");
                } else if (value == VehicleHmiConstants.TIRE_THREE) {
                    mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
                    mImageViewSuccessBrOne.setVisibility(View.VISIBLE);
                    mTextViewTireBrOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleBr.isRunning()) {
                            mAxleBr.stop();
                            mImageViewBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_UP));
                            mImageViewMr.setVisibility(View.VISIBLE);
                            mAxleMr.start();
                        }
                        mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                        mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("3");
                } else if (value == VehicleHmiConstants.TIRE_FOUR) {
                    updateAxleTwoTireFourBackground();
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleMr.isRunning()) {
                            mAxleMr.stop();
                            mImageViewMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_UP));
                        }
                    }
                    updatePairingText("4");
                } else {
                    TraceLog.log(Log.INFO, "TPM :", "value : " + value);
                }
            } else if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_TWO
                    && mNumberOfTiresValue == VehicleHmiConstants.TIRE_EIGHT) {
                if (value == VehicleHmiConstants.TIRE_ONE) {
                    mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewSuccessMlOne.setVisibility(View.VISIBLE);
                    mTextViewTireMlOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                        mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    } else {
                        mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    }
                    updatePairingText("1");
                } else if (value == VehicleHmiConstants.TIRE_TWO) {
                    mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    mImageViewSuccessMlTwo.setVisibility(View.VISIBLE);
                    mTextViewTireMlTwo.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleMl.isRunning()) {
                            mAxleMl.stop();
                            mImageViewMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_DOWN));
                            mImageViewBl.setVisibility(View.VISIBLE);
                            mAxleBl.start();
                        }
                        mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                        mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("2");
                } else if (value == VehicleHmiConstants.TIRE_THREE) {
                    mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewSuccessBlOne.setVisibility(View.VISIBLE);
                    mTextViewTireBlOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    } else {
                        mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    }
                    updatePairingText("3");
                } else if (value == VehicleHmiConstants.TIRE_FOUR) {
                    mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    mImageViewSuccessBlTwo.setVisibility(View.VISIBLE);
                    mTextViewTireBlTwo.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleBl.isRunning()) {
                            mAxleBl.stop();
                            mImageViewBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_DOWN));
                            mImageViewMiddle.setVisibility(View.VISIBLE);
                            mAxleMiddle.start();
                            mMiddleArrowTimer.start();
                        }
                        mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                        mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("4");
                } else if (value == VehicleHmiConstants.TIRE_FIVE) {
                    mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewSuccessBrOne.setVisibility(View.VISIBLE);
                    mTextViewTireBrOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    } else {
                        mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
                    }
                    updatePairingText("5");
                } else if (value == VehicleHmiConstants.TIRE_SIX) {
                    mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
                    mImageViewSuccessBrTwo.setVisibility(View.VISIBLE);
                    mTextViewTireBrTwo.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleBr.isRunning()) {
                            mAxleBr.stop();
                            mImageViewBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_UP));
                            mImageViewMr.setVisibility(View.VISIBLE);
                            mAxleMr.start();
                        }
                        mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                        mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("6");
                } else if (value == VehicleHmiConstants.TIRE_SEVEN) {
                    mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewSuccessMrOne.setVisibility(View.VISIBLE);
                    mTextViewTireMrOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    } else {
                        mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
                    }
                    updatePairingText("7");
                } else if (value == VehicleHmiConstants.TIRE_EIGHT) {
                    updateAxleTwoTireEightBackground();
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleMr.isRunning()) {
                            mAxleMr.stop();
                            mImageViewMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_UP));
                        }
                    }
                    updatePairingText("8");
                } else {
                    TraceLog.log(Log.INFO, "TPM :", "value : " + value);
                }
            } else if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_THREE
                    && mNumberOfTiresValue == VehicleHmiConstants.TIRE_SIX) {
                if (value == VehicleHmiConstants.TIRE_ONE) {
                    mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleTl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    mImageViewSuccessTlOne.setVisibility(View.VISIBLE);
                    mTextViewTireTlOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleTl.isRunning()) {
                            mAxleTl.stop();
                            mImageViewT.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_DOWN));
                            mImageViewMl.setVisibility(View.VISIBLE);
                            mAxleMl.start();
                        }
                        mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                        mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("1");
                } else if (value == VehicleHmiConstants.TIRE_TWO) {
                    mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    mImageViewSuccessMlOne.setVisibility(View.VISIBLE);
                    mTextViewTireMlOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleMl.isRunning()) {
                            mAxleMl.stop();
                            mImageViewMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_DOWN));
                            mImageViewBl.setVisibility(View.VISIBLE);
                            mAxleBl.start();
                        }
                        mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                        mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("2");
                } else if (value == VehicleHmiConstants.TIRE_THREE) {
                    mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    mImageViewSuccessBlOne.setVisibility(View.VISIBLE);
                    mTextViewTireBlOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleBl.isRunning()) {
                            mAxleBl.stop();
                            mImageViewBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_DOWN));
                            mImageViewMiddle.setVisibility(View.VISIBLE);
                            mAxleMiddle.start();
                            mMiddleArrowTimer.start();
                        }
                        mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                        mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("3");
                } else if (value == VehicleHmiConstants.TIRE_FOUR) {
                    mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
                    mImageViewSuccessBrOne.setVisibility(View.VISIBLE);
                    mTextViewTireBrOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleBr.isRunning()) {
                            mAxleBr.stop();
                            mImageViewBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_UP));
                            mImageViewMr.setVisibility(View.VISIBLE);
                            mAxleMr.start();
                        }
                        mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                        mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("4");
                } else if (value == VehicleHmiConstants.TIRE_FIVE) {
                    mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
                    mImageViewSuccessMrOne.setVisibility(View.VISIBLE);
                    mTextViewTireMrOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleMr.isRunning()) {
                            mAxleMr.stop();
                            mImageViewMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_UP));
                            mImageViewTr.setVisibility(View.VISIBLE);
                            mAxleTr.start();
                        }
                        mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleTr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                        mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("5");
                } else if (value == VehicleHmiConstants.TIRE_SIX) {
                    updateAxleThreeTireSixBackground();
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleTr.isRunning()) {
                            mAxleTr.stop();
                            mImageViewTr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_UP));
                        }
                    }
                    updatePairingText("6");
                } else {
                    TraceLog.log(Log.INFO, "TPM :", "value : " + value);
                }
            } else if (mNumberOfAxlesValue == VehicleHmiConstants.AXLE_THREE
                    && mNumberOfTiresValue == VehicleHmiConstants.TIRE_TWELVE) {
                if (value == VehicleHmiConstants.TIRE_ONE) {
                    mImageViewTireTlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewSuccessTlOne.setVisibility(View.VISIBLE);
                    mTextViewTireTlOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        mImageViewTireTlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleTl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                        mTextViewTireTlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("1");
                } else if (value == VehicleHmiConstants.TIRE_TWO) {
                    mImageViewTireTlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleTl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    mImageViewSuccessTlTwo.setVisibility(View.VISIBLE);
                    mTextViewTireTlTwo.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleTl.isRunning()) {
                            mAxleTl.stop();
                            mImageViewT.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_DOWN));
                            mImageViewMl.setVisibility(View.VISIBLE);
                            mAxleMl.start();
                        }
                        mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                        mTextViewTireMlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("2");
                } else if (value == VehicleHmiConstants.TIRE_THREE) {
                    mImageViewTireMlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewSuccessMlOne.setVisibility(View.VISIBLE);
                    mTextViewTireMlOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mTextViewTireMlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    } else {
                        mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    }
                    updatePairingText("3");
                } else if (value == VehicleHmiConstants.TIRE_FOUR) {
                    mImageViewTireMlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    mImageViewSuccessMlTwo.setVisibility(View.VISIBLE);
                    mTextViewTireMlTwo.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleMl.isRunning()) {
                            mAxleMl.stop();
                            mImageViewMl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_DOWN));
                            mImageViewBl.setVisibility(View.VISIBLE);
                            mAxleBl.start();
                        }
                        mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                        mTextViewTireBlOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("4");
                } else if (value == VehicleHmiConstants.TIRE_FIVE) {
                    mImageViewTireBlOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewSuccessBlOne.setVisibility(View.VISIBLE);
                    mTextViewTireBlOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mTextViewTireBlTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    } else {
                        mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    }
                    updatePairingText("5");
                } else if (value == VehicleHmiConstants.TIRE_SIX) {
                    mImageViewTireBlTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS));
                    mImageViewSuccessBlTwo.setVisibility(View.VISIBLE);
                    mTextViewTireBlTwo.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleBl.isRunning()) {
                            mAxleBl.stop();
                            mImageViewBl.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_DOWN));
                            mImageViewMiddle.setVisibility(View.VISIBLE);
                            mAxleMiddle.start();
                            mMiddleArrowTimer.start();
                        }
                        mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                        mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("6");
                } else if (value == VehicleHmiConstants.TIRE_SEVEN) {
                    mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewSuccessBrOne.setVisibility(View.VISIBLE);
                    mTextViewTireBrOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    } else {
                        mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
                    }
                    updatePairingText("7");
                } else if (value == VehicleHmiConstants.TIRE_EIGHT) {
                    mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
                    mImageViewSuccessBrTwo.setVisibility(View.VISIBLE);
                    mTextViewTireBrTwo.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleBr.isRunning()) {
                            mAxleBr.stop();
                            mImageViewBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_UP));
                            mImageViewMr.setVisibility(View.VISIBLE);
                            mAxleMr.start();
                        }
                        mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                        mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("8");
                } else if (value == VehicleHmiConstants.TIRE_NINE) {
                    mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewSuccessMrOne.setVisibility(View.VISIBLE);
                    mTextViewTireMrOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    } else {
                        mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
                    }
                    updatePairingText("9");
                } else if (value == VehicleHmiConstants.TIRE_TEN) {
                    mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
                    mImageViewSuccessMrTwo.setVisibility(View.VISIBLE);
                    mTextViewTireMrTwo.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleMr.isRunning()) {
                            mAxleMr.stop();
                            mImageViewMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_UP));
                            mImageViewTr.setVisibility(View.VISIBLE);
                            mAxleTr.start();
                        }
                        mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mImageViewAxleTr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT_RIGHT));
                        mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    }
                    updatePairingText("10");
                } else if (value == VehicleHmiConstants.TIRE_ELEVEN) {
                    mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                            UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
                    mImageViewSuccessTrOne.setVisibility(View.VISIBLE);
                    mTextViewTireTrOne.setVisibility(View.GONE);
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                        mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                                UiResourceConstant.COLOR_ACCENT_HOVER));
                    } else {
                        mImageViewAxleTr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
                    }
                    updatePairingText("11");
                } else if (value == VehicleHmiConstants.TIRE_TWELVE) {
                    updateAxleThreeTireTwelveBackground();
                    if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
                        if (mAxleTr.isRunning()) {
                            mAxleTr.stop();
                            mImageViewTr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                                    UiResourceConstant.VF_TRAILER_PAIRING_UP));
                        }
                    }
                    updatePairingText("12");
                } else {
                    TraceLog.log("SET_UP_ALL_TIRES", "INVALID_COMBINATION");
                }
            } else {
                TraceLog.log("TPM :", "mNumberOfAxlesValue : "
                        + mNumberOfAxlesValue + " mNumberOfTiresValue : "
                        + mNumberOfTiresValue);
            }
            if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE
                    || mScreenIdentification
                    == VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE) {
                mTpmProgramCompleted = true;
                tpmProgramCompleted();
            }
        } else {
            TraceLog.log(Log.WARN, "TPM :", "id : " + id);
        }
    }

    /**
     * @brief Method to update  axle one tire two background update.
     */
    private void updateAxleOneTireTwoBackground() {
        mImageViewTireBrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
        mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_BG_SUCCESS));
        mImageViewSuccessBrOne.setVisibility(View.VISIBLE);
        mTextViewTireBrOne.setVisibility(View.GONE);
    }

    /**
     * @brief Method to update  axle one tire four background update.
     */
    private void updateAxleOneTireFourBackground() {
        mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
        mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
        mImageViewSuccessBrTwo.setVisibility(View.VISIBLE);
        mTextViewTireBrTwo.setVisibility(View.GONE);
    }

    /**
     * @brief Method to update  axle two tire two background update.
     */
    private void updateAxleTwoTireFourBackground() {
        mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
        mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
        mImageViewSuccessMrOne.setVisibility(View.VISIBLE);
        mTextViewTireMrOne.setVisibility(View.GONE);
    }

    /**
     * @brief Method to update  axle two tire Eight background update.
     */
    private void updateAxleTwoTireEightBackground() {
        mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
        mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
        mImageViewSuccessMrTwo.setVisibility(View.VISIBLE);
        mTextViewTireMrTwo.setVisibility(View.GONE);
    }

    /**
     * @brief Method to update  axle three tire twelve background update.
     */
    private void updateAxleThreeTireSixBackground() {
        mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
        mImageViewAxleTr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
        mImageViewSuccessTrOne.setVisibility(View.VISIBLE);
        mTextViewTireTrOne.setVisibility(View.GONE);
    }

    /**
     * @brief Method to update axle three tire two background update.
     */
    private void updateAxleThreeTireTwelveBackground() {
        mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_TIRE_SUCCESS));
        mImageViewAxleTr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                UiResourceConstant.VF_TRAILER_BG_SUCCESS_RIGHT));
        mImageViewSuccessTrTwo.setVisibility(View.VISIBLE);
        mTextViewTireTrTwo.setVisibility(View.GONE);
    }

    @Override
    public void onBackKeyPress() {
        if (mTpmProgramCompleted) {
            Util.dismissDialog(getFragmentManager());
        } else {
            mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                    .STOP_TPM_PROGRAMMING, VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
            Util.dismissDialog(getFragmentManager());
        }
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
            mTextViewTireBlOne.setVisibility(View.VISIBLE);
            mTextViewTireBrOne.setVisibility(View.VISIBLE);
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
            mTextViewTireBlOne.setVisibility(View.VISIBLE);
            mTextViewTireBrOne.setVisibility(View.VISIBLE);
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
            mTextViewTireBlOne.setVisibility(View.VISIBLE);
            mTextViewTireBrOne.setVisibility(View.VISIBLE);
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
            mTextViewTireBlOne.setVisibility(View.VISIBLE);
            mTextViewTireBrOne.setVisibility(View.VISIBLE);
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
            mTextViewTireBlOne.setVisibility(View.VISIBLE);
            mTextViewTireBrOne.setVisibility(View.VISIBLE);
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
            mTextViewTireBlOne.setVisibility(View.VISIBLE);
            mTextViewTireBrOne.setVisibility(View.VISIBLE);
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
            TraceLog.log("TPM", "mNumberOfTiresValue : " + mNumberOfTiresValue);
        }
        updateCurrentPairingTire();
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
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else {
                TraceLog.log("TPM - updateCurrentPairingTire", "mSelectedTire : " + mSelectedTire);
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
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_FOUR) {
                mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else {
                TraceLog.log("TPM - updateCurrentPairingTire", "mSelectedTire : " + mSelectedTire);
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
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_FOUR) {
                mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else {
                TraceLog.log("TPM - updateCurrentPairingTire", "mSelectedTire : " + mSelectedTire);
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
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_SIX) {
                mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_SEVEN) {
                mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_EIGHT) {
                mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else {
                TraceLog.log("TPM - updateCurrentPairingTire", "mSelectedTire : " + mSelectedTire);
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
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_FIVE) {
                mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_SIX) {
                mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleTr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else {
                TraceLog.log("TPM - updateCurrentPairingTire", "mSelectedTire : " + mSelectedTire);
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
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_EIGHT) {
                mImageViewTireBrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleBr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireBrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_NINE) {
                mImageViewTireMrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireMrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_TEN) {
                mImageViewTireMrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleMr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireMrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_ELEVEN) {
                mImageViewTireTrOne.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleTr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireTrOne.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else if (mSelectedTire == VehicleHmiConstants.TIRE_TWELVE) {
                mImageViewTireTrTwo.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_TIRE_HIGHLIGHT));
                mImageViewAxleTr.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.VF_TRAILER_BG_HIGHLIGHT));
                mTextViewTireTrTwo.setTextColor(Util.getColorFromResourceManager(getContext(),
                        UiResourceConstant.COLOR_ACCENT_HOVER));
            } else {
                TraceLog.log("TPM - updateCurrentPairingTire", "mSelectedTire : " + mSelectedTire);
            }
        } else {
            TraceLog.log("TPM - updateCurrentPairingTire", "mSelectedTire : " + mSelectedTire);
        }
    }

    /**
     * @param tireNumber Tire number
     * @brief Method to invoke onPause fragment.
     */
    private void updatePairingText(String tireNumber) {
        TraceLog.entryLog();
        String updateTire = mTirePairingSuccess.replace("%1$s", tireNumber);
        mPairingSuccessfulTxt.setText(updateTire);
        TraceLog.exitLog();
    }

    /**
     * @brief : This is an android lifecycle method to handle actions when it stops.
     */
    @Override
    public void onStop() {
        super.onStop();
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "tirePressureMonitorSetupFragment:", "onStop() invoked");
        if (!mIsNotStopTpmSignalSend) {
            mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                    .STOP_TPM_PROGRAMMING, VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
            dismissAllDialogs(getFragmentManager());
        }
        TraceLog.exitLog();
    }

}