/**
 * @file        MeaaKyBoard.java
 * @brief       This Class loads of smart keyboard.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 *              ALL RIGHTS RESERVED.
 * @author      Binil S
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.libkeyboard.SmartKeyboard;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class PersonalAccountMeaaKeyBoard {

    /**
     * Instance of PersonalAccountMeaaKeyBoard Class.
     */
    private static PersonalAccountMeaaKeyBoard sInstance;

    /**
     * Instance of Intent Class.
     */
    Intent mIntentConnection;

    /**
     * Instance of Bundle.
     */
    Bundle mBundle;

    /**
     * Instance of Messenger Class.
     */
    private Messenger mMessenger;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Status of PersonalAccountService Connection.
     */
    private boolean mIsServiceConnected = false;

    /**
     * @brief Method for service connection
     */
    private final ServiceConnection mServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mLogUtility.info(LogUtilityConstants.PA_MEAA_KEYBOARD_SERVICE_DISCONNECTED_ENTRY);
            mMessenger = null;
            mIsServiceConnected = false;
        }

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mLogUtility.info(LogUtilityConstants.PA_MEAA_KEYBOARD_SERVICE_CONNECTED_ENTRY);
            mMessenger = new Messenger(service);
            mIsServiceConnected = true;
        }
    };

    /**
     * @brief Method to get instance of PersonalAccountPropertyPool Class.
     * @return PersonalAccountPropertyPool.
     */
    public static PersonalAccountMeaaKeyBoard getInstance() {
        if (sInstance == null) {
            sInstance = new PersonalAccountMeaaKeyBoard();
        } else {
            TraceLog.log(Log.WARN, UiConstants.TAG, "Instance already exist");
        }
        return sInstance;
    }


    /**
     * @brief Method for send data to smart keyboard
     * @param v view
     * @param type type of text
     */
    public void onSendData(View v, int type) {
        mLogUtility.info(LogUtilityConstants.PA_MEAA_KEYBOARD_SEND_DATA_ENTRY);
        if (isServiceConnected()) {
            Message msg = Message.obtain(null, SmartKeyboard.MessageId.MSG_SETTING_AVAILABLE_CHARS);
            msg.replyTo = new Messenger(new ResponseHandler());

            switch (type) {
                case UiConstants.TEXT_DATA_EMPTY:
                    enableKeyboardCharacterEmptyText();
                    break;
                case UiConstants.TEXT_DATA:
                    enableAllCharacter();
                    break;
                default:
                    mLogUtility.info(LogUtilityConstants.PA_MEAA_KEYBOARD_ON_SEND_DATA_NO_VALUE_MATCH);
            }

            msg.setData(mBundle);
            try {
                mMessenger.send(msg);
            } catch (RemoteException e) {
                mLogUtility.warn(LogUtilityConstants.PA_MEAA_KEYBOARD_ON_SEND_REMOTE_EXCEPTION);
            }
        } else {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    onSendData(v, type);
                }
            }, 100);
        }
        mLogUtility.info(LogUtilityConstants.PA_MEAA_KEYBOARD_SEND_DATA_EXIT);
    }

    /**
     * @brief Method for enabling keyboard character while text box having data
     */
    private void enableKeyboardCharacterEmptyText() {
        mBundle.putIntArray(SmartKeyboard.KeyId.KEY_AVAILABLE_SPECIAL_CODES,
                new int[]{SmartKeyboard.Codes.CODE_SHIFT,
                          SmartKeyboard.Codes.CODE_CAPSLOCK,
                          SmartKeyboard.Codes.CODE_OUTPUT_TEXT,
                          SmartKeyboard.Codes.CODE_SWITCH_ALPHA_SYMBOL,
                          SmartKeyboard.Codes.CODE_SETTINGS,
                          SmartKeyboard.Codes.CODE_SHORTCUT,
                          SmartKeyboard.Codes.CODE_LANGUAGE_SWITCH,
                          SmartKeyboard.Codes.CODE_EMOJI,
                          SmartKeyboard.Codes.CODE_SYMBOL_SHIFT,
                          SmartKeyboard.Codes.CODE_ALPHA_FROM_EMOJI,
                          SmartKeyboard.Codes.CODE_TAB,
                          SmartKeyboard.Codes.CODE_SPACE,
                          SmartKeyboard.Codes.CODE_INVERTED_QUESTION_MARK,
                          SmartKeyboard.Codes.CODE_INVERTED_EXCLAMATION_MARK});
    }

    /**
     * @brief Method for enabling keyboard character while text box having data
     */
    private void enableKeyboardCharacterTextData() {
        mBundle.putIntArray(SmartKeyboard.KeyId.KEY_AVAILABLE_SPECIAL_CODES,
                new int[]{SmartKeyboard.Codes.CODE_DELETE,
                          SmartKeyboard.Codes.CODE_SHIFT,
                          SmartKeyboard.Codes.CODE_DONE,
                          SmartKeyboard.Codes.CODE_CAPSLOCK,
                          SmartKeyboard.Codes.CODE_LANGUAGE_SWITCH,
                          SmartKeyboard.Codes.CODE_SWITCH_ALPHA_SYMBOL,
                          SmartKeyboard.Codes.CODE_OUTPUT_TEXT,
                          SmartKeyboard.Codes.CODE_SETTINGS,
                          SmartKeyboard.Codes.CODE_SPACE,
                          SmartKeyboard.Codes.CODE_SHORTCUT});
    }


    /**
     * @brief Method for enabling all keyboard character
     */
    private void enableAllCharacter() {
        mBundle.putIntArray(SmartKeyboard.KeyId.KEY_AVAILABLE_SPECIAL_CODES,
                new int[]{SmartKeyboard.Codes.CODE_SHIFT,
                          SmartKeyboard.Codes.CODE_CAPSLOCK,
                          SmartKeyboard.Codes.CODE_OUTPUT_TEXT,
                          SmartKeyboard.Codes.CODE_SWITCH_ALPHA_SYMBOL,
                          SmartKeyboard.Codes.CODE_DONE,
                          SmartKeyboard.Codes.CODE_DELETE,
                          SmartKeyboard.Codes.CODE_SETTINGS,
                          SmartKeyboard.Codes.CODE_SHORTCUT,
                          SmartKeyboard.Codes.CODE_ACTION_NEXT,
                          SmartKeyboard.Codes.CODE_ACTION_PREVIOUS,
                          SmartKeyboard.Codes.CODE_LANGUAGE_SWITCH,
                          SmartKeyboard.Codes.CODE_EMOJI,
                          SmartKeyboard.Codes.CODE_SHIFT_ENTER,
                          SmartKeyboard.Codes.CODE_SYMBOL_SHIFT,
                          SmartKeyboard.Codes.CODE_ALPHA_FROM_EMOJI,
                          SmartKeyboard.Codes.CODE_TAB,
                          SmartKeyboard.Codes.CODE_SPACE,
                          SmartKeyboard.Codes.CODE_INVERTED_QUESTION_MARK,
                          SmartKeyboard.Codes.CODE_INVERTED_EXCLAMATION_MARK});
    }

    /**
     * @brief Methof to connect service
     * @param mContext context
     */
    public void onConnectToService(Context mContext) {
        mLogUtility.info(LogUtilityConstants.PA_MEAA_KEYBOARD_CONNECT_SERVICE_ENTRY);
        // We bind to the service
        mIntentConnection = new Intent();
        mIntentConnection.setClassName(SmartKeyboard.Config.PACKAGE_NAME,
                SmartKeyboard.Config.CLASS_NAME);
        bindKeyboardServiceConnection(mContext);
        mLogUtility.info(LogUtilityConstants.PA_MEAA_KEYBOARD_CONNECT_SERVICE_EXIT);
    }

    /**
     * @brief Method for bind smart key board
     * @param context context
     */
    public void bindKeyboardServiceConnection(Context context) {
        mLogUtility.info(LogUtilityConstants.PA_MEAA_KEYBOARD_BIND_SERVICE_CONNECTION_ENTRY);
        if (!isServiceConnected()) {
            context.bindService(mIntentConnection, mServiceConnection,
                    Context.BIND_AUTO_CREATE);
        }
        initializeKeyboard();
        mLogUtility.info(LogUtilityConstants.PA_MEAA_KEYBOARD_BIND_SERVICE_CONNECTION_EXIT);
    }

    /**
     * @brief Method for initialize Keyboard
     */
    private void initializeKeyboard() {
        mLogUtility.info(LogUtilityConstants.PA_MEAA_KEYBOARD_PARAMETER_INITIALIZE);
        mBundle = new Bundle();
    }

    /**
     * @brief Method for unbind smart key board
     * @param context context
     */
    public void unBindKeyboardServiceConnection(Context context) {
        mLogUtility.info(LogUtilityConstants.PA_MEAA_KEYBOARD_UNBIND_SERVICE_CONNECTION_ENTRY);
        if (isServiceConnected() && context != null) {
            context.unbindService(mServiceConnection);
            mIsServiceConnected = false;
        }
        mLogUtility.info(LogUtilityConstants.PA_MEAA_KEYBOARD_UNBIND_SERVICE_CONNECTION_EXIT);
    }

    /**
     * @brief Method for check service connected
     */
    private boolean isServiceConnected() {
        return mIsServiceConnected;
    }

    /**
     * @brief class for ResponseHandler
     */
    private class ResponseHandler extends Handler {
        @Override
        public void handleMessage(Message msg) {
            int respCode = msg.what;
            mLogUtility.info(LogUtilityConstants.PA_MEAA_KEYBOARD_RESPONSE_HANDLER_ENTRY);
            if (respCode == SmartKeyboard.MessageId.MSG_GETTING_AVAILABLE_CHARS) {
                char[] availableChars = msg.getData().getCharArray(SmartKeyboard.KeyId.KEY_AVAILABLE_CHARS);
            }
            mLogUtility.info(LogUtilityConstants.PA_MEAA_KEYBOARD_RESPONSE_HANDLER_EXIT);
        }
    }

    /*
     @brief: Method for generating alpha numeric character
     */
    private char[] generateAlphaNumericChars() {
        char[] alphaNumeric = new char[65536];
        char[] allChars = new char[65536];
        for (int index = 0; index < 65536; index++) {
            allChars[index] = ((char) index);
        }
        Matcher matcher = null;
        //pattern to match all alphanumeric characters
        Pattern alphaNumericPattern = Pattern.compile("\\p{Alnum}");
        int j = 0;
        for (char current : allChars) {
            matcher = alphaNumericPattern.matcher("" + current);
            boolean b = matcher.find();
            if (b) {
                j++;
                alphaNumeric[j] = current;
            }
        }
        alphaNumeric = Arrays.copyOfRange(alphaNumeric, 0, j);
        return alphaNumeric;
    }
}
