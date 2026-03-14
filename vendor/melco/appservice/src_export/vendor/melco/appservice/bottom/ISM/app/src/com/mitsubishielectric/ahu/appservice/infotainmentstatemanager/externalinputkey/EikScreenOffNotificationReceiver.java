/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKNR_BOOT_DAEMON_FINISHED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKNR_FW_SERVICE_RESTARTED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKNR_LOGGING_FEASIBILITY_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKNR_ON_INF_STATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKNR_ON_KEY_CB;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKNR_ON_LONG_KEY_CB;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKNR_ON_SYSTEM_STATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKNR_SCREEN_OFF_IGNORED_BOOTD_NOT_FINISHED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKNR_SCREEN_OFF_IGNORED_EMERGENCY;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKNR_SCREEN_OFF_IGNORED_IDLE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKNR_SCREEN_OFF_IGNORED_LOGGING_FEASIBILITY;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKNR_SCREEN_OFF_NOTIFY_LISTENER;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKNR_SCREEN_OFF_UNEXPECTED_KEY_RELEASE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKNR_SUNSCRIBED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey.EikConstantsToString.keyActionToString;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey.EikConstantsToString.keyToString;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.EXTERNAL_INPUT_KEY_SERVICE;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ELoggingFeasibilityState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus.IBootDaemonStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loggingfeasibility.processor.ILoggingFeasibilityProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IExternalInputKeyNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.restart.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.processor.ISystemStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * This class is responsible for subscription to EIK service and process notification from this
 * service
 */
public final class EikScreenOffNotificationReceiver extends IExternalInputKeyServiceListener.Stub
        implements IFwServiceRestartEventReceiver,
                ISystemStateProcessorListener,
                IInfotainmentStateProcessorListener,
                ILoggingFeasibilityProcessorListener,
                IBootDaemonStatusProcessorListener {

    private final ExternalInputKeyManager mExternalInputKeyManager;
    private final IExternalInputKeyNotificationProcessor mListener;
    private AtomicBoolean mIdleState = new AtomicBoolean(false);
    private AtomicBoolean mEmergencyState = new AtomicBoolean(false);
    private AtomicReference<ELoggingFeasibilityState> mLoggingFeasibilityState =
            new AtomicReference<>(ELoggingFeasibilityState.NOT_VALID);
    private int mKeyAction = EKeyAction.RELEASE;
    private AtomicBoolean mBootDaemonFinished = new AtomicBoolean(false);

    public EikScreenOffNotificationReceiver(
            ExternalInputKeyManager externalInputKeyManager,
            IExternalInputKeyNotificationProcessor listener) {
        mExternalInputKeyManager =
                Objects.requireNonNull(
                        externalInputKeyManager,
                        "ISM. EikScreenOffNotificationReceiver: ExternalInputKeyManager should be not"
                                + " null");
        mListener =
                Objects.requireNonNull(
                        listener,
                        "ISM. EikScreenOffNotificationReceiver: "
                                + "IExternalInputKeyNotificationProcessor should be not null");

        subscribeToExtInputService();
    }

    @Override
    public void bootDaemonFinished(EScreenProgress screenProgress) {
        MLog.i(ISM_FUNCTION_ID, EIKNR_BOOT_DAEMON_FINISHED);
        mBootDaemonFinished.set(true);
    }

    @Override
    public void onLoggingFeasibilityStateChanged(ELoggingFeasibilityState state) {
        MLog.i(ISM_FUNCTION_ID, EIKNR_LOGGING_FEASIBILITY_CHANGED, state.toString());
        mLoggingFeasibilityState.set(state);
    }

    @Override
    public void onStateChanged(EISState state) {
        MLog.i(ISM_FUNCTION_ID, EIKNR_ON_INF_STATE, state.toString());
        mEmergencyState.set(state == EISState.Emergency);
    }

    @Override
    public void onStateChanged(ESystemState systemState) {
        MLog.i(ISM_FUNCTION_ID, EIKNR_ON_SYSTEM_STATE, systemState.toString());
        mIdleState.set(systemState == ESystemState.IDLE);
    }

    @Override
    public synchronized void onKeyCB(int key, int value, int priority) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                EIKNR_ON_KEY_CB,
                "key: "
                        + keyToString(key)
                        + ", value: "
                        + keyActionToString(value)
                        + ", priority: "
                        + priority);

        if (key == EKey.SCREEN_OFF
                && (value == EKeyAction.SHORT_PRESS || value == EKeyAction.LONG_PRESS)) {
            mKeyAction = value;
        } else if (key == EKey.SCREEN_OFF && value == EKeyAction.RELEASE) {
            if (mKeyAction == EKeyAction.SHORT_PRESS || mKeyAction == EKeyAction.LONG_PRESS) {
                handleKeyAction();
                mKeyAction = value;
            } else {
                MLog.w(ISM_FUNCTION_ID, EIKNR_SCREEN_OFF_UNEXPECTED_KEY_RELEASE);
            }
        }
    }

    private void handleKeyAction() {
        if (!mBootDaemonFinished.get()) {
            MLog.i(ISM_FUNCTION_ID, EIKNR_SCREEN_OFF_IGNORED_BOOTD_NOT_FINISHED);
        } else if (mIdleState.get()) {
            MLog.i(ISM_FUNCTION_ID, EIKNR_SCREEN_OFF_IGNORED_IDLE);
        } else if (mEmergencyState.get()) {
            MLog.i(ISM_FUNCTION_ID, EIKNR_SCREEN_OFF_IGNORED_EMERGENCY);
        } else if (mKeyAction == EKeyAction.LONG_PRESS
                && mLoggingFeasibilityState.get() == ELoggingFeasibilityState.VALID) {
            MLog.i(ISM_FUNCTION_ID, EIKNR_SCREEN_OFF_IGNORED_LOGGING_FEASIBILITY);
        } else {
            MLog.i(ISM_FUNCTION_ID, EIKNR_SCREEN_OFF_NOTIFY_LISTENER);
            mListener.onScreenOffKeyClicked();
        }
    }

    @Override
    public void onKeyLongPressCB(int key) throws RemoteException {
        MLog.i(ISM_FUNCTION_ID, EIKNR_ON_LONG_KEY_CB, key);
    }

    @Override
    public void onKeyShortPressCB(int key) throws RemoteException {
        // STUB
    }

    private void subscribeToExtInputService() {
        KeyPriorityPair priorityPair = new KeyPriorityPair();
        priorityPair.setKeyCode(EKey.SCREEN_OFF);
        priorityPair.setKeyPrio(EKeyPriority.PRIORITY_RESIDENT);

        mExternalInputKeyManager.subscribeKeyPress(priorityPair, this);
        MLog.i(ISM_FUNCTION_ID, EIKNR_SUNSCRIBED);
    }

    @Override
    public void onFwServiceRestarted(String serviceName, IBinder binder) {
        if (serviceName.equals(EXTERNAL_INPUT_KEY_SERVICE)) {
            MLog.i(ISM_FUNCTION_ID, EIKNR_FW_SERVICE_RESTARTED);
            subscribeToExtInputService();
        }
    }
}
