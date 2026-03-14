/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.ism;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

import com.fca.uconnect.managers.IVariantInfo;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.connections.tbmcontroller.TbmControllerManager;
import com.fca.uconnectservice.connections.variantinfo.VarianInfoManager;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.suspendtoram.SuspendToRamController;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IECallStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.annotation.Nullable;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.RemoteException;

/**
 * This class is API to ISM in AppManager project
 */
public final class InfortaimentStateManager {

    /**
     * The interface to connection with InfotainmentStateManagerService
     */
    private static IInfotainmentStateManagerService sIsmService;

    /**
     * @param service binder that was received from connection
     * set null if connection was interrupted
     */
    void setService(@Nullable IInfotainmentStateManagerService service) {
        sIsmService = service;
    }

    /**
     * The function sends Shut Down Request On to the
     * InfortaimentStateManager
     * The binding to ISM is required
     */
    public void sendShutDownRequestOn(Context context) {
        SuspendToRamController strController =
                SuspendToRamController.getInstance();
        if (strController.isRestoreMustBeInterrupted()) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_ISM_SDTRON_DECLINED);
            return;
        }
        if (IsShutdownTimerRequestAllowed(context)) {
            sendShutDownRequest(EShutDownTimerRequest.WAIT_REQUIRED);
        }
    }

    /**
     * The function sends Shut Down Request Off to the
     * InfortaimentStateManager
     * The binding to ISM is required
     */
    public void sendShutDownRequestOff(Context context) {
        if (IsShutdownTimerRequestAllowed(context)) {
            sendShutDownRequest(EShutDownTimerRequest.NO_WAIT);
        }
    }

    /**
     * The function register ECallStatusCallBack {@link #mECallStatusListener}
     * to ISM
     */
    void subscribeECallStatus() {
        if (sIsmService != null) {
            try {
                sIsmService.subscribeECallStatus(mECallStatusListener);
            } catch (RemoteException e) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_ISM_SUBSCRIBE_ECALL_REMOTE_EXCEPTION,
                        Objects.toString(e.getMessage()));
            }
        }
    }

    /**
     * The function register ECallStatusCallBack {@link #mECallStatusListener}
     * to ISM
     */
    void unsubscribeECallStatus() {
        if (sIsmService != null) {
            try {
                sIsmService.unsubscribeECallStatus(mECallStatusListener);
            } catch (RemoteException e) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_ISM_UNSUBSCRIBE_ECALL_REMOTE_EXCEPTION,
                        Objects.toString(e.getMessage()));
            }
        }
    }

    /**
     * Performs subscription on system state changes.
     */
    void subscribeSystemStatusChange() {
        if (sIsmService != null) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_ISM_SUBSCRIBE_SYSTEM_STATE);
            try {
                SuspendToRamController strController =
                        SuspendToRamController.getInstance();
                sIsmService.subscribeSystemState(
                        strController.getSystemStateListener());
            } catch (RemoteException e) {
                MLog.e(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_ISM_SUBSCRIBE_SYSTEM_STATE_EXCEPTION,
                        Objects.toString(e.getMessage()));
            }
        } else {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_ISM_SUBSCRIBE_SERVICE_IS_NULL);
        }
    }

    /**
     * Performs unsubscribe operation from system state changes.
     */
    void unsubscribeSystemStatusChange() {
        if (sIsmService != null) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_ISM_UNSUBSCRIBE_SYSTEM_STATE);
            try {
                SuspendToRamController strController =
                        SuspendToRamController.getInstance();
                sIsmService.unsubscribeSystemState(
                        strController.getSystemStateListener());
            } catch (RemoteException e) {
                MLog.e(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_ISM_UNSUBSCRIBE_SYSTEM_STATE_EXCEPTION,
                        Objects.toString(e.getMessage()));
            }
        } else {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_ISM_UNSUBSCRIBE_SERVICE_IS_NULL);
        }
    }

    private static boolean sECallStatusFromIsm = false;

    public boolean isECallFromIsm() {
        return sECallStatusFromIsm;
    }

    private IECallStatusListener mECallStatusListener = new IECallStatusListener.Stub() {
        @Override
        public void onECallStatusChanged(EECallStatus status) throws RemoteException {
            ApplicationManager am = ApplicationManager.getInstance();
            boolean eCallFromTbm = new TbmControllerManager().getEcallStatusFromTbm();
            if (status == EECallStatus.LEGISLATIVE_ON) {
                sECallStatusFromIsm = true;
                am.setECALL_ACTIVE(sECallStatusFromIsm);
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_ISM_ECALL_ON);
            }
            else if (status == EECallStatus.OFF) {
                sECallStatusFromIsm = false;
                am.setECALL_ACTIVE(eCallFromTbm);
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_ISM_ECALL_OFF);
            } else {
                MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_ISM_ECALL_UNKNOWN,
                        Objects.toString(status));
            }
        }
    };

    /**
     * AppManager sends "Shut Down Timer Request" to
     * InfortaimentStateManager
     *
     * @param value of request. If value equals
     * com.mitsubishielectric.ahu.appservice.EShutDownTimerRequest#NO_WAIT
     * then it is Shutdown RequestOff. If value equals
     * com.mitsubishielectric.ahu.appservice.EShutDownTimerRequest#WAIT_REQUIRED
     * it is Shutdown Request ON
     */
    private void sendShutDownRequest(EShutDownTimerRequest value) {
        try {
            if (sIsmService != null) {
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_ISM_SEND_SDTR, Objects.toString(value));
                sIsmService.shutDownTimerRequestChanged(value);
            } else {
                MLog.e(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_ISM_SEND_SDTR_BINDER_NULL);
            }
        } catch (RemoteException e) {
            MLog.e(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_ISM_SEND_SDTR_REMOTE_EXCEPTION,
                    Objects.toString(e.getMessage()));
        }
    }

    /**
     * The “Shut Down Timer Request” is only issued when both of the following conditions are met:
     * PROXI_CAN_NODE_35(TBM_Presence) = 1 : TBM is enabled
     * NET_CAPABILITY_TCU is included in NetworkCapabilities : TBM is currently connected
    */
    private boolean IsShutdownTimerRequestAllowed(Context context) {
        boolean isTBM_Presence = false;
        boolean isTbmNetCorrect = false;

        if (VarianInfoManager.getInstance().getTBMPresent() == IVariantInfo.VALUE_STATE_ON) {
            isTBM_Presence = true;
            isTbmNetCorrect = isTbmNetworkAvailable(context);
        } else {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_ISM_TBM_ABSENT);
        }

        if (!isTbmNetCorrect) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_ISM_NET_ERROR);
        }

        return isTBM_Presence && isTbmNetCorrect;
    }

    /**
     * Returns a Network currently use by the system
     * @return false if TBM network is not connected
     * or there is no internet connection present
     * for it
     */
    private boolean isTbmNetworkAvailable(Context context) {
        boolean isAvailable = false;

        ConnectivityManager connectivityManager = (ConnectivityManager) context
                .getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager != null) {
            List<Network> networks = Arrays.asList(connectivityManager.getAllNetworks());
            isAvailable = networks.stream().filter(n -> {
                boolean res = false;
                NetworkCapabilities netCap = connectivityManager.getNetworkCapabilities(n);
                boolean isNetCapAcceptable =
                        netCap.hasCapability(NetworkCapabilities.NET_CAPABILITY_TCU)
                        && netCap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
                if (isNetCapAcceptable) {
                    NetworkInfo networkInfo = connectivityManager.getNetworkInfo(n);
                    if (networkInfo != null) {
                        res = networkInfo.isAvailable();
                    }
                }
                return res;
            }).count() != 0;
        }

        return isAvailable;
    }

}
