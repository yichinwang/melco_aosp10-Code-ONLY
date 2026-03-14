/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.inputmethod.latin.smartinput;

import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.Log;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class SmartInputService extends Service {

    private static final String TAG = SmartInputService.class.getSimpleName();

    private static final int MSG_SETTING_AVAILABLE_CHARS = 1013;
    private static final int MSG_GETTING_AVAILABLE_CHARS = 1014;
    private static final String KEY_AVAILABLE_CHARS = "_key_available_chars_";
    private static final String KEY_AVAILABLE_SPECIAL_CODES = "_key_available_special_codes_";
    private static final String USER_DEBUG = "userdebug";

    private Messenger mMessenger;


    @Override
    public IBinder onBind(Intent intent) {
        mMessenger = new Messenger(new IncomingHandler());
        printLog("onBind " + intent+ ",mMessenger " + mMessenger);
        return mMessenger.getBinder();
    }

    @Override
    public boolean onUnbind(Intent intent) {
        printLog("onUnbind " + intent+ ",mMessenger " + mMessenger);
        SmartInputManager.getInstance().clearAvailableKeys();
        return super.onUnbind(intent);
    }


    private class IncomingHandler extends Handler {

        private IncomingHandler() {
            SmartInputManager.init(SmartInputService.this);
        }

        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case MSG_SETTING_AVAILABLE_CHARS:
                    printLog("handleMessage MSG_SETTING_AVAILABLE_CHARS data" + msg.getData());
                    if (msg.getData() != null) {
                        char[] availableChars = msg.getData().getCharArray(KEY_AVAILABLE_CHARS);
                        int[] availableSpecialCodes = msg.getData().getIntArray(KEY_AVAILABLE_SPECIAL_CODES);
                        SmartInputManager.getInstance().setAvailableKeys(availableChars, availableSpecialCodes);
                    }
                    break;
                case MSG_GETTING_AVAILABLE_CHARS:
                    printLog(" handleMessage MSG_GETTING_AVAILABLE_CHARS data" + msg.replyTo);
                    //provide chars
                    Message msgAns = Message.obtain(null, MSG_GETTING_AVAILABLE_CHARS);
                    Bundle b = new Bundle();
                    b.putCharArray(KEY_AVAILABLE_CHARS, SmartInputManager.getInstance().getAvailableKeys());
                    msgAns.setData(b);
                    try {
                        msg.replyTo.send(msgAns);
                    } catch (RemoteException e) {
                        //ignore
                        printLog("MSG_GETTING_AVAILABLE_CHARS remote exception " + e.getLocalizedMessage());
                    }
                    break;
                default:
                    super.handleMessage(msg);
            }
        }
    }

    private static void printLog(String message) {
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.d(TAG, message);
        }
    }

}
