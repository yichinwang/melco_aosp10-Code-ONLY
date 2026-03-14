/**
 * @file AutoRadioOnFragment.java
 * @brief AutoRadioOnFragment loads view for Audo Radio On Setting.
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
 * @brief Implementation for AutoRadioOnFragment class.
 *        AutoRadioOnFragment class contains the implementations for switching media auto radio On
 *        source and it also extends Fragment class.
 */
public class AutoRadioOnFragment extends Fragment implements View.OnClickListener,
        IAudioSettingsView, IRootUpdater {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = VehicleHmiConstants.TAG;

    /**
     * Variable to store back button image.
     */
    private ImageView mImageViewBack;


    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * TextView for auto radio on title.
     */
    private TextView mTextViewAutoRadioOnTitle;

    /**
     * Button view to store AutoRadio On.
     */
    private TextView mButtonAutoRadioOnOn;

    /**
     * Button view to store AutoRadio Off.
     */
    private TextView mButtonAutoRadioOnOff;

    /**
     * Button view to store AutoRadio Recall Back.
     */
    private TextView mButtonAutoRadioOnRecall;

    /**
     * Variable to store inflated view instance.Button view
     */
    private View mInflatedView;

    /**
     * Header layout
     */
    private View mHeaderLayout;

    /**
     * Variable for Screen Size
     */
    private int mScreenSize;

    /**
     * RelativeLayout view to store AutoRadio On.
     */
    private RelativeLayout mLayoutButtonRadioOn;

    /**
     * RelativeLayout to store AutoRadio Off.
     */
    private RelativeLayout mLayoutButtonRadioOff;

    /**
     * RelativeLayout to store AutoRadio Recall.
     */
    private RelativeLayout mLayoutButtonRadioRecall;

    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(null, this);
    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();


    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return view : view object.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        mInflatedView = (View) inflater.inflate(R.layout.fragment_radio_auto_on, container,
                false);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

        mImageViewBack = mInflatedView.findViewById(R.id.image_back_button);
        mTextViewAutoRadioOnTitle = mInflatedView.findViewById(R.id.text_settings_item_title);
        mButtonAutoRadioOnOn = mInflatedView.findViewById(R.id.button_auto_radio_on);
        mButtonAutoRadioOnOff = mInflatedView.findViewById(R.id.button_auto_radio_off);
        mButtonAutoRadioOnRecall = mInflatedView.findViewById(R.id.button_auto_radio_recall);
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        mLayoutButtonRadioOn = mInflatedView.findViewById(R.id.linear_layout_on);
        mLayoutButtonRadioOff = mInflatedView.findViewById(R.id.linear_layout_off);
        mLayoutButtonRadioRecall = mInflatedView.findViewById(R.id.linear_layout_recall);

        mLayoutButtonRadioOn.setOnClickListener(this);
        mLayoutButtonRadioOff.setOnClickListener(this);
        mLayoutButtonRadioRecall.setOnClickListener(this);
        if (mImageViewBack != null) {
            mImageViewBack.setOnClickListener(this);
        }

        TextView radioAutoTitle = mInflatedView.findViewById(R.id.text_auto_radio_description);
        radioAutoTitle.setText(Util.getStringResource(mInflatedView.getContext(),
                UiResourceConstant.CONST_AUTO_RADIO_TITLE));
        mButtonAutoRadioOnOn.setText(Util.getStringResource(mInflatedView.getContext(),
                UiResourceConstant.CONST_AUTO_RADIO_BUTTON_TEXT_ON));
        mButtonAutoRadioOnOff.setText(Util.getStringResource(mInflatedView.getContext(),
                UiResourceConstant.CONST_AUTO_RADIO_BUTTON_TEXT_OFF));
        mButtonAutoRadioOnRecall.setText(Util.getStringResource(mInflatedView.getContext(),
                UiResourceConstant.CONST_AUTO_RADIO_BUTTON_RECALL_TEXT));
        mHeaderLayout = mInflatedView.findViewById(R.id.frame_layout_settings_common_title);
        updateHeaderVisibility();
        updateView();
        TraceLog.exitLog();
        return mInflatedView;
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
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MCHOSENAUTORADIOOFFWITHDOORID, view.getId());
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
                    .AUTO_ON_RADIO, VsmServiceInterfaceConstants.AutoRadioStatus.AUTO_RADIO_ON);
        } else if (viewId == R.id.linear_layout_off) {
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .AUTO_ON_RADIO, VsmServiceInterfaceConstants.AutoRadioStatus.AUTO_RADIO_OFF);
        } else if (viewId == R.id.linear_layout_recall) {
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .AUTO_ON_RADIO, VsmServiceInterfaceConstants.AutoRadioStatus
                    .AUTO_RADIO_RECALL_LAST);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_ONCLICK_EVENT_NOT_HANDLED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update status message view.
     */
    private void updateView() {
        TraceLog.entryLog();
        if (mTextViewAutoRadioOnTitle != null) {
            mTextViewAutoRadioOnTitle.setText(Util.getStringResource(mInflatedView.getContext(),
                    UiResourceConstant.AUTO_ON_RADIO));
        }
        int autoRadioOnValue = mVehicleSettingsDetailPresenter.getAudioSettings(
                VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUTORADIOONVALUE, autoRadioOnValue);
        updateAutoRadioSettings(autoRadioOnValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Setting to update current radio status message.
     * @param settingsStatus : radio status.
     */
    public void updateAutoRadioSettings(int settingsStatus) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SETTINGSSTATUS, settingsStatus);
        if (isAdded()) {
            switch (settingsStatus) {
                case VsmServiceInterfaceConstants.AutoRadioStatus.AUTO_RADIO_ON:
                    // Setting the selected state to show the red highlight
                    mLayoutButtonRadioRecall.setSelected(false);
                    mLayoutButtonRadioOn.setSelected(true);
                    mLayoutButtonRadioOff.setSelected(false);
                    mButtonAutoRadioOnRecall.setSelected(false);
                    mButtonAutoRadioOnOn.setSelected(true);
                    mButtonAutoRadioOnOff.setSelected(false);
                    break;

                case VsmServiceInterfaceConstants.AutoRadioStatus.AUTO_RADIO_OFF:
                    // Setting the selected state to show the red highlight
                    mLayoutButtonRadioRecall.setSelected(false);
                    mLayoutButtonRadioOn.setSelected(false);
                    mLayoutButtonRadioOff.setSelected(true);
                    mButtonAutoRadioOnRecall.setSelected(false);
                    mButtonAutoRadioOnOn.setSelected(false);
                    mButtonAutoRadioOnOff.setSelected(true);

                    break;

                case VsmServiceInterfaceConstants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST:
                    // Setting the selected state to show the red highlight
                    mLayoutButtonRadioRecall.setSelected(true);
                    mLayoutButtonRadioOn.setSelected(false);
                    mLayoutButtonRadioOff.setSelected(false);
                    mButtonAutoRadioOnRecall.setSelected(true);
                    mButtonAutoRadioOnOn.setSelected(false);
                    mButtonAutoRadioOnOff.setSelected(false);
                    break;

                default:
                    TraceLog.log(Log.WARN, TAG, "click event not handled");
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_AUTO_RADIO_FRAGMENT_CLICK_EVENT);

                    break;
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_AUTO_RADIO_FRAGMENT_NOT_ADDED);
            TraceLog.log(Log.WARN, TAG, "Fragment is not added to activity");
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
        unSubscribeExternalKeyListner();
        ExternalInputKeyServiceInterfaceManager.getInstance().setHardKeyBackPress(VehicleHmiConstants
                .SettingsViewId.AUTO_ON_RADIO);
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
     * @brief Method to update the value when notify called from service.
     * @param id : Property Id.
     * @param value : updated value.
     */
    @Override
    public void updateAudioSettingValue(int id, int value) {
        TraceLog.entryLog();
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_AUTO_RADIO_FRAGMENT_SETTING_VALUE, value);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "settingValue :" + value);
        if (isAdded()) {
            updateAutoRadioSettings(value);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UPDATE_AUTO_RADIO_FRAGMENT_NOT_ADDED);
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "Fragment is not added to activity");
        }
        TraceLog.exitLog();
    }

    @Override
    public void onBackKeyPress() {
        Log.d("AUTO_RADIO", "OnBack press");
        subscribeExternalKeyListner();
        mVehicleSettingsDetailPresenter.updateView();
    }

    /**
     * @brief Method to set Root Updater to BaseActivity.
     * @param context : Context instance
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
        mVehicleSettingsDetailPresenter = null;
        mLoggerInstance = null;
        super.onDestroy();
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
