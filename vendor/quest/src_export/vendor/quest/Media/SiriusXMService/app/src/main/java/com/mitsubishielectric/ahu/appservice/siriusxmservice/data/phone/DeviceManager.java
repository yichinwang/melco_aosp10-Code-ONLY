/**
 * @file       DeviceManager.java
 * @brief      This class is for Device Manager service interaction.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rinson Chacko
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.phone;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerMediaCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief This class is used to interact with Device Manager service.
 */
public class DeviceManager {

    /**
     * Member variable for keeping device manager package.
     */
    private static final String DEVICE_MANAGER_SERVICE_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice."
            + "devicemanagerservice";

    /**
     * Member variable for keeping device manager class.
     */
    private static final String DEVICE_MANAGER_SERVICE_CLASS_NAME = "com.mitsubishielectric.ahu.appservice."
            + "devicemanagerservice.DeviceManagerService";

    /**
     * Variable to represent application context.
     */
    private Context mContext;

    /**
     * Member variable for keeping the instance of IDeviceManagerService.
     */
    private IDeviceManagerService mDeviceManagerService;

    /**
     * Member variable for keeping the instance of IDeviceManagerService.
     */
    private IDeviceManagerMediaCallbacks mDeviceManagerCallback = new DeviceManagerCallback();

    /**
     * Member variable for keeping the instance of IDeviceManagerService.
     */
    private DeviceManagerConnection mDeviceManagerConnection = new DeviceManagerConnection();

    /**
     * Member variable for keeping the instance of SiriusxmNotifications.
     */
    private SiriusxmNotifications mSiriusxmNotifications;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor for DeviceManager.
     * @param context : Object of Context.
     * @param siriusxmNotifications : Object of SiriusxmNotifications.
     */
    public DeviceManager(Context context, SiriusxmNotifications siriusxmNotifications) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mSiriusxmNotifications = siriusxmNotifications;
        mContext = context;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind with phone service.
     */
    public void bindService() {
        TraceLog.entryLog();
        Intent intent = new Intent(DEVICE_MANAGER_SERVICE_PACKAGE_NAME);
        intent.setClassName(DEVICE_MANAGER_SERVICE_PACKAGE_NAME, DEVICE_MANAGER_SERVICE_CLASS_NAME);
        boolean bRet = mContext.bindService(intent, mDeviceManagerConnection, Context.BIND_AUTO_CREATE);
        TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "bRet " + bRet);
        if (bRet) {
            TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "Device manager bind success");
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Device manager bind fail");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle connection and disconnection status between Siriusxm Service and Device manager.
     */
    private class DeviceManagerConnection implements ServiceConnection {

        /**
         * @brief Method to indicate device manager service is connected.
         * @param name : Component name.
         * @param service : Binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onServiceConnected");
            mDeviceManagerService
                    = IDeviceManagerService.Stub.asInterface(service);
            try {
                mDeviceManagerService.registerMediaCallbacks(mDeviceManagerCallback);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to indicate device manager service is disconnected.
         * @param name : Component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            try {
                mDeviceManagerService.unregisterMediaCallbacks(mDeviceManagerCallback);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onServiceDisconnected");
                mDeviceManagerService = null;
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief  Method for get Active Phone.
     * @return String : Device Address.
     */
    public String getActivePhone() {
        TraceLog.entryLog();
        String deviceId = "";
        if (mDeviceManagerService != null) {
            try {
                if (!mDeviceManagerService.getConnectedDeviceList(DeviceConstants.PROFILE_HFP).isEmpty()) {
                    deviceId = mDeviceManagerService.getActivePhone();
                    mLogUtility.info(SiriusServiceLogIds.SXM_PHONE_MNGR_ACTIVE_CALL_AVAILABLE,
                            "getActivePhone()" + deviceId);
                }
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "deviceId from getActivePhone is " + deviceId);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(SiriusxmConstants.TAG + "RemoteException", e);
                mLogUtility.info(SiriusServiceLogIds.SXM_PHONE_MNGR_ACTIVE_CALL_AVAILABLE,
                        "ERROR getActivePhone" + deviceId);
            }
        }
        TraceLog.exitLog();
        return deviceId;
    }

    /**
     *  @brief to get connected device list
     *  @param profile : Bluetooth profile constant - DeviceConstants.PROFILE_HFP
     *  @return DeviceData : list of device
     */
    public List<DeviceData> getConnectedDeviceList(int profile) {
        TraceLog.entryLog();
        List<DeviceData> deviceDataList = null;
        if (mDeviceManagerService != null) {
            try {
                deviceDataList = mDeviceManagerService.getConnectedDeviceList(DeviceConstants.PROFILE_HFP);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getPairedDeviceList" + mDeviceManagerService
                        .getPairedDeviceList());
            } catch (RemoteException e) {
                TraceLog.exceptionLog(SiriusxmConstants.TAG + "RemoteException", e);
            }
        }
        TraceLog.exitLog();
        return deviceDataList;
    }

    /**
     * @brief Method to handle notification from Device manager service to siriusxm service..
     */
    class DeviceManagerCallback extends IDeviceManagerMediaCallbacks.Stub {

        /**
         * @brief Notify Profile status changed.
         * @param profileType : String - profile type.
         * @param deviceId : device id of the changed device.
         * @param profileStatus : Integer - profile status value.
         */
        @Override
        public void notifyProfileStatusChanged(String deviceId, int profileType, int
                profileStatus) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(SiriusServiceLogIds.DEVICE_MANAGER_PROFILE_CHANGE_DEVICE_ID, deviceId);
            mLogUtility.info(SiriusServiceLogIds.DEVICE_MANAGER_PROFILE_CHANGE_PROFILE_TYPE, profileType);
            mLogUtility.info(SiriusServiceLogIds.DEVICE_MANAGER_PROFILE_CHANGE_PROFILE_STATUS, profileStatus);
            boolean callConnectedStatus = SiriusxmCommonInfo.getInstance().getIsDeviceCallConnected();
            if (mDeviceManagerService != null) {
                if (profileType == DeviceConstants.PROFILE_HFP
                        && profileStatus == DeviceConstants.ConnectionState.CONNECTED && !callConnectedStatus) {
                    mLogUtility.info(SiriusServiceLogIds
                            .DEVICE_MANAGER_PROFILE_CHANGE_PROFILE_STATUS_CONNECTED);
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,  "status connected");
                    mSiriusxmNotifications.notifyProfileStatusChanged(true);
                } else if (profileType == DeviceConstants.PROFILE_HFP
                        && profileStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                    List<DeviceData> deviceDataList = mDeviceManagerService
                            .getConnectedDeviceList(DeviceConstants.PROFILE_HFP);
                    if (deviceDataList != null && !deviceDataList.isEmpty() && !callConnectedStatus) {
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                "status disconnected but another device active");
                        mLogUtility.info(SiriusServiceLogIds
                                .PROFILE_CHANGE_PROFILE_STATUS_DISCONNECTED_ANOTHER_DEVICE_AVAILABLE);
                        mSiriusxmNotifications.notifyProfileStatusChanged(true);
                    } else {
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "status disconnected");
                        mLogUtility.info(SiriusServiceLogIds.PROFILE_CHANGE_PROFILE_STATUS_DISCONNECTED);
                        mSiriusxmNotifications.notifyProfileStatusChanged(false);
                    }
                } else {
                    mLogUtility.info(SiriusServiceLogIds.PROFILE_CHANGE_PROFILE_STATUS_HFP_NOT_AVAILABLE);
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "HFP status not available");
                }
            } else {
                mLogUtility.info(SiriusServiceLogIds.PROFILE_CHANGE_DEVICE_MANGER_SERVICE_NULL);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,  "mDeviceManagerService null");

            }
            TraceLog.exitLog();
        }
    }
}
