/**
 * @file      RadioConnectionHandler.java
 * @brief     Provides callback for Radio Connection.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;


/**
 * @brief Handler class for notifying the callback for Radio Connection.
 */
public class RadioConnectionHandler extends Handler {

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private final WeakReference<RadioServiceManager> mRadioServiceInstance;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief This is the default constructor for RadioConnectionHandler.
     */
    RadioConnectionHandler(RadioServiceManager radioServiceManager) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        mRadioServiceInstance = new WeakReference<>(radioServiceManager);
    }

    /**
     * @brief     This method is called when the sendMessage() method of handler is called.
     * @param     msg : Instance of Message, which contains the information passed
     *            through the callback.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     * @exception IllegalStateException : Throws when this method is not in an appropriate
     *            state for the requested operation.
     */
    @Override
    public void handleMessage(Message msg) {
        super.handleMessage(msg);
        TraceLog.entryLog();
        RadioServiceManager radioServiceManager = mRadioServiceInstance.get();
        if (radioServiceManager != null) {
            int broadcastCount = radioServiceManager.beginConnectionInfoBroadcast();
            mLogUtility.info(RadioServiceLogIds.RADIO_CONNECTION_HANDLER_HANDLE_MSG,
                    new Integer[]{broadcastCount, msg.what});
            try {
                for (int index = 0; index < broadcastCount; index++) {

                    switch (msg.what) {
                        case RadioConstants.AIDL_NOTIFY_RADIO_CONNECTED:
                            mLogUtility.info(RadioServiceLogIds
                                    .RADIO_SRV_HANDLER_NOTIFY_RADIO_CONNECTED);
                            TraceLog.log(Log.INFO,  RadioConstants.TAG, "radio connected");
                            radioServiceManager.getRadioConnectionInfoList()
                                    .getBroadcastItem(index).onRadioConnected();
                            break;

                        case RadioConstants.AIDL_NOTIFY_RADIO_DISCONNECTED:
                            mLogUtility.info(RadioServiceLogIds
                                    .RADIO_SRV_HANDLER_NOTIFY_RADIO_DISCONNECTED);
                            TraceLog.log(Log.INFO,  RadioConstants.TAG, "radio disconnected");
                            radioServiceManager.getRadioConnectionInfoList()
                                    .getBroadcastItem(index).onRadioDisconnected();
                            break;

                        default:

                            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                                    "HandleMessage:message not recognised");

                            break;
                    }
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
            } catch (IllegalStateException e) {
                TraceLog.exceptionLog("IllegalStateException: ", e);
            } finally {
                radioServiceManager.finishConnectionInfoBroadcast();
            }
        }
        TraceLog.exitLog();
    }
}
