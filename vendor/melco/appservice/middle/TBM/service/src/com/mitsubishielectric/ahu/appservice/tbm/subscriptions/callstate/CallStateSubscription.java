/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate;

import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaCallStateChange;
import com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol.IAudioModeManagerController;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateSubscriptionControlListener;
import com.mitsubishielectric.ahu.appservice.tbm.timercontroller.OneTimeTimer;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CSS_ERROR_NOTIFYING_SUBSCRIBER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CSS_NOTIFY_SUBSCRIBERS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CSS_SUBSCRIBE_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CSS_UNSUBSCRIBE_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_CSS_COLLECT_DATA;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_CSS_COLLECT_FINISHED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_CSS_SEND_STATE_EMPTY_WAIT_LIST;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_CSS_SEND_STATE_WITH_REASON;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_CSS_WAIT_GO_TO_COLLECT;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_CSS_WAIT_NEW_DATA;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

/**
 * This class implements external subscription on TBM Service's CallState notifications
 */
public final class CallStateSubscription implements ICallStateSubscription,
        ICallStateSubscriptionControlListener, ICurrentCallInfo {
    private static final int ALWAYS_REMOVE_IDX = 0;

    private final RemoteCallbackList<IFcaCallStateChange> mListeners;
    private OneTimeTimer mTimer;
    private ECallType mCallTypeLast = ECallType.TYPE_CALL_SNA;
    private ECallStatus mCallStateLast = ECallStatus.STATE_CALL_SNA;

    private boolean mWaitState = true;
    private CallStateCollector mCallStateCollector = new CallStateCollector();
    private IAudioModeManagerController mAudioModeManagerController;

    public CallStateSubscription(RemoteCallbackList<IFcaCallStateChange> listeners,
                                 OneTimeTimer timer,
                                 long timePeriod, TimeUnit timeUnit) {
        mListeners = Objects.requireNonNull(listeners, "TBM. CallStateSubscription" +
                " RemoteCallBackList parameter is null");

        mTimer = timer.execute(()->sendState(true)).after(timePeriod, timeUnit);
    }

    @Override
    public synchronized void subscribe(IFcaCallStateChange listener) {
        if (listener != null) {
            mListeners.register(listener);
            notifyListener(listener, mCallTypeLast, mCallStateLast);
        } else {
            MLog.w(TBM_FUNCTION_ID, CSS_SUBSCRIBE_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void unsubscribe(IFcaCallStateChange listener) {
        if (listener != null) {
            mListeners.unregister(listener);
        } else {
            MLog.w(TBM_FUNCTION_ID, CSS_UNSUBSCRIBE_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void onCallStateChanged(ECallType callType, ECallStatus callState) {
        MLog.i(TBM_FUNCTION_ID, CSS_NOTIFY_SUBSCRIBERS, "CallType = " + callType.name() +
                "; CallState = " + callState.name() + "; Is wait state: " + mWaitState);

        // If only ECallType or ECallStatus changed, then wait "timeout"
        // until receive new msg.
        if (mWaitState) {
            waitState(callType, callState);
        } else {
            collectState(callType, callState);
        }
    }

    @Override
    public synchronized ECallStatus getCallStatus() {
        return mCallStateLast;
    }

    @Override
    public synchronized ECallType getCallType() {
        return mCallTypeLast;
    }

    public void subscribeAmmNotificator(IAudioModeManagerController audioModeManagerController) {
        mAudioModeManagerController = audioModeManagerController;
        if (mAudioModeManagerController != null) {
            mAudioModeManagerController.onCallStateChanged(mCallTypeLast, mCallStateLast);
        }
    }

    private void waitState(ECallType callType, ECallStatus callState) {
        if (isNewValues(callType, callState)) {
            // ECallStatus and ECallType new ==> notify clients immediately
            MLog.i(TBM_FUNCTION_ID, TBM_CSS_WAIT_NEW_DATA);
            notifyListeners(callType, callState);
            saveNewValues(callType, callState);
        } else {
            // ECallStatus or ECallType old ==> start timer and collect statuses and types
            MLog.i(TBM_FUNCTION_ID, TBM_CSS_WAIT_GO_TO_COLLECT);
            startWaiting();
            collectState(callType, callState);
        }
    }

    private void collectState(ECallType callType, ECallStatus callState) {
        MLog.i(TBM_FUNCTION_ID, TBM_CSS_COLLECT_DATA, "CallType:" + callType +
                "; CallStatus: " + callState);
        mCallStateCollector.addItem(callType, callState);

        if (mCallStateCollector.finished()) {
            MLog.i(TBM_FUNCTION_ID, TBM_CSS_COLLECT_FINISHED);
            sendState(false);
        }
    }

    private synchronized void sendState(boolean dueTimeout) {
        if (!dueTimeout) {
            mTimer.cancel();
        }

        MLog.i(TBM_FUNCTION_ID, TBM_CSS_SEND_STATE_WITH_REASON, "Timeout: " + dueTimeout);
        List<CallStateData> waitList = getWaitList(dueTimeout);

        if (waitList == null) {
            MLog.w(TBM_FUNCTION_ID, TBM_CSS_SEND_STATE_EMPTY_WAIT_LIST);
            return;
        }

        // Notify listeners
        for (CallStateData item : waitList) {
            notifyListeners(item.getCallType(), item.getCallStatus());
        }

        CallStateData itemLast = waitList.get(waitList.size() - 1);
        saveNewValues(itemLast.getCallType(), itemLast.getCallStatus());

        // set wait state
        mWaitState = true;
    }

    private boolean isNewValues(ECallType callType, ECallStatus callStatus) {
        return (mCallTypeLast != callType) && (mCallStateLast != callStatus);
    }

    private void saveNewValues(ECallType callType, ECallStatus callStatus) {
        mCallTypeLast = callType;
        mCallStateLast = callStatus;
    }

    private void startWaiting() {
        mTimer.start();
        mWaitState = false;
        mCallStateCollector.initialize(mCallTypeLast, mCallStateLast);
    }

    private List<CallStateData> getWaitList(boolean dueTimeout) {
        List<CallStateData> waitList = mCallStateCollector.getWaitList();

        if (waitList.isEmpty()) {
            MLog.w(TBM_FUNCTION_ID, TBM_CSS_SEND_STATE_EMPTY_WAIT_LIST);
            return null;
        }

        // Remove item with index 0, it's last status
        waitList.remove(ALWAYS_REMOVE_IDX);

        if (!dueTimeout) {
            // Check. Should remove item before last.
            CallStateData itemBeforeLast = waitList.get(waitList.size() - 2);
            CallStateData itemLast = waitList.get(waitList.size() - 1);

            if ((itemBeforeLast.getCallStatus() == itemLast.getCallStatus()) ||
                    (itemBeforeLast.getCallType() == itemLast.getCallType())) {
                // Remove item before last
                waitList.remove(waitList.size() - 2);
            }
        }

        return waitList;
    }

    private void notifyListeners(ECallType callType, ECallStatus callState) {
        int callBackCount = mListeners.beginBroadcast();
        for(int index = 0; index < callBackCount; index++) {
            IFcaCallStateChange listener = mListeners.getBroadcastItem(index);
            notifyListener(listener, callType, callState);
        }
        mListeners.finishBroadcast();

        // Request AMM to route audio path only after external notification finished.
        if (mAudioModeManagerController != null) {
            mAudioModeManagerController.onCallStateChanged(callType, callState);
        }
    }

    private void notifyListener(IFcaCallStateChange listener, ECallType callType,
                                ECallStatus callState) {
        try {
            listener.onCallStateChanged(callType, callState);
        } catch (RemoteException e) {
            logException(CSS_ERROR_NOTIFYING_SUBSCRIBER, e);
        }
    }
}
