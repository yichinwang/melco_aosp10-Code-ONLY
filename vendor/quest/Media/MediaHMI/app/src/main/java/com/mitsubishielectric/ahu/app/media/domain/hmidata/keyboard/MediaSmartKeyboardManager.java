/**
 * @file      MediaSmartKeyboardManager.java
 * @brief     Class to handle Media smart keyboard updates
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.keyboard;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.mitsubishielectric.ahu.libkeyboard.SmartKeyboard;

import java.util.Arrays;

/**
 * @brief This class contains implementation of MediaSmartKeyboardManager
 */
public class MediaSmartKeyboardManager {

    /**
     * String to store name of tag.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Member variable for keeping the instance of MediaSmartKeyboardManager
     */
    private static MediaSmartKeyboardManager sInstance;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of Context
     */
    private Context mContext;

    /**
     * variable used for mMessenger
     */
    private Messenger mMessenger;

    /**
     * Member variable for keeping application type value
     */
    private int mApplicationType;

    /**
     * Variable to set smart keyboard service bind status .
     */
    private boolean mSmartKeyboardBindStatus = false;

    /**
     * @brief Service connection object for keyboard.
     */
    private final ServiceConnection mServiceConnection = new ServiceConnection() {

        /**
         * @brief Service connected callback for keyboard.
         * @param name : name of the component.
         * @param service : service object.
         * @exception RemoteException : thrown when binder remote-invocation fails.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SMART_KEYBOARD_MNGR_LOGS,
                    "onServiceConnected appType:" + mApplicationType);
            mMessenger = new Messenger(service);
        }

        /**
         * @brief Service disconnected callback for radio.
         * @param name : name of the component
         * @exception RemoteException : thrown when binder remote-invocation fails.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SMART_KEYBOARD_MNGR_LOGS,
                    "onServiceDisconnected appType:" + mApplicationType);
            mMessenger = null;
        }
    };

    /**
     * Constructor for MediaSmartKeyboardManager
     */
    private MediaSmartKeyboardManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief  Method to get static instance of MediaSmartKeyboardManager.
     * @return MediaSmartKeyboardManager : Instance of MediaSmartKeyboardManager.
     */
    public static synchronized MediaSmartKeyboardManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaSmartKeyboardManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to connect to the Smartkeyboard service
     * @param context : context
     * @param applicationType : application type
     */
    public void connectToService(Context context, int applicationType) {
        TraceLog.entryLog();
        mContext = context;
        mApplicationType = applicationType;
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SMART_KEYBOARD_MNGR_LOGS,
                "connectToService appType:" + mApplicationType);
        Intent intentConnection = new Intent();
        intentConnection.setClassName(SmartKeyboard.Config.PACKAGE_NAME,
                SmartKeyboard.Config.CLASS_NAME);
        mSmartKeyboardBindStatus = mContext.bindService(intentConnection, mServiceConnection,
                Context.BIND_AUTO_CREATE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind the Smartkeyboard service
     */
    public void unBindService() {
        TraceLog.entryLog();
        if (mContext != null && mSmartKeyboardBindStatus) {
            mContext.unbindService(mServiceConnection);
            mSmartKeyboardBindStatus = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the available characters to Abc keyboard.
     * @param availChar : String for setting the available character to keyboard
     * @exception RemoteException  : remote exception
     */
    public void setAbcKeyboard(char[] availChar, int bandType) {
        TraceLog.log(Log.INFO, TAG, " Inside setAbcKeyboard");
        TraceLog.log(Log.INFO, TAG, "" + bandType);
        Message msg = Message.obtain(null, SmartKeyboard.MessageId.MSG_SETTING_AVAILABLE_CHARS);
        String availCharStr = Arrays.toString(availChar);
        // We pass the value
        Bundle bundle = new Bundle();
        if (availCharStr.matches(MediaConstants.MEDIA_HMI_NUMBER_AVAILABLE)) {
            TraceLog.log(Log.INFO, TAG, "Numbers available in the AvailChar");
            availCharStr = availCharStr.replaceAll(MediaConstants.MEDIA_HMI_REMOVE_NUM_CHAR_SYMBOL,
                    MediaConstants.EMPTY_STRING);
            availChar = availCharStr.toCharArray();
            bundle.putIntArray(SmartKeyboard.KeyId.KEY_AVAILABLE_SPECIAL_CODES,
                    new int[]{SmartKeyboard.Codes.CODE_LANGUAGE_SWITCH, SmartKeyboard
                            .Codes.CODE_SWITCH_ALPHA_SYMBOL});
        } else {
            TraceLog.log(Log.INFO, TAG, "Alphabets available in AvailChar");
            bundle.putIntArray(SmartKeyboard.KeyId.KEY_AVAILABLE_SPECIAL_CODES,
                    new int[]{SmartKeyboard.Codes.CODE_LANGUAGE_SWITCH});
        }
        bundle.putCharArray(SmartKeyboard.KeyId.KEY_AVAILABLE_CHARS, availChar);
        msg.setData(bundle);
        try {
            if (mMessenger != null) {
                mMessenger.send(msg);
            } else {
                TraceLog.log(Log.WARN, TAG, " mMessenger is null ");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("setAbcKeyboard ", e);
        }
    }

    /**
     * @brief Method to set the available characters to keyboard.
     * @param availChar : String for setting the available character to keyboard
     * @exception RemoteException  : remote exception
     */
    public void setSearchKeyboard(char[] availChar) {
        TraceLog.entryLog();
        Message msg = Message.obtain(null, SmartKeyboard.MessageId.MSG_SETTING_AVAILABLE_CHARS);
        // We pass the value
        Bundle bundle = new Bundle();
        bundle.putCharArray(SmartKeyboard.KeyId.KEY_AVAILABLE_CHARS, availChar);
        bundle.putIntArray(SmartKeyboard.KeyId.KEY_AVAILABLE_SPECIAL_CODES,
                new int[]{ SmartKeyboard.Codes.CODE_DELETE, SmartKeyboard.Codes.CODE_SHIFT, SmartKeyboard
                        .Codes.CODE_DONE, SmartKeyboard.Codes.CODE_LANGUAGE_SWITCH, SmartKeyboard
                        .Codes.CODE_SHIFT_ENTER, SmartKeyboard
                        .Codes.CODE_ACTION_NEXT, SmartKeyboard
                        .Codes.CODE_ACTION_PREVIOUS, SmartKeyboard
                        .Codes.CODE_ALPHA_FROM_EMOJI, SmartKeyboard
                        .Codes.CODE_CAPSLOCK, SmartKeyboard
                        .Codes.CODE_LANGUAGE_SWITCH, SmartKeyboard
                        .Codes.CODE_SETTINGS, SmartKeyboard
                        .Codes.CODE_SWITCH_ALPHA_SYMBOL, SmartKeyboard
                        .Codes.CODE_EMOJI, SmartKeyboard
                        .Codes.CODE_SPACE});
        msg.setData(bundle);
        try {
            if (mMessenger != null) {
                mMessenger.send(msg);
            } else {
                TraceLog.log(Log.WARN, TAG, " mMessenger is null ");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("setAbcKeyboard ", e);
        }
        TraceLog.exitLog();
    }
}
