package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.audiomanager;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IClusterStatus;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;


/**
 * @brief Infotainment state manager is common interface for all
 *        update for the update from Infotainment service.
 */
public class IpcAudioModeManager {

    /**
     * Member variable for keeping the instance of MediaAudioManager
     */
    private static IpcAudioModeManager sIpcAudioModeManager = new IpcAudioModeManager();

    /**
     * Variable for keeping audio mode manager instance
     */
    private AudioModeManager mAudioModeManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance of Util class.
     */
    private Util mUtil;

    /**
     * Variable to store Mute status
     */
    private boolean mIsMuteOn;

    /**
     * Variable contains reference of IClusterStatus.
     */
    private IClusterStatus mClusterStatus;


    /**
     * @brief Call back Method to get Mute status from EntertainmentMuteStateListener.
     * @param muteStatus integer value of Mute status
     */
    private AudioModeManager.OnEntertainmentMuteStateListener mEntertainmentMuteStateListener =
            new AudioModeManager.OnEntertainmentMuteStateListener() {
        @Override
        public void onEntertainmentMuteStateChanged(int muteStatus) {
            mLogUtility.debug(IpcServiceManagerConstants.AUDIO_MANAGER_MUTE_STATE_CALLBACK_RECEIVED,
                    "Music Mute status: " + muteStatus);
            if (mUtil.isMuteStatusSupport()) {
                if (muteStatus == 1) {
                    mIsMuteOn = true;
                    if (mClusterStatus != null) {
                        mLogUtility.debug(IpcServiceManagerConstants.AUDIO_MANAGER_MUTE_STATE_ON_RECEIVED,
                                "Mute On: " + mIsMuteOn);
                        mClusterStatus.notifyBlockedState(IpcServiceManagerConstants.ClusterStatus.AUDIO_MUTE);
                    }
                } else {
                    if (mClusterStatus != null && mIsMuteOn) {
                        mIsMuteOn = false;
                        mLogUtility.debug(IpcServiceManagerConstants.AUDIO_MANAGER_MUTE_STATE_RECOVERED,
                                "Mute recovered: " + mIsMuteOn);
                        mClusterStatus.notifyUnBlockedState(IpcServiceManagerConstants.ClusterStatus.AUDIO_MUTE);
                    }
                }
                mLogUtility.debug(IpcServiceManagerConstants.IPC_AUDIOMODE_MANAGER_NOTIFY_AUDIO_CHANGE_STATUS,
                        "Mute Status : " + muteStatus);
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.NOTIFY_AUDIO_CHANGE_INVALID_VEHICLE);
            }
        }
    };

    /**
     * @brief Default constructor
     */
    private IpcAudioModeManager() {
        mUtil = Util.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to set Cluster status Listener.
     * @param listener of type IClusterStatus
     */
    public void setListener(IClusterStatus listener) {
        mClusterStatus = listener;
    }

    /**
     * @brief Method to return object for singleton class
     * @return Class object
     */
    public static IpcAudioModeManager getInstance() {
        synchronized (IpcAudioModeManager.class) {
            if (sIpcAudioModeManager == null) {
                sIpcAudioModeManager = new IpcAudioModeManager();
            }
        }
        return sIpcAudioModeManager;
    }

    /**
     * @brief Method to set audio binder to MediaAudioManager.
     * @param audioModeManager AudioModeManager binder
     */
    public void setAudioManagerBinder(IBinder audioModeManager) {
        entryLog();
        if (audioModeManager != null) {
            AudioModeManager.setBinder(audioModeManager);
            mLogUtility.info(IpcServiceManagerConstants.IPC_AUDIO_MODE_MANAGER_BINDER_SET,
                    "IPCAudioManager binder set");
            mAudioModeManager = AudioModeManager.getInstance();
            requestMuteState();
        } else {
            mLogUtility.warn(IpcServiceManagerConstants
                            .IPC_AUDIO_MODE_MANAGER_REQUEST_MUTE_STATUS_BINDER_NULL,
                    "IPCAudioManager init audioModeManager");
        }
        mLogUtility.info(IpcServiceManagerConstants.IPC_SRV_AUD_MGR_INIT_AMM_INITIALIZED);
        exitLog();
    }

    /**
     * @brief Method to request Mute status.
     */
    private void requestMuteState() {
        entryLog();
        if (mAudioModeManager != null) {
            mAudioModeManager
                    .registerOnEntertainmentMuteStateChangeListener(mEntertainmentMuteStateListener);
            mLogUtility.info(IpcServiceManagerConstants
                            .IPC_AUDIO_MODE_MANAGER_REQUEST_MUTE_STATUS_MANAGER_REGISTER_MUTE_LISTENER_SUCCESS,
                    "register mute state listener is success");
        } else {
            mLogUtility.warn(IpcServiceManagerConstants.IPC_AUDIO_MODE_MANAGER_REQUEST_MUTE_STATUS_MANAGER_NULL,
                    "IPC AudiomodeManager is null while requesting mute state");
        }
        exitLog();
    }

    /**
     * @brief Method to return Mute status.
     * @return boolean variable for Mute status
     */
    public boolean isMuteOn() {
        entryLog();
        exitLog();
        return mIsMuteOn;
    }
}
