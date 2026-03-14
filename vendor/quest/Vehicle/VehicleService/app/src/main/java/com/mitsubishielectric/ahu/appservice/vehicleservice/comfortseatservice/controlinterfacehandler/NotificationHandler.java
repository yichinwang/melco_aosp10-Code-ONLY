/**
 * @file       NotificationHandler.java
 * @brief      NotificationHandler class to handle the broadcasting of the data changed related to
 *             control interface listener.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ControlItem;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortControlListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class to handle the dat broadcast.
 */
class NotificationHandler extends Handler {

    /**
     * @breif  An instance of RemoteCallbackList of IComfortControlListener
     */
    private final RemoteCallbackList<IComfortControlListener> mListener =
            new RemoteCallbackList<>();

    /**
     * @breif Default constructor.
     */
    NotificationHandler(Looper looper) {
        super(looper);
    }

    /**
     * @breif This method executes handler specified task
     * @param msg : Instance of message bundle.
     */
    @Override
    public void handleMessage(Message msg) {
        Bundle data = msg.getData();
        int controlItemId = data.getInt(Constant.CONTROL_ITEM);
        int controlLevel = data.getInt(Constant.CONTROL_LEVEL);
        int currentStatus = data.getInt(Constant.CONTROL_STATUS);
        int seatPosition = data.getInt(Constant.SEAT_POSITION);
        ControlItem item = new ControlItem(controlItemId, controlLevel,
                currentStatus, seatPosition);
        broadCastCastChange(item);
    }

    /**
     * @breif Method to loop through all the listener and broadcast the data changed.
     * @param item Current changed item.
     * @throws RemoteException Exception .
     */
    private synchronized void broadCastCastChange(ControlItem item) {
        if (null != item) {
            int broadcastCount = mListener.beginBroadcast();
            for (int index = Constant.DEFAULT_INDEX; index < broadcastCount; index++) {
                if (mListener.getBroadcastItem(index) != null) {
                    try {
                        mListener.getBroadcastItem(index).notifyControlItemStatus(item);
                    } catch (RemoteException e) {
                        LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID)
                                .debug(ClimatePopUpConstant.LOG_CLIMATE_HEATED_SEAT_STATE, e.getMessage());
                        TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
                    }
                }
            }
            mListener.finishBroadcast();
        }
    }

    /**
     * @breif Method to register the listener.
     * @param listener Current listener reference.
     */
    void subscribe(IComfortControlListener listener) {
        mListener.register(listener);
    }

    /**
     * @breif Method to un-register the listener.
     * @param listener Current listener reference.
     */
    void unSubscribe(IComfortControlListener listener) {
        mListener.unregister(listener);
    }
}
