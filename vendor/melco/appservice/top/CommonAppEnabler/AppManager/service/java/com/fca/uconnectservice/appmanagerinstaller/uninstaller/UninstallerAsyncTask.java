/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.appmanagerinstaller.uninstaller;

import java.util.ArrayList;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.appmanagerinstaller.AnsweringMachine;
import com.fca.uconnectservice.log.AppManagerInstallerLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.content.ClipData;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Messenger;

/**
 * This class used to handle uninstallation intent
 */
public final class UninstallerAsyncTask extends AsyncTask<Intent, Void, Void> {

    @Override
    protected Void doInBackground(Intent... intents) {
        final int requestCode = intents[0].getIntExtra(
            AppManager.EXTRA_REQUEST_CODE, -1);
        MLog.i(AppManagerInstallerLog.FUNC_ID,
                AppManagerInstallerLog.LOG_ID_UNINSTALL_INTENT, requestCode);
        ClipData clipData = intents[0].getClipData();
        final boolean clipDataIsEmpty = Utils.isClipDataEmpty(clipData);
        Messenger msg = intents[0].getParcelableExtra(
                AppManager.EXTRA_CALLBACK);
        final boolean continueOnFailFlag = intents[0].getBooleanExtra(
                AppManager.EXTRA_CONTINUE_ON_FAIL, false);
        String packageFromExtras = intents[0].getStringExtra(
                AppManager.EXTRA_PACKAGE_NAME);
        if (packageFromExtras == null) {
            packageFromExtras = intents[0].getStringExtra(Intent.EXTRA_PACKAGE_NAME);
        }
        if (!clipDataIsEmpty && msg != null) {
            MLog.i(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_UNINSTALL_INTENT_CLIPDATA);
            ArrayList<String> packageList = getPackageList(clipData);
            AnsweringMachine answeringMachine =
                    new AnsweringMachine(msg, requestCode, packageList.size());
            Uninstaller uninstaller = new Uninstaller();
            for (String packageName : packageList) {
                if (!uninstaller.uninstallApp(packageName, answeringMachine)) {
                    if (!continueOnFailFlag) {
                        break;
                    }
                }
            }
        } else if (clipDataIsEmpty && packageFromExtras != null && msg != null) {
            MLog.i(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_UNINSTALL_INTENT_EXTRAS);
            AnsweringMachine answeringMachine =
                    new AnsweringMachine(msg, requestCode, 1);
            Uninstaller uninstaller = new Uninstaller();
            uninstaller.uninstallApp(packageFromExtras, answeringMachine);
        } else {
            if (clipDataIsEmpty && packageFromExtras == null && msg != null) {
                AnsweringMachine answeringMachine =
                        new AnsweringMachine(msg, requestCode, 0);
                answeringMachine.addSession(-1, "EmptyClipData");
                answeringMachine.onSessionComplete(0, AppManager.STATE_UNINSTALL_FAILED,
                        AppManager.ERROR_NO_APPS_LISTED);
            }
            MLog.w(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_UNINSTALL_INTENT_ERROR);
        }
        return null;
    }

    /**
     * Convert ClipData to ArrayList of String
     * @param incomingData
     * @return easy-to-use data format
     */
    private ArrayList<String> getPackageList(ClipData incomingData) {
        ArrayList<String> result = new ArrayList<>();
        for (int i = 0; i < incomingData.getItemCount(); i++) {
            String packageName = incomingData.getItemAt(i).getText().toString();
            result.add(packageName);
        }
        return result;
    }

}
