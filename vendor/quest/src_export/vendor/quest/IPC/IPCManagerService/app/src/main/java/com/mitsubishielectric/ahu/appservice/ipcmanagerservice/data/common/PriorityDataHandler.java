package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.audiomanager.IpcAudioModeManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.ismmanager.IpcIsmManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessage;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class PriorityDataHandler implements IClusterStatus {

    /**
     * Variable to store TelematicInfoMessage for Hu Locked.
     */
    private TelematicInfoMessage mHuLocked;

    /**
     * Variable to store TelematicInfoMessage for Audio Off.
     */
    private TelematicInfoMessage mAudioOff;

    /**
     * Variable to store TelematicInfoMessage for Mute.
     */
    private TelematicInfoMessage mAudioMute;

    /**
     * Variable contains reference of IPriorityDataUpdate.
     */
    private IPriorityDataUpdate mPriorityDataUpdate;

    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility;


    /**
     * @brief Default constructor
     */
    public PriorityDataHandler() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
        IpcIsmManager.getInstance().setListener(PriorityDataHandler.this);
        IpcAudioModeManager.getInstance().setListener(PriorityDataHandler.this);
    }

    /**
     * @brief Method to set Priority Data Update Listener.
     * @param listener of type IPriorityDataUpdate
     */
    public void setListener(IPriorityDataUpdate listener) {
        entryLog();
        mPriorityDataUpdate = listener;
        exitLog();
    }

    /**
     * @brief Method to set the Active status.
     */
    public boolean isActive() {
        entryLog();
        boolean mIsActive;
        mIsActive = IpcIsmManager.getInstance().isHuLockActive() || IpcIsmManager.getInstance().isAudioOff()
                || IpcAudioModeManager.getInstance().isMuteOn();
        exitLog();
        return mIsActive;
    }

    /**
     * @brief Method to set the Active status.
     * @return request
     */
    public TelematicInfoMessage getClusterPriorityRequest() {
        entryLog();
        TelematicInfoMessage request = null;
        if (IpcIsmManager.getInstance().isHuLockActive()) {
            // First Message of Hu Locked is set from resources to change text based on latest language set
            if (mHuLocked == null) {
                mLogUtility.debug(IpcServiceManagerConstants.IPC_TEL_INFO_HU_LOCKACTIVE,
                        "NULL");
                createHuLockMsg();
            }
            try {
                String huLockedMsg = Util.getInstance().getStringResource(hmi.common.resources
                        .R.string.cluster_lock_text);
                mHuLocked.setFirstMessage(huLockedMsg);
            } catch (NullPointerException e) {
                TraceLog.exceptionLog(IpcServiceManagerConstants.TAG
                        + "HuLocked null", e);
            }
            request = mHuLocked;
        } else if (IpcIsmManager.getInstance().isAudioOff()) {
            // First Message of Audio off is set from resources to change text based on latest language set
            if (mAudioOff == null) {
                mLogUtility.debug(IpcServiceManagerConstants.IPC_TEL_INFO_AUDIO_OFF,
                        "NULL");
                createAudioOffMsg();
            }
            try {
                String audioOffMsg = Util.getInstance().getStringResource(hmi.common.resources
                        .R.string.cluster_music_off_text);
                mAudioOff.setFirstMessage(audioOffMsg);
            } catch (NullPointerException e) {
                TraceLog.exceptionLog(IpcServiceManagerConstants.TAG
                        + "Audio Off null", e);
            }
            request = mAudioOff;
        } else if (IpcAudioModeManager.getInstance().isMuteOn()) {
            // First Message of Audio mute is set from resources to change text based on latest language set
            if (mAudioMute == null) {
                mLogUtility.debug(IpcServiceManagerConstants.IPC_TEL_INFO_MUTE_ON,
                        "NULL");
                createAudioMutedMsg();
            }
            try {
                if (Util.getInstance().getVehicleModelName()
                        .equals(IpcServiceManagerConstants.VehicleModel.CHEROKEE)
                        || Util.getInstance().getVehicleModelName()
                        .equals(IpcServiceManagerConstants.VehicleModel.MX)
                        || Util.getInstance().getVehicleModelName()
                        .equals(IpcServiceManagerConstants.VehicleModel.DUV598)
                        || Util.getInstance().getVehicleModelName()
                        .equals(IpcServiceManagerConstants.VehicleModel.VEHICLE_DT)
                        || Util.getInstance().getVehicleModelName()
                        .equals(IpcServiceManagerConstants.VehicleModel.VEHICLE_DJD2)
                        || Util.getInstance().getVehicleModelName()
                        .equals(IpcServiceManagerConstants.VehicleModel.VEHICLE_DS)
                        || Util.getInstance().getVehicleModelName()
                        .equals(IpcServiceManagerConstants.VehicleModel.VEHICLE_RU)
                        || Util.getInstance().getVehicleModelName()
                        .equalsIgnoreCase(IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25)) {
                    String muteMsg = Util.getInstance().getStringResource(hmi.common.resources
                            .R.string.cluster_mute_text);
                    mAudioMute.setFirstMessage(muteMsg);
                }
            } catch (NullPointerException e) {
                TraceLog.exceptionLog(IpcServiceManagerConstants.TAG
                        + "Audio mute null", e);
            }
            request = mAudioMute;
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.IPC_TEL_INFO_MSG_NOT_RECIEVED);
            mLogUtility.debug(IpcServiceManagerConstants.IPC_TEL_INFO_HU_LOCKACTIVE,
                    IpcIsmManager.getInstance().isHuLockActive());
            mLogUtility.debug(IpcServiceManagerConstants.IPC_TEL_INFO_AUDIO_OFF,
                    IpcIsmManager.getInstance().isAudioOff());
            mLogUtility.debug(IpcServiceManagerConstants.IPC_TEL_INFO_MUTE_ON,
                    IpcAudioModeManager.getInstance().isMuteOn());
        }
        exitLog();
        return request;
    }

    /**
     * @brief Method to notify the blocked state.
     * @param type integer value
     */
    @Override
    public void notifyBlockedState(int type) {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.PRIORITY_DATA_HANDLER_BLOCKED_STATUS_TYPE,
                "Blocked Type : " + type);
        TelematicInfoMessage request;
        if (type == IpcServiceManagerConstants.ClusterStatus.HU_LOCKED) {
            request = createHuLockMsg();
        } else if (type == IpcServiceManagerConstants.ClusterStatus.AUDIO_OFF) {
            request = createAudioOffMsg();
        } else {
            request = createAudioMutedMsg();
        }
        notifyBlockedData(request);
        exitLog();
    }

    /**
     * @brief Method to notify the Unblocked state.
     * @param type integer value
     */
    @Override
    public void notifyUnBlockedState(int type) {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.PRIORITY_DATA_HANDLER_UNBLOCKED_STATUS_TYPE,
                "Unblocked Type : " + type);
        if (type == IpcServiceManagerConstants.ClusterStatus.HU_LOCKED) {
            releaseHuLockMsg();
        } else if (type == IpcServiceManagerConstants.ClusterStatus.AUDIO_OFF) {
            releaseAudioOffMsg();
        } else {
            releaseAudioMute();
        }
        notifyUnBlockedData();
        exitLog();
    }

    /**
     * @brief Method to notify E/A Call state.
     */
    @Override
    public void notifyEaCallState() {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.PRIORITY_DATA_HANDLER_BLOCKED_STATUS_TYPE,
                "EA Type : " + IpcServiceManagerConstants.ClusterStatus.EA_CALL);
        if (mPriorityDataUpdate != null) {
            mPriorityDataUpdate.notifyEaCallState();
        }
        exitLog();
    }

    /**
     * @brief Method to notify non E/A Call state.
     */
    @Override
    public void notifyNonEaCallState(int type) {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.PRIORITY_DATA_HANDLER_UNBLOCKED_STATUS_TYPE,
                "Non EA Type : " + IpcServiceManagerConstants.ClusterStatus.EA_CALL);
        if (mPriorityDataUpdate != null) {
            mPriorityDataUpdate.notifyNonEaCallState();
        }
        exitLog();
    }

    /**
     * @brief Method to notify the Unblocked Data.
     */
    private void notifyUnBlockedData() {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.PRIORITY_DATA_HANDLER_UNBLOCKED_STATUS);
        if (mPriorityDataUpdate == null) {
            return;
        } else {
            mPriorityDataUpdate.notifyUnBlockedState(Util.getInstance().isVehicleCherokee()
                    || Util.getInstance().isVehicleDt25());
        }
        exitLog();
    }

    /**
     * @brief Method to notify the Unblocked Data.
     * @param request of type TelematicInfoMessage.
     */
    private void notifyBlockedData(TelematicInfoMessage request) {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.PRIORITY_DATA_HANDLER_BLOCKED_STATUS);
        if (mPriorityDataUpdate == null) {
            return;
        } else {
            mPriorityDataUpdate.notifyBlockedState(request, Util.getInstance().isVehicleCherokee()
                    || Util.getInstance().isVehicleDt25());
        }
        exitLog();
    }

    /**
     * @brief Method to create the Audio Off Message.
     */
    private TelematicInfoMessage createAudioOffMsg() {
        entryLog();
        if (mAudioOff == null) {
            String msg = Util.getInstance().getStringResource(hmi.common.resources
                    .R.string.cluster_music_off_text);
            mAudioOff = new TelematicInfoMessage(IpcManagerConstants.MediaInfoCode.AUDIO_OFF,
                        msg, null, null);
            mAudioOff.setRequestType(IpcServiceManagerConstants
                    .MessageDataType.TELEMATIC_PRIORITY_AUDIO);
        }
        exitLog();
        return mAudioOff;
    }

    /**
     * @brief Method to release the Audio Off status.
     */
    private void releaseAudioOffMsg() {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.PRIORITY_DATA_HANDLER_RELEASE_AUDIO_OFF);
        mAudioOff = null;
        exitLog();
    }

    /**
     * @brief Method to create the Hu Locked Message.
     */
    private TelematicInfoMessage createHuLockMsg() {
        entryLog();
        if (mHuLocked == null) {
            String msg = Util.getInstance().getStringResource(hmi.common.resources
                    .R.string.cluster_lock_text);
            if (Util.getInstance().isVehicleCherokee()) {
                mHuLocked = new TelematicInfoMessage(IpcManagerConstants.MediaInfoCode.HU_LOCKED,
                        msg, null, null);
            } else {
                mHuLocked = new TelematicInfoMessage(IpcManagerConstants.MediaInfoCode.LOCKED_RADIO,
                        msg, null, null);
            }
            mHuLocked.setRequestType(IpcServiceManagerConstants
                    .MessageDataType.TELEMATIC_PRIORITY_AUDIO);
        }
        exitLog();
        return mHuLocked;
    }

    /**
     * @brief Method to release the Hu Locked status.
     */
    private void releaseHuLockMsg() {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.PRIORITY_DATA_HANDLER_RELEASE_HU_LOCKED);
        mHuLocked = null;
        exitLog();
    }

    /**
     * @brief Method to create the Mute Message.
     */
    private TelematicInfoMessage createAudioMutedMsg() {
        entryLog();
        if (mAudioMute == null) {
            String msg = null;
            if (Util.getInstance().getVehicleModelName()
                    .equals(IpcServiceManagerConstants.VehicleModel.CHEROKEE)
                    || Util.getInstance().getVehicleModelName()
                    .equals(IpcServiceManagerConstants.VehicleModel.MX)
                    || Util.getInstance().getVehicleModelName()
                    .equals(IpcServiceManagerConstants.VehicleModel.DUV598)
                    || Util.getInstance().isVehicleDjD2() || Util.getInstance().isVehicleDt()
                    || Util.getInstance().isVehicleDs() || Util.getInstance().isVehicleRu()
                    || Util.getInstance().isVehicleDt25()) {
                msg = Util.getInstance().getStringResource(hmi.common.resources
                        .R.string.cluster_mute_text);
            }

            mAudioMute = new TelematicInfoMessage(IpcManagerConstants.MediaInfoCode.MUTE,
                    msg, null, null);
            mAudioMute.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO);
        }
        exitLog();
        return mAudioMute;
    }

    /**
     * @brief Method to release the Mute status.
     */
    public void releaseAudioMute() {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.PRIORITY_DATA_HANDLER_RELEASE_AUDIO_MUTE);
        mAudioMute = null;
        exitLog();
    }
}
