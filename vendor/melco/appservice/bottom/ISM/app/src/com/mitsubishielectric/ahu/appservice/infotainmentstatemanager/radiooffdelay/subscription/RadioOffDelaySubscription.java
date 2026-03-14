/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.RODS_NULL_OBJ_LISTENER_SUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.RODS_NULL_OBJ_LISTENER_UNSUBS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.RODS_REM_CB_CALL_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRadioOffDelayListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.processor.IRadioOffDelayProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** This class is responsible for notifying external listeners about Radio Off Delay */
public final class RadioOffDelaySubscription
        implements IRadioOffDelaySubscription, IRadioOffDelayProcessorListener {
    private final RemoteCallbackList<IRadioOffDelayListener> mCallBackList;
    private int mLastRadioOffDelay;

    public RadioOffDelaySubscription(RemoteCallbackList<IRadioOffDelayListener> callbackList) {
        mCallBackList =
                Objects.requireNonNull(
                        callbackList,
                        "ISM. RadioOffDelaySubscription: " + "List of listeners is null");
    }

    @Override
    public void onRadioOffDelayChanged(int value) {
        if (mLastRadioOffDelay != value) {
            mLastRadioOffDelay = value;
            notifyAllListeners(value);
        }
    }

    @Override
    public int getRadioOffDelay() {
        return mLastRadioOffDelay;
    }

    @Override
    public void subscribeRadioOffDelay(IRadioOffDelayListener listener) {
        if (listener != null) {
            mCallBackList.register(listener);
            notifyListener(listener, mLastRadioOffDelay);
        } else {
            MLog.w(ISM_FUNCTION_ID, RODS_NULL_OBJ_LISTENER_SUBS);
        }
    }

    @Override
    public void unsubscribeRadioOffDelay(IRadioOffDelayListener listener) {
        if (listener != null) {
            mCallBackList.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, RODS_NULL_OBJ_LISTENER_UNSUBS);
        }
    }

    private void notifyListener(IRadioOffDelayListener listener, int value) {
        try {
            listener.onDelayValueChange(value);
        } catch (RemoteException e) {
            logException(RODS_REM_CB_CALL_FAIL, e);
        }
    }

    private void notifyAllListeners(int value) {
        int callbackCount = mCallBackList.beginBroadcast();
        try {
            for (int i = 0; i < callbackCount; i++) {
                notifyListener(mCallBackList.getBroadcastItem(i), value);
            }
        } finally {
            mCallBackList.finishBroadcast();
        }
    }
}
