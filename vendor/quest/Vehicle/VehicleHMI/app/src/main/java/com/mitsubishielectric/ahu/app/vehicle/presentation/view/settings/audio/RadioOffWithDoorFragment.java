/**
 * @file RadioOffWithDoorFragment.java
 * @brief RadioOffWithDoorFragment loads view for Radio off with door Setting.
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
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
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
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief Implementation for RadioOffWithDoorFragment class.
   RadioOffWithDoorFragment class contains the implementations for showing radio off with
   door open and close information and also extends Fragment class.
 */
public class RadioOffWithDoorFragment extends Fragment implements View.OnClickListener,
        IAudioSettingsView, IRootUpdater {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = VehicleHmiConstants.TAG;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Variable to store back button image.
     */
    private ImageView mImageViewBack;

    /**
     * TextView for radio off with door title.
     */
    private TextView mTextViewRadioOffWithDoorTitle;

    /**
     * Button view to store RadioOffWithDoor On.
     */
    private TextView mButtonRadioOffWithDoorOn;

    /**
     * Button view to store RadioOffWithDoor Off.
     */
    private TextView mButtonRadioOffWithDoorOff;

    /**
     * TextView for radio off with door description.
     */
    private TextView mTextViewRadioOffWithDoorDescription;

    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(null, this);

    /**
     * Header layout
     */
    private View mHeaderLayout;

    /**
     * Variable for Screen Size
     */
    private int mScreenSize;

    /**
     * RelativeLayout view to store RadioOffWithDoor On for 8.4/10.1.
     */
    private RelativeLayout mButtonRadioOffWithDoorOnLayout;

    /**
     * RelativeLayout view to store RadioOffWithDoor Off for 8.4/10.1.
     */
    private RelativeLayout mButtonRadioOffWithDoorOffLayout;
    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();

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
        View view = inflater.inflate(R.layout.fragment_radio_off_with_door, container, false);
        mContext = view.getContext();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

        mImageViewBack = view.findViewById(R.id.image_back_button);
        mTextViewRadioOffWithDoorDescription =
                view.findViewById(R.id.text_radio_off_with_door_description);
        mTextViewRadioOffWithDoorTitle = view.findViewById(R.id.text_settings_item_title);
        mButtonRadioOffWithDoorOn = view.findViewById(R.id.btn_radio_off_with_door_on);
        mButtonRadioOffWithDoorOff = view.findViewById(R.id.btn_radio_off_with_door_off);
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        mButtonRadioOffWithDoorOnLayout = view.findViewById(R.id.linear_layout_on);
        mButtonRadioOffWithDoorOffLayout = view.findViewById(R.id.linear_layout_off);
        mButtonRadioOffWithDoorOnLayout.setOnClickListener(this);
        mButtonRadioOffWithDoorOffLayout.setOnClickListener(this);
        if (mImageViewBack != null) {
            mImageViewBack.setOnClickListener(this);
        }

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
        TraceLog.log(Log.INFO, TAG, "mChosenAutoRadioOffWithDoofrId :" + view.getId());
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUTO_RADIO_OFF_WITH_DOOR_ID, view.getId());

        int viewId = view.getId();
        if (viewId == R.id.image_back_button) {
            subscribeExternalKeyListner();
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mVehicleSettingsDetailPresenter.setBackButtonPressed();
            }
            mVehicleSettingsDetailPresenter.updateView();
        } else if (viewId == R.id.linear_layout_on) {
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .RADIO_OFF_WITH_DOOR, VsmServiceInterfaceConstants.RadioOffWithDoorStatus
                    .RADIO_OFF_WITH_DOOR_ON);
        } else if (viewId == R.id.linear_layout_off) {
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .RADIO_OFF_WITH_DOOR, VsmServiceInterfaceConstants.RadioOffWithDoorStatus
                    .RADIO_OFF_WITH_DOOR_OFF);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_EVENT_HANDLE, view.getId());

        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update radio off with door status message view.
     */
    private void updateView() {
        TraceLog.entryLog();
        if (mTextViewRadioOffWithDoorTitle != null) {
            mTextViewRadioOffWithDoorTitle.setText(getResourceString(UiResourceConstant
                    .RADIO_OFF_WITH_DOOR));
        }
        mTextViewRadioOffWithDoorDescription.setText(getResourceString(UiResourceConstant
                .RADIO_OFF_WITH_DOOR_DESCRIPTION));
        mButtonRadioOffWithDoorOn.setText(getResourceString(UiResourceConstant
                .RADIO_OFF_WITH_DOOR_BUTTON_ON));
        mButtonRadioOffWithDoorOff.setText(getResourceString(UiResourceConstant
                .RADIO_OFF_WITH_DOOR_BUTTON_OFF));
        int radioOffWithDoorValue = mVehicleSettingsDetailPresenter.getAudioSettings(
                VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR);
        TraceLog.log(Log.INFO, TAG, "radioOffWithDoorValue : " + radioOffWithDoorValue);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_RADIO_OFF_WITH_DOOR_VALUE, radioOffWithDoorValue);

        updateRadioOffWithDoorSettings(radioOffWithDoorValue);
        TraceLog.exitLog();
    }

    /**
     * @param settingStatus : Setting status.
     * @brief Updates the Radio status corresponding to the Door settings.
     */
    public void updateRadioOffWithDoorSettings(int settingStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "settingStatus : " + settingStatus);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_RADIO_OFF_WITH_SETTINGSTATUS_VALUE, settingStatus);

        if (isAdded()) {
            switch (settingStatus) {
                case VsmServiceInterfaceConstants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON:
                    mButtonRadioOffWithDoorOnLayout.setSelected(true);
                    mButtonRadioOffWithDoorOffLayout.setSelected(false);
                    mButtonRadioOffWithDoorOn.setSelected(true);
                    mButtonRadioOffWithDoorOff.setSelected(false);
                    break;
                case VsmServiceInterfaceConstants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF:
                    mButtonRadioOffWithDoorOnLayout.setSelected(false);
                    mButtonRadioOffWithDoorOffLayout.setSelected(true);
                    mButtonRadioOffWithDoorOn.setSelected(false);
                    mButtonRadioOffWithDoorOff.setSelected(true);
                    break;
                default:
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_EVENT_UNHANDLE);

                    break;
            }
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_RADIO_OFF_WITH_DOOR_FRAGMENT_NOT_ADDED);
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
                .SettingsViewId.RADIO_OFF_WITH_DOOR);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        mVehicleSettingsDetailPresenter.stopObserver();
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            if (mExternalInputKeyServiceInterfaceManager != null) {
                mExternalInputKeyServiceInterfaceManager.setHardKeyBackPress(VehicleHmiConstants
                        .SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param id    : Property id.
     * @param value : updated value.
     * @brief Method to update the value when notify called from service.
     */
    @Override
    public void updateAudioSettingValue(int id, int value) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SETTING_UPDATING_AUDIO_VALUE, value);
        if (isAdded()) {
            updateRadioOffWithDoorSettings(value);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_RADIO_OFF_WITH_DOOR_FRAGMENT_NOT_ADDED);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onBackKeyPress() {
        subscribeExternalKeyListner();
        Log.d("RADIOOFF", "OnBackpress");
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
     * @brief Invokes the onDestroy method
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mVehicleSettingsDetailPresenter = null;
        mLoggerInstance = null;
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
