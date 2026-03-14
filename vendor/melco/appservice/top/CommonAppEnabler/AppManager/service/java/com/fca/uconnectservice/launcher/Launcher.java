/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.launcher;

import com.fca.uconnect.appmanager.AppManager;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.appmanagerdrm.AppManagerDRM;
import com.fca.uconnectservice.AppManagerSAM;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.certprovider.AppManagerCertVerifier;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.saver.InstallerSaver;
import com.fca.uconnectservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;

import static com.fca.uconnectservice.log.Const.DELIMITER_TWO_COLONS;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;
import android.os.UserHandle;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.lang.SecurityException;

public final class Launcher {

    /**
     * AppManagerService context
     * <p>It is needed for start services
     */
    private final Context mContext;

    private static ArrayList<String> sDelayedQueue = new ArrayList<>();

    /**
     * AppManagerLauncher constructor.
     * @param context needed for registration intent receivers and
     * 2nd party app launching
     */
    public Launcher() {
        mContext = AppManagerService.getContext();
    }

    /**
     * Launch all second party applications
     */
    public void launch2ndPartyApp() {
        launch();
    }

    /**
     * Create task to restore app (if it needed) and launch all installed
     * 2nd party app
     */
    public void bootComleteTask() {
        new LaunchTask().executeOnExecutor(AsyncTask.SERIAL_EXECUTOR);
    }

    /**
     * The method gets list of installed 2nd party applications
     * and launch these services in order whitch listed in
     * {@link AppManagerDRM#getAppStartSequence()}.<p>
     * Threre are three condition to start application:<ul>
     * <li>Check from {@link AppManagerDRM#isAppAutoStart(String)}
     * is true
     * <li>The application has MELCO signature
     * <li>The hash of installed application and the hash of the base
     * applications is equal</ul>
     * <p>Each service started 3 times if service will not started
     * @see #autoStart
     * @see #checkSignature
     * @see #apkHashMatch
     */
    private void launch() {
        InstallerSaver installerSaver = new InstallerSaver(mContext);
        final boolean samStatus = AppManagerSAM.getInstance().getSamState();
        if (samStatus){
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_LAUNCHER_SAM_IS_ENABLED);
        }
        LinkedHashSet<String> sequence = new AppManagerDRM(mContext).getAppStartSequence();
        for (String packageName : sequence) {
            //Check if the AppManager did the installation of application
            if (!installerSaver.isAppInstalled(packageName)) {
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_LAUNCHER_NOT_INSTALLED, packageName);
            }
            String hash = installerSaver.getApplicationHash(packageName);
            launchApp(packageName, samStatus, hash, true);
        }
    }

    /**
     * This method launches given application.
     * If SAM is not enabled then hash and sinature checks will
     * be performed
     * @param packageName Application package name
     * @param samStatus Status of SAM
     * @param hash Application hash
     * @param resetInitStatus determines wether INITIALIZING status should
     * be set to false after app launch or not
     */
    private void launchApp(String packageName, boolean samStatus, String hash, boolean resetInitStatus) {
        //Check if the application shall start by AppManager
        int launchFlag = autoStart(packageName);
        if (launchFlag == AppManagerDRM.NOT_LAUNCH_APPLICATION) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_LAUNCHER_IGNORE_LAUNCH,
                    packageName);
            return;
        } else if (launchFlag == AppManagerDRM.DRM_NO_RECORDS) {
            if (!packageName.equals(AppManagerConstants.AOTA_APK)) {
                if (!packageName.equals(AppManagerConstants.AOTA_UPDATER_APK)) {
                    if (!packageName.equals(AppManagerConstants.TC_APK)) {
                        sDelayedQueue.add(packageName);
                        MLog.i(AppManagerServiceLog.FUNC_ID,
                                AppManagerServiceLog.LOG_ID_LAUNCHER_DELAY_LAUNCH,
                                packageName);
                    }
                }
            }
            return;
        } else {
            ApplicationManager am = ApplicationManager.getInstance();
            //Check hash and signature of application if SAM is not enabled
            if (!samStatus) {
                AppManagerCertVerifier certVerifier =
                        new AppManagerCertVerifier();
                if (!Utils.apkHashMatch(packageName, hash)) {
                    MLog.w(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_LAUNCHER_HASH_ERROR,
                                    packageName);
                    if (resetInitStatus) {
                        am.setINITIALIZING(packageName, false);
                    }
                    am.setAPKHASH_ERR(packageName, true);
                    return;
                }
                if (!certVerifier.isApkCertified(packageName)) {
                    MLog.w(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_LAUNCHER_SIGNATURE_ERROR,
                                    packageName);
                    if (resetInitStatus) {
                        am.setINITIALIZING(packageName, false);
                    }
                    am.setSIGNATURE_ERR(packageName, true);
                    return;
                }
            }
            Intent intent = new Intent(AppManager.ACTION_AUTO_START);
            intent.setPackage(packageName);
            try {
                for (int i = 0; i < 3; i++) {
                    ComponentName result = mContext.
                            startForegroundServiceAsUser(intent, UserHandle.CURRENT);
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_LAUNCHER_LAUNCHING,
                            packageName);
                    if (result != null) {
                        if (resetInitStatus) {
                            am.setINITIALIZING(packageName, false);
                        }
                        break;
                    }
                }
            } catch (SecurityException e) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_LAUNCHER_SECURITY_EXCEPTION,
                        packageName + DELIMITER_TWO_COLONS + Objects.toString(e.getMessage()));
            }
        }
    }

    /**
     * This method launches application with given packageName
     * @param packageName
     * @param resetInitStatus determines wether INITIALIZING status should
     * be set to false after app launch or not
     */
    public void launchApp(String packageName, boolean resetInitStatus) {
        String hash = new InstallerSaver(mContext).
                getApplicationHash(packageName);
        launchApp(packageName, AppManagerSAM.getInstance().getSamState(),
                hash, resetInitStatus);
    }

    /**
     * The method check auto start parameter from drm for service
     * @param packageName of service
     * @return there are three variant of return<ul>
     * <li>{@link AppManagerDRM#LAUNCH_APPLICATION} if application
     * should be started
     * <li>{@link AppManagerDRM#NOT_LAUNCH_APPLICATION} if application
     * shouldn't be started
     * <li>{@link AppManagerDRM#DRM_NO_RECORDS} if there are no records
     * about the application. In this case application will be sent to
     * {@link #sDelayedQueue}. This is a sequance of instaling application
     * from AOTA. At first AOTA install application, but it could be that
     * the records in DRM is absent. Then AOTA send NEW_DRM action and
     * then AppManager re-launched all applications from
     * {@link #sDelayedQueue}</ul>
     */
    private int autoStart(String packageName) {
        AppManagerDRM mDrm = new AppManagerDRM(mContext);
        return mDrm.isAppAutoStart(packageName);
    }

    public void launchDelayedApps() {
        //Protection if sDelayedQueue will be modified
        final ArrayList<String> queue = new ArrayList<>(sDelayedQueue);
        for (String packageName: queue) {
            launchApp(packageName, false);
        }
        sDelayedQueue.clear();
    }
}
