/**
 * @file        IpodDeviceManager.java
 * @brief       This file manages ipod device related functionalites.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.ipod.IpodIapManagerProxy;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief This class manages ipod device related functionalites.
 */
public class IpodDeviceManager  {

    /**
     * Constant for ipod callback event
     */
    private static final int IPOD_CALLBACK_TYPE = 0x0b;

    /**
     * Member variable for keeping the instance of IipodServiceNotification.
     */
    private IipodServiceNotification mIipodServiceNotification;

    /**
     * Member variable for keeping the instance of IpodIapManagerProxy.
     */
    private IpodIapManagerProxy mIpodIapManagerProxy;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to store Ipod device name
     */
    private String mIpodDeviceName;

    /**
     * @brief Parameterized constructor of class IpodDeviceManager
     * @param ipodServiceNotification : ipod service notification object.
     * @param ipodIapManagerProxy : IpodIapManagerProxy instance
     */
    public IpodDeviceManager(IipodServiceNotification ipodServiceNotification,
                             IpodIapManagerProxy ipodIapManagerProxy) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mIipodServiceNotification = ipodServiceNotification;
        mIpodIapManagerProxy = ipodIapManagerProxy;
        TraceLog.exitLog();
    }

    /**
     * @brief Notifies IAP service is initialized
     */
    public void onIpodInitSuccess() {
        TraceLog.entryLog();
        mIipodServiceNotification.notifyIpodInitSuccess();
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to update Ipod device connection status.
     * @param connectionStatus : Connection status.
     * @param ipodDevice : iPod Device details.
     */
    public void onConnectStatusChanged(int connectionStatus, IpodDevice ipodDevice) {
        TraceLog.entryLog();
        MediaIpodDevice mediaIpodDevice = new MediaIpodDevice();
        TraceLog.log(Log.INFO, TAG, "onConnectStatusChanged:" + connectionStatus);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_DEV_CONNECTION_STATUS_UPDATED, connectionStatus);
        if (ipodDevice != null && ipodDevice.getUsbDevice() != null) {
            mediaIpodDevice.setIpodDeviceId(ipodDevice.getUsbDevice().getDeviceId());
            mediaIpodDevice.setIpodName(mIpodDeviceName);
            mediaIpodDevice.setIpodSerialNo(ipodDevice.getUsbDevice().getSerialNumber());
            mediaIpodDevice.setIpodPort(ipodDevice.getPortNo());
            TraceLog.log(Log.INFO, TAG, "Device ID: " + ipodDevice.getUsbDevice().getDeviceId());
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_ON_CONNECT_STATUS_CHNGD_DEV_ID,
                    ipodDevice.getUsbDevice().getDeviceId());
            TraceLog.log(Log.INFO, TAG, "Device name: " + mIpodDeviceName);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_ON_CONNECT_STATUS_CHNGD_DEV_NAME,
                    mIpodDeviceName);
            TraceLog.log(Log.INFO, TAG, "Port: " + ipodDevice.getPortNo());
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_ON_CONNECT_STATUS_CHNGD_PORT,
                    ipodDevice.getPortNo());
            TraceLog.log(Log.INFO, TAG, "Serial no: " + ipodDevice.getUsbDevice().getSerialNumber());
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_ON_CONNECT_STATUS_CHNGD_SERIAL_NO,
                    ipodDevice.getUsbDevice().getSerialNumber());
        } else {
            TraceLog.log(Log.ERROR, TAG, "IpodDevice content is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "IpodDeviceManager onConnectStatusChanged ipodDevice");
        }
        mediaIpodDevice.setConnectionStatus(connectionStatus);
        mIipodServiceNotification.notifyConnectionStatus(mediaIpodDevice);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to update Ipod device name
     * @parm type : Callback type
     */
    public void onIpodEvent(int type) {
        TraceLog.entryLog();
        if (type == IPOD_CALLBACK_TYPE) {
            mIpodDeviceName = mIpodIapManagerProxy.getDeviceName();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to select ipod device
     * @param ipodDeviceId : ipod id
     * @return boolean : Status of the call to IAP service.
     */
    public boolean selectIpodSource(int ipodDeviceId) {
        TraceLog.entryLog();
        Boolean status = false;
        TraceLog.log(Log.INFO, TAG, "ipodDevice id-" + ipodDeviceId);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_SELECT_IPOD_SRC_DEV_ID, ipodDeviceId);
        List<IpodDevice> deviceList = mIpodIapManagerProxy.getIpodDevices();
        for (IpodDevice ipodDevice: deviceList) {
            TraceLog.log(Log.INFO, TAG, "ipodDevice id exists " + ipodDevice.getUsbDevice().getDeviceId());
            if (ipodDeviceId == ipodDevice.getUsbDevice().getDeviceId()) {
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_SELECT_IPOD_SWTH_IPOD_DEV);
                status = mIpodIapManagerProxy.switchIpodDevice(ipodDevice);
                break;
            }
        }
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_SELECT_IPOD_SWTH_IPOD_DEV_STS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get the connected ipod device list
     * @return List<MediaIpodDevice/> : List of ipod device.
     */
    public List<MediaIpodDevice> getIpodDeviceList() {
        TraceLog.entryLog();
        List<IpodDevice> mediaIpodDeviceList;
        List<MediaIpodDevice>  ipodDeviceList = new ArrayList<>();
        mediaIpodDeviceList = mIpodIapManagerProxy.getIpodDevices();
        if (mediaIpodDeviceList != null) {
            for (IpodDevice ipodDevice : mediaIpodDeviceList) {
                MediaIpodDevice mediaIpodDevice = new MediaIpodDevice();
                mediaIpodDevice.setIpodDeviceId(ipodDevice.getUsbDevice().getDeviceId());
                mediaIpodDevice.setIpodName(mIpodDeviceName);
                mediaIpodDevice.setIpodSerialNo(ipodDevice.getUsbDevice().getSerialNumber());
                mediaIpodDevice.setIpodPort(ipodDevice.getPortNo());
                TraceLog.log(Log.INFO, TAG, "Device ID: " + ipodDevice.getUsbDevice().getDeviceId());
                TraceLog.log(Log.INFO, TAG, "Device name: " + mIpodDeviceName);
                TraceLog.log(Log.INFO, TAG, "Port: " + ipodDevice.getPortNo());
                TraceLog.log(Log.INFO, TAG, "Serial no: " + ipodDevice.getUsbDevice().getSerialNumber());
                ipodDeviceList.add(mediaIpodDevice);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "ipod device list is null ");
            mLogUtility.warn(IpodServiceLogIds.IPOD_SRV_DEV_MGR_DEV_LIST_NULL);
        }
        TraceLog.exitLog();
        return ipodDeviceList;
    }

    /**
     * @brief Method to get connection status
     * @return  int : connection status
     */
    public int getConnectionStatus() {
        TraceLog.entryLog();
        mIpodIapManagerProxy.getIpodConnectStatus();
        TraceLog.exitLog();
        return 0;
    }
}