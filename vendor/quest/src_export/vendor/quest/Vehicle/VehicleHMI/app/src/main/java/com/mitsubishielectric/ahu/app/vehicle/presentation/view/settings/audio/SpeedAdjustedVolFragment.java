/**
 * @file SpeedAdjustedVolFragment.java
 * @brief SpeedAdjustedVolFragment loads view for Speed Adjusted volume Setting.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio;

import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.TAG;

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
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;


/**
 * @brief Implementation for SpeedAdjustedVolFragment class.
   SpeedAdjustedVolFragment class contains the implementation for
   fixing speed adjusted volume level
 */
public class SpeedAdjustedVolFragment extends Fragment implements View.OnClickListener,
        IAudioSettingsView, IRootUpdater {
    /**
     * String to store trace tag string.
     */
    private static final String TAG = VehicleHmiConstants.TAG;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

    /**
     * Variable to store back button image.
     */
    private ImageView mBtnBackButton;
    /**
     * TextView for speed adjusted volume title.
     */
    private TextView mSpeedAdjustedVolumeTitle;

    /**
     * View for selected volume level off.
     */
    private View mSpeedOffView;
    /**
     * View for selected volume level one.
     */
    private View mSpeedOneView;
    /**
     * View for selected volume level two.
     */
    private View mSpeedTwoView;
    /**
     * View for selected volume level three.
     */
    private View mSpeedThreeView;
    /**
     * image for selected volume level off.
     */
    private ImageView mSpeedOffimage;
    /**
     * image for selected volume level one.
     */
    private ImageView mSpeedOneimage;
    /**
     * image for selected volume level two.
     */
    private ImageView mSpeedTwoimage;
    /**
     * image for selected volume level three.
     */
    private ImageView mSpeedThreeimage;

    /**
     * Instance of ScreenResolution.
     */
    private ScreenResolution mScreenResolution;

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
        View view = inflater.inflate(R.layout.fragment_speed_adjusted_vol, container,
                false);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mBtnBackButton = view.findViewById(R.id.image_back_button);
        mSpeedAdjustedVolumeTitle = view.findViewById(R.id.text_settings_item_title);

        if (mLoggerInstance == null) {
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        }
        mScreenResolution = ScreenResolution.getInstance(getContext());
        mSpeedOneimage = view.findViewById(R.id.image_speed_one);
        mSpeedTwoimage = view.findViewById(R.id.image_speed_two);
        mSpeedThreeimage = view.findViewById(R.id.image_speed_three);

        mHeaderLayout = view.findViewById(R.id.frame_layout_settings_common_title);
        if (mBtnBackButton != null) {
            mBtnBackButton.setOnClickListener(this);
        }
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();

        if (!(mScreenSize
                == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR || mScreenSize
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
            mSpeedOffView = view.findViewById(R.id.view_speed_off);
            mSpeedOneView = view.findViewById(R.id.view_speed_one);
            mSpeedTwoView = view.findViewById(R.id.view_speed_two);
            mSpeedThreeView = view.findViewById(R.id.view_speed_three);
            mSpeedOffView.setSelected(true);
            mSpeedOffView.setEnabled(true);

            if (mHeaderLayout != null) {
                if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                    mHeaderLayout.setVisibility(View.GONE);
                } else {
                    mHeaderLayout.setVisibility(View.VISIBLE);
                }
            }
        } else {
            mHeaderLayout.setVisibility(View.GONE);
            mSpeedOffimage = view.findViewById(R.id.image_speed_off);
        }


        TextView speedAdjustedVolumeText = view.findViewById(R.id.text_speed_adjusted_vol);
        speedAdjustedVolumeText.setText(Util.getStringResource(view.getContext(),
                UiResourceConstant.SPEED_ADJUSTED_VOL_TEXT));

        TextView speedAdjustedVolumeOff = view.findViewById(R.id.text_speed_adjusted_vol_off);
        speedAdjustedVolumeOff.setText(Util.getStringResource(view.getContext(),
                UiResourceConstant.SPEED_ADJUSTED_VOL_OFF));

        TextView speedAdjustedVolumeOne = view.findViewById(R.id.text_speed_adjusted_vol_one);
        speedAdjustedVolumeOne.setText(Util.getStringResource(view.getContext(),
                UiResourceConstant.SPEED_ADJUSTED_VOL_ONE));

        TextView speedAdjustedVolumeTwo = view.findViewById(R.id.text_speed_adjusted_vol_two);
        speedAdjustedVolumeTwo.setText(Util.getStringResource(view.getContext(),
                UiResourceConstant.SPEED_ADJUSTED_VOL_TWO));

        TextView speedAdjustedVolumeThree = view.findViewById(R.id.text_speed_adjusted_vol_three);
        speedAdjustedVolumeThree.setText(Util.getStringResource(view.getContext(),
                UiResourceConstant.SPEED_ADJUSTED_VOL_THREE));

        RelativeLayout speedLevelOffLayout = view.findViewById(R.id.relative_layout_speed_off);
        speedLevelOffLayout.setOnClickListener(this);
        RelativeLayout speedLevelOneLayout = view.findViewById(R.id.relative_layout_speed_one);
        speedLevelOneLayout.setOnClickListener(this);
        RelativeLayout speedLevelTwoLayout = view.findViewById(R.id.relative_layout_speed_two);
        speedLevelTwoLayout.setOnClickListener(this);
        RelativeLayout speedLevelThreeLayout = view.findViewById(R.id.relative_layout_speed_three);
        speedLevelThreeLayout.setOnClickListener(this);




        TraceLog.exitLog();
        return view;
    }

    /**
     * @param view object of view.
     * @brief Speed level click listeners for the class.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SPEED_ADJUSTED_VOLUME_ID,
                view.getId());
        int viewId = view.getId();
        if (viewId == R.id.image_back_button) {
            subscribeExternalKeyListner();
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mVehicleSettingsDetailPresenter.setBackButtonPressed();
            }
            mVehicleSettingsDetailPresenter.updateView();
        } else if (viewId == R.id.relative_layout_speed_off) {
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .SPEED_ADJUSTED_VOLUME, VsmServiceInterfaceConstants
                    .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
        } else if (viewId == R.id.relative_layout_speed_one) {
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .SPEED_ADJUSTED_VOLUME, VsmServiceInterfaceConstants
                    .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE);
        } else if (viewId == R.id.relative_layout_speed_two) {
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .SPEED_ADJUSTED_VOLUME, VsmServiceInterfaceConstants
                    .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO);
        } else if (viewId == R.id.relative_layout_speed_three) {
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .SPEED_ADJUSTED_VOLUME, VsmServiceInterfaceConstants
                    .SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SPEED_ADJUST_FRAGMENT_NOT_ADDED_CLICK_UNHANDLE);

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
        updateView();
        mVehicleSettingsDetailPresenter.startObserver();
        unSubscribeExternalKeyListner();
        ExternalInputKeyServiceInterfaceManager.getInstance().setHardKeyBackPress(VehicleHmiConstants
                .SettingsViewId.SPEED_ADJUSTED_VOLUME);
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
     * @param id    : property Id.
     * @param value : updated value.
     * @brief Method to update the value when notify called from service.
     */
    @Override
    public void updateAudioSettingValue(int id, int value) {
        TraceLog.entryLog();
        if (isAdded()) {
            updateView();
        } else {
            if (mLoggerInstance == null) {
                mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
            }
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SPEED_ADJUST_FRAGMENT_NOT_ADDED);

        }
        TraceLog.exitLog();
    }

    @Override
    public void onBackKeyPress() {
        subscribeExternalKeyListner();
        mVehicleSettingsDetailPresenter.updateView();
    }

    /**
     * @brief Method to set SpeedAdjustedVolume off.
     */
    private void setSpeedLevelOff() {
        TraceLog.entryLog();

        if (mSpeedOneimage != null && mSpeedTwoimage != null && mSpeedThreeimage != null) {
            mSpeedOneimage.clearColorFilter();
            mSpeedTwoimage.clearColorFilter();
            mSpeedThreeimage.clearColorFilter();
            int screenSize = getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mSpeedOneimage.setEnabled(true);
                mSpeedOneimage.setSelected(false);
                mSpeedOneView.setEnabled(true);
                mSpeedOneView.setSelected(false);
                mSpeedTwoimage.setEnabled(true);
                mSpeedTwoimage.setSelected(false);
                mSpeedTwoView.setEnabled(true);
                mSpeedTwoView.setSelected(false);
                mSpeedThreeimage.setEnabled(true);
                mSpeedThreeimage.setSelected(false);
                mSpeedThreeView.setEnabled(true);
                mSpeedThreeView.setSelected(false);
            } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                if (mSpeedOffimage != null) {
                    mSpeedOffimage.setEnabled(true);
                    mSpeedOffimage.setSelected(true);
                    mSpeedOneimage.setEnabled(true);
                    mSpeedOneimage.setSelected(false);
                    mSpeedTwoimage.setEnabled(true);
                    mSpeedTwoimage.setSelected(false);
                    mSpeedThreeimage.setEnabled(true);
                    mSpeedThreeimage.setSelected(false);
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "setSpeedLevelOff: Unknown Screen Size");
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method to set SpeedAdjustedVolume level one.
     */
    private void setSpeedLevelOne() {
        TraceLog.entryLog();
        if (mSpeedOneimage != null && mSpeedTwoimage != null && mSpeedThreeimage != null) {
            int screenSize = getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mSpeedOneimage.setEnabled(true);
                mSpeedOneimage.setSelected(true);
                mSpeedOneView.setEnabled(true);
                mSpeedOneView.setSelected(true);
                mSpeedTwoimage.setEnabled(true);
                mSpeedTwoimage.setSelected(false);
                mSpeedTwoView.setEnabled(true);
                mSpeedTwoView.setSelected(false);
                mSpeedThreeimage.setEnabled(true);
                mSpeedThreeimage.setSelected(false);
                mSpeedThreeView.setEnabled(true);
                mSpeedThreeView.setSelected(false);
            } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                if (mSpeedOffimage != null) {
                    mSpeedOffimage.setEnabled(true);
                    mSpeedOffimage.setSelected(false);
                    mSpeedOneimage.setEnabled(true);
                    mSpeedOneimage.setSelected(true);
                    mSpeedTwoimage.setEnabled(true);
                    mSpeedTwoimage.setSelected(false);
                    mSpeedThreeimage.setEnabled(true);
                    mSpeedThreeimage.setSelected(false);
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "setSpeedLevelOne: Unknown Screen Size");
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method to set SpeedAdjustedVolume level two.
     */
    private void setSpeedLevelTwo() {
        TraceLog.entryLog();
        if (mSpeedOneimage != null && mSpeedTwoimage != null && mSpeedThreeimage != null) {
            int screenSize = getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mSpeedOneimage.setEnabled(true);
                mSpeedOneimage.setSelected(true);
                mSpeedOneView.setEnabled(true);
                mSpeedOneView.setSelected(true);
                mSpeedTwoimage.setEnabled(true);
                mSpeedTwoimage.setSelected(true);
                mSpeedTwoView.setEnabled(true);
                mSpeedTwoView.setSelected(true);
                mSpeedThreeimage.setEnabled(true);
                mSpeedThreeimage.setSelected(false);
                mSpeedThreeView.setEnabled(true);
                mSpeedThreeView.setSelected(false);

            } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                if (mSpeedOffimage != null && mSpeedOneimage != null) {
                    mSpeedOffimage.setEnabled(true);
                    mSpeedOffimage.setSelected(false);
                    mSpeedOneimage.setEnabled(true);
                    mSpeedOneimage.setSelected(false);
                    mSpeedTwoimage.setEnabled(true);
                    mSpeedTwoimage.setSelected(true);
                    mSpeedThreeimage.setEnabled(true);
                    mSpeedThreeimage.setSelected(false);
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "setSpeedLevelTwo: Unknown Screen Size");
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method to set SpeedAdjustedVolume level three.
     */
    private void setSpeedLevelThree() {
        TraceLog.entryLog();
        if (mSpeedOneimage != null && mSpeedTwoimage != null && mSpeedThreeimage != null) {
            int screenSize = getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mSpeedOneimage.setEnabled(true);
                mSpeedOneimage.setSelected(true);
                mSpeedOneView.setEnabled(true);
                mSpeedOneView.setSelected(true);
                mSpeedTwoimage.setEnabled(true);
                mSpeedTwoimage.setSelected(true);
                mSpeedTwoView.setEnabled(true);
                mSpeedTwoView.setSelected(true);
                mSpeedThreeimage.setEnabled(true);
                mSpeedThreeimage.setSelected(true);
                mSpeedThreeView.setEnabled(true);
                mSpeedThreeView.setSelected(true);
            } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                if (mSpeedOffimage != null && mSpeedOneimage != null && mSpeedTwoimage != null) {
                    mSpeedOffimage.setEnabled(true);
                    mSpeedOffimage.setSelected(false);
                    mSpeedOneimage.setEnabled(true);
                    mSpeedOneimage.setSelected(false);
                    mSpeedTwoimage.setEnabled(true);
                    mSpeedTwoimage.setSelected(false);
                    mSpeedThreeimage.setEnabled(true);
                    mSpeedThreeimage.setSelected(true);
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "setSpeedLevelThree: Unknown Screen Size");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the Fragment based on the current settings value.
     */
    private void updateView() {
        TraceLog.entryLog();
        if (mSpeedAdjustedVolumeTitle != null) {
            mSpeedAdjustedVolumeTitle.setText(Util.getStringResource(getContext(),
                    UiResourceConstant.SPEED_ADJUSTED_VOLUME));
        }
        int currentSpeedAdjustedVolLevel = mVehicleSettingsDetailPresenter.getAudioSettings(
                VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MCURRENTSPEEDADJUSTEDVOLLEVEL, currentSpeedAdjustedVolLevel);

        setSelectedVolumeLevel(currentSpeedAdjustedVolLevel);

        TraceLog.exitLog();
    }

    /**
     * @param volumeLevel : object of speed adjusted volume level.
     * @brief Method to set selected volume level in view.
     */
    private void setSelectedVolumeLevel(int volumeLevel) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MVOLUMELEVEL, volumeLevel);
        switch (volumeLevel) {
            case VsmServiceInterfaceConstants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF:
                setSpeedLevelOff();
                break;
            case VsmServiceInterfaceConstants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE:
                setSpeedLevelOne();
                break;
            case VsmServiceInterfaceConstants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO:
                setSpeedLevelTwo();
                break;
            case VsmServiceInterfaceConstants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE:
                setSpeedLevelThree();
                break;
            default:
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_SPEED_ADJUST_DEFAULT_VALUE_UNHANDLE);

                break;
        }
        TraceLog.exitLog();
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

    private int getScreenSize() {
        TraceLog.entryLog();
        int screenSize = mScreenResolution.getScreenSize();
        TraceLog.log(Log.INFO, TAG, "screenSize : " + screenSize);
        TraceLog.exitLog();
        return screenSize;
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

