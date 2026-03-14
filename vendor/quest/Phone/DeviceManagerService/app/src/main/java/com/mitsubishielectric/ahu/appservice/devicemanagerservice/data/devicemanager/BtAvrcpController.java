/**
 * @file        BtAvrcpController.java
 * @brief       This class extends the IAvrcpController methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import static com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants.TAG;

import android.bluetooth.BluetoothAvrcpController;
import android.bluetooth.BluetoothDevice;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IAvrcpController;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 *@brief This class extends the IAvrcpController methods
 */
public class BtAvrcpController extends IAvrcpController.Stub {

    /**
     * Constant for repeating literal 'mAvrcpController object is null'.
     */
    private static final String BTAVRCP_OBJ_NULL =  "mAvrcpController object is null";

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility;
    /**
     * BluetoothAvrcpController object instance
     */
    @Nullable
    private BluetoothAvrcpController mAvrcpController;


    /**
     * @brief Default constructor
     * @param avrcpController : Object used to hold avrcpController
     */
    public BtAvrcpController(Object avrcpController) {
        TraceLog.entryLog();
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        mAvrcpController = (BluetoothAvrcpController) avrcpController;
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to send avrcp commend to Bt
     * @param a2dpDevice : Bluetooth device
     * @param keyCode : key code
     * @param keyState : key state
     * @throws RemoteException : Remote Exception
     */
    @Override
    public void sendPassThroughCmd(BluetoothDevice a2dpDevice, int keyCode, int keyState)
            throws RemoteException {
        TraceLog.entryLog();
        if (mAvrcpController != null) {
            //mAvrcpController.sendPassThroughCmd(a2dpDevice, keyCode, keyState);
        } else {
            TraceLog.qLog(Log.WARN, TAG, BTAVRCP_OBJ_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.BAC_SPTC_MAVRCP_CONTROLLER_SEND_AVRCP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to get get child items
     * @param a2dpDevice : Bluetooth device
     * @param category : list category
     * @param startId : start id
     * @param count : number of items
     * @throws RemoteException : RemoteException
     */
    @Override
    public void getChildren(BluetoothDevice a2dpDevice, String category, int startId, int count)
            throws RemoteException {
        TraceLog.entryLog();
        if (mAvrcpController != null) {
            //mAvrcpController.getChildren(a2dpDevice, category, startId, count);
        } else {
            TraceLog.qLog(Log.WARN, TAG, BTAVRCP_OBJ_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.BAC_GC_MAVRCP_CONTROLLER_OBJECT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to fetch attr and  play item
     * @param a2dpDevice : Bluetooth device
     * @param itemId : item id
     */
    @Override
    public void fetchAttrAndPlayItem(BluetoothDevice a2dpDevice, String itemId)
            throws RemoteException {
        TraceLog.entryLog();
        if (mAvrcpController != null) {
            //mAvrcpController.fetchAttrAndPlayItem(a2dpDevice, itemId);
        } else {
            TraceLog.qLog(Log.WARN, TAG, BTAVRCP_OBJ_NULL);
            sLogUtility.warn(DeviceManagerServiceLogIds.BAC_FAAPI_MAVRCP_OBJECT_NULL);
        }
        TraceLog.exitLog();
    }
}
