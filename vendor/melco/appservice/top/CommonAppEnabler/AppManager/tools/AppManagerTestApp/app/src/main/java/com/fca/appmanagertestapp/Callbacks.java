package com.fca.appmanagertestapp;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import com.fca.appmanagertestapp.testclasses.DRM;
import com.fca.uconnect.appmanager.AppManager;

import static com.fca.appmanagertestapp.JsonUtils.addJsonData;
import static com.fca.appmanagertestapp.JsonUtils.addJsonError;
import static com.fca.appmanagertestapp.JsonUtils.addJsonResult;
import static com.fca.appmanagertestapp.JsonUtils.sendJsonResponse;
import static com.fca.appmanagertestapp.MainActivity.TAG;

public class Callbacks {
    public static TextView sTextView;

    /**
     * https://velocity.globallogic.com/jira/browse/MRL-10408
     * Message.what = EXTRA_REQUEST_CODE
     * Message.arg1 = RESULT_OK if success or RESULT_NOK if failure
     * Message.arg2 = Set an appropriate error code
     */
    public static class RtnCallback extends Handler {
        @Override
        public void handleMessage(Message msg) {
            String status = "RTN Complete: " + msg.arg1 + " " + msg.arg2;
            Log.i(TAG, status);
            sTextView.setText(status);

            //TODO: Add error handling
            addJsonResult("arg1", msg.arg1);
            addJsonResult("arg2", msg.arg2);
            sendJsonResponse();
        }
    }

    /**
     * https://velocity.globallogic.com/jira/browse/MRL-22965
     * Message.what = EXTRA_REQUEST_CODE
     * Message.arg1 = RESULT_OK if success, RESULT_NOK if failure
     * Message.arg2 = ERROR_CODE
     * Message.setData = Last reset (ACTION_APP_RTN) epoch time(milliseconds)
     * as Bundle.putLong#EXTRA_TIME
     */
    public static class CheckLastResetCallback extends Handler {
        @Override
        public void handleMessage(Message msg) {
            String status = "Secure time = " + msg.getData().getLong(AppManager.EXTRA_TIME, 0);
            Log.i(TAG, status);
            sTextView.setText(status);

            //TODO: Add error handling
            addJsonResult("arg1", msg.arg1);
            addJsonResult("arg2", msg.arg2);
            addJsonResult("data", status);
            sendJsonResponse();
        }
    }

    /**
     * https://velocity.globallogic.com/jira/browse/MRL-10398
     * Message.what = EXTRA_REQUEST_CODE
     * Message.arg1 = RESULT_OK if success or RESULT_NOK if failure
     * Message.arg2 = Error code
     * Message.setData = {Bundle.putInt#com.fca.Uconnect.CommonApp.extra.STATE = INSTALL_STATE
     * Bundle.putFloatArray#com.fca.Uconnect.CommonApp.extra.PROGRESS = {
     * [0]: indicates the overall progress.
     * [1]: indicates the current package installing progress.}
     * Bundle.putString#com.fca.Uconnect.CommonApp.extra.PACKAGE = installing package}
     */
    public static class InstallCallback extends Handler {
        @Override
        public void handleMessage(Message msg) {
            Bundle bundle = msg.getData();
            int state = bundle.getInt(AppManager.EXTRA_STATE);
            float[] progress = bundle.getFloatArray(AppManager.EXTRA_PROGRESS);
            String packageName = bundle.getString(AppManager.EXTRA_PACKAGE_NAME);
            //TODO: Add error handling
            addJsonResult("arg1", msg.arg1);
            addJsonResult("arg2", msg.arg2);
            addJsonData("state", state);
            addJsonData("overall", progress[0]);
            addJsonData("progress", progress[1]);
            addJsonData("package", packageName);
            sendJsonResponse();
        }
    }

    /**
     * https://velocity.globallogic.com/jira/browse/MRL-10914
     * Message.what = EXTRA_REQUEST_CODE
     * Message.arg2 = RESULT_OK if success or RESULT_NOK if failure
     * Message.arg2 = ERROR_NO_DRM
     * Message.setData = DRM property data for a given “App Identifier”
     * as Bundle.putString#EXTRA_TEXT and DRM file uri as Bundle.putString#EXTRA_STREAM
     */
    public static class GetDRM extends Handler {
        @Override
        public void handleMessage(Message msg) {
            final Context context = MainActivity.getContext();
            int what = msg.what;
            int drmRequestCode = DRM.GetGetDRMRequestCode();
            if (what == drmRequestCode) {
                int result = msg.arg1;
                int error = msg.arg2;
                Log.i(TAG, "GET_DRM result: " + result);
                Toast.makeText(context, "GetDRM: result = " + result, Toast.LENGTH_LONG).show();

                addJsonResult("arg1", msg.arg1);
                addJsonResult("arg2", msg.arg2);
                addJsonResult("data", msg.getData().getString("android.intent.extra.TEXT"));
            } else {
                Log.i(TAG, "GET_DRM request code mismatch: " + Integer.toString(what));
                Toast.makeText(context, "GetDRM request code mismatch: " + what + " " + drmRequestCode, Toast.LENGTH_LONG).show();

                addJsonError("code", -32600);
                addJsonError("message", "Response ID mismatch");
            }
            sendJsonResponse();
        }
    }

    /**
     * https://velocity.globallogic.com/jira/browse/MRL-10912
     * Message.what = EXTRA_REQUEST_CODE
     * Message.arg1 = RESULT_OK if success or RESULT_NOK if failure
     * Message.arg2 = Error code
     */
    public static class VerifyDRM extends Handler {
        @Override
        public void handleMessage(Message msg) {
            final Context context = MainActivity.getContext();
            int what = msg.what;
            int drmRequestCode = DRM.GetVerifyDRMRequestCode();
            if (what == drmRequestCode) {

                int result = msg.arg1;
                int error = msg.arg2;
                Log.i(TAG, "VERIFY_DRM result: " + result);
                Toast.makeText(context, "VerifyDRM: result = " + result, Toast.LENGTH_LONG).show();

                addJsonResult("arg1", msg.arg1);
                addJsonResult("arg2", msg.arg2);
            } else {
                String message = "VERIFY_DRM request code mismatch: " + Integer.toString(what); // "VerifyDRM request code mismatch: " + what + " " + drmRequestCode
                Log.i(TAG, message);
                Toast.makeText(context, message, Toast.LENGTH_LONG).show();

                addJsonError("code", -32600);
                addJsonError("message", "Response ID mismatch");
            }
            sendJsonResponse();
        }
    }

    /**
     * https://velocity.globallogic.com/jira/browse/MRL-33218
     * Message.what = EXTRA_REQUEST_CODE
     * Message.arg1 = result of operation: RESULT_OK: SUCCESS,
     * RESULT_NOK: FAILURE
     * RESULT_UNKNOWN: UNKNOWN
     * Message.arg2 = ERROR_CODES
     * Message.getData = DRM file as Bundle.getString#EXTRA_TEXT
     */
    public static class NewDRM extends Handler {
        @Override
        public void handleMessage(Message msg) {
            final Context context = MainActivity.getContext();
            int what = msg.what;
            int drmRequestCode = DRM.GetNewDRMRequestCode();
            if (what == drmRequestCode) {
                int result = msg.arg1;
                int errorCode = msg.arg2;
                Log.i(TAG, "PROCESS_NEW_DRM result: " + Integer.toString(result) + " errorCode: " + Integer.toString(errorCode));
                Toast.makeText(context, "NewDRM: result = " + result + "; errorCode = " + errorCode, Toast.LENGTH_LONG).show();

                addJsonResult("arg1", msg.arg1);
                addJsonResult("arg2", msg.arg2);
            } else {
                Log.i(TAG, "PROCESS_NEW_DRM request code mismatch: " + Integer.toString(what));
                Toast.makeText(context, "NewDRM request code mismatch: " + what + " " + drmRequestCode, Toast.LENGTH_LONG).show();

                addJsonError("code", -32600);
                addJsonError("message", "Response ID mismatch");
            }
            sendJsonResponse();
        }
    }

    /**
     * https://velocity.globallogic.com/jira/browse/MRL-22834
     * Response	Message.what = EXTRA_REQUEST_CODE
     * Message.arg2 = RESULT_OK if checked application is avaible or RESULT_NOK if is not or failure
     * Message.arg2 = ERROR_APK_NOT_FOUND if RESULT_NOK
     */
    public static class CheckAvailability extends Handler {
        @Override
        public void handleMessage(Message msg) {
            int result = msg.arg2;
            String resultString = Integer.toString(result);

            // Display result on UI for manual testing
            Log.i(TAG, resultString);
            sTextView.append(Integer.toHexString(result));

            addJsonResult("arg1", msg.arg1);
            addJsonResult("arg2", msg.arg2);

            sendJsonResponse();
        }
    }
}
