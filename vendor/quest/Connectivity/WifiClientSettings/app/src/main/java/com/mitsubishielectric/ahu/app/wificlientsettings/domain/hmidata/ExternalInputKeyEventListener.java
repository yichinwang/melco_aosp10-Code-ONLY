/**
 * @file ExternalInputKeyServiceManager.java
 * @brief IExternalInputKeyServiceListener.Stub for external input key services notification.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Krishnendhu O T
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

import android.os.Message;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief IExternalInputKeyServiceListener.Stub for external input key services notification.
 */
public class ExternalInputKeyEventListener extends IExternalInputKeyServiceListener.Stub {

    /**
     * variable to store object of EikServiceEventHandler
     */
    private final EikServiceEventHandler mEikServiceEventHandler;
    /**
     * Member variable for keeping the ExternalInputKeyServiceManager instance.
     */
    private ExternalInputKeyInterfaceServiceManager mExtInputKeyServiceManager;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief DdServiceEventListener constructor
     * @param eikServiceEventHandler : object of EikServiceEventHandler.
     */
    public ExternalInputKeyEventListener(EikServiceEventHandler
                                                 eikServiceEventHandler,
                                         ExternalInputKeyInterfaceServiceManager
                                                 externalInputKeyInterfaceServiceManager) {
        TraceLog.entryLog();
        mEikServiceEventHandler = eikServiceEventHandler;
        mExtInputKeyServiceManager = externalInputKeyInterfaceServiceManager;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Listener method for getting external input key press notifications.
     * @param     key : Pressed key name.
     * @param     value : Pressed key action.
     * @param     priority : pressed key priority.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void onKeyCB(int key, int value, int priority) throws RemoteException {
        mLogUtility.info(WifiClientSettingsLogIds.EXT_INPUT_LISTENER_KEY_CB,
                new Integer[]{key, value, priority});
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                "EIKListener onKeyCB value" + value,
                WifiClientSettingsHmiConstants.TAG + "EIKListener onKeyCB value" + value);
        if (mEikServiceEventHandler != null && mExtInputKeyServiceManager != null) {
            if (value == WifiClientSettingsHmiConstants.HK_ACTION_VALUE_TWO
                    || value == WifiClientSettingsHmiConstants.HK_ACTION_VALUE_THREE) {
                switch (key) {
                    case EKey.BACK:
                        Message msg = mEikServiceEventHandler.obtainMessage(
                                WifiClientSettingsHmiConstants.BACK_BUTTON_EVENT);
                        mEikServiceEventHandler.sendMessage(msg);
                        mLogUtility.warn(WifiClientSettingsLogIds.WC_EIK_ONKEYCB_EKEY_BCK_BTN,
                                WifiClientSettingsHmiConstants.TAG,
                                "External input key EKey.back button");
                        break;
                    default:
                        mLogUtility.warn(WifiClientSettingsLogIds.WC_EIK_ONKEYCB_EKEY_EVNT_NOT_HANDLED,
                                WifiClientSettingsHmiConstants.TAG,
                                "External input key event not handled");
                        break;
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mExtInputKeyHandler");
        }
    }

    /**
     * @brief Listener method for getting external input long key press notifications.
     * @param     key : Pressed key name.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void onKeyLongPressCB(int key) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                "EIKListener onKeyLongPressCB" + key,
                WifiClientSettingsHmiConstants.TAG + "EIKListener onKeyLongPressCB" + key);
        TraceLog.exitLog();
    }

    /**
     * @brief Listener method for getting external input short key press notifications.
     * @param     key : Pressed key name.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void onKeyShortPressCB(int key) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                "EIKListener onKeyShortPressCB" + key,
                WifiClientSettingsHmiConstants.TAG + "EIKListener onKeyShortPressCB" + key);
        TraceLog.exitLog();
    }
}
