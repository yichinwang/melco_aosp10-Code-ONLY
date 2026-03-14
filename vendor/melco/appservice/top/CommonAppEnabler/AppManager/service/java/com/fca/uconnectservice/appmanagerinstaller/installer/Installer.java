/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.appmanagerinstaller.installer;

import static com.fca.uconnectservice.log.Const.DELIMITER_TWO_COLONS;
import static com.fca.uconnectservice.log.LogUtil.installerStatusToString;
import static com.mitsubishielectric.ahu.lib.utillib.Utils.getLastMethodFromThrowable;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.Utils;
import com.fca.uconnectservice.appmanagerinstaller.AnsweringMachine;
import com.fca.uconnectservice.appmanagerinstaller.LocalIntentReceiver;
import com.fca.uconnectservice.log.AppManagerInstallerLog;
import com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverApi;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.fca.uconnectservice.saver.InstallerSaver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.net.Uri;

 /**
  * This class is used as a main engine to install apk file.
  * Do not use this class as public class instead {@link InstallerApi}
  */
public final class Installer {

    private Context mContext;

    public Installer() {
        mContext = AppManagerService.getContext();
    }

    /**
     * Install package using file data to install apk and send callback
     * to client
     * @param  apkFile content of apk file
     * @param  packageName string name of a package
     * @param  answeringMachine callback to client. If it absent send null
     * @return true if install was successful
     */
    boolean installApp(@NonNull final File apkFile, @NonNull final String packageName,
            @Nullable AnsweringMachine answeringMachine) {
        boolean result = false;
        PackageInstaller packageInstaller =
                mContext.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params =
                new PackageInstaller.SessionParams(
                        PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(packageName);
        setPermissions(apkFile, packageName, params);
        PackageInstaller.Session session = null;
        OutputStream outputStream = null;
        InputStream inputStream = null;
        final double FILE_READING_WORK = 0.85d;
        final double FSYNC_WORK = 0.9d;
        int sessionId = 0;
        try {
            // Create session and register callbacks for checking session status
            // and send status to AppManager's client
            sessionId = packageInstaller.createSession(params);
            MLog.i(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_INSTALL_SESSION_CREATED, sessionId, packageName);
            if (answeringMachine != null) {
                answeringMachine.addSession(sessionId, packageName);
            }
            // Check pre-install conditions: signature and installCondition
            if (checkPreInstallConditions(sessionId, apkFile, answeringMachine)) {
                // Prepare to install
                session = packageInstaller.openSession(sessionId);
                outputStream = session.openWrite(packageName + ".apk", 0, -1);
                inputStream = new FileInputStream(apkFile);
                //Hash apk calculation using MessageDigest while it is copying
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                byte[] buffer = new byte[65536];
                //Coping file is 85% at all installation operation
                final double fileSize =
                        inputStream.available() / FILE_READING_WORK;
                int bytesRead;
                int bytesReaded = 0;
                // Coping data from file to PackageInstaller
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    md.update(buffer, 0, buffer.length);
                    outputStream.write(buffer, 0, bytesRead);
                    //Progress consists of unziping and system work
                    //Set unziping progress
                    if (answeringMachine != null) {
                        bytesReaded += bytesRead;
                        final double progress = (bytesReaded / fileSize);
                        answeringMachine.onProgressChanged(sessionId,
                                AppManager.STATE_INSTALL_STARTED,
                                progress);
                    }
                }
                MLog.i(AppManagerInstallerLog.FUNC_ID,
                        AppManagerInstallerLog.LOG_ID_INSTALL_COPING_COMPLETE, sessionId);
                // needed to ensure bytes have been persisted to disk
                // and then close when finished
                session.fsync(outputStream);
                if (answeringMachine != null) {
                    answeringMachine.onProgressChanged(sessionId,
                            AppManager.STATE_INSTALL_STARTED,
                                    FSYNC_WORK);
                }
                MLog.i(AppManagerInstallerLog.FUNC_ID,
                        AppManagerInstallerLog.LOG_ID_INSTALL_FSYNC_COMPLETE, sessionId);
                inputStream.close();
                inputStream = null;
                outputStream.close();
                outputStream = null;
                final LocalIntentReceiver receiver = new LocalIntentReceiver();
                session.commit(receiver.getIntentSender());
                MLog.i(AppManagerInstallerLog.FUNC_ID,
                        AppManagerInstallerLog.LOG_ID_INSTALL_COMMITED, sessionId);

                /**
                 * Wait for the result of the operation (blocking call) and notify a caller
                 * about it if the corresponding callback has been provided.
                 * It can be interrupted, for example, when the SUSPEND power state is entered.
                 * In this case, the operation is considered failed.
                 */
                final Intent installResult = receiver.getResult();

                final int status = installResult.getIntExtra(
                        PackageInstaller.EXTRA_STATUS,
                                PackageInstaller.STATUS_FAILURE);
                int stateOfInstall = AppManager.STATE_INSTALL_FAILED;
                if (status == PackageInstaller.STATUS_SUCCESS){
                    stateOfInstall = AppManager.STATE_INSTALL_FINISHED;
                    byte[] hashArray = md.digest();
                    savePackageName(packageName, hashArray);
                    result = true;
                }
                MLog.i(AppManagerInstallerLog.FUNC_ID, AppManagerInstallerLog.LOG_ID_INSTALL_FINISH,
                        sessionId, installerStatusToString(status));

                if (answeringMachine != null) {
                    answeringMachine.onSessionComplete(sessionId,
                            stateOfInstall, status);
                }
            }
        } catch (IOException e) {
            MLog.e(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_EXCEPTION_IO, sessionId,
                    packageName + DELIMITER_TWO_COLONS + getLastMethodFromThrowable(e));
            if (answeringMachine != null){
                answeringMachine.onSessionComplete(sessionId,
                        AppManager.STATE_INSTALL_FAILED,
                                AppManager.ERROR_IO);
            }
        } catch (SecurityException e){
            MLog.e(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_EXCEPTION_SECURITY, sessionId,
                    packageName + DELIMITER_TWO_COLONS + getLastMethodFromThrowable(e));
            if (answeringMachine != null){
                answeringMachine.onSessionComplete(sessionId,
                        AppManager.STATE_INSTALL_FAILED,
                                AppManager.ERROR_IO);
            }
        } catch (IllegalArgumentException e){
            MLog.e(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_EXCEPTION_ILLEGAL_ARGUMENT, sessionId,
                    packageName + DELIMITER_TWO_COLONS +  getLastMethodFromThrowable(e));
            if (answeringMachine != null){
                answeringMachine.onSessionComplete(sessionId,
                        AppManager.STATE_INSTALL_FAILED,
                                AppManager.ERROR_IO);
            }
        } catch (NoSuchAlgorithmException e) {
            MLog.e(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_EXCEPTION_NO_SUCH_ALGORITHM, sessionId,
                    packageName + DELIMITER_TWO_COLONS + getLastMethodFromThrowable(e));
            if (answeringMachine != null){
                answeringMachine.onSessionComplete(sessionId,
                        AppManager.STATE_INSTALL_FAILED, AppManager.ERROR_IO);
            }
        } catch (InterruptedException e) {
            MLog.w(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_INSTALL_APP_EXCEPTION_INTERRUPTED, sessionId,
                    packageName + DELIMITER_TWO_COLONS + getLastMethodFromThrowable(e));
            Thread.currentThread().interrupt();
            if (answeringMachine != null) {
                answeringMachine.onSessionComplete(sessionId,
                        AppManager.STATE_INSTALL_FAILED,
                        PackageInstaller.STATUS_FAILURE);
            }
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    MLog.w(AppManagerInstallerLog.FUNC_ID,
                            AppManagerInstallerLog.LOG_ID_EXCEPTION_IO, sessionId,
                            packageName + DELIMITER_TWO_COLONS + getLastMethodFromThrowable(e));
                }
            }
            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (IOException e) {
                    MLog.w(AppManagerInstallerLog.FUNC_ID,
                            AppManagerInstallerLog.LOG_ID_EXCEPTION_IO, sessionId,
                            packageName + DELIMITER_TWO_COLONS + getLastMethodFromThrowable(e));
                }
            }
            if (session != null) {
                session.close();
                MLog.i(AppManagerInstallerLog.FUNC_ID,
                        AppManagerInstallerLog.LOG_ID_INSTALL_SESSION_CLOSED, sessionId);
            }
            if (sessionId > 0) {
                try {
                    packageInstaller.abandonSession(sessionId);
                    MLog.i(AppManagerInstallerLog.FUNC_ID,
                            AppManagerInstallerLog.LOG_ID_INSTALL_SESSION_ABANDONED, sessionId);
                } catch (SecurityException e) {
                    MLog.i(AppManagerInstallerLog.FUNC_ID,
                            AppManagerInstallerLog.LOG_ID_INSTALL_SESSION_ABANDON_FAILED,
                            sessionId);
                }
            }
        }
        if (result) {
            ManifestReceiverApi manApi = new ManifestReceiverApi();
            manApi.addFromManifest(apkFile, packageName);
        }
        return result;
    }

    /**
     * There is granting permissions for 2nd party applications
     * during installaton.
     *
     * @param apkFile from witch functions gets requested permissions
     * @param packageName of installed application
     * @param params curret SessionParams
     */
    private void setPermissions(File apkFile, String packageName,
            PackageInstaller.SessionParams params) {
        PackageManager pm = mContext.getPackageManager();
        PackageInfo info = new PackageManagerApi().
                getPermissionOfApkFile(apkFile.getAbsolutePath());
        if ((info != null) && (info.requestedPermissions != null)) {
            for (String permission : info.requestedPermissions) {
                MLog.i(AppManagerInstallerLog.FUNC_ID,
                        AppManagerInstallerLog.LOG_ID_INSTALL_ADD_PERMISSION, permission);
            }
            params.setGrantedRuntimePermissions(info.requestedPermissions);
        } else {
            MLog.w(AppManagerInstallerLog.FUNC_ID,
                    AppManagerInstallerLog.LOG_ID_INSTALL_APK_NOT_FOUND, packageName);
        }
    }

    /**
     * The function check conditions before start installations
     * The first condition is check install conditions in
     * {@link #isInstallConditionsApplied(File)}.
     * The second condition is check signature of apk file
     * in {@link #isFcaApplication(File)}
     *
     * @param sessionId number of session to check
     * @param apkFile file to check
     * @param answeringMachine callback to the client. If it absent set null
     * @return true if all conditions is applied
     */
    private boolean checkPreInstallConditions(int sessionId, File apkFile,
            @Nullable AnsweringMachine answeringMachine) {
        boolean result = true;
        InstallerApi api = new InstallerApi();
        if (!api.isInstallConditionsApplied(apkFile)) {
            result = false;
            if (answeringMachine != null) {
                answeringMachine.onSessionComplete(sessionId,
                        AppManager.STATE_INSTALL_FAILED,
                                AppManager.ERROR_INSTALL_CONDITION);
            }
        } else if (!api.isFcaApplication(apkFile)) {
            result = false;
            if (answeringMachine != null) {
                answeringMachine.onSessionComplete(sessionId,
                        AppManager.STATE_INSTALL_FAILED,
                                AppManager.ERROR_APK_NOT_SIGNED);
            }
        }
        return result;
    }

    /**
     * Save name of installed package to file {@link #INSTALED_APP_FILE}
     * @param packageName of installed file
     * @see #installApp(Uri, String)
     */
    private void savePackageName(String packageName, byte[] hashArray) {
        new InstallerSaver(mContext).saveApplication(packageName,
                Utils.getFileHash(hashArray));
    }

}
