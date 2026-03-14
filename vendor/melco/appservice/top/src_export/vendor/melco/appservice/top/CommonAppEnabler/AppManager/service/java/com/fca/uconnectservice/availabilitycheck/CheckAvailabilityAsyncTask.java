/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.availabilitycheck;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.appmanagerdrm.AppManagerDRM;
import com.fca.uconnectservice.AppManagerSAM;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.certprovider.AppManagerCertVerifier;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.saver.InstallerSaver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Messenger;

/**
 * AsyncTask for "com.fca.Uconnect.CommonApp.CHECK_APP_AVAILABILITY" action
 * processing
 */
public final class CheckAvailabilityAsyncTask extends AsyncTask<Intent, Void, Void> {
    protected Void doInBackground(Intent... intents) {
        final int requestCode =
                intents[0].getIntExtra(AppManager.EXTRA_REQUEST_CODE, -1);
        MLog.d(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_CAAT_DO_IN_BACKGROUND, requestCode);
        final Messenger callback =
                intents[0].getParcelableExtra(AppManager.EXTRA_CALLBACK);
        final String packageName =
                intents[0].getStringExtra(AppManager.EXTRA_PACKAGE_NAME);
        if (callback != null) {
            if (packageName != null) {
                MLog.d(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_CAAT_PACKAGENAME, packageName);
                int result = isPackageValid(packageName,
                        AppManagerSAM.getInstance().getSamState());
                Utils.sendMessage(callback, null, requestCode,
                        AppManager.ERROR_NONE, result, Utils.CREATE_MESSAGE);
            } else {
                Utils.sendMessage(callback, null, requestCode,
                        AppManager.RESULT_NOK, AppManager.ERROR_APK_NOT_FOUND,
                                Utils.CREATE_MESSAGE);
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_CAAT_NULLED_PACKAGE);
            }
        } else {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_CAAT_NULLED_MESSANGER);
        }
        return null;
    }

    private int codeOfAppAvailable(String packageName){
        int result = AppManagerConstants.OTHER_ERROR;
        ApplicationManager applicationManager = ApplicationManager.getInstance();
        if (applicationManager != null) {
            result = applicationManager.getStatusForApp(packageName);
        }
        return result;
    }

       /**
     * The function checks hash of installed aplication.
     * @param packageName of application to check
     * @return true if the saved hash is equal to the hash
     * of base APK for this applications
     * if a application is 1nd or 3rd then return true
     */
    private int isPackageValid(String packageName, boolean isSamEnabled) {
        int result = AppManagerConstants.OTHER_ERROR;
        AppManagerDRM mDrm = new AppManagerDRM(AppManagerService.getContext());
        // if package is listed in drm file, then it is treated as 2ndPartyApp
        // and certification and hash has to be checked
        int isPackage2ndPartyApp = mDrm.isPackageListedInDRM(packageName);
        if (isPackage2ndPartyApp == AppManager.ERROR_NONE) {
            if (isSamEnabled) {
                result = codeOfAppAvailable(packageName);
                MLog.d(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_CAAT_SAM_ENABLED, result);
            }
            else {
                String hashSaved = new InstallerSaver(AppManagerService.getContext()).
                        getApplicationHash(packageName);
                ApplicationManager am = ApplicationManager.getInstance();
                if (Utils.apkHashMatch(packageName, hashSaved)) {
                    result = AppManagerConstants.AVAILABLE;
                    am.setAPKHASH_ERR(packageName, false);
                } else {
                    result = AppManagerConstants.APKHASH_ERR;
                    am.setAPKHASH_ERR(packageName, true);
                }
                AppManagerCertVerifier cert = new AppManagerCertVerifier();
                if (cert.isApkCertified(packageName)) {
                    am.setSIGNATURE_ERR(packageName, false);
                } else {
                    result = result | AppManagerConstants.SIGNATURE_ERR;
                    am.setSIGNATURE_ERR(packageName, true);
                }

                result = result | codeOfAppAvailable(packageName);

                MLog.d(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_CAAT_RESULT, result);
            }
        }
        // if package is not listed in drm, then it is treated as 1st/3d patryApp and
        // has to be launched in any case
        else if (isPackage2ndPartyApp == AppManager.ERROR_DRM_GRANTLIST) {
            result = AppManagerConstants.AVAILABLE;
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_CAAT_THIRD_PARTY_APP_RESULT_AVAILABLE);
        }

        return result;
    }
}
