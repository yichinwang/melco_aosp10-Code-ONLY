/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.appmanagerinstaller.uninstaller;

import static com.fca.uconnectservice.log.Const.DELIMITER_TWO_COLONS;
import static com.fca.uconnectservice.log.LogUtil.installerStatusToString;

import java.util.ArrayList;
import java.util.Map;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.appmanagerdrm.AppManagerDRM;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.appmanagerinstaller.AnsweringMachine;
import com.fca.uconnectservice.appmanagerinstaller.LocalIntentReceiver;
import com.fca.uconnectservice.log.AppManagerInstallerLog;
import com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverApi;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.fca.uconnectservice.saver.InstallerSaver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.annotation.Nullable;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;

 /**
  * This class is used for uninstallation 2nd party applications.
  * This class also could be used for uninstalation process in
  * the AppManager project
  */
public final class Uninstaller {

    private Context mContext;

    public Uninstaller() {
        mContext = AppManagerService.getContext();
    }

    /**
     * Delete package
     * @param  packageName package to uninstall
     * @param  answeringMachine callback to client. If it absent send null
     * @return true if uninstalling is success
     */
    public boolean uninstallApp(String packageName, @Nullable AnsweringMachine answeringMachine) {
        boolean result = false;
        MLog.i(AppManagerInstallerLog.FUNC_ID,
                AppManagerInstallerLog.LOG_ID_UNINSTALL_START, packageName);
        final int UNINSTALL_SESSION = 0;
        final double INIT_WORK = 0.33d;
        ApplicationManager.getInstance().setAOTA_UPDATE(packageName);
        PackageInstaller packageInstaller =
                mContext.getPackageManager().getPackageInstaller();
        if (answeringMachine != null) {
            answeringMachine.addSession(UNINSTALL_SESSION, packageName);
            answeringMachine.onProgressChanged(UNINSTALL_SESSION,
                    AppManager.STATE_UNINSTALL_STARTED,
                            INIT_WORK);
        }
        LocalIntentReceiver receiver = new LocalIntentReceiver();
        // The uninstallation of
        // com.fca.uconnect.fcacustompermissions is prohibited
        if (packageName.equals(AppManagerConstants.FCA_PERMISSION_APK)) {
            final int status = PackageInstaller.STATUS_FAILURE_BLOCKED;
            final int stateOfUninstall = AppManager.STATE_UNINSTALL_FAILED;
            MLog.i(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_UNINSTALL_FINISHED,
                    installerStatusToString(status) +
                            DELIMITER_TWO_COLONS + packageName);
            if (answeringMachine != null) {
                answeringMachine.onSessionComplete(UNINSTALL_SESSION,
                        stateOfUninstall, status);
            }
        } else {
            if (isAppInstalled(packageName)) {
                packageInstaller.uninstall(packageName, receiver.getIntentSender());

                int status = PackageInstaller.STATUS_FAILURE;
                try {
                    /**
                     * Wait for the result of the operation (blocking call) and notify a caller
                     * about it if the corresponding callback has been provided.
                     * It can be interrupted, for example, when the SUSPEND power state is entered.
                     * In this case, the operation is considered failed.
                     */
                    final Intent uninstallResult = receiver.getResult();
                    status = uninstallResult.getIntExtra(PackageInstaller.EXTRA_STATUS,
                            PackageInstaller.STATUS_FAILURE);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                int stateOfUninstall = AppManager.STATE_UNINSTALL_FAILED;
                if (status == PackageInstaller.STATUS_SUCCESS) {
                    stateOfUninstall = AppManager.STATE_UNINSTALL_FINISHED;
                    ApplicationManager.getInstance().removeApplication(packageName);
                    removePackageName(packageName);
                    result = true;
                }
                MLog.i(AppManagerInstallerLog.FUNC_ID,
                        AppManagerInstallerLog.LOG_ID_UNINSTALL_FINISHED,
                        installerStatusToString(status) +
                                DELIMITER_TWO_COLONS + packageName);
                if (answeringMachine != null) {
                    answeringMachine.onSessionComplete(UNINSTALL_SESSION,
                            stateOfUninstall, status);
                }
            } else {
                ApplicationManager.getInstance().removeApplication(packageName);
                if (answeringMachine != null) {
                    answeringMachine.onSessionComplete(UNINSTALL_SESSION,
                            AppManager.STATE_UNINSTALL_FAILED,
                                    AppManager.ERROR_APK_NOT_FOUND);
                }
            }
        }
        if (result) {
            ManifestReceiverApi manApi = new ManifestReceiverApi();
            manApi.removeEntry(packageName);
        }
        return result;
    }

    /**
     * Uninstall all 2nd party applications, those was installed by
     * AppManager
     */
    public void uninstallAll(boolean isRstExemptConsidered) {
        AppManagerDRM drm = new AppManagerDRM(mContext);
        ArrayList<String> exemptApps = drm.getRstExemptAppList();
        Map<String, ?> appsList = new InstallerSaver(mContext).
                getAllInstalledAplication();
        for (Map.Entry<String,?> entry : appsList.entrySet()) {
            String packageName = entry.getKey();
            // The uninstallation of
            // com.fca.uconnect.fcacustompermissions is prohibited
            if (!packageName.equals(AppManagerConstants.FCA_PERMISSION_APK)) {
                if (!isRstExemptConsidered || !exemptApps.contains(packageName)) {
                    uninstallApp(packageName, null);
                }
            }
        }
    }

    /**
     * Remove name of uninstalled package to file {@link #INSTALED_APP_FILE}
     * @param packageName of uninstalled file
     * @see #uninstallApp(String)
     */
    private void removePackageName(String packageName) {
        new InstallerSaver(mContext).removeApplication(packageName);
    }

    private boolean isAppInstalled(String packageName) {
        InstallerSaver installerSaver = new InstallerSaver(mContext);
        if (new PackageManagerApi().isPackageExist(packageName)) {
            return true;
        } else if (installerSaver.isAppInstalled(packageName)) {
            installerSaver.removeApplication(packageName);
        }

        return false;
    }

}
