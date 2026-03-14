/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.appmanagerinstaller.installer;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.certprovider.AppManagerCertVerifier;
import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.AppManagerSAM;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.installconditions.InstallConditions;
import com.fca.uconnectservice.launcher.Launcher;
import com.fca.uconnectservice.log.AppManagerInstallerLog;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.fca.uconnectservice.appmanagerinstaller.AnsweringMachine;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.Utils;

import android.annotation.Nullable;
import android.content.Context;
import android.content.ContextWrapper;
import android.net.Uri;

 /**
  * This is class is used as API for installation in AppManager project
  * If in AppManager's class needs to install apk file, then it shall be
  * used {@link #installApp(File, String)} or
  * {@link #installApp(Uri, AnsweringMachine)}
  * Also, this class provide the {@link #isInstallConditionsApplied(File)}
  * method to checks installCondition without installation and
  * the {@link #isFcaApplication(File)} to check signature in apk file
  */
public final class InstallerApi {

    private Context mContext;

    private final String mApkFilePath;

    public InstallerApi() {
        mContext = AppManagerService.getContext();
        ContextWrapper cw = new ContextWrapper(mContext);
        mApkFilePath = cw.getDataDir() + File.separator + "apkFile";
    }

    public String getApkFilePath() {
        return mApkFilePath;
    }

    /**
     * Installs package which is contained in uri parameter (usually received from an intent).
     * Uses backup file to continue installation later if it is interrupted.
     * @param  uri reference on content of apk file
     * @param  answeringMachine callback to client. If it absent set null
     * @return true if install was successful
     */
    public boolean installApp(Uri uri, @Nullable AnsweringMachine answeringMachine) {
        boolean result = false;
        File apkFile = new File(mApkFilePath);

        if (uri == null || uri.equals(Uri.EMPTY)) {
            MLog.w(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_INSTALL_EMPTY_URI);

            answerForNullPackage(answeringMachine, AppManager.STATE_INSTALL_FAILED,
                    AppManager.ERROR_NO_APPS_LISTED);

            return result;
        }
        MLog.i(AppManagerInstallerLog.FUNC_ID,
                AppManagerInstallerLog.LOG_ID_INSTALL_URI, uri.toString());

        try (
            final InputStream inputStream = mContext.getContentResolver().openInputStream(uri);
            final FileOutputStream outputStream = new FileOutputStream(apkFile)
        ) {
            if (apkFile.createNewFile()) {
                MLog.i(AppManagerInstallerLog.FUNC_ID,
                        AppManagerInstallerLog.LOG_ID_INSTALL_TEMP_FILE_CREATED);
            } else {
                MLog.i(AppManagerInstallerLog.FUNC_ID,
                        AppManagerInstallerLog.LOG_ID_INSTALL_TEMP_FILE_REWROTE);
            }
            byte[] buffer = new byte[65535];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush();
            outputStream.close();
            String packageName = new PackageManagerApi().getPackageName(apkFile);
            if (packageName != null) {
                ApplicationManager.getInstance().setAOTA_UPDATE(packageName);
                result = new Installer().installApp(apkFile, packageName, answeringMachine);
                ApplicationManager.getInstance().addApplication(packageName);
                if (result) {
                    new Launcher().launchApp(packageName, false);
                }
                if (apkFile.delete()) {
                    MLog.i(AppManagerInstallerLog.FUNC_ID,
                            AppManagerInstallerLog.LOG_ID_INSTALL_TEMP_FILE_DELETED);
                } else {
                    MLog.w(AppManagerInstallerLog.FUNC_ID,
                            AppManagerInstallerLog.LOG_ID_INSTALL_TEMP_FILE_NOT_DELETED);
                }
            } else {
                answerForNullPackage(answeringMachine, AppManager.STATE_INSTALL_FAILED,
                        AppManager.ERROR_INTENT_FAILURE);
            }
        } catch (FileNotFoundException e) {
            MLog.w(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_EXCEPTION_FILE_NOT_FOUND,
                    Utils.getLastMethodFromThrowable(e));

            answerForNullPackage(answeringMachine, AppManager.STATE_INSTALL_FAILED,
                    AppManager.ERROR_APK_NOT_FOUND);
        } catch (IOException e) {
            MLog.w(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_EXCEPTION_IO,
                    Utils.getLastMethodFromThrowable(e));

            answerForNullPackage(answeringMachine, AppManager.STATE_INSTALL_FAILED,
                    AppManager.ERROR_IO);
        }

        return result;
    }

    /**
     * Installs package using file data to install apk (usually of a predownloaded app)
     * @param  apkFile content of apk file
     * @param  packageName string name of a package
     * @return true if install was successful
     */
    public boolean installApp(final File apkFile, final String packageName) {
        ApplicationManager.getInstance().setAOTA_UPDATE(packageName);
        boolean result = new Installer().installApp(apkFile, packageName, null);
        ApplicationManager.getInstance().addInitApplication(packageName);
        return result;
    }

    /**
     * The function check FCA signature of file
     * @param apkFile file to check
     * @return true if apk file has FCA signature
     */
    public boolean isFcaApplication(File apkFile) {
        final boolean samStatus = AppManagerSAM.getInstance().getSamState();
        boolean result = true;
        //Check signature of application if SAM is not enabled
        if (!samStatus) {
            result = new AppManagerCertVerifier().isCertificateValid(apkFile);
        }
        return result;
    }

    /**
     * The function check installConditions
     * @param apkFile file to check
     * @return true if condition is applied
     */
    public boolean isInstallConditionsApplied(File apkFile) {
        boolean result = true;
        InstallConditions ic = new InstallConditions();
        result = ic.check(apkFile);

        return result;
    }

    private static void answerForNullPackage(@Nullable AnsweringMachine answeringMachine,
                                             final int state, final int error) {
        if (answeringMachine == null) {
            return;
        }
        answeringMachine.addSession(0, "null");
        answeringMachine.onSessionComplete(0, state, error);
    }
}
