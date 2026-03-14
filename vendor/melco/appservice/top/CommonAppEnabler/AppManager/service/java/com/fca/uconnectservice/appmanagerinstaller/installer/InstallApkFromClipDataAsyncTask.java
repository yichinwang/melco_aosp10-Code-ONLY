/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.appmanagerinstaller.installer;

import java.util.ArrayList;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.appmanagerinstaller.AnsweringMachine;
import com.fca.uconnectservice.log.AppManagerInstallerLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Messenger;

 /**
  * This class used to handle installation intent with ClipData object
  */
public final class InstallApkFromClipDataAsyncTask extends AsyncTask<Intent, Void, Void> {

    protected Void doInBackground(Intent... intents) {
        final int requestCode = intents[0].getIntExtra(AppManager.EXTRA_REQUEST_CODE, -1);
        MLog.i(AppManagerInstallerLog.FUNC_ID,
                AppManagerInstallerLog.LOG_ID_INSTALL_INTENT_CLIPDATA, requestCode);
        ClipData clipData = intents[0].getClipData();
        final boolean clipDataIsEmpty = Utils.isClipDataEmpty(clipData);
        Messenger msg = intents[0].getParcelableExtra(
                AppManager.EXTRA_CALLBACK);
        final boolean continueOnFailFlag = intents[0].getBooleanExtra(
                AppManager.EXTRA_CONTINUE_ON_FAIL, false);
        if (!clipDataIsEmpty && msg != null) {
            ArrayList<Uri> apksUri = getUriList(clipData);
            AnsweringMachine answeringMachine =
                    new AnsweringMachine(msg, intents[0].getIntExtra(
                            AppManager.EXTRA_REQUEST_CODE, 0), apksUri.size());
            InstallerApi installer = new InstallerApi();
            for (Uri uri : apksUri) {
                if (!installer.installApp(uri, answeringMachine)) {
                    if (!continueOnFailFlag){
                        break;
                    }
                }
            }
        } else {
            if (clipDataIsEmpty && msg != null) {
                AnsweringMachine answeringMachine =
                        new AnsweringMachine(msg, requestCode, 0);
                answeringMachine.addSession(-1, "EmptyClipData");
                answeringMachine.onSessionComplete(0, AppManager.STATE_INSTALL_FAILED,
                        AppManager.ERROR_NO_APPS_LISTED);
            }
            MLog.w(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_INSTALL_INTENT_ERROR);
        }
        return null;
    }

    /**
     * Convert ClipData to ArrayList of Uri
     * @param  incomingData ClipData from {@see #mInstallFromClipDataReceiver}
     * @return easy-to-use data format
     */
    private ArrayList<Uri> getUriList(ClipData incomingData) {
        ArrayList<Uri> result = new ArrayList<>();
        for (int i = 0; i < incomingData.getItemCount(); i++) {
            Uri uri = incomingData.getItemAt(i).getUri();
            result.add(uri);
        }
        return result;
    }
}
