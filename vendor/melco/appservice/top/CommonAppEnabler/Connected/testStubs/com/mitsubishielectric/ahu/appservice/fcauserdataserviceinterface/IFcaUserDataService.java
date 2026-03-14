/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaUserDataService.aidl
package com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface;

import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback;

import java.util.Map;

public interface IFcaUserDataService {

    /**
     * Return whether there is an active projection (AA/CP)
     *
     * @return a boolean set to true if projection is active
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_LOW)
     */
    boolean getProjectionStatus() throws RemoteException;

    /**
     * Get power USB load for any USB of the vehicle
     *
     * @return an HashMap where each entry's key is USB ID (a unique string id for each USB.
     * Unicity must be enforced vehicle wise)
     * and value is a float that represent the power load expressed in Watt unit
     *
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_LOW)
     */
    Map getUSBPowerLoadStatus() throws RemoteException;

    /**
     * Get USB port usage of all available USB ports.
     *
     * @return an HashMap where each entry's key is USB ID and value is a USBPortUsage enum value
     * represented as an ordinal value
     *
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_LOW)
     */
    Map getUSBPortUsage() throws RemoteException;

    /**
     * Get BT devices currently connected. Returns an HashMap with deviceID as key and BTProfile as value.
     * The length of the returned HashMap gives the number of total connected devices.
     *
     * @return an HashMap where each entry's key is BT device ID (device unique identifier) and
     * value is a BTProfile enum represented as an ordinal value
     *
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_LOW)
     */
    Map getConnectedDevices() throws RemoteException;

    /**
     * Get current device phone call status for all connected devices
     *
     * @return a HashMap<String, PhoneCallStatus> where key is deviceID and value is the phone call status
     * for a given device represented as an ordinal value
     *
     * @throws PropertyNotSupported if the platform does not support this API.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_LOW)
     */
    Map getDevicePhoneCallStatus() throws RemoteException;

    /**
     * Registers listening for User Data change callback
     *
     * @param callback implementation
     * @throws PropertyNotSupported when requesting a signal that is not available on the current architecture.
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_LOW
     */
    boolean registerUserDataCallback(IFCAIUserDataCallback callback) throws RemoteException;

    /**
     * Unregisters listening for User Data change callback
     *
     * @param callback implementation
     * @return boolean value to determine success
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_LOW
     */
    boolean unregisterUserDataCallback(IFCAIUserDataCallback callback) throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaUserDataService {

    }
}
