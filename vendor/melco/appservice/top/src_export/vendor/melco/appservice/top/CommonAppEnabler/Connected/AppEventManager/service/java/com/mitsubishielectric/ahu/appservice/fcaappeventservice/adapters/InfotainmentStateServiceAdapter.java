/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaappeventservice.adapters;

import android.annotation.NonNull;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FirmwareEventsManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;

public class InfotainmentStateServiceAdapter
        implements ICaeAdapter<IInfotainmentStateManagerService> {
    // Early Loading Singletone
    private final static InfotainmentStateServiceAdapter INSTANCE =
            new InfotainmentStateServiceAdapter();

    private IInfotainmentStateManagerService mISMSrvBinder = null;

    private final ISystemStateListener mSystemStateListener = new ISystemStateListener.Stub() {
        @Override
        public void onSystemStateChange(ESystemState state) {
            FirmwareEventsManager.getInstance()
                    .updateIgnitionStatusProperty(isIgnitionStatusOn(state));
        }
    };

    public static InfotainmentStateServiceAdapter getInstance() {
        return INSTANCE;
    }

    private InfotainmentStateServiceAdapter() {}

    @Override
    public boolean initializeConnection(@NonNull IInfotainmentStateManagerService binder) {
        if (isAdapterInitialized()) {
            terminateConnection();
        }

        mISMSrvBinder = binder;

        boolean result = false;
        try {
            mISMSrvBinder.subscribeSystemState(mSystemStateListener);
            result = true;
        } catch (RemoteException e) {
            // TODO: change log
            // MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
            //         FcaEventNotificationServiceLog.LOG_ID_PERSONAL_ACC_EXCEPTION_REG_CALLBACKS);
        }
        return result;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            try {
                mISMSrvBinder.unsubscribeSystemState(mSystemStateListener);
            } catch (RemoteException e) {
                // TODO: change logs
                // MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                //        FcaEventNotificationServiceLog.LOG_ID_PERSONAL_ACC_EXCEPTION_UNREG_CALLBACKS);
            } finally {
                mISMSrvBinder = null;
            }
        }
        return true;
    }

    @Override
    public boolean isAdapterInitialized() {
        return mISMSrvBinder != null;
    }

    public boolean isIgnitionStatusOn() {
        boolean res = false;
        if (!isAdapterInitialized()) {
            return res;
        }

        try {
            ESystemState state = mISMSrvBinder.getSystemState();
            res = isIgnitionStatusOn(state);
        } catch (RemoteException e) {
            // TODO: change log
            // MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
            //         FcaEventNotificationServiceLog.LOG_ID_PERSONAL_ACC_EXCEPTION_REG_CALLBACKS);
        }

        return res;
    }

    private boolean isIgnitionStatusOn(ESystemState newState) {
        switch (newState) {
            case FULL:
            case IDLE:
            case BENCH:
                return true;
            default:
                return false;
        }
    }
}
