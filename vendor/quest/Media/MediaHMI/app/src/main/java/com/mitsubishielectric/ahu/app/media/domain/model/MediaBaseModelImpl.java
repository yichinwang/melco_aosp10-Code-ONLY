/**
 * @file        MediaBaseModelImpl.java
 * @brief       This file contains the base model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.SbrInfoKey.SBR_MUTE_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.VolumeLimitInfoKey.VOLUME_LIMIT_LEVEL;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.VolumeLimitInfoKey.VOLUME_LIMIT_STATUS;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.Observer;
import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * @brief Implementation for MediaBaseModelImpl class.
 *        MediaBaseModelImpl contains the base implementations required for Media Model.
 */
public class MediaBaseModelImpl extends Observer implements IMediaBaseModel {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Variable to store object of IMediaBasePresenter class
     */
    private IMediaBasePresenter mMediaBasePresenter;
    /**
     * Array for storing events
     */
    private ArrayList<Integer> mEventList = new ArrayList<>();

    /**
     * Variable to store the object of LogUtility.
     */
    private LogUtility mLogUtility;

    /**
     * @brief MediaBaseModelImpl constructor
     */
    public MediaBaseModelImpl() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief This method is used to register the observer of event
     */
    @Override
    public void start() {
        if (mEventList != null) {
            for (Integer event : mEventList) {
                Subject observable = getEventObservable(event);
                if (observable != null) {
                    observable.register(this);
                    TraceLog.log(Log.DEBUG, TAG, "Event registered : " + event);
                }
            }
        }
    }

    /**
     * @brief This method is used to unregister the observer of event
     */
    @Override
    public void stop() {
        if (mEventList != null) {
            for (Integer event : mEventList) {
                Subject observable = getEventObservable(event);
                if (observable != null) {
                    observable.unregister(this);
                    TraceLog.log(Log.DEBUG, TAG, "Event unregistered : " + event);
                }
            }
        }
    }

    /**
     * @brief Method which notifies the observed events.
     * @param event : service event notification.
     * @param data : service event data.
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_MODEL_NOTIFY_EVENT, event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_BROWSE_ENTER:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TUNE_KNOB_BROWSE_ENTER");
                mMediaBasePresenter.onTuneKnobBrowseEnter();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SCROLL_RIGHT:
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_MDL_IMPL_NFY_TUNE_KNOB_SCROLL_RIGHT);
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TUNE_KNOB_SCROLL_RIGHT");
                mMediaBasePresenter.onTuneKnobScrolledRight((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_LONG_PRESS_SEEK_UP:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TUNE_KNOB_LONG_PRESS_SEEK_UP");
                mMediaBasePresenter.onSeekUpKeyLongPress();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_LONG_PRESS_SEEK_DOWN:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TUNE_KNOB_LONG_PRESS_SEEK_DOWN");
                mMediaBasePresenter.onSeekDownKeyLongPress();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SEEK_RELEASE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TUNE_KNOB_LONG_PRESS_SEEK_RELEASE");
                mMediaBasePresenter.onSeekDownKeyRelease();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SCROLL_LEFT:
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_MDL_IMPL_NFY_TUNE_KNOB_SCROLL_LEFT);
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TUNE_KNOB_SCROLL_LEFT");
                mMediaBasePresenter.onTuneKnobScrolledLeft((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_ADVANCE_PRESSED:
                mMediaBasePresenter.onPresetButtonPressed((int) data, null,
                        MediaConstants.INVALID_POSITION, MediaConstants.INVALID_POSITION);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE:
                mMediaBasePresenter.onTuneComplete((StationInfo) data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE");
                HashMap map = (HashMap) data;
                int judgementType = (int) map.get(MediaConstants.KEY_DD_TYPE);
                int judgementState = (int) map.get(MediaConstants.KEY_DD_STATUS);
                getMediaHmiData().setJudgementState(judgementState, judgementType);
                mMediaBasePresenter.onNotifyDdStateChanged(judgementType, judgementState);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_KEY_SENSE_ENTMT_MUTE_STATE:
                HashMap<String, Integer> sbrInfo = (HashMap<String, Integer>) data;
                int muteStatus = sbrInfo.get(SBR_MUTE_STATUS);
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_KEY_SENSE_ENTMT_MUTE_STATE");
                mMediaBasePresenter.onNotifyKeySenseMuteChanged(muteStatus);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_KEY_SENSE_VOL_LIMIT:
                HashMap<String, Integer> volumeLimitInfo = (HashMap<String, Integer>) data;
                int volumeLimitStatus = volumeLimitInfo.get(VOLUME_LIMIT_STATUS);
                int volumeLimitLevel = volumeLimitInfo.get(VOLUME_LIMIT_LEVEL);
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_KEY_SENSE_VOL_LIMIT");
                mMediaBasePresenter.onNotifyKeySenseVolumeLimitChanged(volumeLimitStatus, volumeLimitLevel);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_EMERGENCY_CALL_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_EMERGENCY_CALL_STATUS");
                if (data != null) {
                    int emergencyCallStatus = (int) data;
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_MDL_IMPL_NFY_EMR_CALL, emergencyCallStatus);
                    mMediaBasePresenter.notifyEmergencyCallStatus(emergencyCallStatus);
                } else {
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_MDL_IMPL_NFY_EMR_CALL_OBJ, "data is null");
                    TraceLog.log(Log.INFO, TAG, "Data is null");
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DAB_PRESENCE_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_DAB_PRESENCE_CHANGED");
                boolean dabPresence = (boolean) data;
                if (getVehicleConfiguration() != null) {
                    getVehicleConfiguration().setDabPresence(dabPresence);
                    mMediaBasePresenter.notifyDabPresenceChanged();
                } else {
                    TraceLog.log(Log.INFO, TAG, "getVehicleConfiguration is null ");
                }
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PERSONAL_ACCOUNT_UPDATE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_PERSONAL_ACCOUNT_UPDATE");
                getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(true);
                mMediaBasePresenter.onNotifyPersonalAccountUpdated((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TOP_ACTIVITY_CHANGE:
                String topActivity = (String) data;
                TraceLog.log(Log.INFO, TAG, "message Received AIDL_NOTIFY_TOP_ACTIVITY_CHANGE " + topActivity);
                mMediaBasePresenter.notifyTopActivityChange(topActivity);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PERSONAL_ACCOUNT_READY:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_RADIO_PERSONAL_ACCOUNT_READY");
                mMediaBasePresenter.onRadioPersonalAccountReady();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_BACK_BUTTON_EVENT:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_BACK_BUTTON_EVENT");
                mMediaBasePresenter.onBackButtonPressed();
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SCREEN_OFF:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SCREEN_OFF");
                boolean isScreenOff = (boolean) data;
                mMediaBasePresenter.notifyScreenOffChange(isScreenOff);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTH_STATE_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_AUTH_STATE_CHANGED");
                boolean authState = (boolean) data;
                mMediaBasePresenter.onNotifyAuthStateChange(authState);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_ALEXA_PRESENCE_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_ALEXA_PRESENCE_CHANGED");
                int alexaPresence = (int) data;
                if (getVehicleConfiguration() != null) {
                    getVehicleConfiguration().setAlexaPresence(alexaPresence);
                    mMediaBasePresenter.onNotifyAlexaPresenceChange(alexaPresence);
                } else {
                    TraceLog.log(Log.INFO, TAG, "getVehicleConfiguration is null ");
                }
                break;

            default:
                TraceLog.log(Log.ERROR, TAG, "Event not handled");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get last received event data
     * @param event : service event
     * @return Object : service event data
     */
    @Override
    public Object getEventData(int event) {
        return getServiceEventManager().getEventData(event);
    }

    /**
     * @brief Method for set data associated with an event
     * @param event : service event
     * @param data : service event data
     */
    @Override
    public void setEventData(int event, Object data) {
        getServiceEventManager().setEventData(event, data);
    }

    /**
     * @brief Method for get observable
     * @param event : service event
     * @return Subject : event observable
     */
    @Override
    public Subject getEventObservable(int event) {
        return getServiceEventManager().getObservable(event);
    }

    /**
     * @brief Method to get Service Interface Manager
     * @return ServiceInterfaceManager : object of ServiceInterfaceManager
     */
    @Override
    public ServiceInterfaceManager getServiceInterfaceManager() {
        return ServiceInterfaceManager.getInstance();
    }

    /**
     * @brief Method to get Service Interface Manager
     * @return ServiceEventManager : object of ServiceEventManager
     */
    @Override
    public ServiceEventManager getServiceEventManager() {
        return ServiceInterfaceManager.getInstance().getServiceEventManager();
    }

    /**
     * @brief Method to get Media HMI Service Interface
     * @return MediaHmiServiceInterface : object of MediaHmiServiceInterface
     */
    @Override
    public MediaHmiServiceInterface getMediaHmiServiceInterface() {
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface();
    }

    /**
     * @brief Method to get Media HMI Settings Service Interface
     * @return MediaHmiSettingsServiceInterface : object of MediaHmiSettingsServiceInterface
     */
    @Override
    public MediaHmiSettingsServiceInterface getMediaHmiSettingsServiceInterface() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance().getMediaHmiSettingsServiceInterface();
    }

    /**
     * @brief Method to get Media Hmi Data object
     * @return MediaHmiData : object of MediaHmiData
     */
    public MediaHmiData getMediaHmiData() {
        return getServiceInterfaceManager().getMediaHmiData();
    }

    /**
     * @brief Method to get radio hmi data object
     * @return RadioHmiData : object of RadioHmiData
     */
    public RadioHmiData getRadioHmiData() {
        return getServiceInterfaceManager().getRadioHmiData();
    }

    /**
     * @brief Method to get SiriusxmHmiData object
     * @return SiriusxmHmiData : object of SiriusxmHmiData
     */
    public SiriusxmHmiData getSiriusxmHmiData() {
        return getServiceInterfaceManager().getSiriusHmiData();
    }

    /**
     * @brief Method to initialize base model.
     * @param mediaBasePresenter : instance of IMediaBasePresenter interface.
     */
    public final void initBaseModel(IMediaBasePresenter mediaBasePresenter) {
        mMediaBasePresenter = mediaBasePresenter;
        // Register the events to be observed
        TraceLog.log(Log.DEBUG, TAG, "Events add start");
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_BROWSE_ENTER);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SCROLL_RIGHT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SCROLL_LEFT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_LONG_PRESS_SEEK_UP);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_LONG_PRESS_SEEK_DOWN);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_KNOB_SEEK_RELEASE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DRIVER_DISTRACTION_TYPE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PERSONAL_ACCOUNT_UPDATE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TOP_ACTIVITY_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_PERSONAL_ACCOUNT_READY);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_EMERGENCY_CALL_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_ADVANCE_PRESSED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DAB_PRESENCE_CHANGED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BACK_BUTTON_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SCREEN_OFF);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_KEY_SENSE_ENTMT_MUTE_STATE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_KEY_SENSE_VOL_LIMIT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTH_STATE_CHANGED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_ALEXA_PRESENCE_CHANGED);
        TraceLog.log(Log.DEBUG, TAG, "Events add complete");
    }

    /**
     * @brief Observe event method
     * @param event : service event
     */
    public final void observeEvent(int event) {
        mEventList.add(event);
        TraceLog.log(Log.DEBUG, TAG, "Event added  : " + event);
    }

    /**
     * @brief Default method to get current source state from service
     * @return SourceStateInfo : current source info
     */
    @Override
    public SourceStateInfo getCurrentSourceState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiData().getCurrentSourceStateData();
    }

    /**
     * @brief Default method to get connection status from service
     * @param source : source
     * @return int : connection status
     */
    @Override
    public int getConnectionStatus(int source) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiData().getConnectionStatusData(source);
    }

    /**
     * @brief Method to show energency call active popup
     * @param moduleType : Module type
     */
    @Override
    public void showEmergencyCallActivePopup(int moduleType) {
        TraceLog.entryLog();
        MediaHmiServiceInterface mediaHmiServiceInterface = getMediaHmiServiceInterface();
        if (mediaHmiServiceInterface != null) {
            mediaHmiServiceInterface.showEmergencyCallActivePopup(moduleType);
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_MDL_IMPL_SHW_EMR_CALL_POPUP_HMI_SRV_INF_NULL);
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_MDL_IMPL_SHW_EMR_CALL_POPUP, moduleType);
        TraceLog.log(Log.INFO, TAG, "showEmergencyCallActivePopup" + moduleType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get object of RadioHmiServiceInterface class.
     * @return RadioHmiServiceInterface : object of RadioHmiServiceInterface
     */
    @Override
    public RadioHmiServiceInterface getRadioHmiServiceInterface() {
        return ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface();
    }

    /**
     * @brief Method to get station info object.
     * @return  : StationInfo object
     */
    @Override
    public StationInfo getRadioStationInfo() {
        return getRadioHmiServiceInterface().getCurrentStationInfo();
    }

    /**
     * @brief  Method used to fetch the siriusxmHmi ChannelData.
     * @return siriusxmHmi ChannelData : Object of SiriusxmHmiChannelData.
     */
    @Override
    public SiriusxmHmiChannelData getChannelContent() {
        return null;
    }

    /**
     * @brief Method to get object of SiriusxmHmiServiceInterface class.
     * @return SiriusxmHmiServiceInterface : object of SiriusxmHmiServiceInterface
     */
    @Override
    public SiriusxmHmiServiceInterface getSiriusxmHmiServiceInterface() {
        return ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface();
    }

    /**
     * @brief  Method to get the current selected fragment.
     * @return int : current selected fragment.
     */
    @Override
    public int getCurrentFragment() {
        return getMediaHmiData().getCurrentFragment();
    }

    /**
     * @brief Method to set the current selected fragment.
     * @param selectedFragment : current selected fragment.
     */
    @Override
    public void setCurrentFragment(int selectedFragment) {
        getMediaHmiData().setCurrentFragment(selectedFragment);
    }

    /**
     * @brief  Method to get the active settings category id.
     * @return int : active settings category id.
     */
    @Override
    public int getSettingsActiveCategoryId() {
        return getMediaHmiData().getSettingsActiveCategoryId();
    }

    /**
     * @brief Method to set the active settings category id.
     * @param activeCategoryId : active settings category id.
     */
    @Override
    public void setSettingsActiveCategoryId(int activeCategoryId) {
        getMediaHmiData().setSettingsActiveCategoryId(activeCategoryId);
    }

    /**
     * @brief  Method to get the app active status.
     * @return int : returning app active status.
     */
    @Override
    public int getAppActiveStatus() {
        return getMediaHmiData().getAppActiveStatus();
    }

    /**
     * @brief Method to set the app active status.
     * @param activeStatus : app active status..
     */
    @Override
    public void setAppActiveStatus(int activeStatus) {
        getMediaHmiData().setAppActiveStatus(activeStatus);
    }

    /**
     * @brief Method for get connection status
     * @param source : source type
     * @return int: device type
     */
    @Override
    public int getConnectedDeviceType(int source) {
        return getMediaHmiData().getConnectedDeviceType(source);
    }

    /**
     * @brief method to get the last attached devicetype in specified Source.
     * @param sourceType : Source Type.
     * @return : connected deviceType.
     */
    @Override
    public int getLastAttachedDeviceType(int sourceType) {
        return getMediaHmiServiceInterface().getLastAttachedDeviceType(sourceType);
    }

    /**
     * @brief Method to get driver distraction judgement state
     * @param judgementType : represent type of judgement
     */
    @Override
    public int getJudgementState(int judgementType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiData().getJudgementState(judgementType);
    }

    /**
     * @brief Method to get driver distraction judgement type.
     */
    @Override
    public int getJudgementType() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiData().getJudgementType();
    }

    /**
     * @brief Method to get current Driver distraction judgement state from service
     * @param judgementType : represent type of judgement
     */
    @Override
    public int getDdState(int judgementType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiServiceInterface().getJudgementState(judgementType);
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .playConfirmationTone(toneType);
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
        return getMediaHmiData().getVehicleConfig();
    }

    /**
     * @brief method to get projection type
     * @param sourceType : source type
     * @return projectionType: usb1 projection type
     */
    @Override
    public int getProjectionType(int sourceType) {
        return getMediaHmiData().getProjectionType(sourceType);
    }

    /**
     * @brief Method to request the state of audio ie,Mute On or Mute Off.
     * @return int : Mute state either mute on or mute off.
     */
    @Override
    public int requestRadioMuteState() {
        return getRadioHmiServiceInterface().requestRadioMuteState();
    }

    /**
     * @brief Method to changing the audio mute state.
     * @param state : Mute state either mute on or mute off.
     */
    @Override
    public void changeRadioMute(int state) {
        TraceLog.entryLog();
        getRadioHmiServiceInterface().changeRadioMute(state);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get AM setting information.
     * @return AmSettingInfo : returns AM setting information.
     */
    @Override
    public AmSettingInfo getAmSettingInfo() {
        return getRadioHmiServiceInterface().getAmSettingInfo();
    }

    /**
     * @brief  This method is called to get FM setting information.
     * @return FmSettingInfo : returns FM setting information.
     */
    @Override
    public FmSettingInfo getFmSettingInfo() {
        return getRadioHmiServiceInterface().getFmSettingInfo();
    }

    /**
     * @brief  Method used for getting the fm2 presence.
     * @return int: Returns the presence of fm2.
     */
    @Override
    public int getFm2Presence() {
        return getRadioHmiServiceInterface().getFm2Presence();
    }

    /**
     * @brief Method to check source is projection or not.
     * @param sourceType : type of the source.
     * @return true if source is projection else false.
     */
    @Override
    public boolean isProjection(int sourceType) {
        return getMediaHmiData().isProjection(sourceType);
    }

    /**
     * @brief Method to check last connected source is projection or not.
     * @param sourceType : type of the source.
     * @return true if last source connected as projection else false.
     */
    @Override
    public boolean isLastProjectionSource(int sourceType) {
        return getMediaHmiServiceInterface().isProjectionSource(sourceType);
    }

    /**
     * @brief  Method to find the call status whether active or not.
     * @return EPhoneCallState : status of call.
     */
    @Override
    public int getPhoneCallActiveState() {
        return getRadioHmiServiceInterface().getPhoneCallActiveState();
    }

    /**
     * @brief Method to check projection source active status.
     * @return true if projection source active else false.
     */
    @Override
    public boolean isLastProjectionSourceActive() {
        return getMediaHmiServiceInterface().isProjectionSourceActive();
    }

    /**
     * @brief Method to set the sxm screen name for sxm notification.
     * @param sxmNotificationScreen : Screen name.
     */
    public void setSxmNotificationScreen(String sxmNotificationScreen) {
        TraceLog.entryLog();
        getMediaHmiData().setSxmNotificationScreen(sxmNotificationScreen);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the sxm screen name for sxm notification.
     * @return String : Screen name.
     */
    public String getSxmNotificationScreen() {
        return getMediaHmiData().getSxmNotificationScreen();
    }

    /**
     * @brief  Method to get the favorite bar visible status
     * @return boolean : returning favorite bar visible status
     */
    @Override
    public boolean getFavoriteBarVisibility() {
        return getMediaHmiData().getFavoriteBarVisibility();
    }

    /**
     * @brief Method to set the favorite bar visible status
     * @param visibility : favorite bar visible status
     */
    @Override
    public void setFavoriteBarVisibility(boolean visibility) {
        getMediaHmiData().setFavoriteBarVisibility(visibility);
    }

    /**
     * @brief Method to check whether the source is supported.
     * @param sourceType : source type
     * @return true if the source supports projection else false.
     */
    @Override
    public boolean isProjectionSupportedSource(int sourceType) {
        return getMediaHmiData().isProjectionSupportedSource(sourceType);
    }

    /**
     * @brief Method to change to projection source when offline.
     * @param selectedSource : source type.
     */
    @Override
    public void changeAudioSource(int selectedSource) {
        TraceLog.entryLog();
        getMediaHmiServiceInterface().changeAudioSource(selectedSource);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for getting the radio personal account status.
     * @return boolean: Returns the radio personal account status.
     */
    @Override
    public boolean getRadioPersonalAccountStatus() {
        return getRadioHmiServiceInterface().getRadioPersonalAccountStatus();
    }

    /**
     * @brief Method to get emergency call status
     * @return int : emergencyCallStatus
     */
    @Override
    public int getEmergencyCallStatus() {
        int emergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;
        MediaHmiData mediaHmiData = getMediaHmiData();
        if (mediaHmiData != null) {
            emergencyCallStatus = mediaHmiData.getEmergencyCallStatus();
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_MDL_IMPL_GET_EMR_CALL_HMI_DATA_NULL);
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_MDL_IMPL_GET_EMR_CALL_STS, emergencyCallStatus);
        return emergencyCallStatus;
    }

    /**
     * @brief  Method to get current top activity information.
     * @return int : returning current top activity id.
     */
    public int getTopActivity() {
        TraceLog.entryLog();
        int topActivity = Constants.ScreenName.HOME;
        MediaHmiData mediaHmiData = getMediaHmiData();
        if (mediaHmiData != null) {
            topActivity = mediaHmiData.getTopActivity();
        } else {
            TraceLog.log(Log.WARN, TAG, "getTopActivity mediaHmiData is null");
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
        return getMediaHmiServiceInterface().isBtPairedDeviceAvailable();
    }

    /**
     * @brief Method to subscribe for Back hard key.
     */
    @Override
    public void subscribeHkBackBtn() {
        TraceLog.entryLog();
        ExternalInputKeyServiceManager.getInstance().registerHmiBackButton();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe for Back hard key.
     */
    @Override
    public void unsubscribeHkBackBtn() {
        ExternalInputKeyServiceManager.getInstance().unRegisterHmiBackButton();
    }

    /**
     * @brief Function to subscribe for External Key.
     */
    @Override
    public void registerExtInputKey() {
        TraceLog.entryLog();
        ExternalInputKeyServiceManager.getInstance().registerHmiExtKeyInputService();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to subscribe for External Key.
     */
    @Override
    public void unRegisterExtInputKey() {
        TraceLog.entryLog();
        ExternalInputKeyServiceManager.getInstance().unRegisterHmiExtKeyInputService();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current Keysense status.
     * @return int : Current Keysense status.
     */
    @Override
    public int getKeySenseMuteStatus() {
        int keySenseStatus = MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus();
        mLogUtility.info(DabHmiLogIds.RADIO_KEYSENSE_STATUS_IN_MIXEDPRESET, keySenseStatus);
        return keySenseStatus;
    }

    /**
     * @brief Function to Show keysense popup
     */
    @Override
    public void showKeySenseEntertainmentPopup() {
        MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
    }

    /**
     * @brief Method to check Alexa Linked status
     * @return boolean: true if Alexa linked else false
     */
    @Override
    public boolean isAlexaLinked() {
        TraceLog.exitLog();
        TraceLog.exitLog();
        return getMediaHmiData().isAlexaLinked();
    }
}
