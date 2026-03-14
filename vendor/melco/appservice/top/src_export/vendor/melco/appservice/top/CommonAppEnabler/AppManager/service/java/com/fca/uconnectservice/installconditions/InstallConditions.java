/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.installconditions;

import android.annotation.NonNull;
import android.annotation.Nullable;

import com.fca.uconnect.managers.IVariantInfo;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.connections.fcacarservice.FcaCarServiceManager;
import com.fca.uconnectservice.log.AppManagerInstallerLog;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.fca.uconnectservice.saver.AppTbmDependencySaver;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CompletableResponse;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;

import java.io.File;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

// This class is thread-safe since no shared data can possibly be shared among threads.
public class InstallConditions {
    protected static final String REGULAR_IC_META_TAG_NAME = "InstallConditions";

    private static final String VEH_LINE_LID_NAME = "VC_VEH_LINE";
    private static final int VEH_LINE_DT_ID = 53;

    protected final ECanArchi mCurrentCanArchi;

    /**
     * It is meant to be created only when AppManager has received the valid can architecture
     * (including unsupported values);
     */
    public InstallConditions() {
        CompletableResponse<ECanArchi> canArchiRes =
                VehicleConfigManagerAdapter.getInstance().getCanArchi();

        mCurrentCanArchi = canArchiRes.getNow();

        MLog.i(AppManagerInstallerLog.FUNC_ID,
                AppManagerInstallerLog.LOG_ID_IC_CAN_ARCHITECTURE, getCanArchiKeyStr());
    }

    /** Determines whether the presence of TBM module is required for the installed application */
    public static boolean isTbmPresenceRequired(@NonNull String packageName) {
        return new AppTbmDependencySaver(AppManagerService.getContext())
                .getTbmPresenceStatusForApp(packageName);
    }

    /**
     * Checks whether the provided apk corresponds to
     * the system configuration and can be installed.
     */
    public boolean check(@NonNull File apkFile) {
        // since the current system's can archi is N/A, IC must be failed
        if (mCurrentCanArchi == null) {
            return false;
        }

        // if no IC meta-tag is defined, then consider that check is successfull.
        // (including UNSUPPORTED keys)
        boolean res = true;

        String metaDataJson = fetchInstallConditionsMetaData(apkFile);

        if (metaDataJson != null && !metaDataJson.isEmpty()) {
            /**
             * In the case of the UNSUPPORTED system's CAN_ARCHI, the IC check is successful
             * only if the IC meta-tag is absent. If the IC meta-tag is defined, then
             * the check is considered failed without additional checks for LIDs.
             */
            if (mCurrentCanArchi == ECanArchi.UNSUPPORTED) {
                res = false;
            } else {
                res = check(metaDataJson);
            }
        }

        // store the TBM_PRESENT status for the successfully processed application
        String packageName = new PackageManagerApi().getPackageName(apkFile);
        if (res && (packageName != null)) {
            new AppTbmDependencySaver(AppManagerService.getContext())
                    .saveTbmPresenceStatusForApp(packageName,
                            InstallConditionsChecker.isTbmRequiredForProcessedConditions());
        }

        MLog.i(AppManagerInstallerLog.FUNC_ID, AppManagerInstallerLog.LOG_ID_IC_CHECK_RESULT,
                Boolean.compare(res, false));

        return res;
    }

    private boolean check(@NonNull String metaDataJson) {
        boolean res = false;

        Set<String> definedCanArchiKeysSet =
                InstallConditionsParser.getDefinedCanArchiKeys(metaDataJson);

        if (definedCanArchiKeysSet != null) {
            Set<String> currentCanArchiKeysSet = getCurrentCanArchiKeys(definedCanArchiKeysSet);

            // if meta-data does not contain definitions for the current CAN architecture,
            // then consider that InstallConditions check can be skipped and app can be installed.
            if (currentCanArchiKeysSet.size() == 0) {
                res = true;
            } else {
                for (String canArchiKey: currentCanArchiKeysSet) {
                    Set<Condition> conditions =
                            InstallConditionsParser.parseMetaData(metaDataJson, canArchiKey);
                    if (conditions != null &&
                            InstallConditionsChecker.check(conditions)) {
                        res = true;
                        // the processed set of InstallConditions was satisfied. Skip the rest.
                        break;
                    }
                }
            }
        }

        return res;
    }

    /** fetches meta-data representing the regular InstallConditions */
    @Nullable
    protected String fetchInstallConditionsMetaData(File apkFile) {
        return new PackageManagerApi()
                .getMetaDataFromApkFile(apkFile, REGULAR_IC_META_TAG_NAME);
    }

    /** returns key name that represents a single set of ICs for the current CAN architecture */
    @NonNull
    protected Set<String> getCurrentCanArchiKeys(@NonNull Set<String> definedCanArchiKeysSet) {
        Set<String> res = new HashSet<>();
        String canArchiKeyStr = getCanArchiKeyStr();

        if (!canArchiKeyStr.isEmpty()) {
            res = definedCanArchiKeysSet.stream().filter(
                    canArchi -> canArchiKeyStr.equals(canArchi)).collect(Collectors.toSet());
        }
        return res;
    }

    // this method is used to map ECanArchi to String in explicit way
    // to cause compilation errors if enum's names are modified
    @NonNull
    private String getCanArchiKeyStr() {
        String res = new String();

        if (mCurrentCanArchi == null) {
            return res;
        }

        switch (mCurrentCanArchi) {
            case PNET:
                res = ECanArchi.PNET.name();
                break;
            case PNET2:
                res = ECanArchi.PNET2.name();
                break;
            case ATL_M:
                res = ECanArchi.ATL_M.name();
                break;
            case ATL_H:
                res = ECanArchi.ATL_H.name();
                break;
            default:
        }

        return res;
    }
}
