/**
 * @file AutoPlayFragment.java
 * @brief AutoPlayFragment loads view for Auto Play Setting.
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
 * @brief Implementation for AutoPlayFragment class.
   AutoPlayFragment class contains the implementations for showing auto play information
   and also extends Fragment class.
 */
public class AutoPlayFragment extends Fragment implements View.OnClickListener,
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
     * TextView for auto play title
     */
    private TextView mTextViewAutoPlayTitle;

    /**
     * Button view to store AutoPlay On.
     */
    private TextView mButtonAutoPlayOn;

    /**
     * Button view to store AutoPlay On.
     */
    private RelativeLayout mLayoutAutoPlayOn;

    /**
     * Button view to store AutoPlay Off.
     */
    private TextView mButtonAutoPlayOff;

    /**
     * Button view to store AutoPlay Off.
     */
    private RelativeLayout mLayoutAutoPlayOff;

    /**
     * private R1TextView mTextViewAutoPlayDesc;
     */

    /**
     * TextView for auto play description.
     */
    private TextView mTextViewAutoPlayDesc;

    /**
     * Variable to store inflated view instance.
     */
    private View mInflatedView;

    /**
     * R1TextView for auto play image.
     */
    private ImageView mImageViewAutoPlay;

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
        mInflatedView = inflater.inflate(R.layout.fragment_auto_play, container, false);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mImageViewBack = mInflatedView.findViewById(R.id.image_back_button);
        mTextViewAutoPlayDesc = mInflatedView.findViewById(R.id.text_auto_play_description);
        mTextViewAutoPlayTitle = mInflatedView.findViewById(R.id.text_settings_item_title);
        mButtonAutoPlayOn = mInflatedView.findViewById(R.id.btn_auto_play_on);
        mLayoutAutoPlayOn = mInflatedView.findViewById(R.id.layout_btn_auto_play_on);
        mButtonAutoPlayOff = mInflatedView.findViewById(R.id.btn_auto_play_off);
        mLayoutAutoPlayOff = mInflatedView.findViewById(R.id.layout_btn_auto_play_off);
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();

        if (mScreenSize
                == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR || mScreenSize
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mImageViewAutoPlay = mInflatedView.findViewById(R.id.auto_image);
            int autoPlaySettingStatus = mVehicleSettingsDetailPresenter.getAudioSettings(
                    VsmServiceInterfaceConstants.Kind.AUTO_PLAY);
            if (autoPlaySettingStatus == VsmServiceInterfaceConstants.AutoPlayStatus.AUTO_PLAY_ON) {
                mImageViewAutoPlay.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_AUTOPLAY_ON));
            } else {
                mImageViewAutoPlay.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_AUTOPLAY_OFF));
            }
        }

        mLayoutAutoPlayOn.setOnClickListener(this);
        mLayoutAutoPlayOff.setOnClickListener(this);
        if (mImageViewBack != null) {
            mImageViewBack.setOnClickListener(this);
        }
        mButtonAutoPlayOff.setClickable(false);
        mButtonAutoPlayOn.setClickable(false);
        mTextViewAutoPlayDesc.setText(Util.getStringResource(mInflatedView.getContext(),
                UiResourceConstant.CONST_AUTO_PLAY_FRAG_TEXT));
        mButtonAutoPlayOn.setText(Util.getStringResource(mInflatedView.getContext(),
                UiResourceConstant.CONST_AUTO_PLAY_FRAG_TEXT_ON));
        mButtonAutoPlayOff.setText(Util.getStringResource(mInflatedView.getContext(),
                UiResourceConstant.CONST_AUTO_PLAY_FRAG_TEXT_OFF));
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
     * @param view : object of View.
     * @brief Setting click listeners of the class.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MCHOSENAUTOPLAYID, view.getId());
        int viewId = view.getId();
        if (viewId == R.id.image_back_button) {
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mVehicleSettingsDetailPresenter.setBackButtonPressed();
            }
            mVehicleSettingsDetailPresenter.updateView();
            subscribeExternalKeyListner();
        } else if (viewId == R.id.layout_btn_auto_play_on) {
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mImageViewAutoPlay.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_AUTOPLAY_ON));
            }
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .AUTO_PLAY, VsmServiceInterfaceConstants.AutoPlayStatus
                    .AUTO_PLAY_ON);
        } else if (viewId == R.id.layout_btn_auto_play_off) {
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mImageViewAutoPlay.setImageDrawable(Util.getImageFromResourceManager(getContext(),
                        UiResourceConstant.GRAPHICS_AUTOPLAY_OFF));
            }
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .AUTO_PLAY, VsmServiceInterfaceConstants.AutoPlayStatus
                    .AUTO_PLAY_OFF);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUTO_PLAY_FRAGMENT_UNHANDLE_CLICK);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update status message view.
     */
    private void updateView() {
        TraceLog.entryLog();
        if (mTextViewAutoPlayTitle != null) {
            mTextViewAutoPlayTitle.setText(Util.getStringResource(mInflatedView.getContext(),
                    UiResourceConstant.AUTO_PLAY));
        }
        int autoPlaySettingStatus = mVehicleSettingsDetailPresenter.getAudioSettings(
                VsmServiceInterfaceConstants.Kind.AUTO_PLAY);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUTOPLAYSETTINGSTATUS, autoPlaySettingStatus);
        updateAutoPlaySettings(autoPlaySettingStatus);
        TraceLog.exitLog();
    }

    /**
     * @param autoPlayStatus : auto play status.
     * @brief Setting the current auto play status message.
     */
    public void updateAutoPlaySettings(int autoPlayStatus) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUTOPLAYSTATUS, autoPlayStatus);
        if (isAdded()) {
            switch (autoPlayStatus) {
                case VsmServiceInterfaceConstants.AutoPlayStatus.AUTO_PLAY_ON:
                    mButtonAutoPlayOn.setSelected(true);
                    mButtonAutoPlayOff.setSelected(false);
                    mLayoutAutoPlayOn.setSelected(true);
                    mLayoutAutoPlayOff.setSelected(false);
                    break;

                case VsmServiceInterfaceConstants.AutoPlayStatus.AUTO_PLAY_OFF:
                    mButtonAutoPlayOff.setSelected(true);
                    mButtonAutoPlayOn.setSelected(false);
                    mLayoutAutoPlayOn.setSelected(false);
                    mLayoutAutoPlayOff.setSelected(true);
                    break;
                default:
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_AUTO_PLAY_FRAGMENT_UNHANDLE_CLICK);
                    break;
            }
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_FRAGMENT_NOT_ADDED_TO_ACTIVITY);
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
                .SettingsViewId.AUTO_PLAY);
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
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_AUDIO_SETTING_VALUE, value);
        if (isAdded()) {
            updateView();
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_AUDIO_FRAGMENT_NOT_ADDED);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onBackKeyPress() {
        Log.d("AUTO_PLAY", "OnBack press");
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