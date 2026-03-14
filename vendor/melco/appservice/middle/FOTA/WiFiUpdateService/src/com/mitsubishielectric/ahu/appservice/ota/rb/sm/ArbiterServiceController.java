package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.IInstallationRequestApprovalListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.ISystemUpdateListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;

public class ArbiterServiceController {
    private FOTAStateMachine mFOTAStateMachine;
    private boolean mIsConnectedToArbiterService;
    private boolean mIsInstallationRequestPostponed;
    private boolean mStartFotaSystemUpdatePostponed;
    private SystemUpdateListener mSystemUpdateListener;

    public ArbiterServiceController(FOTAStateMachine sm) {
        mFOTAStateMachine = sm;
        mSystemUpdateListener = new SystemUpdateListener(this);
    }

    /*
     * ServiceConnection to get instance of IArbiterService aidl interface
     */
    private ServiceConnection mArbiterServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName className, IBinder service) {
            mIsConnectedToArbiterService = true;
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ARBITER_SERVICE_CONNECTED);
            MelcoPL.addSystemUpdateListener(mSystemUpdateListener);
            if (mIsInstallationRequestPostponed) {
                mIsInstallationRequestPostponed = false;
                installationRequest();
            }
            if (mStartFotaSystemUpdatePostponed) {
                mStartFotaSystemUpdatePostponed = false;
                startFotaSystemUpdate();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName className) {
            mIsConnectedToArbiterService = false;
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ARBITER_SERVICE_DISCONNECTED);
        }
    };

    public void connectArbiterService() {
        if (mIsConnectedToArbiterService == true) {
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ARBITER_SERVICE_CONNECTED);
        } else {
            MelcoPL.connectArbiterService(mArbiterServiceConnection);
        }
    }

    public void installationRequest() {
        if (!mIsConnectedToArbiterService) {
            mIsInstallationRequestPostponed = true;
            return;
        }
        // ArbiterService->installationRequest() expected result->true as UPDATE_TYPE.OTA_SYSTEM has
        // top priority level, installation may not be allowed only if ISM not available
        if (MelcoPL.installationRequest(UPDATE_TYPE.OTA_SYSTEM, new OTAInstallationRequestApprovalListener())) {
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_ALLOWED);
        } else {
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_NOT_ALLOWED);
        }
    }

    // ArbiterService->installationFinished() send NOT_AVAILABLE to ISM
    public void installationFinished() {
        boolean isSnapshotAllowed = !mFOTAStateMachine.hasSMMessages(SMMessage.SM_MESSAGE_PREVENT_LOG_SNAPSHOT_TRIGGER);
        OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL,
                "ArbiterServiceController.installationFinished isSnapshotAllowed: " + isSnapshotAllowed);
        if (isSnapshotAllowed && MelcoPL.getAutoLogAfterUpdateSuccess()) {
            final long shutdownDelay = 15000L;
            mFOTAStateMachine.getFacade().getLogdogAdapter().doSnapshot("SYS_SWDL_FOTA_NOTAVAIL");
            mFOTAStateMachine.getHandler().postDelayed(() -> MelcoPL.installationFinished(UPDATE_TYPE.OTA_SYSTEM), shutdownDelay);
        } else{
            // synchronous/blocking call is critical for handling of
            // 'Non Idle Monitor Reset' event (isSnapshotAllowed == false)
            // we have to notify ArbiterService before WiFiUpdateService killing
            MelcoPL.installationFinished(UPDATE_TYPE.OTA_SYSTEM);
        }
    }

    public void startFotaSystemUpdate() {
        if (!mStartFotaSystemUpdatePostponed) {
            mStartFotaSystemUpdatePostponed = true;
            return;
        }
        MelcoPL.startSystemUpdate(UPDATE_TYPE.OTA_SYSTEM);
    }

    public void finishFotaSystemUpdate() {
        MelcoPL.finishSystemUpdate(UPDATE_TYPE.OTA_SYSTEM);
    }

    public boolean isUsbSystemUpdateStarted() {
        return mSystemUpdateListener.isUsbSystemUpdateInProgress();
    }

    class OTAInstallationRequestApprovalListener extends IInstallationRequestApprovalListener.Stub {

        @Override
        public void onRequestGranted() throws RemoteException {
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_GRANTED);
        }

        @Override
        public void onRequestDenied() throws RemoteException {
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_DENIED);
        }
    }

    static class SystemUpdateListener extends ISystemUpdateListener.Stub {

        private final ArbiterServiceController mArbiterServiceController;
        private boolean mIsUsbSystemUpdateInProgress;

        public SystemUpdateListener(ArbiterServiceController arbiterServiceController){
            mArbiterServiceController = arbiterServiceController;
        }

        boolean isUsbSystemUpdateInProgress() {
            return mIsUsbSystemUpdateInProgress;
        }

        @Override
        public void onUpdateStarted(UPDATE_TYPE type) throws RemoteException {
            if (type == UPDATE_TYPE.USB_SYSTEM) {
                mIsUsbSystemUpdateInProgress = true;
                mArbiterServiceController.mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_USB_SYSTEM_UPDATE_STARTED);
            }
        }

        @Override
        public void onUpdateFinished(UPDATE_TYPE type) throws RemoteException {
            if (type == UPDATE_TYPE.USB_SYSTEM) {
                mIsUsbSystemUpdateInProgress = false;
                mArbiterServiceController.mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_USB_SYSTEM_UPDATE_FINISHED);
            }
        }
    }
}
