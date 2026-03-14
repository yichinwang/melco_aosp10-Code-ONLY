/**
 * @file         BluetoothManagerCallback.java
 * @brief        Implementation for IBluetoothManagerCallback to connect to IBluetooth instance.
 * @copyright    COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *               ALL RIGHTS RESERVED
 * @author       Athira Sabu
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.IBluetooth;
import android.bluetooth.IBluetoothManagerCallback;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Implementation for IBluetoothManagerCallback to connect to IBluetooth instance.
 */
public class BluetoothManagerCallback extends IBluetoothManagerCallback.Stub {

    /**
     * Constant for repeating literal 'mBluetooth == null : '.
     */
    private static final String BTMC_BT_NULL =  "mBluetooth == null : ";

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility;
    /**
     * Method for get bluetooth service
     */
    private static final String METHOD_GET_BLUETOOTH_SERVICE = "getBluetoothService";
    /**
     * Instance of IBluetooth
     */
    private IBluetooth mBluetooth;

    /**
     * @brief Constructor of BluetoothManagerCallback
     */
    public BluetoothManagerCallback() {
        TraceLog.entryLog();
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter != null) {
            try {
                Method method = bluetoothAdapter.getClass().getDeclaredMethod(METHOD_GET_BLUETOOTH_SERVICE,
                        IBluetoothManagerCallback.class);
                if (!method.isAccessible()) {
                    method.setAccessible(true);
                }
                mBluetooth = (IBluetooth) method.invoke(bluetoothAdapter, this);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, BTMC_BT_NULL + (mBluetooth == null));
                sLogUtility.warn(DeviceManagerServiceLogIds.BMC_MBLUETOOTH);
            } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException
                    exception) {
                TraceLog.exceptionLog("Exception in getBluetoothService", exception);
                sLogUtility.error(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_GET_BLUETOOTH_SERVICE_EXCEPTION, exception.getMessage());
            }

        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "BluetoothAdapter is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.BMC_MBLUETOOTH_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get IBluetooth instance.
     * @return IBluetooth : Instance of IBluetooth.
     */
    public IBluetooth getIBluetooth() {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, BTMC_BT_NULL + (mBluetooth == null));
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_GET_BLUETOOTH_INSTANCE,
                "mBluetooth", BTMC_BT_NULL + (mBluetooth == null));
        return mBluetooth;
    }

    /**
     * @brief Method called when on bluetooth service up.
     * @param bluetoothService : Instance of IBluetooth.
     */
    @Override
    public void onBluetoothServiceUp(IBluetooth bluetoothService) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "onBluetoothServiceUp : "
                + bluetoothService);
        mBluetooth = bluetoothService;
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, BTMC_BT_NULL + (mBluetooth == null));
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_ON_BLUETOOTH_SERVICE_UP,
                "bluetoothService", "mBluetooth : " + bluetoothService);
    }

    /**
     * @brief Method called when on Bluetooth Service Down
     */
    @Override
    public void onBluetoothServiceDown() {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, BTMC_BT_NULL + (mBluetooth == null));
        mBluetooth = null;
    }

    /**
     * @brief Method called when on Bluetooth adapter down.
     */
    @Override
    public void onBrEdrDown() {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, BTMC_BT_NULL + (mBluetooth == null));
        mBluetooth = null;
    }
}
