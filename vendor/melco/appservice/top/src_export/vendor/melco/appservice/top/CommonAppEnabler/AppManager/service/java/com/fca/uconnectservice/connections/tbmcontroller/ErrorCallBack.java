/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.tbmcontroller;

import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IErrorCallBack;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * Implementation of IErrorCallBack for TBMContorllerService.
 * Use {@link #getCallback()} to get this implementation
 */
final class ErrorCallBack {

    private final static IErrorCallBack sCallbackImpl = new IErrorCallBack.Stub() {

        @Override
        public void onBUBFailStsChanged(int bubFailSts) {
            //doesn't need notifications of 2ndPartyApps statuses for this error
        }

        @Override
        public void onGPSFailStsChanged(boolean gpsFailSts) {

        }

        @Override
        public void onEcallFailStsChanged(boolean sosFailSts) {
            MLog.d(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_TBM_CLBK_ECALLFAILSTS);
            ApplicationManager.getInstance().setECALL_ERR(sosFailSts);
        }

        @Override
        public void onWiFiFailStsChanged(boolean wifiFailSts) {
            MLog.d(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_TBM_CLBK_WIFIFAILSTS);
            ApplicationManager.getInstance().setWIFI_ERR(wifiFailSts);
        }

        @Override
        public void onSystemFailStsChanged(boolean systemFailSts) {
            MLog.d(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_TBM_CLBK_SYSFAILSTS);
            ApplicationManager.getInstance().setSYSTEM_ERR(systemFailSts);
        }
    };

    IErrorCallBack getCallback() {
        return sCallbackImpl;
    }

}
