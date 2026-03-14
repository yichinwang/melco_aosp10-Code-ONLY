/**
 * @file        MediaPhoneServiceManager.java
 * @brief       This is used for communicate between phone service and media service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.MUTE_OFF;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.MUTE_ON;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.CONST_FALSE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.CONST_TRUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.settings.MediaSettingsManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;

/**
 * @brief   Implementation for MediaPhoneServiceManager class.
 *          This is used for communicate between phone service and media service.
 */
public class MediaPhoneServiceManager {

    /**
     * Constant variable to store Siri state index.
     */
    private static final int SIRI_STATE_INDEX = 0;

    /**
     * Constant variable to store deviceId index.
     */
    private static final int DEVICE_ID_INDEX = 1;

    /**
     * Constant for keeping register mute listener delay value
     */
    private static final int REGISTER_MUTE_LISTENER_DELAY = 100;

    /**
     * Singleton instance of MediaPhoneServiceManager
     */
    private static MediaPhoneServiceManager sInstance;

    /**
     * Variable to store the Siri session active status.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store phone service stub.
     */
    private IPhoneService mPhoneServiceInterface;

    /**
     * Variable to store current siri status data.
     */
    private HashMap<String, SiriSessionAction> mSiriSessionStatusMap = new HashMap<>();

    /**
     * Handler to initiate Siri wait timer.
     */
    private Handler mSiriSessionHandler = new Handler();

    /**
     * Variable to store whether Service is registered.
     */
    private boolean mIsRegistered = CONST_FALSE;

    /**
     * @brief Service connection object for Phone service.
     */
    private ServiceConnection mPhoneServiceConnection = new ServiceConnection() {
        /**
         * @brief Call back method onServiceConnected, for bind service call
         * @param name component name
         * @param service service
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            try {
                mPhoneServiceInterface = IPhoneService.Stub.asInterface(service);
                mPhoneServiceInterface.registerMediaCallbacks(mMediaListener);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PH_MGR_ON_SRV_CONNECT_SUCCESS);
                getActiveSiriStatusFromPhone();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("onServiceDisconnected RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PH_MGR_ON_SRV_CONNECT_RUNTIME_EXCEPTION, e.getMessage());
            }
            TraceLog.exitLog();
        }


        /**
         * @brief Call back method onServiceDisconnected
         * @param name : component name
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            try {
                mPhoneServiceInterface.unregisterMediaCallbacks(mMediaListener);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PH_MGR_ON_DCNCT);
                mPhoneServiceInterface = null;
            } catch (RemoteException e) {
                TraceLog.exceptionLog("onServiceDisconnected RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PH_MGR_ON_DCNCT_RUNTIME_EXCEPTION, e.getMessage());
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Interface to receive phone service to media events.
     */
    private NotifySiriStatusListener mINotifyMediaCallBack = (siriStatus, deviceId) -> {
        TraceLog.entryLog();
        String message = "siriStatus = [" + siriStatus + "], deviceId = [" + deviceId + "]";
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PH_MGR_ON_NOTIFY_SIRI_STATUS, message);
        if (siriStatus != null && deviceId != null) {
            if (siriStatus.equals(PhoneConstants.SIRI_STARTED)) {
                SiriSessionAction action = mSiriSessionStatusMap.get(deviceId);
                if (action != null) {
                    mSiriSessionHandler.removeCallbacks(action);
                }
                mSiriSessionStatusMap.put(deviceId, new SiriSessionAction(deviceId));
            } else if (siriStatus.equals(PhoneConstants.SIRI_ENDED)) {
                MediaSettingsManager settingsManager = MediaSettingsManager.getMediaSettingsManager();
                if (settingsManager.getMuteState() == MUTE_OFF && mIsRegistered) {
                    MediaAudioManager mediaAudioManager = MediaAudioManager.getInstance();
                    settingsManager.unregisterMuteListener();
                    mediaAudioManager.requestChangeMuteState(MUTE_ON);
                    Timer timer = new Timer();
                    Handler muteRegisterHandler = new Handler(Looper.getMainLooper());
                    timer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            mediaAudioManager.requestChangeMuteState(MUTE_OFF);
                            if (mIsRegistered) {
                                muteRegisterHandler.postDelayed(settingsManager::registerMuteListener,
                                        REGISTER_MUTE_LISTENER_DELAY);
                            }
                        }
                    }, Constants.SIRI_MUTE_STATE_DELAY);
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "mSiriSessionStatusMap empty or Mute status Mute On");
                }
                SiriSessionAction action = mSiriSessionStatusMap.get(deviceId);
                if (action != null) {
                    mSiriSessionHandler.postDelayed(action, Constants.SIRI_TIMEOUT_DELAY);
                } else {
                    TraceLog.log(Log.WARN, TAG, "mINotifyMediaCallBack: SIRI_ENDED object null");
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "NotifySiriStatusListener : onNotifySiriStatus event not handled");
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaPhoneServiceManager notifySiriStatusToMedia siriStatus");
        }
        TraceLog.exitLog();
    };

    /**
     * Variable to store phone service to media events class.
     */
    private final NotifyMediaListener mMediaListener = new NotifyMediaListener(mINotifyMediaCallBack);

    /**
     * @brief Class to handle Siri action.
     */
    private class SiriSessionAction  implements Runnable {

        /**
         * Variable to store the current device id.
         */
        private String mSiriStartedDeviceId;

        /**
         * @brief Constructor for the runnable object.
         * @param deviceId : device id.
         */
        public SiriSessionAction(String deviceId) {
            mSiriStartedDeviceId = deviceId;
        }

        @Override
        public void run() {
            TraceLog.entryLog();
            mSiriSessionStatusMap.remove(mSiriStartedDeviceId);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PH_MGR_SIRI_TIMER_EXIT);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Constructor for media phone service manager.
     */
    private MediaPhoneServiceManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief To get the instance of MediaPhoneServiceManager with parameter
     * @return MediaPhoneServiceManager : MediaPhoneServiceManager instance
     */
    public static MediaPhoneServiceManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaPhoneServiceManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to bind init service.
     */
    public void init(Context context) {
        TraceLog.entryLog();
        mIsRegistered = CONST_TRUE;
        if (mPhoneServiceInterface == null) {
            bindPhoneService(context);
        } else {
            getActiveSiriStatusFromPhone();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get active Siri status from phone service.
     */
    private void getActiveSiriStatusFromPhone() {
        TraceLog.entryLog();
        try {
            List<String> activeSiriStatus = mPhoneServiceInterface.getSiriActiveStatus();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PH_MGR_INIT_STATUS, String.valueOf(activeSiriStatus));
            if (activeSiriStatus != null && !activeSiriStatus.isEmpty()
                    && activeSiriStatus.size() == Constants.DEFAULT_INT_VALUE_TWO) {
                String deviceId = activeSiriStatus.get(DEVICE_ID_INDEX);
                String state = activeSiriStatus.get(SIRI_STATE_INDEX);
                if (Objects.equals(state, PhoneConstants.SIRI_STARTED)) {
                    mSiriSessionStatusMap.put(deviceId, new SiriSessionAction(deviceId));
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaPhoneServiceManager getActiveSiriStatusFromPhone");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getActiveSiriStatusFromPhone", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind phone service.
     */
    private void bindPhoneService(Context context) {
        TraceLog.entryLog();
        Intent intentMedia = new Intent(Constants.PHONE_SERVICE_PACKAGE);
        intentMedia.setClassName(Constants.PHONE_SERVICE_PACKAGE, Constants.PHONE_SERVICE_CLASS);
        context.bindService(intentMedia, mPhoneServiceConnection, Context.BIND_AUTO_CREATE);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PH_MGR_BIND_SERVICE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind Phone service.
     */
    public void unBindPhoneService() {
        TraceLog.entryLog();
        mIsRegistered = CONST_FALSE;
        mSiriSessionStatusMap.clear();
        mSiriSessionHandler.removeCallbacksAndMessages(null);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PH_MGR_UNBIND_SERVICE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if siri is activated for device.
     * @param sourceType : source type.
     * @return true if device is active.
     */
    public boolean isSiriActivatedForDevice(int sourceType) {
        return isSiriActivatedForDevice(sourceType, null);
    }

    /**
     * @brief Method to check if siri is activated for device.
     * @param sourceType : source type.
     * @param deviceId : device id.
     * @return true if device is active.
     */
    public boolean isSiriActivatedForDevice(int sourceType, String deviceId) {
        TraceLog.entryLog();
        boolean isSiriActivatedForDevice  = Constants.CONST_FALSE;
        if (sourceType == Constants.SourceType.BTA) {
            isSiriActivatedForDevice = mSiriSessionStatusMap.containsKey(deviceId);
        } else if (sourceType == Constants.SourceType.USB1
                || sourceType == Constants.SourceType.USB2) {
            int status = MediaCommonData.getMediaCommonData().getIpodHfpConnectionStatus(sourceType);
            if (status == Constants.IpodA2DpConnectionStatus.CONNECTED
                    && !mSiriSessionStatusMap.isEmpty()) {
                isSiriActivatedForDevice = Constants.CONST_TRUE;
            }
            TraceLog.log(TAG,
                    "isSiriActivatedForDevice: getIpodA2dpConnectionStatus :" + status);
        } else {
            TraceLog.log(Log.WARN, TAG, "MediaPhoneServiceManager isSiriActivatedForDevice: event not handled");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PH_MGR_SIRI_ACTIVE_DEVICE_STATUS,
                "deviceId :" + deviceId +  "mIsSiriSessionActive :" + isSiriActivatedForDevice);
        TraceLog.log(TAG, "mIsSiriSessionActive :" + isSiriActivatedForDevice);
        TraceLog.exitLog();
        return isSiriActivatedForDevice;
    }

    /**
     * Interface used to notify siri change events to MediaPhoneServiceManager.
     */
    public interface NotifySiriStatusListener {
        /**
         * @brief Method used for notifying the siri status to media
         * @param siriStatus : Represents the siri status.
         * @param deviceId : Represents the device id.
         */
        void onNotifySiriStatus(String siriStatus, String deviceId);
    }
}
