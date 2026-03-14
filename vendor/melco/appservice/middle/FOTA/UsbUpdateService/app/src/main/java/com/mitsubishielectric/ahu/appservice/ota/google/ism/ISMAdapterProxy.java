/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.ism;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.ota.common.ism.ISMAdapter;
import com.mitsubishielectric.ahu.appservice.ota.google.OtaUsbUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.google.UsbOtaLog;
import com.mitsubishielectric.ahu.appservice.ota.google.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.google.sm.USBAbstractSM;
import com.mitsubishielectric.ahu.appservice.ota.google.sm.systemstate.SystemStateProxy;

public class ISMAdapterProxy extends ISMAdapter {
    private final SystemStateProxy mSystemStateListener;
    private IInfotainmentStateManagerService mIsmService;
    private final USBAbstractSM mUSBStateMachine;
    private boolean mListenerSubscribed = false;

    public ISMAdapterProxy(USBAbstractSM sm) {
        mSystemStateListener = new SystemStateProxy(sm);
        mUSBStateMachine = sm;
    }

    @Override
    public void onIsmConnectAction(IInfotainmentStateManagerService ismService) throws RemoteException {
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "ISMAdapterProxy: onIsmConnectAction");
        mIsmService = ismService;
        mUSBStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_ISM_CONNECTED);
    }

    public void subscribeSystemState() throws RemoteException, NullPointerException {
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "ISMAdapterProxy: subscribeSystemState, mListenerSubscribed = " + mListenerSubscribed);
        if (!mListenerSubscribed) {
            mIsmService.subscribeSystemState(mSystemStateListener);
            mListenerSubscribed = true;
        }
    }
}
