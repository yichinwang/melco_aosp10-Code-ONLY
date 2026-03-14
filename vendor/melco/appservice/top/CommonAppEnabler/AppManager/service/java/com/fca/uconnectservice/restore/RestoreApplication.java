/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.restore;

import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.appmanagerdrm.AppManagerDRM;
import com.fca.uconnectservice.appmanagerdrm.DRMProperties;
import com.fca.uconnectservice.appmanagerinstaller.installer.InstallerApi;
import com.fca.uconnectservice.appmanagerinstaller.uninstaller.Uninstaller;
import com.fca.uconnectservice.AppManagerSAM;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.RestoreStatus;
import com.fca.uconnectservice.appmanagerinstaller.uninstaller.Uninstaller;
import com.fca.uconnectservice.connections.AppManagerConnector;
import com.fca.uconnectservice.connections.fcacarservice.FcaCarServiceManager;
import com.fca.uconnectservice.launcher.Launcher;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverApi;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.fca.uconnectservice.saver.ConfigurationSaver;
import com.fca.uconnectservice.saver.FirstBootSaver;
import com.fca.uconnectservice.saver.InstallerSaver;
import com.fca.uconnectservice.saver.RestoreApplicationSaver;
import com.fca.uconnectservice.suspendtoram.SuspendToRamController;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CompletableResponse;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;

import android.content.Context;
import android.os.AsyncTask;

import java.io.File;
import java.util.ArrayList;

public final class RestoreApplication {

    /**
     * An enumeration that represents possible trigger of the restore process.
     * Supports serialization ({@link #toValue()})
     * and deserialization ({@link #fromValue(int)}).
     * Note: to not break the serialization do not modify constructors' arguments
     * for already existed constants of this enumeration.
     */
    public enum ERestoreCause {
        COLDBOOT(0), RTN(1), NONE(2);

        private final int mValue;

        ERestoreCause(int value) {
            mValue = value;
        }

        public static ERestoreCause fromValue(int value) {
            for (ERestoreCause cause : values()) {
                if (cause.mValue == value) {
                    return cause;
                }
            }

            return NONE;
        }

        public int toValue() {
            return mValue;
        }
    }

    /**
     * Context is needed to save DRM hash
     */
    private Context mContext;

    /**
     * A variable for holding the cause of the restore
     */
    private final ERestoreCause mRestoreCause;

    /**
     * Values of app state variable
     */
    private enum EAppState {
        APP_STATE_NOP,
        APP_STATE_INSTALL,
        APP_STATE_UNINSTALL,
    }

    private SuspendToRamController mStrController;

    public RestoreApplication(ERestoreCause restoreStatus) {
        mContext = AppManagerService.getContext();
        mStrController = SuspendToRamController.getInstance();
        mRestoreCause = restoreStatus;
    }

    /**
     * The function implement full process of restoring of applications
     * Restoring is triggered when DRM or PROXI setting are updated
     * @see #drmUpdate()
     * @see #checkPreDownloadApps()
     * @see AppManagerSAM#sendSamStatus()
     * @see #launch2ndPartyApp()
     */
    public void restore() {
        AppManagerConnector connector = AppManagerConnector.getInstance();
        ApplicationManager applicationManager = ApplicationManager.getInstance();

        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_RESTORE_INIT_APP);
        mStrController.setRestoreStarted();
        new RestoreStatus().startRestoreProccess();
        new RestoreApplicationSaver(mContext).saveRestoreCause(mRestoreCause);
        checkPrevSession();
        checkPreDownloadApps();
        if (mStrController.isRestoreMustBeInterrupted()) {
            mStrController.setRestoreWasInterrupted();
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RESTORE_SUSPENDED);
            return;
        }
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_RESTORE_ALL_APP_IN);

        AppManagerSAM.getInstance().sendSamStatus();

        //set up connection so TbmFota have time to start
        connector.registerTbmFotaCallback();

        new Launcher().launch2ndPartyApp();
        applicationManager.setInitManualApps();
        connector.registerTbmCallbacks();
        new RestoreStatus().finishRestoreProccess();
        new RestoreApplicationSaver(mContext).saveRestoreCause(ERestoreCause.NONE);

        /**
         * First boot is completed if at least a single proxi value is cached as a result of
         * the installation of an application with actual install conditions (at least a single
         * application with actual IC is supposed to be present). Once the first boot is completed
         * (regardless of the number of tries), then the restore process is skipped on coldboot
         * (it only takes place if the cached configuration is changed).
         */
        if (new ConfigurationSaver(mContext).getAllCachedLidNames().length > 0) {
            new FirstBootSaver(mContext).saveFirstBoot();
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RESTORE_CAN_EMPTY);
        }
        mStrController.setRestoreEnded();
    }

    /**
     * Is used to recover non-predownloaded app (e.g. installed via intent) from the backup file,
     * if such recovery is needed
     */
    private void checkPrevSession() {
        InstallerApi installer = new InstallerApi();
        File apkFile = new File(installer.getApkFilePath());
        if (apkFile.exists()) {
            String packageName = new PackageManagerApi().getPackageName(apkFile);
            if (packageName != null) {
                // if package name is not null then
                // file is not currupt and service could restore it
                boolean result = installer.installApp(apkFile, packageName);
                if (result) {
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_RESTORE_PREV_CHECK_INSTALLED);
                } else {
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_RESTORE_PREV_CHECK_NOT_INSTALLED);
                }
            } else {
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_RESTORE_PREV_CHECK_FILE_CORRUPTED);
            }
            apkFile.delete();
        }
    }

    /**
     * The function install or uninstall pre-download applications<p>
     * Install app if it is not installed and install condition check is successful<p>
     * If DRM hash is changed do:
     * Uninstall app if install condition check is unsuccessful.
     * Install(overwrite, rely on PackageInstaller's actions) app if install condition check is successful.<p>
     * Uninstall app if cached PROXY is changed and install condition check is unsuccessful<p>
     * @see AppManagerInstaller#isInstallConditionsApplied(File)
     */
    private void checkPreDownloadApps() {
        ArrayList<File> appToInstall = RestoreUtils.getApkFromRepository();
        if (appToInstall == null) {
            return;
        }

        boolean isConfigurationUpdated =
                new ConfigurationSaver(mContext).detectConfigurationUpdate();

        CompletableResponse<ECanArchi> canArchiRes =
                VehicleConfigManagerAdapter.getInstance().getCanArchi();

        final ECanArchi canArchi = new FcaCarServiceManager().getCanArchi();

        /**
         * If the CAN architecture value defined on the side of the VehicleConfigManagerAdapter
         * or FcaCarServiceManager side is not available, or these values are different, then all
         * applications must be removed and awaiting for a valid CAN_ARCHI is initiated.
         */
        if (!canArchiRes.isDone() || canArchi == null || canArchi != canArchiRes.getNow()) {
            new Uninstaller().uninstallAll(false);
            // no need to monitor CAN archi value appearance (Restart should be tried)
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RESTORE_CAN_ARCHI_TYPE_IS_ERROR,
                    ("VCMA - " + (canArchiRes.getNow() == null ? "null" :
                            canArchiRes.getNow().name()))
                    + (" CAN - " + (canArchi == null ? "null" : canArchi.name())));
            return;
        }

        ApplicationManager applicationManager = ApplicationManager.getInstance();
        InstallerApi installer = new InstallerApi();

        // isDrmUpdated() creates the internal drm.properties if needed.
        boolean isDrmUpdated = RestoreUtils.isDrmUpdated();

        /**
         * Consider the update statuses of the DRM and system configuration
         * from the previous restore session.
         */
        RestoreApplicationSaver restoreSaver = new RestoreApplicationSaver(mContext);
        boolean prevConfigUpdated = restoreSaver.getConfigUpdated();
        boolean prevDrmUpdated = restoreSaver.getDrmUpdated();
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_RESTORE_PREV_UPDATES,
                Boolean.compare(prevConfigUpdated, false), Boolean.compare(prevDrmUpdated, false));
        isConfigurationUpdated = isConfigurationUpdated || prevConfigUpdated;
        isDrmUpdated = isDrmUpdated || prevDrmUpdated;

        /**
         * Save the update statuses of the DRM and system configuration
         * for the possible resumed restore.
         */
        restoreSaver.saveConfigUpdated(isConfigurationUpdated);
        restoreSaver.saveDrmUpdated(isDrmUpdated);

        boolean isRestoreAfterRtn = mRestoreCause == ERestoreCause.RTN;
        if (isRestoreAfterRtn) {
            isDrmUpdated = false;  // ignore DRM updating result during RTN process
        }

        DRMProperties props = new AppManagerDRM(mContext).getDRMProperties();
        boolean isFirstBoot = new FirstBootSaver(mContext).isFirstBoot();
        boolean isInstallNeeded =
                isConfigurationUpdated || isDrmUpdated ||
                        isFirstBoot || isRestoreAfterRtn;

        for (File apk : appToInstall) {
            if (mStrController.isRestoreMustBeInterrupted()) {
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_RESTORE_SUSPENDED_WITHIN_CYCLE);
                return;
            }

            EAppState appState = EAppState.APP_STATE_NOP;
            PackageManagerApi packageManager = new PackageManagerApi();
            String packageName = packageManager.getPackageName(apk);
            if (packageName == null) {
                continue;
            }
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_RESTORE_APP_IS_IN_APP_PACKAGE,
                    packageName);
            if (props == null || props.appsDRMGrantInfo(packageName) == null) {
                if (packageManager.isPackageExist(packageName)) {
                    appState = EAppState.APP_STATE_UNINSTALL;
                } else {
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_RESTORE_APP_NOT_INSTALLED_NOT_IN_DRM,
                            packageName);
                    // there is no need to add this app to the ApplicationManager
                    continue;
                }
            // check if an app is already installed on the system
            } else if (!packageManager.isPackageExist(packageName)) {
                if (isInstallNeeded) {
                    appState = EAppState.APP_STATE_INSTALL;
                }
            } else if (isDrmUpdated) {
                if (installer.isInstallConditionsApplied(apk)) {
                    appState = EAppState.APP_STATE_INSTALL;
                } else {
                    appState = EAppState.APP_STATE_UNINSTALL;
                }
            } else if (isConfigurationUpdated && !installer.isInstallConditionsApplied(apk)) {
                    appState = EAppState.APP_STATE_UNINSTALL;
            } else if (!checkAppIsSaved(packageName)) {
                /*
                 * This case is for a rare situation when an app is intalled on the system,
                 * but is not correctly processed (is not saved) by AppManager.
                 * It is possible when the restore process has been interrupted (e.g. by STR).
                 * 'Installed' app should be considered as not valid and need to be re-installed.
                 */
                appState = EAppState.APP_STATE_INSTALL;
            }

            switch (appState) {
                case APP_STATE_INSTALL: {
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_RESTORE_APP_INSTALL,
                            packageName);
                    installer.installApp(apk, packageName);
                    break;
                }
                case APP_STATE_UNINSTALL: {
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_RESTORE_APP_UNINSTALL,
                            packageName);
                    new Uninstaller().uninstallApp(packageName, null);
                    break;
                }
                case APP_STATE_NOP: {
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_RESTORE_APP_INSTALLED,
                            packageName);
                    applicationManager.addInitApplication(packageName);
                    new ManifestReceiverApi().addFromManifest(apk,
                            packageName);
                    break;
                }
            }
        }
        restoreSaver.resetRestoreProcessingData();
    }

    private boolean checkAppIsSaved(String packageName) {
        InstallerSaver installerSaver = new InstallerSaver(mContext);
        return installerSaver.isAppInstalled(packageName);
    }
}
