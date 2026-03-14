/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.ism.ISMAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.systemstate.SystemStateProxy;

public class WifiIsmAdapter extends ISMAdapter {
    private final SystemStateProxy mSystemStateListener;
    private final SystemStateTransitionBlockedProxy mSystemStateTransitionBlockedProxy;
    private final FOTAStateMachine mFOTAStateMachine;
    private IInfotainmentStateManagerService mIsmService;

    public WifiIsmAdapter(FOTAStateMachine sm) {
        mSystemStateListener = new SystemStateProxy(sm, this);
        mSystemStateTransitionBlockedProxy = new SystemStateTransitionBlockedProxy(sm);
        mFOTAStateMachine = sm;
    }

    public void fotaUpdateStateChanged(EFotaUpdateState state) {
        long shutdownDelay = 0L;
        if (MelcoPL.getAutoLogAfterUpdateSuccess()) {
            switch(state) {
                case NOT_AVAILABLE:
                    shutdownDelay = 15000L;
                    mFOTAStateMachine.getFacade().getLogdogAdapter().doSnapshot("SYS_SWDL_FOTA_NOTAVAIL");
                    break;
                case FINISHED:
                    shutdownDelay = 15000L;
                    mFOTAStateMachine.getFacade().getLogdogAdapter().doSnapshot("SYS_SWDL_FOTA_FINISHED");
                    break;
                default:
                    OtaLog.i(OtaWifiRBUpdateLog.LogID.ISMException, "FOTA update state change skipped. State is " + state);
                    break;
            }
        }
        mFOTAStateMachine.getHandler().postDelayed(() -> sendFotaUpdateStateChanging(state), shutdownDelay);
    }

    public void sendFotaUpdateStateChanging(EFotaUpdateState state) {
        WifiIsmAdapter.super.fotaUpdateStateChanged(state);
    }

    @Override
    public void onIsmConnectAction(IInfotainmentStateManagerService ismService) throws RemoteException {
        synchronized(this) {
            mIsmService = ismService;
            mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ISM_CONNECTED);
            mIsmService.subscribeSystemStateTransitionFotaUpdate(mSystemStateTransitionBlockedProxy);
        }
    }

    public void subscribeSystemState() throws RemoteException, NullPointerException {
        synchronized(this) {
            mIsmService.subscribeSystemState(mSystemStateListener);
        }
    }

    public ESystemState getSystemState() {
        return mSystemStateListener.getSystemState();
    }

    public boolean isReady() {
        synchronized(this) {
            return (mIsmService != null);
        }
    }
}
