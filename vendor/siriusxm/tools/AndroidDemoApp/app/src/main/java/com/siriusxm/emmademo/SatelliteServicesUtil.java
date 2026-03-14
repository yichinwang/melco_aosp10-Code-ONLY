package com.siriusxm.emmademo;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

public class SatelliteServicesUtil {

    public static final String TAG = SatelliteServicesUtil.class.getSimpleName();
    private static final String DL_PACKAGE_STRING = "com.siriusxm.svcsxedl";
    private static final String DL_SERVICE_STRING = "com.siriusxm.svcsxedl.SxeDlService";
    private static final String DL_ACTION_START_SERVICE = "com.siriusxm.svcsxedl.START";
    private static final String DL_EXTRA_DATA_SERVICES = "com.siriusxm.DataServices";
    private static final String DL_ENABLED_SERVICES = "bcatimage,cclogo,gd,ivsm,phonetics,sportslogo,wbmd";
    private static final String DL_EXTRA_DEVICE_PATH = "com.siriusxm.SdarsDevicePath";
    private static final String DL_EXTRA_HTTP_PORT = "com.siriusxm.HttpPort";
    private static final String DL_HTTP_PORT = "8089";
    private static final String DL_EXTRA_SERVER = "com.siriusxm.Server";
    private static final String DL_RESOURCE_DIR = "com.siriusxm.ResourcesDir";

    public static class Settings {
        // null means not present.

        // Possible values:
        // "/dev/ttyS1" or whatever the uart path is.
        // "123.456.78.1:1515" or wherever the IP-based Mimosa host is (if running
        // the IP-based Mimosa-specific SvcSxeDL apk).
        String dlDevPath = null;

        // Mandatory.  ":8089" or "127.0.0.1:8089" or some unix domain socket host
        String dlServer = null;
    }

    public static void startSxeDl(Context context, Settings settings) {

        Log.i(TAG, "Starting SXeDL Service");

        Intent intent;

        intent = new Intent();
        intent.putExtra(DL_EXTRA_DATA_SERVICES, DL_ENABLED_SERVICES);
        if (settings.dlDevPath != null) {
            intent.putExtra(DL_EXTRA_DEVICE_PATH, settings.dlDevPath);
        }

        intent.putExtra(DL_EXTRA_HTTP_PORT, DL_HTTP_PORT);
        if (settings.dlServer != null) {
            intent.putExtra(DL_EXTRA_SERVER, settings.dlServer);
        }

        intent.setComponent(
                new ComponentName(DL_PACKAGE_STRING, DL_SERVICE_STRING));
        intent.setAction(DL_ACTION_START_SERVICE);
        try {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent);
            }
            else {
                context.startService(intent);
            }
        } catch (NullPointerException ex) {
            // no app is available to receive the intent
            Log.e(TAG, "FAILED TO START SXeDL Service: " + ex.getMessage());
        }
    }

    public static boolean stopSxeDl(Context context) {
        Log.i(TAG, "Stopping SXeDl Service");

        Intent intent = new Intent();

        intent.setComponent(
                new ComponentName(DL_PACKAGE_STRING, DL_SERVICE_STRING));
        intent.setAction(DL_ACTION_START_SERVICE);
        boolean stopped = false;
        try {
            stopped = context.stopService(intent);
        } catch (NullPointerException ex) {
            // no app is available to receive the intent
            Log.e(TAG, "FAILED TO STOP SXEDLSERVICE: " + ex.getMessage());
        }
        Log.v(TAG, "Stopped DL: " + stopped);
        return stopped;
    }
}
