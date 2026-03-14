/*
 * @file      FirmwareUpdateInterface.java
 * @brief     This is the stub implementation for ISiriusxmFirmwareUpdateInterface.
 *            Usb/Wifi update service will use these interfaces.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.stub;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmFirmwareUpdateInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmFirmwareUpdateListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This is the stub implementation for ISiriusxmFirmwareUpdateInterface.
 *        The apis in this file is used by Usb/Wifi update service.
 */
public class FirmwareUpdateInterface extends ISiriusxmFirmwareUpdateInterface.Stub {

    /**
     * Member variable for keeping the instance of SiriusxmServiceManager.
     */
    private final SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     *@brief This is the default constructor for FirmwareUpdateInterface.
     */
    FirmwareUpdateInterface() {
        TraceLog.entryLog();
        mSiriusxmServiceManager = SiriusxmServiceManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief  This API is defined to start firmware update.
     * @param  firmwareFilePath : String file path of new firmware file.
     * @param  updateListener : Instance of ISiriusxmFirmwareUpdateListener used for callbacks.
     * @return ApiResult : Int status of api call.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int requestSiriusUpdate(String firmwareFilePath,
                                   ISiriusxmFirmwareUpdateListener updateListener)
            throws RemoteException {
        return mSiriusxmServiceManager.requestSiriusUpdate(firmwareFilePath, updateListener);
    }

    /**
     * @brief  This API is defined to to remove firmware update callback object.
     *         Must be called before unbind.
     * @param  siriusxmFirmwareUpdateListener : Instance of ISiriusxmFirmwareUpdateListener.
     * @return ApiResult : Int status of api call.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int unregisterListener(ISiriusxmFirmwareUpdateListener siriusxmFirmwareUpdateListener)
            throws RemoteException {
        return mSiriusxmServiceManager.unregisterListener(siriusxmFirmwareUpdateListener);
    }
}
