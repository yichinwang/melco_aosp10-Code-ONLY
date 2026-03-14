/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.ERROR_CALLING_REMOTE_LISTENER;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.REMOTE_LISTENER_NOTIFIED;

import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class JudgmentSubscription
        implements JudgmentSubscriptionInterface, JudgmentStateChangeListener {
    private final Map<EJudgmentType, RemoteCallbackList<IJudgmentListener>> mSubscription =
            new ConcurrentHashMap<>();

    @Override
    public synchronized void subscribe(EJudgmentType judgmentType, IJudgmentListener listener) {
        RemoteCallbackList<IJudgmentListener> cbList = mSubscription.get(judgmentType);
        if (cbList == null) {
            cbList = new RemoteCallbackList<>();
            mSubscription.put(judgmentType, cbList);
        }
        cbList.register(listener);
    }

    @Override
    public synchronized void unsubscribe(EJudgmentType judgmentType, IJudgmentListener listener) {
        RemoteCallbackList<IJudgmentListener> cbList = mSubscription.get(judgmentType);
        if (cbList != null) {
            cbList.unregister(listener);
        }
    }

    @Override
    public synchronized void onStateChanged(EJudgmentType judgmentType, ERestrictionState state) {
        RemoteCallbackList<IJudgmentListener> cbList = mSubscription.get(judgmentType);
        if (cbList != null) {
            notifyAllListeners(cbList, judgmentType, state);
        }
    }

    private void notifyAllListeners(
            RemoteCallbackList<IJudgmentListener> cbList,
            EJudgmentType judgmentType,
            ERestrictionState state) {
        int callbackCount = cbList.beginBroadcast();
        for (int cbIndex = 0; cbIndex < callbackCount; cbIndex++) {
            IJudgmentListener listener = cbList.getBroadcastItem(cbIndex);
            notifyListener(listener, judgmentType, state);
        }
        cbList.finishBroadcast();
    }

    /** This method only call remote listener, and handle exception if happened */
    private void notifyListener(
            IJudgmentListener listener, EJudgmentType judgmentType, ERestrictionState state) {
        try {
            listener.onStateChanged(judgmentType, state);

            final String binderHashCode =
                    String.format("%08x", getBinderHashCode(listener.asBinder()));

            MLog.i(
                    DDC_SRV_FUNCTION_ID,
                    REMOTE_LISTENER_NOTIFIED,
                    judgmentType.toString()
                            + ":"
                            + state.toString()
                            + " for listener "
                            + binderHashCode);
        } catch (RemoteException e) {
            MLog.w(DDC_SRV_FUNCTION_ID, ERROR_CALLING_REMOTE_LISTENER, e.getMessage());
        }
    }

    private int getBinderHashCode(IBinder binder) {
        return binder == null ? 0 : binder.hashCode();
    }
}
