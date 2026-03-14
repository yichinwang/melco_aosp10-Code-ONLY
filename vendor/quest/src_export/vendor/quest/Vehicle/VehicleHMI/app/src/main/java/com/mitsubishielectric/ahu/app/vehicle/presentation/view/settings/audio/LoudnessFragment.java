/**
 * @file LoudnessFragment.java
 * @brief LoudnessFragment loads view for Loudness Setting.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nagarjuna
 */


package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio;

import android.content.Context;
import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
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
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief Implementation for LoudnessFragment class.
   LoudnessFragment class contains the implementations for showing Loudness
   also extends Fragment class.
 */

public class LoudnessFragment extends Fragment implements View.OnClickListener,
        IAudioSettingsView, IRootUpdater {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = VehicleHmiConstants.TAG;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to store back button image.
     */
    private ImageView mImageViewBack;

    /**
     * TextView for loudness title.
     */
    private TextView mTextViewLoudnessTitle;

    /**
     * Button view to store Loudness On.
     */
    private TextView mButtonLoudnessOn;

    /**
     * Layout view to store Loudness On.
     */
    private ConstraintLayout mLayoutLoudnessOn;

    /**
     * Button view to store Loudness Off.
     */
    private TextView mButtonLoudnessOff;

    /**
     * Layout view to store Loudness Off.
     */
    private ConstraintLayout mLayoutLoudnessOff;

    /**
     * TextView for Loudness description.
     */
    private TextView mTextViewLoudnessDescription;

    /**
     * Header layout
     */
    private View mHeaderLayout;

    /**
     * Variable for Screen Size
     */
    private int mScreenSize;
    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();

    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(null, this);

    /**
     * @param inflater           :           object of LayoutInflater
     * @param container          :          object of ViewGroup
     * @param savedInstanceState : object of Bundle
     * @return view : view object
     * @brief Fragment life cycle method onCreateView
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_loudness, container, false);
        mContext = view.getContext().getApplicationContext();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

        mImageViewBack = view.findViewById(R.id.image_back_button);
        mTextViewLoudnessDescription =
                view.findViewById(R.id.text_loudness_description);
        mTextViewLoudnessTitle = view.findViewById(R.id.text_settings_item_title);
        mButtonLoudnessOn = view.findViewById(R.id.btn_loudness_on);
        mLayoutLoudnessOn = view.findViewById(R.id.layout_btn_loudness_on);
        mButtonLoudnessOff = view.findViewById(R.id.btn_loudness_off);
        mLayoutLoudnessOff = view.findViewById(R.id.layout_btn_loudness_off);
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        mLayoutLoudnessOff.setOnClickListener(this);
        mLayoutLoudnessOn.setOnClickListener(this);
        if (mImageViewBack != null) {
            mImageViewBack.setOnClickListener(this);
        }
        mButtonLoudnessOn.setClickable(false);
        mButtonLoudnessOff.setClickable(false);
        mHeaderLayout = view.findViewById(R.id.frame_layout_settings_common_title);
        updateHeaderVisibility();
        updateView();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief method to update status of header visibility.
     */
    private void updateHeaderVisibility() {
        switch (mScreenSize) {
            case CommonControlConstants.ScreenSize.SEVEN_INCH:
                mHeaderLayout.setVisibility(View.VISIBLE);
                break;
            case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
            case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
            case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
                mHeaderLayout.setVisibility(View.GONE);
                break;
            default:
                break;

        }
    }

    /**
     * @param view : object of View.
     * @brief Setting click listeners of the class.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "mChosenAutoLoudnessId :" + view.getId());
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOUDNESS_FRAGMENT_ID, view.getId());

        int viewId = view.getId();
        if (viewId == R.id.image_back_button) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "Back_button");
            subscribeExternalKeyListner();
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mVehicleSettingsDetailPresenter.setBackButtonPressed();
            }
            mVehicleSettingsDetailPresenter.updateView();
        } else if (viewId == R.id.layout_btn_loudness_on) {
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .LOUDNESS, VsmServiceInterfaceConstants.LoudnessStatus
                    .LOUDNESS_ON);
        } else if (viewId == R.id.layout_btn_loudness_off) {
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .LOUDNESS, VsmServiceInterfaceConstants.LoudnessStatus
                    .LOUDNESS_OFF);
        } else {
            TraceLog.log(Log.WARN, TAG, "click event not handled");
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_LOUDNESS_FRAGMENT_EVENT_NOT_HANDLE);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update Loudness status message view.
     */
    private void updateView() {
        TraceLog.entryLog();
        if (mTextViewLoudnessTitle != null) {
            mTextViewLoudnessTitle.setText(getResourceString(UiResourceConstant
                    .LOUDNESS));
        }
        mTextViewLoudnessDescription.setText(getResourceString(UiResourceConstant
                .LOUDNESS_DESCRIPTION));
        mButtonLoudnessOn.setText(getResourceString(UiResourceConstant
                .LOUDNESS_BUTTON_ON));
        mButtonLoudnessOff.setText(getResourceString(UiResourceConstant
                .LOUDNESS_BUTTON_OFF));
        int loudnessValue = mVehicleSettingsDetailPresenter.getAudioSettings(
                VsmServiceInterfaceConstants.Kind.LOUDNESS);
        TraceLog.log(Log.INFO, TAG, "loudnessValue : " + loudnessValue);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LOUDNESS_VALUE, loudnessValue);

        updateLoudnessSettings(loudnessValue);
        TraceLog.exitLog();
    }

    /**
     * @param settingStatus : Setting status.
     * @brief Updates the Loudness status corresponding to the Door settings.
     */
    public void updateLoudnessSettings(int settingStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "settingStatus : " + settingStatus);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LOUDNESS_SETTING_STATUS, settingStatus);

        if (isAdded()) {
            switch (settingStatus) {
                case VsmServiceInterfaceConstants.LoudnessStatus.LOUDNESS_ON:
                    // Setting the selected state to show the red highlight
                    mLayoutLoudnessOn.setSelected(true);
                    mLayoutLoudnessOff.setSelected(false);
                    mButtonLoudnessOn.setSelected(true);
                    mButtonLoudnessOff.setSelected(false);
                    break;
                case VsmServiceInterfaceConstants.LoudnessStatus.LOUDNESS_OFF:
                    // Setting the selected state to show the red highlight
                    mLayoutLoudnessOn.setSelected(false);
                    mLayoutLoudnessOff.setSelected(true);
                    mButtonLoudnessOn.setSelected(false);
                    mButtonLoudnessOff.setSelected(true);
                    break;
                default:
                    TraceLog.log(Log.WARN, TAG, "click event not handled");
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LOUDNESS_EVENT_NOT_HANDLE);

                    break;
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "Fragment is not added to activity");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LOUDNESS_FRAGMENT_NOT_ADDED);

        }
        TraceLog.exitLog();
    }

    /**
     * @param resourceName : resource name.
     * @return String : resource name.
     * @brief Method to get the value from ResourceManager.
     */
    @NonNull
    private String getResourceString(String resourceName) {
        TraceLog.entryLog();
        String text = "";
        text = Util.getStringResource(mContext, resourceName);
        TraceLog.exitLog();
        return text;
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
        ExternalInputKeyServiceInterfaceManager.getInstance().setHardKeyBackPress(VehicleHmiConstants
                .SettingsViewId.LOUDNESS);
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
        super.onPause();
        TraceLog.exitLog();
    }

    /**
     * @param id    : Property Id.
     * @param value : updated value.
     * @brief Method to update the value when notify called from service.
     */
    @Override
    public void updateAudioSettingValue(int id, int value) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SETTINGVALUE_UPDATINGAUDIO, value);
        if (isAdded()) {
            updateView();
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "Fragment is not added to activity");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_LOUDNESS_FRAGMENT_NOT_ADDED);

        }
        TraceLog.exitLog();
    }

    @Override
    public void onBackKeyPress() {
        Log.d("EQUALIZZER", "OnBackpress");
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "Backkeypress");
        subscribeExternalKeyListner();
        mVehicleSettingsDetailPresenter.updateView();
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
