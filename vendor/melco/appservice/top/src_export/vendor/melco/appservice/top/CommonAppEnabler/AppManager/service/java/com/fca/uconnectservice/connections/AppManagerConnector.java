/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections;

import android.os.RemoteException;

import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.connections.tbmcontroller.TbmControllerManager;
import com.fca.uconnectservice.connections.tbmfota.TbmFotaManager;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

/**
 * Class is used for registartion these callbacks:<ul>
 * <li>{@link com.fca.uconnectservice.connections.tbmcontroller.CallStateChangeCallback}
 * <li>{@link com.fca.uconnectservice.connections.tbmcontroller.ErrorCallBack}
 * <li>{@link com.fca.uconnectservice.connections.tbmfota.TbmFotaActualUpdateStsCallback}
 * </ul>
 * All callbacks to external services shall be registered from this module
 */
public final class AppManagerConnector {

    /** An early-loading singleton. */
    private final static AppManagerConnector INSTANCE = new AppManagerConnector();

    private boolean mIsCallChangeRegistered = false;
    private boolean mIsErrorChangeRegistered = false;
    private boolean mStatusesSet = false;

    private AppManagerConnector() {
    }

    /**
     * @brief Get instance of AppManagerConnector
     * @return instance of AppManagerConnector
     */
    public static AppManagerConnector getInstance() {
        return INSTANCE;
    }

    public void registerTbmCallbacks() {
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_AMC_REG_TBM_CB);

        try {
            TbmControllerManager tbmContMan = new TbmControllerManager();
            if (tbmContMan.isConnected()) {
                if (!mIsCallChangeRegistered) {
                    mIsCallChangeRegistered = tbmContMan.registerCallChange();
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_AMC_REG_CALL_CHANGE,
                            Boolean.compare(mIsCallChangeRegistered, false));
                }
                if (!mIsErrorChangeRegistered) {
                    mIsErrorChangeRegistered = tbmContMan.registerErrorChange();
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_AMC_REG_ERROR_CHANGE,
                            Boolean.compare(mIsErrorChangeRegistered, false));
                }

                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_AMC_REG_TBM_CB_DONE);
            }
        } catch (SecurityException | RemoteException e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AMC_REG_TBM_CB_EXCEPTION,
                    Objects.toString(e.getMessage()));
        }
        if (!mStatusesSet && mIsCallChangeRegistered && mIsErrorChangeRegistered) {
            setCurrentStatuses();
            mStatusesSet = true;
        }
    }

    public void unregisterTbmCallbacks() {
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_AMC_UNREG_TBM_CB);
        try {
            TbmControllerManager tbmContMan = new TbmControllerManager();
            if (tbmContMan.isConnected()) {
                tbmContMan.unregisterCallChange();
                tbmContMan.unregisterErrorChange();
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_AMC_UNREG_TBM_CB_DONE);
            }
        } catch (SecurityException | RemoteException e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AMC_UNREG_TBM_CB_EXCEPTION,
                    Objects.toString(e.getMessage()));
        }
    }

    public void registerTbmFotaCallback() {
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_AMC_REG_FOTA_CB);
        try {
            TbmFotaManager tbmFotaManager = new TbmFotaManager();
            if (tbmFotaManager.isConnected()) {
                tbmFotaManager.registerAsyncConnection();
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_AMC_REG_FOTA_CB_DONE);
            }
        } catch (SecurityException | RemoteException e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AMC_REG_FOTA_CB_EXCEPTION,
                    Objects.toString(e.getMessage()));
        }
    }

    public void unregisterTbmFotaCallback() {
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_AMC_UNREG_FOTA_CB);
        try {
            TbmFotaManager tbmFotaManager = new TbmFotaManager();
            if (tbmFotaManager.isConnected()) {
                tbmFotaManager.unRegisterAsyncConnection();
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_AMC_UNREG_FOTA_CB_DONE);
            }
        } catch (SecurityException | RemoteException e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AMC_UNREG_FOTA_CB_EXCEPTION,
                    Objects.toString(e.getMessage()));
        }
    }

    private void setCurrentStatuses() {
        int status = AppManagerConstants.AVAILABLE;
        TbmControllerManager tbmContMan = new TbmControllerManager();
        try {
            boolean wifiFailStatus = tbmContMan.getWiFiFailSts();
            boolean systemFailStatus = tbmContMan.getSystemFailSts();
            boolean eCallFailStatus = tbmContMan.getEcallFailSts();
            boolean eCallStatus = tbmContMan.getCurrentECallStatus();

            if (wifiFailStatus) {
                status = status | AppManagerConstants.WIFI_ERR;
            }
            if (systemFailStatus) {
                status = status | AppManagerConstants.SYSTEM_ERR;
            }
            if (eCallFailStatus) {
                status = status | AppManagerConstants.ECALL_ERR;
            }
            if (eCallStatus) {
                status = status | AppManagerConstants.ECALL_ACTIVE;
            }
        } catch (SecurityException | RemoteException e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AMC_SET_CUR_STS_EXCEPTION,
                    Objects.toString(e.getMessage()));
        }

        ApplicationManager.getInstance().setInitialStatus(status);
        ApplicationManager.getInstance().setInitialStatusToApps();
    }
}
