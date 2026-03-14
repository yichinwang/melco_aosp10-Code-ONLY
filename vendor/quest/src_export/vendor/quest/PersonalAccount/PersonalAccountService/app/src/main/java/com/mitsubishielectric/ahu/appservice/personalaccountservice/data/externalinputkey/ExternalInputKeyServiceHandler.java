/**
 * @file      ExternalInputKeyServiceHandler.java
 * @brief     Class for communicating with the PersonalAccount HMI.
 *            Provides the external input key events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.externalinputkey;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.lang.ref.WeakReference;

/**
 * @brief Handler class for notifying aidl broadcast.
 *        This will avoid concurrent notification.
 */
public class ExternalInputKeyServiceHandler extends Handler {

    /**
     * @brief Member variable for keeping the instance of ExternalInputKeyServiceManager.
     */
    private final WeakReference<ExternalInputKeyServiceManager> mExternalInputKeyService;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * @brief This is the default constructor for ExternalInputKeyServiceHandler.
     */
    public ExternalInputKeyServiceHandler(ExternalInputKeyServiceManager externalInputKeyServiceManager) {
        mExternalInputKeyService = new WeakReference<>(externalInputKeyServiceManager);
    }

    /**
     * @brief     This method is called when the sendMessage() method of handler is called.
     * @param     msg : Instance of Message, which contains the information passed
     *            through the callback.
     */
    @Override
    public void handleMessage(Message msg) {
        super.handleMessage(msg);
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_EXTRNL_HANDLER_HANDLE_ENTRY);

        ExternalInputKeyServiceManager extInputKeyServiceManager = mExternalInputKeyService.get();
        if (extInputKeyServiceManager != null) {
            synchronized (extInputKeyServiceManager) {
                int broadcastCount = extInputKeyServiceManager.beginBroadcast();

                try {
                    broadcastEventOperation(msg, extInputKeyServiceManager, broadcastCount);
                } catch (RemoteException e) {
                    mLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_EXTRNL_HANDLER_HANDLE_REMOTE_EXCEPTION, e.getMessage());
                } catch (IllegalStateException e) {
                    mLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_EXTRNL_HANDLER_HANDLE_ILLEGAL_STATE_EXCEPTION, e.getMessage());
                }
                extInputKeyServiceManager.finishBroadcast();
            }
        }
    }

    /**
     * @brief : Method used to perform broadcast event.
     * @param msg : Instance of Message.
     * @param extInputKeyServiceManager : Instance of ExternalInputKeyServiceManager.
     * @param broadcastCount : Broadcast count.
     * @throws RemoteException : RemoteException.
     */
    private void broadcastEventOperation(Message msg, ExternalInputKeyServiceManager
            extInputKeyServiceManager, int broadcastCount) throws RemoteException {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_EXTRNL_HANDLER_BROADCAST_EVENT_OPERATION_ENTRY);
        for (int index = 0; index < broadcastCount; index++) {
            switch (msg.what) {
                case PersonalAccountServiceConstants.ExternalInputKeys.TUNE_KNOB_BROWSE_ENTER:
                    extInputKeyServiceManager.getExternalInputKeyCallbackList()
                            .getBroadcastItem(index).onTuneKnobBrowseEnter();
                    break;

                case PersonalAccountServiceConstants.ExternalInputKeys.TUNE_KNOB_SCROLL_RIGHT:
                    extInputKeyServiceManager.getExternalInputKeyCallbackList()
                            .getBroadcastItem(index).onTuneKnobScrollRight((int) msg.obj);
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_EXTRNL_HANDLER_BROADCAST_EVENT_OPERATION_RIGHT_VALUE, (int)
                            msg.obj);
                    break;

                case PersonalAccountServiceConstants.ExternalInputKeys.TUNE_KNOB_SCROLL_LEFT:
                    extInputKeyServiceManager.getExternalInputKeyCallbackList()
                            .getBroadcastItem(index).onTuneKnobScrollLeft((int) msg.obj);
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_EXTRNL_HANDLER_BROADCAST_EVENT_OPERATION_LEFT_VALUE, (int)
                            msg.obj);
                    break;

                case PersonalAccountServiceConstants.ExternalInputKeys.EIS_STATE_CHANGE:
                    extInputKeyServiceManager.getExternalInputKeyCallbackList()
                            .getBroadcastItem(index).onEisStateChangeEvent();
                    break;

                case PersonalAccountServiceConstants.ExternalInputKeys.BACK_BUTTON:
                    extInputKeyServiceManager.getExternalInputKeyCallbackList()
                            .getBroadcastItem(index).onBackPress();
                    break;

                case PersonalAccountServiceConstants.ExternalInputKeys.BLACK_SCREEN:
                    extInputKeyServiceManager.getExternalInputKeyCallbackList()
                            .getBroadcastItem(index).onBlackScreen();
                    break;

                default:
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_EXTRNL_HANDLER_BROADCAST_EVENT_OPERATION_INVALID_VALUE);
                    break;
            }
        }
    }
}
