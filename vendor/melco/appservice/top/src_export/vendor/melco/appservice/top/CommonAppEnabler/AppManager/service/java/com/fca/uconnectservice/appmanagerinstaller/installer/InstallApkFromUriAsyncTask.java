/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.appmanagerinstaller.installer;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.appmanagerinstaller.AnsweringMachine;
import com.fca.uconnectservice.log.AppManagerInstallerLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Messenger;

 /**
  * This class used to handle installation intent with URI object
  */
public final class InstallApkFromUriAsyncTask extends AsyncTask<Intent, Void, Void> {

    protected Void doInBackground(Intent... intents) {
        final int requestCode = intents[0].getIntExtra(AppManager.EXTRA_REQUEST_CODE, -1);
        MLog.i(AppManagerInstallerLog.FUNC_ID,
                AppManagerInstallerLog.LOG_ID_INSTALL_INTENT_URI, requestCode);
        Uri uri = intents[0].getData();
        Messenger msg = intents[0].getParcelableExtra(
                AppManager.EXTRA_CALLBACK);
        if (uri != null && msg != null) {
            AnsweringMachine answeringMachine =
                    new AnsweringMachine(msg, intents[0].getIntExtra(
                            AppManager.EXTRA_REQUEST_CODE, 0), 1);
            new InstallerApi().installApp(uri, answeringMachine);
        } else {
            if (uri == null && msg != null) {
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
}
