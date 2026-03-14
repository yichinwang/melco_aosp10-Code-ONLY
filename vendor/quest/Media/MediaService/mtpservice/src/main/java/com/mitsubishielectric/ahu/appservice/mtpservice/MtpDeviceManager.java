/**
 * @file        MtpDeviceManager.java
 * @brief       Class for handling device level functionalities like connect, disconnect, scan etc
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi TM
 */

package com.mitsubishielectric.ahu.appservice.mtpservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient.MtpServiceClient;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.MtpDeviceStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief This class is responsible for Mtp Device manger functionalites.
 */
public class MtpDeviceManager {

    /**
     * Member variable for keeping the instance of MtpServiceNotification.
     */
    IMtpServiceNotification mMtpServiceNotification;

    /**
     * Member variable for keeping the instance of MtpServiceNotification.
     */
    MtpServiceClient mMtpServiceClient = MtpServiceClient.getInstance();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief MtpDeviceManager constructor.
     */
    public  MtpDeviceManager(IMtpServiceNotification mtpServiceNotification) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mMtpServiceNotification = mtpServiceNotification;
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get Mtp device status.
     */
    public MtpDeviceStatus getMtpDeviceStatus(int sourceType, String portId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceClient.getMtpDeviceStatus(sourceType, portId);
    }

    /**
     * @brief Function to handles onConnected event.
     */
    public void onConnected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Mtp Devicemanager onConnected not implemented: ");
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_DEV_MGR_ON_CONNECTED);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to handle onDisconnected event.
     */
    public void onDisconnected() {
        TraceLog.entryLog();
        //onDisconnected API is not implemented for MTP.
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get device connection status
     * @return int: Current connection status of this device
     */
    public int getConnectionStatus() {
        TraceLog.entryLog();
        //getConnectionStatus API is not implemented for MTP.
        TraceLog.exitLog();
        return Constants.ConnectionStatus.DISCONNECTED;
    }

    /**
     * @brief Function to handle onDeviceScan event.
     */
    public void onDeviceScan() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MtpDeviceManager onDeviceScan not implemented");
        TraceLog.exitLog();
    }

    /**
     * @brief Function to deinitialize Device service.
     */
    public void deInitDeviceService() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MtpDeviceManager deInitDeviceService not implemented");
        TraceLog.exitLog();
    }

    /**
     * Function to set mtp device connection status.
     * @param status : connection status.
     */
    public void mtpDeviceConnectionStatus(boolean status) {
        TraceLog.entryLog();
        mMtpServiceClient.mtpDeviceConnectionStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify source type changed status.
     * @param newSource : new source
     */
    public void usbSourceChanged(int newSource, String portId) {
        TraceLog.entryLog();
        mMtpServiceClient.usbSourceChanged(newSource, portId);
        TraceLog.log(Log.INFO, TAG, "usbSourceChanged" + newSource + "portId" + portId);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_DEV_MGR_USB_SOURCE_CHANGED, newSource);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set usb port list.
     * @param usbPortList : sub port list
     * @param sourceType : source type
     */
    public void setUsbPortList(List<String> usbPortList, int sourceType) {
        mMtpServiceClient.setUsbPortList(usbPortList, sourceType);
    }
}
