/**
 * @file TargetTirePressureKeyboard.java
 * @brief TargetTirePressureKeyboard loads view for Set target tire pressure.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Rajan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import android.content.res.Resources;

import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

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

import java.util.List;

/**
 * @brief Implementation for TargetTirePressureKeyboard class.
   TargetTirePressureKeyboard fragment contains the target tire pressure settings
 */

public class TargetTirePressureKeyboard extends DialogFragment implements ITirePressureSettingsView,
    View.OnClickListener {
    /**
     * Variable to store inflated view instance.
     */
    private View mInflatedView;
    /**
     * Instance of the TextView to show PSI value text.
     */
    private TextView mTextViewPsiValue;
    /**
     * Instance of the TextView to show Done text.
     */
    private TextView mTextViewDone;
    /**
     * Instance of the TextView to show target tire pressure text.
     */
    private TextView mTextViewTargetTirePressureTxt;
    /**
     * Instance of the TextView to show target tire pressure.
     */
    private TextView mTextViewTargetTirePressure;
    /**
     * Instance of the ImageButton to show Button close.
     */
    private ImageButton mImageButtonClose;
    /**
     * Instance of the ImageButton to show Button clear.
     */
    private ImageButton mImageButtonClear;

    /**
     * Instance of the Button to show Button zero value.
     */
    private Button mButtonZero;

    /**
     * Instance of the Button to show Button one value.
     */
    private Button mButtonOne;

    /**
     * Instance of the Button to show Button two value.
     */
    private Button mButtonTwo;

    /**
     * Instance of the Button to show Button three value.
     */
    private Button mButtonThree;

    /**
     * Instance of the Button to show Button four value.
     */
    private Button mButtonFour;

    /**
     * Instance of the Button to show Button five value.
     */
    private Button mButtonFive;

    /**
     * Instance of the Button to show Button six value.
     */
    private Button mButtonSix;

    /**
     * Instance of the Button to show Button seven value.
     */
    private Button mButtonSeven;

    /**
     * Instance of the Button to show Button eight value.
     */
    private Button mButtonEight;

    /**
     * Instance of the Button to show Button nine value.
     */
    private Button mButtonNine;

    /**
     * Variable to store tire pressure value
     */
    private String mTirePressureValue = "";

    /**
     * Variable to store tire pressure value
     */
    private String mTirePressurePsiValue = "";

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
     * Variable to store the current pressure unit.
     */
    private int mPressureUnit;

    /**
     * Variable to store the number of digits entered in Keypad.
     */
    private int mDigitsEntered = VehicleHmiConstants.DEFAULT_INT_VALUE;

    /**
     * Variable to store Constant for default PSI value.
     */
    private int mDefaultPsiValue = VehicleHmiConstants.DEFAULT_PSI_VALUE;

    /**
     * Variable to store conversion for PSI value.
     */
    private int mConversionPsiValue = VehicleHmiConstants.PSI_VALUE_CONVERSION;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to store the current pressure unit string value.
     */
    private String mPressureUnitTxt = VehicleHmiConstants.UNIT_PSI;

    /**
     * Variable to store the current pressure unit string value.
     */
    private String mTargetTirePressurePressureUnitTxt;

    /**
     * Variable to store the maz pressure value in current unit.
     */
    private int mMaxTirePressureInCurrentUnit = VehicleHmiConstants.MAX_TARGET_TIRE_PRESSURE;

    /**
     * Variable to store the maz pressure value in current unit.
     */
    private int mMinTirePressureInCurrentUnit = VehicleHmiConstants.MIN_TARGET_TIRE_PRESSURE;

    /**
     * Variable to store the default tire pressure psi value.
     */
    private int mPsIValueFive = VehicleHmiConstants.FIVE_INDEX;

    /**
     * Instance of Util class
     */
    private Util mUtil = new Util();

    /**
     * Instance for Data class
     */
    private Data mData = Data.getInstance();

    /**
     * constant for speed.
     */
    private double mSpeedConst;

    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
        new VehicleSettingsDetailPresenter(this);

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();


    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        if (getDialog() == null) {
            return;
        }
        Resources res = getContext().getResources();
        int height = (int) res.getDimension(R.dimen.keypad_height);
        int width = (int) res.getDimension(R.dimen.keypad_width);
        getDialog().getWindow().setLayout(width, height);
        getDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        TraceLog.exitLog();
    }

    /**
     * @param inflater           : object of LayoutInflater.
     * @param container          : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : current view instance.
     * @brief Fragment life cycle method onCreateView.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        TraceLog.entryLog();
        mInflatedView = inflater.inflate(R.layout.fragment_tire_pressure_keypad, container, false);
        Bundle bundleArgs = getArguments();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mSpeedConst = Util.getSpeedConstant();
        if (null != bundleArgs) {
            mNumberOfAxlesValue = bundleArgs.getInt(VehicleHmiConstants.VEHICLE_AXLES_BUNDLE_KEY);
            mNumberOfTiresValue = bundleArgs.getInt(VehicleHmiConstants.VEHICLE_TIRES_BUNDLE_KEY);
            mScreenIdentification = bundleArgs.getInt(VehicleHmiConstants.VEHICLE_SCREEN_BUNDLE_KEY);
            mSelectedTire = bundleArgs.getInt(VehicleHmiConstants.VEHICLE_SELECTED_TIRE_KEY);
        }
        mPressureUnit = VsmServiceInterfaceManager
            .getInstance().getStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE);
        if (mUtil.isPnetArchitecture()) {
            if (mPressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                mPressureUnitTxt = VehicleHmiConstants.UNIT_PSI;
            } else if (mPressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                mPressureUnitTxt = VehicleHmiConstants.UNIT_KPA;
            } else if (mPressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_TWO) {
                mPressureUnitTxt = VehicleHmiConstants.UNIT_BAR;
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TARGET_TIRE_PRESSURE_UNIT, mPressureUnit);
            }
        } else {
            if (mPressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                mPressureUnitTxt = VehicleHmiConstants.UNIT_KPA;
            } else if (mPressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                mPressureUnitTxt = VehicleHmiConstants.UNIT_PSI;
            } else if (mPressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_TWO) {
                mPressureUnitTxt = VehicleHmiConstants.UNIT_BAR;
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TARGET_TIRE_PRESSURE_UNIT, mPressureUnit);
            }
        }
        TraceLog.log(Log.INFO, "TirePressureKeyboard:", "Tire pressure unit: " + mPressureUnit);
        mMaxTirePressureInCurrentUnit = Math.round(mUtil
            .getConvertedTirePressureUnit(mMaxTirePressureInCurrentUnit, mPressureUnit));
        mMinTirePressureInCurrentUnit = Math.round(mUtil
            .getConvertedTirePressureUnit(mMinTirePressureInCurrentUnit, mPressureUnit));
        mPsIValueFive = Math.round(mUtil
            .getConvertedTirePressureToPsI(mPsIValueFive, mPressureUnit));
        initView();
        TraceLog.exitLog();
        return mInflatedView;
    }


    /**
     * @brief Method to invoke onResume fragment.
     */

    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        if ((mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES)
                || (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE)) {
            // Flag set to true and EIK is unsubscribed only when user access this screen from
            // SET_UP_ALL_TIRES or SET_TARGET_TIRE_PRESSURE screens
            mData.setTrailerSettingOpened(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
            mExternalInputKeyServiceInterfaceManager.unSubscribeExternalKeyPress();
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to invoke onPause fragment.
     */

    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
            if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Trailer Tire Pressure Keyboard onPause");
            }
        } else {
            // EIK subscription needs to be done only when this screen is not accessed from
            // SET_UP_ALL_TIRES or SET_TARGET_TIRE_PRESSURE screens
            mData.setTrailerSettingOpened(VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
            mExternalInputKeyServiceInterfaceManager.subscribeExternalKeyPress();
        }
        TraceLog.exitLog();
    }


    /**
     * @brief - Initialize Views
     */
    private void initView() {
        TraceLog.entryLog();
        int tirepressureCurrent = getTargetTirepressure();
        mTextViewDone = mInflatedView.findViewById(R.id.button_done);
        if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES) {
            mTextViewDone.setText(Util.getStringResource(getContext(),
                UiResourceConstant.NEXT));
        } else {
            mTextViewDone.setText(Util.getStringResource(getContext(),
                UiResourceConstant.DONE));
        }
        mTextViewTargetTirePressureTxt = mInflatedView
            .findViewById(R.id.vf_text_tire_pressure_enter_target_tire_pressure);
        mTargetTirePressurePressureUnitTxt = mTextViewTargetTirePressureTxt.getText().toString();
        if (mPressureUnit == VsmServiceInterfaceConstants.TirePressureUnit.UNIT_BAR) {
            mTargetTirePressurePressureUnitTxt = mTargetTirePressurePressureUnitTxt
                .replace("%1$s", (VehicleHmiConstants.MIN_TARGET_TIRE_PRESSURE_BAR
                    + "-" + VehicleHmiConstants.MAX_TARGET_TIRE_PRESSURE_BAR + mPressureUnitTxt));
        } else {
            mTargetTirePressurePressureUnitTxt = mTargetTirePressurePressureUnitTxt
                .replace("%1$s", (mMinTirePressureInCurrentUnit
                    + "-" + mMaxTirePressureInCurrentUnit + mPressureUnitTxt));
        }
        mTextViewTargetTirePressureTxt.setText(mTargetTirePressurePressureUnitTxt);
        mImageButtonClose = mInflatedView.findViewById(R.id.button_close);
        mTextViewTargetTirePressure = mInflatedView.findViewById(R.id.target_tire_pressure_txt);
        mTextViewPsiValue = mInflatedView.findViewById(R.id.txt_psi_value);
        mButtonZero = mInflatedView.findViewById(R.id.button_zero);
        mButtonOne = mInflatedView.findViewById(R.id.button_one);
        mButtonTwo = mInflatedView.findViewById(R.id.button_two);
        mButtonThree = mInflatedView.findViewById(R.id.button_three);
        mButtonFour = mInflatedView.findViewById(R.id.button_four);
        mButtonFive = mInflatedView.findViewById(R.id.button_five);
        mButtonSix = mInflatedView.findViewById(R.id.button_six);
        mButtonSeven = mInflatedView.findViewById(R.id.button_seven);
        mButtonEight = mInflatedView.findViewById(R.id.button_eight);
        mButtonNine = mInflatedView.findViewById(R.id.button_nine);
        mImageButtonClear = mInflatedView.findViewById(R.id.button_clear_keypad);
        mTirePressurePsiValue = mTextViewPsiValue.getText().toString();
        if (mPressureUnit == VsmServiceInterfaceConstants.TirePressureUnit.UNIT_BAR) {
            float tirepressureValue = mUtil.getConvertedTirePressureUnit(
                tirepressureCurrent, mPressureUnit);
            float decimalTirePressureValue = mUtil.roundToSingleDecimal(tirepressureValue);
            mTirePressureValue = String.valueOf(decimalTirePressureValue);
            mTextViewPsiValue.setText(mTirePressurePsiValue.replace("%1$s", (mTirePressureValue
                + UiResourceConstant.EMPTY_SPACE + mPressureUnitTxt)));
            mTextViewTargetTirePressure.setText(mTirePressureValue);
            mDigitsEntered = mTirePressureValue.length() - VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;
        } else {
            mTextViewPsiValue.setText(mTirePressurePsiValue.replace("%1$s", (Math.round(mUtil
                .getConvertedTirePressureUnit(tirepressureCurrent, mPressureUnit))
                + UiResourceConstant.EMPTY_SPACE + mPressureUnitTxt)));
            mTextViewTargetTirePressure.setText(String.valueOf(Math.round(mUtil
                .getConvertedTirePressureUnit(tirepressureCurrent, mPressureUnit))));
            mTirePressureValue = String.valueOf(Math.round(mUtil
                .getConvertedTirePressureUnit(tirepressureCurrent, mPressureUnit)));
        }
        mTextViewDone.setOnClickListener(this);
        mImageButtonClose.setOnClickListener(this);
        mButtonZero.setOnClickListener(this);
        mButtonOne.setOnClickListener(this);
        mButtonTwo.setOnClickListener(this);
        mButtonThree.setOnClickListener(this);
        mButtonFour.setOnClickListener(this);
        mButtonFive.setOnClickListener(this);
        mButtonSix.setOnClickListener(this);
        mButtonSeven.setOnClickListener(this);
        mButtonEight.setOnClickListener(this);
        mButtonNine.setOnClickListener(this);
        mImageButtonClear.setOnClickListener(this);
        TraceLog.exitLog();
    }

    /**
     * @param view : object of View.
     * @brief Setting click listeners of the class.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.button_done) {
            if (VsmServiceInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants
                .Kind.VEHICLE_INFO_SPEED_VSO) > mSpeedConst) {
                Util.dismissDialog(getFragmentManager());
                mVehicleSettingsDetailPresenter
                    .setTirePressureListOnDriverDistarction(VsmServiceInterfaceConstants
                        .Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE);
            } else {
                if (!mTirePressureValue.equals("")) {
                    float currentValueInUnit = Float.parseFloat(mTirePressureValue);
                    if (currentValueInUnit >= mMinTirePressureInCurrentUnit
                        || (mPressureUnit == VsmServiceInterfaceConstants.TirePressureUnit.UNIT_BAR
                        && currentValueInUnit >= VehicleHmiConstants.MIN_TARGET_TIRE_PRESSURE_BAR)) {
                        int roundCurrentPsIvalue = Math.round(mUtil
                            .getConvertedTirePressureToPsI(currentValueInUnit, mPressureUnit));
                        mVehicleSettingsDetailPresenter.updateTirePressure(VsmServiceInterfaceConstants.Kind
                            .SET_TRLR_TPM_PRESS, roundCurrentPsIvalue);
                        if (mScreenIdentification == VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE) {
                            dismissAllDialogs(getFragmentManager());
                        } else {
                            Bundle bundle = new Bundle();
                            bundle.putInt(VehicleHmiConstants.VEHICLE_TIRES_BUNDLE_KEY, mNumberOfTiresValue);
                            bundle.putInt(VehicleHmiConstants.VEHICLE_AXLES_BUNDLE_KEY, mNumberOfAxlesValue);
                            bundle.putInt(VehicleHmiConstants.VEHICLE_SCREEN_BUNDLE_KEY, mScreenIdentification);
                            bundle.putInt(VehicleHmiConstants.VEHICLE_SELECTED_TIRE_KEY, mSelectedTire);
                            bundle.putInt(VehicleHmiConstants.VEHICLE_TIRE_PRESSURE_KEY, mPsIValueFive);
                            DialogFragment newFragment = new TirePressureSenorPairingFragment();
                            newFragment.setArguments(bundle);
                            newFragment.show(getFragmentManager(), "TAG");
                            dismiss();
                        }
                    }
                }
            }
        } else if (viewId == R.id.button_close) {
            dismiss();
        } else if (viewId == R.id.button_zero) {
            setTargetTirePressure(0);
        } else if (viewId == R.id.button_one) {
            setTargetTirePressure(1);
        } else if (viewId == R.id.button_two) {
            setTargetTirePressure(2);
        } else if (viewId == R.id.button_three) {
            setTargetTirePressure(3);
        } else if (viewId == R.id.button_four) {
            setTargetTirePressure(4);
        } else if (viewId == R.id.button_five) {
            setTargetTirePressure(5);
        } else if (viewId == R.id.button_six) {
            setTargetTirePressure(6);
        } else if (viewId == R.id.button_seven) {
            setTargetTirePressure(7);
        } else if (viewId == R.id.button_eight) {
            setTargetTirePressure(8);
        } else if (viewId == R.id.button_nine) {
            setTargetTirePressure(9);
        } else if (viewId == R.id.button_clear_keypad) {
            if (!mTirePressureValue.equals("")) {
                StringBuffer sb = new StringBuffer(mTirePressureValue);
                if (mPressureUnit == VsmServiceInterfaceConstants.TirePressureUnit.UNIT_BAR) {
                    if (mDigitsEntered > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                        mDigitsEntered--;
                        char digit = sb.charAt(sb.length() - VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                        int digitToClear = Integer.parseInt(String.valueOf(digit));
                        float valueAfterClear = clearTirePressureInDecimal(digitToClear);
                        if (valueAfterClear == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                            mDigitsEntered = VehicleHmiConstants.DEFAULT_INT_VALUE;
                        }
                        mTirePressureValue = String.valueOf(valueAfterClear);
                        mTextViewTargetTirePressure.setText(mTirePressureValue);
                    }
                } else {
                    sb.deleteCharAt(sb.length() - VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                    if (sb.length() > VehicleHmiConstants.DEFAULT_INT_VALUE
                        && !sb.toString().equals(VehicleHmiConstants.DEFAULT_STRING_VALUE)) {
                        mTirePressureValue = sb.toString();
                    } else {
                        TraceLog.log(Log.INFO, "TargetTirePressureKeyboard:", "Character Deletion on Empty String");
                        mTirePressureValue = VehicleHmiConstants.DEFAULT_STRING_VALUE;
                    }
                    mTextViewTargetTirePressure.setText(mTirePressureValue);

                }
            } else {
                TraceLog.log(Log.INFO, "TargetTirePressureKeyboard:", "else...");
            }
        } else {
            TraceLog.log(VehicleHmiConstants.TAG, "Unknown ViewId");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get target tire pressure value.
     */
    private int getTargetTirepressure() {
        TraceLog.entryLog();
        int targetTirePressureValue = 0;
        int targetTirePressure = VsmServiceInterfaceManager
            .getInstance().getStatus(VsmServiceInterfaceConstants.Kind.SET_TRLR_TPM_PRESS);
        targetTirePressureValue = Math.round(targetTirePressure * VehicleHmiConstants.TIRE_PRESSURE_FACTOR);
        if (targetTirePressureValue < VehicleHmiConstants.MIN_TARGET_TIRE_PRESSURE
            || targetTirePressureValue > VehicleHmiConstants.MAX_TARGET_TIRE_PRESSURE) {
            targetTirePressureValue = mDefaultPsiValue;
        }
        TraceLog.exitLog();
        return targetTirePressureValue;
    }

    /**
     * @param tirePressure : tire pressure digit to be cleared.
     * @brief Method to clear target tire pressure value in decimal.
     */
    private float clearTirePressureInDecimal(int tirePressure) {
        TraceLog.entryLog();
        float currentTirePressure = Float.parseFloat(mTirePressureValue);
        float newTirePressure = (currentTirePressure - (tirePressure / VehicleHmiConstants.TIRE_PRESSURE_FLOAT_FACTOR))
            / VehicleHmiConstants.TIRE_PRESSURE_FLOAT_FACTOR;
        TraceLog.exitLog();
        return mUtil.roundToSingleDecimal(newTirePressure);
    }

    /**
     * @param tirePressure : tire pressure.
     * @brief Method to update target tire pressure.
     */
    private void setTargetTirePressure(int tirePressure) {
        TraceLog.entryLog();
        if (mTextViewTargetTirePressure.getText().toString().equals(VehicleHmiConstants.INPUT_VALUE_ZERO)) {
            clearTirePressureView();
        }
        if (mPressureUnit == VsmServiceInterfaceConstants.TirePressureUnit.UNIT_BAR) {
            if (mDigitsEntered < VehicleHmiConstants.SECOND_INDEX) {
                float targetTirePressure = setTirePressureInDecimal(tirePressure);
                if (targetTirePressure <= VehicleHmiConstants.MAX_TARGET_TIRE_PRESSURE_BAR
                    && targetTirePressure > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                    mDigitsEntered++;
                    mTirePressureValue = String.valueOf(targetTirePressure);
                    mTextViewTargetTirePressure.setText(mTirePressureValue);
                }
            }
        } else {
            String tirePressureValue = mTirePressureValue + tirePressure;
            int targetTirePressure = Integer.parseInt(tirePressureValue);
            if (targetTirePressure <= mMaxTirePressureInCurrentUnit) {
                mTirePressureValue = tirePressureValue;
                mTextViewTargetTirePressure.setText(mTirePressureValue);
            }
        }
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

    @Override
    public void onBackKeyPress() {
    }

    /**
     * @param tirePressure : tire pressure digit entered.
     * @brief Method to get target tire pressure value in decimal.
     */
    private float setTirePressureInDecimal(int tirePressure) {
        TraceLog.entryLog();
        float currentTirePressure = Float.parseFloat(mTirePressureValue);
        float newTirePressure = (currentTirePressure * VehicleHmiConstants.TIRE_PRESSURE_FLOAT_FACTOR)
            + (tirePressure / VehicleHmiConstants.TIRE_PRESSURE_FLOAT_FACTOR);
        TraceLog.exitLog();
        return newTirePressure;
    }

    /**
     * @brief Method to clear tire pressure value.
     */
    private void clearTirePressureView() {
        mTirePressureValue = VehicleHmiConstants.DEFAULT_STRING_VALUE;
        mTextViewTargetTirePressure.setText(VehicleHmiConstants.DEFAULT_STRING_VALUE);
    }
}