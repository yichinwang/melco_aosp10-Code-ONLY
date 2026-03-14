package com.fca.appmanagertestapp.testclasses;

import android.content.Intent;
import android.os.Handler;
import android.os.Messenger;
import android.util.Log;

import com.fca.appmanagertestapp.Callbacks;
import com.fca.appmanagertestapp.MainActivity;
import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerConstants;

import static com.fca.appmanagertestapp.MainActivity.TAG;
import static com.fca.uconnect.appmanager.AppManager.*;

public class RTN extends BaseTestClass {

    public static void sendAPP_RTN() {
        sendRtnIntent(ACTION_APP_RTN, new Callbacks.RtnCallback());
    }

    public static void sendCLEAR_PERSONAL_DATA() {
        sendRtnIntent(ACTION_CLEAR_PERSONAL_DATA_RTN, new Callbacks.RtnCallback());
    }

    public static void sendCheckLastRTN() {
        sendRtnIntent(ACTION_CHECK_LAST_RESET, new Callbacks.CheckLastResetCallback());
    }

    public static void sendHMI_RTN() {
        sendRtnIntent(AppManagerConstants.ACTION_HMI_RTN, new Callbacks.RtnCallback());
    }

    private static void sendRtnIntent(String action, Handler cb) {
        Intent intent = new Intent(action);
        intent.setPackage(AppManager.UCONNECT_SERVICE_PACKAGE);
        intent.putExtra(EXTRA_REQUEST_CODE, requestCode++);
        intent.putExtra(EXTRA_CALLBACK, new Messenger(cb));

        final String actionForLog = action.replace("com.fca.Uconnect.CommonApp.", "");
        Log.i(TAG, "SEND " + actionForLog + " INTENT");

        MainActivity.getContext().sendBroadcast(intent);

        if (MainActivity.getTerminateAfterMessengerSent()) {
            Log.i(TAG, "sendRtnIntent: System.exit(0)");
            System.exit(0);
        }
    }

}
