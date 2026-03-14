/**
 * @file      SiriusxmFactoryResetManager.java
 * @brief     This is for managing factory reset related operations.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rahul H
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.EmmaHelper;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.FileUtils;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmExtendedServiceManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.File;
import java.io.IOException;

/**
 * @brief Implementation for SiriusxmFactoryResetManager class.
 *        SiriusxmFactoryResetManager class contains the implementations for the factory reset.
 */
public class SiriusxmFactoryResetManager {

    /**
     * Member variable for keeping the instance of SiriusxmFactoryResetManager.
     */
    private static SiriusxmFactoryResetManager sSxmFactoryResetManager;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of SiriusxmExtendedServiceManager.
     */
    private SiriusxmExtendedServiceManager mSiriusxmExtendedServiceManager;

    /**
     * @brief Default constructor for the class.
     */
    private SiriusxmFactoryResetManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mSiriusxmExtendedServiceManager = SiriusxmExtendedServiceManager.getInstance();
    }

    /**
     * @brief  This method is called for getting the SiriusxmFactoryResetManager instance.
     * @return SiriusxmFactoryResetManager : SiriusxmFactoryResetManager instance.
     */
    public static synchronized SiriusxmFactoryResetManager getInstance() {
        TraceLog.entryLog();
        if (sSxmFactoryResetManager == null) {
            synchronized (SiriusxmFactoryResetManager.class) {
                if (sSxmFactoryResetManager == null) {
                    sSxmFactoryResetManager = new SiriusxmFactoryResetManager();
                }
            }
        }
        TraceLog.exitLog();
        return sSxmFactoryResetManager;
    }

    /**
     * @brief This method is called to reset the baseline in sxm.
     */
    public void baselineReset() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_FAC_RESET_MNGR_BASELINE_RESET);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "baselineReset ");
        EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.SHUTDOWN);
        SiriusxmCommonInfo.getInstance().setIsBaselineInitiated(true);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to reset the baseline in sxm.
     */
    public void baselineResetFileExchange() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_FAC_RESET_MNGR_BASELINE_RESET_FILE_EXCHANGE);
        boolean status = SiriusxmConstants.RESULT_FAIL;
        if (deleteBaselines()
                && restoreGoldenPackage(SiriusxmConstants.GOLDEN_PACKAGE_SRC_PATH, SiriusxmConstants.DEST_PATH)) {
            status = SiriusxmConstants.RESULT_SUCCESS;
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_FAC_RESET_MNGR_BASELINE_RESET_FILE_EXCHANGE,
                "shutDownEmma onNotifyBaselineResetComplete");
        SiriusxmServiceManager.getInstance().getEngModeNotifications()
                .onNotifyBaselineResetComplete(status);
        mLogUtility.info(SiriusServiceLogIds.SXM_FACTORY_RESET_MANAGER_BASELINE_RESET_STATUS, status);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to restore
     * @param srcPath : Source package path.
     * @param desPath : destination package path.
     * @return isRestored indicates package restored or not
     */
    private boolean restoreGoldenPackage(String srcPath, String desPath) {
        TraceLog.entryLog();
        boolean isRestored;
        mLogUtility.info(SiriusServiceLogIds.SXM_FAC_RST_MNGR_RESTORE_GOLDEN_PACK, "entry");
        try {
            File file = new File(desPath);
            boolean status = true;
            if (!file.exists()) {
                status = file.mkdir();
            }
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "directory source path : " + srcPath);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "directory destination path : " + desPath);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "directory status " + status);
            mLogUtility.info(SiriusServiceLogIds.SXM_FACTORY_RESET_MANAGER_DIRECTORY_SRC_PATH, srcPath);
            mLogUtility.info(SiriusServiceLogIds.SXM_FACTORY_RESET_MANAGER_DIRECTORY_DES_PATH, desPath);
            mLogUtility.info(SiriusServiceLogIds.SXM_FACTORY_RESET_MANAGER_DIRECTORY_STATUS, status);
            if (status) {
                mLogUtility.info(SiriusServiceLogIds.SXM_FAC_RST_MNGR_RESTORE_GOLDEN_PACK, "copy");
                FileUtils.copyFileOrDirectory(srcPath, desPath);
                isRestored = SiriusxmConstants.RESULT_SUCCESS;
            } else {
                isRestored = SiriusxmConstants.RESULT_FAIL;
                mLogUtility.info(SiriusServiceLogIds.SXM_FAC_RST_MNGR_RESTORE_GOLDEN_PACK, "cannot create directory");
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "cannot create directory");
            }
        } catch (IOException e) {
            isRestored = SiriusxmConstants.RESULT_FAIL;
            TraceLog.exceptionLog("IOExceptionMessage", e);
            mLogUtility.warn(SiriusServiceLogIds.SXM_FACTORY_RESET_MANAGER_RESTORE_GOLDENPACKAGE_EXCEPTION,
                    "IoException in restoreGoldenPackage : " + e.toString());
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_FAC_RST_MNGR_RESTORE_GOLDEN_PACK,
                "result: " + isRestored);
        TraceLog.exitLog();
        return isRestored;
    }

    /**
     * @brief This method is called to delete the siriusxm baseline directory.
     */
    private boolean deleteBaselines() {
        boolean status;
        TraceLog.entryLog();
        String path = SiriusxmConstants.PACKAGE_PATH;
        mLogUtility.info(SiriusServiceLogIds.SXM_FACTORY_RESET_MANAGER_DELETE_PATH, path);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "." + path);
        File dir = new File(path);
        FileUtils.deleteDirectory(dir);
        if (dir.exists()) {
            status = SiriusxmConstants.RESULT_FAIL;
        } else {
            status = SiriusxmConstants.RESULT_SUCCESS;
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "directory status : " + status);
        mLogUtility.info(SiriusServiceLogIds.SXM_FACTORY_RESET_MANAGER_DELETE_BASELINE_DIRECTORY_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is called to Shutdown EMMA and delete IVSM file .
     */
    public void resetIvsm() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_FACTORY_RESET_MANAGER_RESET_IVSM_ENTRY);
        EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.SHUTDOWN);
        //SonarQube bug fix.
        new Handler(Looper.getMainLooper()).postDelayed(this::deleteIvsmFile,
                SiriusxmConstants.SXM_IVSM_RESET_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to delete IVSM file .
     */
    private void deleteIvsmFile() {
        TraceLog.entryLog();
        boolean status;
        String path = SiriusxmConstants.PACKAGE_PATH_IVSM;
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "." + path);
        mLogUtility.info(SiriusServiceLogIds.SXM_FACTORY_RESET_MANAGER_DELETE_IVSM_FILE_PATH, path);
        File dir = new File(path);
        FileUtils.forceDelete(dir);
        if (dir.exists()) {
            status = SiriusxmConstants.RESULT_FAIL;
        } else {
            status = SiriusxmConstants.RESULT_SUCCESS;
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "IVSM Delete status : " + status);
        mLogUtility.info(SiriusServiceLogIds.SXM_FACTORY_RESET_MANAGER_DELETE_IVSM_FILE_STATUS, status);
        SiriusxmServiceManager.getInstance().getEngModeNotifications().onNotifyResetIvsm(status);
        //Clear Historical data counter for Diag.
        SiriusxmServiceManager.getInstance().resetTimer();
        SiriusxmServiceManager.getInstance().startSiriusXmHistoricalData();
        TraceLog.exitLog();
    }
}