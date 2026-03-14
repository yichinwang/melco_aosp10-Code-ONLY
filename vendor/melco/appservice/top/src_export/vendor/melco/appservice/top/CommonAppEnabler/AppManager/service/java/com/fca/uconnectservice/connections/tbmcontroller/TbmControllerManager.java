/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.tbmcontroller;

import com.fca.ahu.lib.tbmcontrollerlib.TBMController;
import com.fca.uconnect.managers.ITBMController;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IFcaTbmControlService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;


import android.os.RemoteException;

import java.util.Objects;

/**
 * This class is API to TbmControllerService in AppManager project
 */
public final class TbmControllerManager {

    private static IFcaTbmControlService sTbmControlService;

    private static TBMController sController;

    private boolean sEcallStatusFromTbm = false;

    void setEcallStatusFromTbm (boolean isEcallOngoing) {
        sEcallStatusFromTbm = isEcallOngoing;
    }

    public boolean getEcallStatusFromTbm() {
        return sEcallStatusFromTbm;
    }

    void setService(IFcaTbmControlService service) {
        sTbmControlService = service;
    }

    void setController(TBMController controller) {
        sController = controller;
    }

    public boolean isConnected() {
        return sController != null;
    }

    public boolean getCurrentECallStatus() {
        boolean result = false;
        if (sTbmControlService != null) {
            try {
                // When E-Call is ongoing ECALL_ACTIVE
                result = isEcallOngoing(sTbmControlService.getCallType(),
                        sTbmControlService.getCallState());
            } catch (SecurityException | RemoteException e) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_TBM_GET_ECALL_STS_EXCEPTION,
                        Objects.toString(e.getMessage()));
            }
        }

        return result;
    }

    public boolean getWiFiFailSts() throws SecurityException, RemoteException {
        return sTbmControlService.getWiFiFailSts();
    }

    public boolean getSystemFailSts() throws SecurityException, RemoteException {
        return sTbmControlService.getSystemFailSts();
    }

    public boolean getEcallFailSts() throws SecurityException, RemoteException {
        return sTbmControlService.getEcallFailSts();
    }

    boolean isEcallOngoing(int callType, int callState) {
        boolean result = false;
        if ((callType == ITBMController.TYPE_CALL_ECall
            || callType == ITBMController.TYPE_CALL_ACNCall)
                && (callState == ITBMController.STATE_CALL_NOT_AVAILABLE
                        || callState == ITBMController.STATE_CALL_DIALING
                        || callState == ITBMController.STATE_CALL_ATTEMPT_FAIL
                        || callState == ITBMController.STATE_CALL_CALL_ESTABLISHED
                        || callState == ITBMController.STATE_CALL_FAIL
                        || callState == ITBMController.STATE_CALL_ENDED
                        || callState == ITBMController.STATE_CALL_CALLBACK_WAIT
                        || callState == ITBMController.STATE_CALL_INCOMING_CALL
                        || callState == ITBMController.STATE_CALL_LOADING)) {
            result = true;
        }
        return result;
    }

    public boolean registerCallChange() throws SecurityException, RemoteException {
        return sTbmControlService.registerCallChange(
                new CallStateChangeCallback().
                getCallback());
    }

    public boolean registerErrorChange() throws SecurityException, RemoteException {
        return sTbmControlService.registerErrorChange(
                new ErrorCallBack().getCallback());
    }

    public void unregisterCallChange() throws SecurityException, RemoteException{
        sTbmControlService.unregisterCallChange(
                new CallStateChangeCallback().
                getCallback());
    }

    public void unregisterErrorChange() throws SecurityException, RemoteException{
        sTbmControlService.unregisterErrorChange(
                new ErrorCallBack().getCallback());
    }

    public boolean registerResetCallback(ITBMController.FcaResetCallBack callback)
            throws PropertyNotSupported {
        return sController.registerResetCallback(callback);
    }

    public boolean unregisterResetCallback(ITBMController.FcaResetCallBack callback)
            throws PropertyNotSupported {
        return sController.unregisterResetCallback(callback);
    }

    public boolean tbmReset(int type)
            throws PropertyNotSupported {
        return sController.tbmReset(type);
    }

}
