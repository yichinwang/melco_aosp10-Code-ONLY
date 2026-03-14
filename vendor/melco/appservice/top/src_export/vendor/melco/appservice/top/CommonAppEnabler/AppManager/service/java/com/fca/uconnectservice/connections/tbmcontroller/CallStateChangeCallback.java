/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.tbmcontroller;

import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.connections.ism.InfortaimentStateManager;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ICallStateChangeCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * Implementation of ICallStateChangeCallback for TBMContorllerService.
 * Use {@link #getCallback()} to get this implementation
 */
final class CallStateChangeCallback {

    private final static ICallStateChangeCallback sCallbackImpl
            = new ICallStateChangeCallback.Stub() {
        @Override
        public void onCallStateChanged(int callType, int callState, int callTerminateReason) {
            MLog.d(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_TBM_CLBK_CALL_STS, callState);
            // During E-Call
            TbmControllerManager manager = new TbmControllerManager();
            boolean isEcallOngoing = manager.isEcallOngoing(callType, callState);
            manager.setEcallStatusFromTbm(isEcallOngoing);

            boolean eCallFromIsm = new InfortaimentStateManager().
                    isECallFromIsm();
            ApplicationManager.getInstance().setECALL_ACTIVE(
                    isEcallOngoing || eCallFromIsm);
        }
    };

    ICallStateChangeCallback getCallback() {
        return sCallbackImpl;
    }
}
