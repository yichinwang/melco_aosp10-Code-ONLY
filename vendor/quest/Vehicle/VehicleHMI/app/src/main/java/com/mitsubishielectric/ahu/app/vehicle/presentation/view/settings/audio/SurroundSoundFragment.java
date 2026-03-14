/**
 * @file SurroundSoundFragment.java
 * @brief SurroundSoundFragment loads view for Surround sound Setting.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief Implementation for SurroundSoundFragment class. SurroundSoundFragment class contains the
   implementation for  surround sound on/off
 */

public class SurroundSoundFragment extends Fragment implements View.OnClickListener,
        IAudioSettingsView, IRootUpdater {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to store back button image.
     */
    private ImageView mBtnBackButton;
    /**
     * TextView for speed adjusted volume title.
     */
    private TextView mSurroundSoundTitle;
    /**
     * Layout for surround sound on.
     */
    private LinearLayout mSurroundSoundOnLayout;
    /**
     * Layout for surround sound off.
     */
    private LinearLayout mSurroundSoundOffLayout;
    /**
     * TextView for surround sound on.
     */
    private TextView mSurroundSoundOnText;
    /**
     * TextView for surround sound off.
     */
    private TextView mSurroundSoundOffText;
    /**
     * TextView for surround sound center text.
     */
    private TextView mSurroundSoundCenterText;
    /**
     * Header layout
     */
    private View mHeaderLayout;

    /**
     * Variable for Screen Size
     */
    private int mScreenSize;

    /**
     * Variable for Fade Status
     */
    private int mSurroudSoundSeatStatus;

    /**
     * Image view to store car background image.
     */
    private ImageView mBackgroundImage;
    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();
    /**
     * Variable to check surround is 2 or 4 seater.
     */
    private boolean mIsSurroundTwoSeater = false;
    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(null, this);

    /**
     * @param inflater           :           object of LayoutInflater.
     * @param container          :          object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View  : view object.
     * @brief Fragment lifecycle method onCreateView.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        View view = inflater.inflate(R.layout.fragment_surround_sound, container,
                false);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

        mBtnBackButton = view.findViewById(R.id.image_back_button);
        mSurroundSoundTitle = view.findViewById(R.id.text_settings_item_title);
        mSurroundSoundOnLayout = view.findViewById(R.id.linear_layout_surround_on);
        mSurroundSoundOffLayout = view.findViewById(R.id.linear_layout_surround_off);
        mSurroundSoundOnText = view.findViewById(R.id.text_surround_sound_on);
        mSurroundSoundOffText = view.findViewById(R.id.text_surround_sound_off);
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        mSurroudSoundSeatStatus = mVehicleSettingsDetailPresenter.getFadeStatusValue();
        if (mSurroudSoundSeatStatus == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            mIsSurroundTwoSeater = false;
        } else {
            mIsSurroundTwoSeater = true;
        }
        mBackgroundImage = view.findViewById(R.id.image_surround_sound);
        if (mScreenSize != CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            TextView surroundSoundMode = view.findViewById(R.id.text_surround_sound_mode);
            surroundSoundMode.setText(Util.getStringResource(view.getContext(),
                    UiResourceConstant.SURROUND_SOUND_MODE_TEXT));
        }
        mSurroundSoundOnText.setText(Util.getStringResource(view.getContext(),
                UiResourceConstant.SURROUND_SOUND_ON_TEXT));
        mSurroundSoundOffText.setText(Util.getStringResource(view.getContext(),
                UiResourceConstant.SURROUND_SOUND_OFF_TEXT));
        mSurroundSoundOnLayout.setOnClickListener(this);
        mSurroundSoundOffLayout.setOnClickListener(this);
        if (mBtnBackButton != null) {
            mBtnBackButton.setOnClickListener(this);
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
     * @param view : object of view.
     * @brief Surround sound click listeners for the class.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MSURROUNDSOUNDVIEWID,
                view.getId());
        int viewId = view.getId();
        if (viewId == R.id.image_back_button) {
            subscribeExternalKeyListner();
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mVehicleSettingsDetailPresenter.setBackButtonPressed();
            }
            mVehicleSettingsDetailPresenter.updateView();
        } else if (viewId == R.id.linear_layout_surround_on) {
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .SURROUND_SOUND, VsmServiceInterfaceConstants.SurroundStatus.AVAILABLE);
            initSurroundSoundView(mIsSurroundTwoSeater, VsmServiceInterfaceConstants.SurroundStatus.AVAILABLE);
        } else if (viewId == R.id.linear_layout_surround_off) {
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .SURROUND_SOUND, VsmServiceInterfaceConstants.SurroundStatus.NOT_AVAILABLE);
            initSurroundSoundView(mIsSurroundTwoSeater, VsmServiceInterfaceConstants.SurroundStatus.NOT_AVAILABLE);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Invalid item");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_INVALID_ITEM);

        }
        TraceLog.exitLog();
    }

    /**
     * @param mIsSurroundTwoSeater : boolean value represent the surround  is 2 or 4 seater.
     * @param surroundSoundStatus  : Surround sound status is ON/OFF.
     * @breif Method to init the Surround sound background image.
     */
    private void initSurroundSoundView(boolean mIsSurroundTwoSeater, int surroundSoundStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "initSurroundSoundView mIsSurroundTwoSeater : " + mIsSurroundTwoSeater);
        if (isAdded()) {
            if (!mIsSurroundTwoSeater) {
                setGraphicsFourSeater(surroundSoundStatus);
            } else {
                setGraphicsTwoSeater(surroundSoundStatus);
            }

        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "initSurroundSoundView "
                    + "Fragment is not added to activity");
        }
        TraceLog.exitLog();
    }

    /**
     * @param surroundSoundStatus : Surround sound status is ON/OFF
     * @breif Method to set graphics for four seater surround sound.
     **/
    private void setGraphicsFourSeater(int surroundSoundStatus) {
        TraceLog.entryLog();
        Drawable drawable;
        mBackgroundImage.setImageDrawable(null);
        if (surroundSoundStatus == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            drawable = Util.getImageResourceForTheme(getContext(),
                    hmi.common.resources.R.drawable.graphics_surround_sound_4_seats);
        } else {
            drawable = Util.getImageResourceForTheme(getContext(),
                    hmi.common.resources.R.drawable.graphics_surround_sound_4_seats_off);
        }
        mBackgroundImage.setImageDrawable(drawable);
        TraceLog.exitLog();
    }

    /**
     * @param surroundSoundStatus : Surround sound status is ON/OFF
     * @breif Method to set graphics for two seater surround sound.
     **/
    private void setGraphicsTwoSeater(int surroundSoundStatus) {
        TraceLog.entryLog();
        Drawable drawable;
        mBackgroundImage.setImageDrawable(null);
        if (surroundSoundStatus == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            drawable = Utils.getDrawableResource(getContext(),
                    UiResourceConstant.GRAPHICS_SURROUND_SOUND_2_SEATS);
        } else {
            drawable = Utils.getDrawableResource(getContext(),
                    UiResourceConstant.GRAPHICS_SURROUND_SOUND_2_SEATS_OFF);
        }
        mBackgroundImage.setImageDrawable(drawable);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set SurroundSound on.
     */
    private void setSurroundSoundOn() {
        TraceLog.entryLog();
        if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            mSurroundSoundOffText.setTextColor(Util.getColorResource(getContext(),
                    hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
            mSurroundSoundOnText.setTextColor(Util.getColorResource(getContext(),
                    hmi.common.resources.R.color.color_media_settings_bt_selected_fg_text_color_1));
        }
        mSurroundSoundOffLayout.setSelected(false);
        mSurroundSoundOnLayout.setSelected(true);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set SurroundSound off.
     */
    private void setSurroundSoundOff() {
        TraceLog.entryLog();
        if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            mSurroundSoundOffText.setTextColor(Util.getColorResource(getContext(),
                    hmi.common.resources.R.color.color_media_settings_bt_selected_fg_text_color_1));
            mSurroundSoundOnText.setTextColor(Util.getColorResource(getContext(),
                    hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
        }
        mSurroundSoundOffLayout.setSelected(true);
        mSurroundSoundOnLayout.setSelected(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the Fragment based on the current settings value.
     */
    private void updateView() {
        TraceLog.entryLog();
        int surroundSoundStatus = mVehicleSettingsDetailPresenter.getAudioSettings(
                VsmServiceInterfaceConstants.Kind.SURROUND_SOUND);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SURROUNDSOUNDSTATUS, surroundSoundStatus);
        setSurroundSoundStatus(surroundSoundStatus);
        initSurroundSoundView(mIsSurroundTwoSeater, surroundSoundStatus);
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            mSurroundSoundTitle.setText(Util.getStringResource(getContext(),
                    UiResourceConstant.SURROUND_SOUND));
        }
        TraceLog.exitLog();
    }

    /**
     * @param status : object of surround sound status.
     * @brief Method to set surround sound status in view.
     */
    private void setSurroundSoundStatus(int status) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SET_MSURROUNDSOUNDVIEWID,
                "mSetSurroundSoundStatus :" + status);
        switch (status) {
            case VsmServiceInterfaceConstants.SurroundStatus.NOT_AVAILABLE:
                setSurroundSoundOff();
                break;
            case VsmServiceInterfaceConstants.SurroundStatus.AVAILABLE:
                setSurroundSoundOn();
                break;
            case VsmServiceInterfaceConstants.SurroundStatus.DISABLED:
                setSurroundSoundDisabled();
                break;
            default:
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "default level not handled");
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_UNHANDLE_DEFAULT_VALUE);

                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set SurroundSound disabled.
     */
    private void setSurroundSoundDisabled() {
        TraceLog.entryLog();
        if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            mSurroundSoundOffText.setTextColor(Util.getColorResource(getContext(),
                    hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
            mSurroundSoundOnText.setTextColor(Util.getColorResource(getContext(),
                    hmi.common.resources.R.color.color_media_settings_bt_fg_text_color_1));
        }
        mSurroundSoundOffLayout.setSelected(false);
        mSurroundSoundOnLayout.setSelected(false);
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
                .SettingsViewId.SURROUND_SOUND);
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
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUDIO_SETTINGVALUE, value);
        if (isAdded()) {
            updateView();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "Fragment is not added to activity");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SURROUND_SOUND_FRAGMENT_NOT_ADDED);

        }
        TraceLog.exitLog();
    }

    @Override
    public void onBackKeyPress() {
        Log.d("SURROUND_SOUND", "OnBackpress");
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

