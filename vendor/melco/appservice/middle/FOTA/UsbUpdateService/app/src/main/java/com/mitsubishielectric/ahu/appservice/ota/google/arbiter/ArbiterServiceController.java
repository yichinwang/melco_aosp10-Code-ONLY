/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.arbiter;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.IInstallationRequestApprovalListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.ISystemUpdateListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.IUSBListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.google.OtaUsbUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.google.UsbOtaLog;
import com.mitsubishielectric.ahu.appservice.ota.google.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.google.sm.USBAbstractSM;

public class ArbiterServiceController implements ServiceConnection {
    private USBAbstractSM mStateMachine;
    private SystemUpdateListener mSystemUpdateListener;

    public ArbiterServiceController(USBAbstractSM sm) {
        mStateMachine = sm;
        mSystemUpdateListener = new SystemUpdateListener(this);
        MelcoPL.connectArbiterService(this);
    }

    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        MelcoPL.setUSBListener(UPDATE_TYPE.USB_SYSTEM, new USBAttachListener(this));
        MelcoPL.addSystemUpdateListener(mSystemUpdateListener);
    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {}

    public void installationRequest() {
        // ArbiterService->installationRequest() expected result->true as UPDATE_TYPE.OTA_SYSTEM has
        // top priority level, installation may not be allowed only if ISM not available
        if (MelcoPL.installationRequest(UPDATE_TYPE.USB_SYSTEM, new OTAInstallationRequestApprovalListener(this))) {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_USB_SYSTEM_INSTALLATION_ALLOWED);
        } else {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_USB_SYSTEM_INSTALLATION_NOT_ALLOWED);
        }
    }

    // ArbiterService->installationFinished() send NOT_AVAILABLE to ISM
    public void installationFinished() {
        MelcoPL.installationFinished(UPDATE_TYPE.USB_SYSTEM);
    }

    public void startUsbSystemUpdate() {
        MelcoPL.startSystemUpdate(UPDATE_TYPE.USB_SYSTEM);
    }

    public void finishUsbSystemUpdate() {
        MelcoPL.finishSystemUpdate(UPDATE_TYPE.USB_SYSTEM);
    }

    public boolean isOtaSystemUpdateInProgress() {
        return mSystemUpdateListener.isOtaSystemUpdateInProgress();
    }

    static class OTAInstallationRequestApprovalListener extends IInstallationRequestApprovalListener.Stub {

        private final ArbiterServiceController mArbiterServiceController;

        public OTAInstallationRequestApprovalListener(ArbiterServiceController arbiterServiceController) {
            mArbiterServiceController = arbiterServiceController;
        }

        @Override
        public void onRequestGranted() throws RemoteException {
            mArbiterServiceController.mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_USB_SYSTEM_INSTALLATION_GRANTED);
            UsbOtaLog.e(OtaUsbUpdateLog.LogID.InstallationRequestListener, "Granted");
        }

        @Override
        public void onRequestDenied() throws RemoteException {
            mArbiterServiceController.mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_USB_SYSTEM_INSTALLATION_DENIED);
            UsbOtaLog.e(OtaUsbUpdateLog.LogID.InstallationRequestListener, "Denied");
        }
    }

    static class USBAttachListener extends IUSBListener.Stub {

        private final ArbiterServiceController mArbiterServiceController;

        public USBAttachListener(ArbiterServiceController arbiterServiceController){
            mArbiterServiceController = arbiterServiceController;
        }

        @Override
        public void onUSBAttached(String pathToUSB) throws RemoteException {
            mArbiterServiceController.mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_USB_SERVICE_ON_MEDIA_MOUNTED, pathToUSB);
        }

        @Override
        public void onUSBDetached() throws RemoteException {
            mArbiterServiceController.mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED);
        }
    }

    static class SystemUpdateListener extends ISystemUpdateListener.Stub {

        private final ArbiterServiceController mArbiterServiceController;
        private boolean mIsOtaSystemUpdateInProgress;

        public SystemUpdateListener(ArbiterServiceController arbiterServiceController){
            mArbiterServiceController = arbiterServiceController;
        }

        boolean isOtaSystemUpdateInProgress() {
            return mIsOtaSystemUpdateInProgress;
        }

        @Override
        public void onUpdateStarted(UPDATE_TYPE type) throws RemoteException {
            if (type == UPDATE_TYPE.OTA_SYSTEM) {
                mIsOtaSystemUpdateInProgress = true;
                mArbiterServiceController.mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_OTA_UPDATE_STARTED);
            }
        }

        @Override
        public void onUpdateFinished(UPDATE_TYPE type) throws RemoteException {
            if (type == UPDATE_TYPE.OTA_SYSTEM) {
                mIsOtaSystemUpdateInProgress = false;
                mArbiterServiceController.mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_OTA_UPDATE_FINISHED);
            }
        }
    }
}
