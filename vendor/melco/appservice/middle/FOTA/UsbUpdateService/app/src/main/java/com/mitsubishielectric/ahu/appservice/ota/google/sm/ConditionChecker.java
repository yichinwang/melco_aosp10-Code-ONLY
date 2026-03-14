/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMIListener;
import com.mitsubishielectric.ahu.appservice.ota.google.OtaUsbUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.google.UsbOtaLog;
import com.mitsubishielectric.ahu.appservice.ota.google.usb.UpdateSettings;
import com.mitsubishielectric.ahu.appservice.ota.common.services.FeatureSet;

import java.io.File;

/**
 * Proxy class to process HMI messages.
 */
class ConditionChecker implements IHMIListener {
    private Context mContext;
    private USBAbstractSM mStateMachine;

    public ConditionChecker(USBAbstractSM stateMachine, Context context) {
        mContext = context;
        mStateMachine = stateMachine;
    }

    public void preconditionCheck() {
        boolean result = true;

        if (mContext.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            UsbOtaLog.e(OtaUsbUpdateLog.LogID.ExternalStoragePermission);
            result = false;
        }
        if (mStateMachine.getFacade().getUpdateArbiter().isFOTAUpdateLocked()) {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.LockedByWiFiInstallation);
            result = false;
        }

        if (result) {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_PRECONDITION_CHECK_UPDATE_ALLOWED);
        } else {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_PRECONDITION_CHECK_UPDATE_NOT_ALLOWED);
        }
    }

    public void isEnoughFreeSpace(String pathToUSBUpdateFile) {
        boolean result = false;

        if (pathToUSBUpdateFile != null) {
            long updateFileSize = new File(pathToUSBUpdateFile).length();
            result = MelcoPL.isSDWLPackageSizeAcceptable(updateFileSize);
        }
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.CheckUpdateFileSize, result ? "true" : "false");

        result = result && MelcoPL.isEnoughFreeSpaceAvailable();


        if (result) {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ENOUGH_FREE_SPACE_AVAILABLE);
        } else {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_NOT_ENOUGH_FREE_SPACE_AVAILABLE);
        }
    }

    public void isMediaMounted() {
        if (mStateMachine.getPathToUSBUpdateFile() != null) {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_USB_MEDIA_IS_MOUNTED);
        } else {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_USB_MEDIA_IS_UNMOUNTED);
        }
    }

    public void isAutoUpdateEnabled() {
        if (MelcoPL.isAutoUpdateEnabled()) {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.AutoUpdateIsEnabled);
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_AUTO_UPDATE_IS_ENABLED);
        } else {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_AUTO_UPDATE_IS_NOT_ENABLED);
        }
    }

    public void isMCPUunpacked() {
        if (mStateMachine.getFacade().getPackageInfoHelper().isMCPUunpacked()) {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_MCPU_IS_UNPACKED);
        } else {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_MCPU_IS_NOT_UNPACKED);
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.UpdatePackageIgnored);
        }
    }

    public void isVCPUunpacked() {
        if (mStateMachine.getFacade().getPackageInfoHelper().isVCPUunpacked()) {
            if (UpdateSettings.getUseLDT()) {
                UsbOtaLog.d(OtaUsbUpdateLog.LogID.LDTVCPUUpdate);
            }
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_VCPU_IS_UNPACKED);
        } else {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_VCPU_IS_NOT_UNPACKED);
        }
    }

    public void isSXMUpdateRequired() {
        if (mStateMachine.getFacade().getPackageInfoHelper().getPackageInfo().isSXMUpdatePresent &&
                FeatureSet.getInstance().isSXMPresent()) {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SXM_UPDATE_REQUIRED);
        } else {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_SXM_UPDATE_NOT_REQUIRED);
        }
    }

    public void isEthernetEndpointUpdateRequired() {
        if (mStateMachine.getFacade().getPackageInfoHelper().getPackageInfo().isEthernetEndpointUpdatePresent &&
                MelcoPL.isVehicleModelSupportsEndpointUpdate()) {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ETHERNET_ENDPOINT_UPDATE_REQUIRED);
        } else {
            mStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ETHERNET_ENDPOINT_UPDATE_NOT_REQUIRED);
        }
    }
}
