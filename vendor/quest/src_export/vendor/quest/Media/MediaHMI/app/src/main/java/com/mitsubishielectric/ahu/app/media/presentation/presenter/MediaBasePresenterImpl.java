/**
 * @file        MediaBasePresenterImpl.java
 * @brief       This file contains the media base presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Base class for MediaPresenterImpl class.
 *          MediaBasePresenterImpl contains the base implementation for MediaPresenterImpl.
 */
public class MediaBasePresenterImpl implements IMediaBasePresenter {

    /**
     * variable to store object of IMediaBaseView
     */
    private IMediaBaseView mMediaBaseView;
    /**
     * variable to store object of IMediaBaseModel
     */
    private IMediaBaseModel mMediaBaseModel;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief MediaBasePresenterImpl constructor
     */
    public MediaBasePresenterImpl() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to initialize base presenter
     * @param mediaBaseView : object of IMediaBaseView
     * @param mediaBaseModel : object of IMediaBaseModel
     */
    public final void initBasePresenter(IMediaBaseView mediaBaseView, IMediaBaseModel mediaBaseModel) {
        mMediaBaseView = mediaBaseView;
        mMediaBaseModel = mediaBaseModel;
        TraceLog.log(Log.INFO, TAG, "MediaBasePresenterImpl initilization: >" + mMediaBaseView.getClass().getName());
    }

    /**
     * @brief Media base presenter start method
     */
    @Override
    public void start() {
        mMediaBaseModel.start();
    }

    /**
     * @brief Media base presenter stop method
     */
    @Override
    public void stop() {
        mMediaBaseModel.stop();
    }

    /**
     * @brief Method to get play status
     * @return int: play status
     */
    @Override
    public int getCurrentPlayStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaBaseModel.getCurrentPlayStatus();
    }

    /**
     * @brief Method to get radio station info
     * @return : StationInfo object.
     */
    @Override
    public StationInfo getRadioStationInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaBaseModel.getRadioStationInfo();
    }

    /**
     * @brief  Method used to fetch the siriusxmHmi ChannelData.
     * @return siriusxmHmi ChannelData : Object of SiriusxmHmiChannelData.
     */
    @Override
    public SiriusxmHmiChannelData getChannelContent() {
        return mMediaBaseModel.getChannelContent();
    }

    /**
     * @brief Method to get the listener of tune nobe browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.entryLog();
        mMediaBaseView.onTuneKnobBrowseEnter();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune nobe scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        mMediaBaseView.onTuneKnobScrolledRight(stepSize);
    }

    /**
     * @brief Method to get the listener of tune nobe scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        mMediaBaseView.onTuneKnobScrolledLeft(stepSize);
    }

    /**
     * @brief Method to get the listener of tune knob seek up long press.
     */
    @Override
    public void onSeekUpKeyLongPress() {
        mMediaBaseView.onSeekUpKeyLongPress();
    }

    /**
     * @brief Method to get the listener of tune knob seek up long press.
     */
    @Override
    public void onSeekDownKeyLongPress() {
        mMediaBaseView.onSeekDownKeyLongPress();
    }

    /**
     * @brief Method to get the listener of tune knob seek release.
     */
    @Override
    public void onSeekDownKeyRelease() {
        mMediaBaseView.onSeekDownKeyRelease();
    }

    /**
     * @brief Method to get the listener of preset button pressed.
     * @param index : Highlight index of preset.
     * @param stationIdInfo : StationIdInfo of the selected preset.
     * @param presetKey : Preset key of the selected preset.
     * @param band : Band of the selected preset.
     */
    @Override
    public void onPresetButtonPressed(int index, StationIdInfo stationIdInfo, int presetKey, int band) {
        mMediaBaseView.onPresetButtonPressed(index, stationIdInfo, presetKey, band);
    }

    /**
     * @brief Callback method to notify tune complete.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        mMediaBaseView.onTuneComplete(stationInfo);
    }

    /**
     * @brief  Method to get the current selected fragment.
     * @return int : current selected fragment.
     */
    @Override
    public int getCurrentFragment() {
        return mMediaBaseModel.getCurrentFragment();
    }

    /**
     * @brief Method to set the current selected fragment.
     * @param selectedFragment : current selected fragment.
     */
    @Override
    public void setCurrentFragment(int selectedFragment) {
        mMediaBaseModel.setCurrentFragment(selectedFragment);
    }

    /**
     * @brief  Method to get the active settings category id.
     * @return int : active settings category id.
     */
    @Override
    public int getSettingsActiveCategoryId() {
        return mMediaBaseModel.getSettingsActiveCategoryId();
    }

    /**
     * @brief Method to set the active settings category id.
     * @param activeCategoryId : active settings category id.
     */
    @Override
    public void setSettingsActiveCategoryId(int activeCategoryId) {
        mMediaBaseModel.setSettingsActiveCategoryId(activeCategoryId);
    }

    /**
     * @brief  Method to get the app active status.
     * @return int : returning app active status.
     */
    @Override
    public int getAppActiveStatus() {
        return mMediaBaseModel.getAppActiveStatus();
    }

    /**
     * @brief Method to set the app active status.
     * @param activeStatus : app active status..
     */
    @Override
    public void setAppActiveStatus(int activeStatus) {
        mMediaBaseModel.setAppActiveStatus(activeStatus);
    }

    /**
     * @brief Method for get Current source state info
     * @return SourceStateInfo: Current source state info
     */
    @Override
    public SourceStateInfo getCurrentSourceState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaBaseModel.getCurrentSourceState();
    }

    /**
     * @brief Method for get connection status
     * @param source : source type
     * @return int: connection status
     */
    @Override
    public int getConnectionStatus(int source) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaBaseModel.getConnectionStatus(source);
    }

    /**
     * @brief Method for get connection status
     * @param source : source type
     * @return int: device type
     */
    @Override
    public int getConnectedDeviceType(int source) {
        return mMediaBaseModel.getConnectedDeviceType(source);
    }


    /**
     * @brief method to get the last attached devicetype in specified Source.
     * @param sourceType : Source Type.
     * @return : connected deviceType.
     */
    @Override
    public int getLastAttachedDeviceType(int sourceType) {
        return mMediaBaseModel.getLastAttachedDeviceType(sourceType);
    }

    /**
     * @brief Method to get the current judgement state.
     * @param judgementType : judgement type value.
     */
    @Override
    public int getJudgementState(int judgementType) {
        return mMediaBaseModel.getJudgementState(judgementType);
    }

    /**
     * @brief Method to get the current judgement type.
     */
    @Override
    public int getJudgementType() {
        return mMediaBaseModel.getJudgementType();
    }

    /**
     * @brief Method to get the dd judgement state from service.
     * @param judgementType : judgement type value.
     */
    @Override
    public int getDdState(int judgementType) {
        return mMediaBaseModel.getDdState(judgementType);
    }

    /**
     * @brief Method to get the indexing status.
     * @return MediaIndexingStatus : Media indexing status.
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        return mMediaBaseModel.getIndexingStatus();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        mMediaBaseModel.playConfirmationTone(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current judgement state.
     * @param judgementType : judgement Type
     * @param restrictionState : State of Driver Distraction restricted/ non restricted
     */
    @Override
    public void onNotifyDdStateChanged(int judgementType, int restrictionState) {
        TraceLog.entryLog();
        mMediaBaseView.onNotifyDdStateChanged(judgementType, restrictionState);
        TraceLog.exitLog();
    }

    /**
     * @brief Driver Distraction restriction state changed
     * @param muteStatus : mute status
     */
    @Override
    public void onNotifyKeySenseMuteChanged(int muteStatus) {
        TraceLog.entryLog();
        mMediaBaseView.onNotifyKeySenseMuteChanged(muteStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief keysense volume limit changes
     * @param volumeLimitStatus : limit status
     * @param volumeLevel : volume level
     */
    @Override
    public void onNotifyKeySenseVolumeLimitChanged(int volumeLimitStatus, int volumeLevel) {
        TraceLog.entryLog();
        mMediaBaseView.onNotifyKeySenseVolumeLimitChanged(volumeLimitStatus, volumeLevel);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify emergency call status
     * @param emergencyCallStatus : Status of emergecy call
     */
    @Override
    public void notifyEmergencyCallStatus(int emergencyCallStatus) {
        TraceLog.entryLog();
        if (mMediaBaseView != null) {
            mMediaBaseView.notifyEmergencyCallStatus(emergencyCallStatus);
        } else {
            TraceLog.log(Log.INFO, TAG, "mediabaseview is null");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_PSR_IMPL_NFY_EMR_CALL_STS_VIEW_NULL);
        }
        TraceLog.log(Log.INFO, TAG, "notifyEmergencyCallStatus" + emergencyCallStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_PSR_IMPL_NFY_EMR_CALL_STS, emergencyCallStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Personal Account data updated
     * @param updateStatus : update status of personal account
     */
    @Override
    public void onNotifyPersonalAccountUpdated(int updateStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifyPersonalAccountUpdated");
        mMediaBaseView.onNotifyPersonalAccountUpdated(updateStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify dab presence changed
     */
    @Override
    public void notifyDabPresenceChanged() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notifyDabPresenceChanged : ");
        mMediaBaseView.notifyDabPresenceChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get vehicle configuration
     * @return VehicleConfig : vehicle config
     */
    @Override
    public VehicleConfig getVehicleConfiguration() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaBaseModel.getVehicleConfiguration();
    }

    /**
     * @brief method to get projection type
     * @param sourceType : source type
     * @return projectionType: usb1 projection type
     */
    @Override
    public int getProjectionType(int sourceType) {
        return mMediaBaseModel.getProjectionType(sourceType);
    }

    /**
     * @brief Method to request the state of audio ie,Mute On or Mute Off.
     * @return int : Mute state either mute on or mute off.
     */
    @Override
    public int requestRadioMuteState() {
        return mMediaBaseModel.requestRadioMuteState();
    }

    /**
     * @brief Method to changing the audio mute state.
     * @param state : Mute state either mute on or mute off.
     */
    @Override
    public void changeRadioMute(int state) {
        TraceLog.entryLog();
        mMediaBaseModel.changeRadioMute(state);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch the source.
     * @param sourceType : Source type.
     */
    @Override
    public void switchSource(int sourceType) {
        TraceLog.entryLog();
        mMediaBaseModel.switchSource(sourceType);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get AM setting information.
     * @return AmSettingInfo : returns AM setting information.
     */
    @Override
    public AmSettingInfo getAmSettingInfo() {
        return mMediaBaseModel.getAmSettingInfo();
    }

    /**
     * @brief  This method is called to get FM setting information.
     * @return FmSettingInfo : returns FM setting information.
     */
    @Override
    public FmSettingInfo getFmSettingInfo() {
        return mMediaBaseModel.getFmSettingInfo();
    }

    /**
     * @brief  Method used for getting the fm2 presence.
     * @return int: Returns the presence of fm2.
     */
    @Override
    public int getFm2Presence() {
        return mMediaBaseModel.getFm2Presence();
    }

    /**
     * @brief Method to check source is projection or not.
     * @param sourceType : type of the source.
     * @return true if source is projection else false.
     */
    @Override
    public boolean isProjection(int sourceType) {
        return mMediaBaseModel.isProjection(sourceType);
    }

    /**
     * @brief Method to check last connected source is projection or not.
     * @param sourceType : type of the source.
     * @return true if last source connected as projection else false.
     */
    @Override
    public boolean isLastProjectionSource(int sourceType) {
        return mMediaBaseModel.isLastProjectionSource(sourceType);
    }

    /**
     * @brief  Method to find the call status whether active or not.
     * @return EPhoneCallState : status of call.
     */
    @Override
    public int getPhoneCallActiveState() {
        return mMediaBaseModel.getPhoneCallActiveState();
    }

    /**
     * @brief Method to check projection source active status.
     * @return true if projection source active else false.
     */
    @Override
    public boolean isLastProjectionSourceActive() {
        return mMediaBaseModel.isLastProjectionSourceActive();
    }

    /**
     * @brief Method to set the sxm screen name for sxm notification.
     * @param sxmNotificationScreen : Screen name.
     */
    public void setSxmNotificationScreen(String sxmNotificationScreen) {
        TraceLog.entryLog();
        mMediaBaseModel.setSxmNotificationScreen(sxmNotificationScreen);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the sxm screen name for sxm notification.
     * @return String : Screen name.
     */
    public String getSxmNotificationScreen() {
        return mMediaBaseModel.getSxmNotificationScreen();
    }

    /**
     * @brief Function to notify top activity change
     * @param topActivity : top Activity
     */
    @Override
    public void notifyTopActivityChange(String topActivity)  {
        TraceLog.entryLog();
        mMediaBaseView.notifyTopActivityChange(topActivity);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the favorite bar visible status
     * @return boolean : returning favorite bar visible status
     */
    @Override
    public boolean getFavoriteBarVisibility() {
        return mMediaBaseModel.getFavoriteBarVisibility();
    }

    /**
     * @brief Method to set the favorite bar visible status
     * @param visibility : favorite bar visible status
     */
    @Override
    public void setFavoriteBarVisibility(boolean visibility) {
        mMediaBaseModel.setFavoriteBarVisibility(visibility);
    }

    /**
     * @brief Method to check whether the source is supported.
     * @param sourceType : source type
     * @return true if the source supports projection else false.
     */
    @Override
    public boolean isProjectionSupportedSource(int sourceType) {
        return mMediaBaseModel.isProjectionSupportedSource(sourceType);
    }

    /**
     * @brief Method to change to projection source when offline.
     * @param sourceType : source type.
     */
    @Override
    public void changeAudioSource(int sourceType) {
        mMediaBaseModel.changeAudioSource(sourceType);
    }

    /**
     * @brief This Method is notified when radio personal account ready.
     */
    @Override
    public void onRadioPersonalAccountReady() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onRadioPersonalAccountReady");
        mMediaBaseView.onRadioPersonalAccountReady();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for getting the radio personal account status.
     * @return boolean: Returns the radio personal account status.
     */
    @Override
    public boolean getRadioPersonalAccountStatus() {
        boolean status  = mMediaBaseModel.getRadioPersonalAccountStatus();
        TraceLog.log(Log.INFO, TAG, "getRadioPersonalAccountStatus" + status);
        return status;
    }

    /**
     * @brief  Method used for getting the emergency call status.
     * @return int: Returns the emergency call status.
     */
    @Override
    public int getEmergencyCallStatus() {
        TraceLog.entryLog();
        int emergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;
        if (mMediaBaseModel != null) {
            emergencyCallStatus = mMediaBaseModel.getEmergencyCallStatus();
        } else {
            TraceLog.log(Log.INFO, TAG, "getEmergencyCallStatus: basemodel is null");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_PSR_IMPL_GET_EMR_CALL_STS_MODEL_NULL);
        }
        TraceLog.log(Log.INFO, TAG, "getEmergencyCallStatus" + emergencyCallStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_PSR_IMPL_GET_EMR_CALL_STS, emergencyCallStatus);
        TraceLog.exitLog();
        return  emergencyCallStatus;
    }

    /**
     * @brief Method to show energency call active popup
     * @param moduleType : Module type
     */
    @Override
    public void showEmergencyCallActivePopup(int moduleType) {
        TraceLog.entryLog();
        if (mMediaBaseModel != null) {
            mMediaBaseModel.showEmergencyCallActivePopup(moduleType);
        } else {
            TraceLog.log(Log.INFO, TAG, "showEmergencyCallActivePopup: basemodel is null");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_PSR_IMPL_SHW_EMR_CALL_POPUP_MODEL_NULL);
        }
        TraceLog.log(Log.INFO, TAG, "showEmergencyCallActivePopup" + moduleType);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_PSR_IMPL_SHW_EMR_CALL_POPUP, moduleType);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get current top activity information.
     * @return int : returning current top activity.
     */
    public int getTopActivity() {
        TraceLog.entryLog();
        int topActivity = Constants.ScreenName.HOME;
        if (mMediaBaseModel != null) {
            topActivity = mMediaBaseModel.getTopActivity();
        } else {
            TraceLog.log(Log.INFO, TAG, "getTopActivity: basemodel is null");
        }
        TraceLog.exitLog();
        return topActivity;
    }

    /**
     * @brief Method to check if btsa supported devices present
     * @return boolean: true if btsa supported devices present else false
     */
    @Override
    public boolean isBtPairedDeviceAvailable() {
        return mMediaBaseModel.isBtPairedDeviceAvailable();
    }

    /**
     * @brief Method to get the listener of HK back button.
     */
    @Override
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        mMediaBaseView.onBackButtonPressed();
        TraceLog.log(Log.INFO, TAG, "MediaBasePresenterImpl : onBackButtonPress  delagated -->"
                + mMediaBaseView.getClass().getName());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe hardkey back button.
     */
    @Override
    public void subscribeHkBackBtn() {
        TraceLog.entryLog();
        mMediaBaseModel.subscribeHkBackBtn();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Unsubscribe hardkey back button.
     */
    @Override
    public void unsubscribeHkBackBtn() {
        TraceLog.entryLog();
        mMediaBaseModel.unsubscribeHkBackBtn();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe External Key.
     */
    @Override
    public void registerExtInputKey() {
        TraceLog.entryLog();
        mMediaBaseModel.registerExtInputKey();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Unsubscribe External Key.
     */
    @Override
    public void unRegisterExtInputKey() {
        TraceLog.entryLog();
        mMediaBaseModel.unRegisterExtInputKey();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify screen off status.
     * @param isScreenOff : screen OFF/ON status
     *                    TRUE  : Screen ON
     *                    FALSE : Screen OFF
     */
    @Override
    public void notifyScreenOffChange(boolean isScreenOff) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MediaBasePresenterImpl : notifyScreenOffChange ");
        mMediaBaseView.notifyScreenOffStatus(isScreenOff);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current Keysense status.
     * @return int : Current Keysense status.
     */
    @Override
    public int getKeySenseMuteStatus() {
        return mMediaBaseModel.getKeySenseMuteStatus();
    }

    /**
     * @brief Function to Show keysense popup
     */
    @Override
    public void showKeySenseEntertainmentPopup() {
        mMediaBaseModel.showKeySenseEntertainmentPopup();
    }

    /**
     * @brief Method is check alexa link status
     */
    @Override
    public boolean isAlexaLinked() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaBaseModel.isAlexaLinked();
    }

    /**
     * @brief Method to notify auth state status
     * @param authState : authState
     */
    @Override
    public void onNotifyAuthStateChange(boolean authState) {
        TraceLog.entryLog();
        mMediaBaseView.onNotifyAuthStateChange(authState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify auth state status
     * @param alexaPresence : alexa presence
     */
    @Override
    public void onNotifyAlexaPresenceChange(int alexaPresence) {
        TraceLog.entryLog();
        mMediaBaseView.onNotifyAlexaPresenceChange(alexaPresence);
        TraceLog.exitLog();
    }
}
