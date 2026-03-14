package com.fca.appmanagertestapp.testclasses;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Message;
import android.os.Messenger;
import android.os.Process;
import android.util.Log;
import android.widget.Toast;

import android.support.v4.content.FileProvider;

import com.fca.appmanagertestapp.Callbacks;
import com.fca.appmanagertestapp.MainActivity;
import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerConstants;

import static com.fca.appmanagertestapp.MainActivity.TAG;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class DRM extends BaseTestClass {

    private static int mGetDRMRequestCode = Process.myPid();
    private static int mNewDRMRequestCode = Process.myPid() + 100;
    private static int mVerifyDRMRequestCode = Process.myPid() + 200;

    static final String DRM_FILE_NAME = "drm.jar";

    public static int GetGetDRMRequestCode() {
        return mGetDRMRequestCode;
    }

    public static int GetNewDRMRequestCode() {
        return mNewDRMRequestCode;
    }

    public static int GetVerifyDRMRequestCode() {
        return mVerifyDRMRequestCode;
    }

    public static void sendVerifyDRM(String packageName) {
        Log.i(TAG, "SEND VERIFY_DRM");
        Intent request = new Intent(AppManager.ACTION_VERIFY_DRM);
        request.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
        request.putExtra(AppManager.EXTRA_REQUEST_CODE, ++mVerifyDRMRequestCode);
        request.putExtra(Intent.EXTRA_PACKAGE_NAME, packageName);
        request.putExtra(AppManager.EXTRA_CALLBACK, new Messenger(new Callbacks.VerifyDRM()));

        MainActivity.getContext().sendBroadcast(request);

        if (MainActivity.getTerminateAfterMessengerSent()) {
            Log.i(TAG, "sendVerifyDRM: System.exit(0)");
            System.exit(0);
        }
    }

    public static void newDRM() {
        final Context context = MainActivity.getContext();
        new AsyncTask<Void, Void, Boolean>() {
            @Override
            protected Boolean doInBackground(Void... voids) {
                File drmFile = context.getFileStreamPath(DRM_FILE_NAME);
                if (drmFile == null || !drmFile.exists()) {
                    // if drm.jar file not existed, copy original from assets
                    byte[] buffer = new byte[16384];
                    try (InputStream is = context.getAssets().open(DRM_FILE_NAME);
                         FileOutputStream fout = context.openFileOutput(DRM_FILE_NAME, Context.MODE_PRIVATE)) {
                        int n;
                        while ((n = is.read(buffer)) >= 0) {
                            fout.write(buffer, 0, n);
                        }

                        drmFile = context.getFileStreamPath(DRM_FILE_NAME);
                    } catch (IOException e) {
                        // log e
                    }
                }
                return (drmFile != null && drmFile.exists());
            }

            @Override
            protected void onPostExecute(Boolean result) {
                Log.i(TAG, "SEND PROCESS_NEW_DRM INTENT");
                Intent request = new Intent("com.fca.Uconnect.CommonApp.PROCESS_NEW_DRM");
                request.setPackage("com.fca.uconnectservice");

                request.putExtra("com.fca.Uconnect.CommonApp.extra.REQUEST_CODE", ++mNewDRMRequestCode);

                File drmFile = context.getFileStreamPath(DRM_FILE_NAME);
                Uri uri = FileProvider.getUriForFile(context, "com.fca.appmanagertestapp", drmFile);
                request.setData(uri);
                request.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                /// TODO: investigate grand uri permissions
                /// INFO: hotfix Permission Denial: opening provider androidx.core.content.FileProvider from ProcessRecord{9b7e7f7 6264:com.fca.uconnectservice/u0a132} (pid=6264, uid=10132) that is not exported from UID 10157
                context.grantUriPermission("com.fca.uconnectservice", uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);

                request.putExtra("com.fca.Uconnect.CommonApp.extra.CALLBACK", new Messenger(new Callbacks.NewDRM()));

                context.sendBroadcast(request/*, "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_APPMANAGER_PROCESS_NEW_DRM"*/);

                if (MainActivity.getTerminateAfterMessengerSent()) {
                    Log.i(TAG, "newDRM: System.exit(0)");
                    System.exit(0);
                }
            }
        }.execute();
    }

    public static void getDRM(String packageName) {
        Log.i(TAG, "GET_DRM");
        Intent request = new Intent(AppManager.ACTION_GET_DRM);
        request.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
        request.putExtra(AppManager.EXTRA_REQUEST_CODE, ++mGetDRMRequestCode);
        request.putExtra(Intent.EXTRA_PACKAGE_NAME, packageName);
        request.putExtra(AppManager.EXTRA_CALLBACK, new Messenger(new Callbacks.GetDRM()));

        MainActivity.getContext().sendBroadcast(request);

        if (MainActivity.getTerminateAfterMessengerSent()) {
            Log.i(TAG, "getDRM: System.exit(0)");
            System.exit(0);
        }
    }
}
