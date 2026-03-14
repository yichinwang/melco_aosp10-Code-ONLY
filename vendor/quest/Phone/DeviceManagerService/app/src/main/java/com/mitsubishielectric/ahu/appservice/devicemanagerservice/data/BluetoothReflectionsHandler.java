/**
 * @file        BluetoothReflectionsHandler.java
 * @brief       This file handles the method invocations using reflections.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Keerthy. S
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.IConnectionServiceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;


/**
 * @brief This class handles BluetoothReflections
 */
class BluetoothReflectionsHandler {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable to denote the remove status.
     */
    private boolean mRemoveStatus;

    /**
     * Instance of ConnectionServiceManagerCallbacks.
     */
    private IConnectionServiceManagerCallbacks mConnectionManagerCallbacks;

    /**
     * @brief Constructor
     */
    public BluetoothReflectionsHandler(IConnectionServiceManagerCallbacks connectionPolicyManager) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        this.mConnectionManagerCallbacks = connectionPolicyManager;
    }

    /**
     * @brief The specific device is unpaired.
     *
     * @param device The device to be unpaired.
     */
    public void unPairDevice(BluetoothDevice device) {
        TraceLog.entryLog();
        new Thread(() -> {
            try {
                Method method = device.getClass().getMethod(DeviceServiceConstants.METHOD_REMOVE_BOND, (Class[]) null);
                mRemoveStatus = (boolean) method.invoke(device, (Object[]) null);
                mLogUtility.info(DeviceManagerServiceLogIds.BRH_UN_PAIR_DEVICE_REMOVE_BOND, device.getAddress());
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "removeBond [" + device.getAddress() + "]");
                if (mConnectionManagerCallbacks != null) {
                    mConnectionManagerCallbacks.removeBondStatus(device.getAddress(), mRemoveStatus);
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "mConnectionManagerCallbacks is null");
                    mLogUtility.warn(
                            DeviceManagerServiceLogIds.BT_REFLECTION_HANDLER_UNPAIR_CONNECTION_MANAGER_CALLBACK_NULL);
                }
            } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
                TraceLog.exceptionLog("IllegalAccessException", e);
                mLogUtility.error(DeviceManagerServiceLogIds.DEV_MGR_SRV_BT_REFLECTION_HANDLER_UNPAIR_DEV_EXCEPTION,
                        e.getMessage());
            }
        }).start();
        TraceLog.exitLog();
    }

    /**
     * @brief The device visibility is handled for bluetooth pairing.
     *
     * @param scanMode Discoverable or Not Discoverable.
     * @return if the scan mode was set or not.
     */
    public boolean enableScanMode(int scanMode) {
        TraceLog.entryLog();
        boolean status = false;
        try {
            BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            status = (boolean) bluetoothAdapter.getClass()
                    .getMethod(DeviceServiceConstants.METHOD_SET_SCAN_MODE, int.class)
                    .invoke(bluetoothAdapter, scanMode);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            TraceLog.exceptionLog("IllegalAccessException", e);
            mLogUtility.error(DeviceManagerServiceLogIds.DEV_MGR_SRV_BT_REFLECTION_HANDLER_EN_SCAN_MODE_EXCEPTION,
                    e.getMessage(),
                    "DeviceManagerService BluetoothReflectionsHandler enableScanMode Exception" + e.getMessage());
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Cancel an in-progress bonding request started with
     * @param bluetoothDevice : Bluetooth Device Instance
     */
    public void cancelBondProcess(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        new Thread(() -> {
            try {
                Method method = bluetoothDevice.getClass()
                        .getMethod(DeviceServiceConstants.METHOD_SET_CANCEL_BOND_PROCESS, (Class[]) null);
                method.invoke(bluetoothDevice, (Object[]) null);
                mLogUtility.info(DeviceManagerServiceLogIds.BRH_CANCEL_BOND_PROCESS, bluetoothDevice.getAddress());
            } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
                TraceLog.exceptionLog("IllegalAccessException", e);
                mLogUtility.error(DeviceManagerServiceLogIds.DEV_MGR_SRV_BT_REFLECTION_HANDLER_CNCL_BND_PRCS_EXCPTION,
                        e.getMessage());
            }
        }).start();
        TraceLog.exitLog();
    }
}
