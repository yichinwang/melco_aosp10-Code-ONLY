/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice;

import com.fca.uconnectservice.ISecondAppStsManager;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.os.IBinder;

/**
 * Implementation of Binder for AppManager service
 * Use {@link #getBinder()} to get this implementation
 */
public class SecondAppStsManagerImpl {

    private final IBinder mBinder
            = new ISecondAppStsManager.Stub() {

        /**
         * Receive request to register on 2ndPartyApp status changes
         */
        @Override
        public void registerSecondAppStsListener(ISecondAppStsCallback callback) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_APPSTS_REG_LISTENER,
                    Utils.getCallingPackage(AppManagerService.getContext()));
            if (callback != null) {
                RemoteCallbacks.getInstance().registerCallback(callback);
                ApplicationManager.getInstance().sendToSubscribers();
            } else {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_APPSTS_REG_LISTENER_NULLED);
            }
        }

        /**
         * Receive request to unregister from 2ndPartyApp
         *  status changes notifications
         */
        @Override
        public void unregisterSecondAppStsListener(ISecondAppStsCallback callback) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_APPSTS_UNREG_LISTENER,
                    Utils.getCallingPackage(AppManagerService.getContext()));
            if (callback != null) {
                RemoteCallbacks.getInstance().unregisterCallback(callback);
            } else {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_APPSTS_UNREG_LISTENER_NULLED);
            }
        }
    };

    public IBinder getBinder() {
        return mBinder;
    }

}
