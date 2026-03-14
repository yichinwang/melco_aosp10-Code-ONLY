/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import static com.mitsubishielectric.ahu.appservice.ota.google.sm.USBAbstractSM.AB_SYNC_START_TIMEOUT_MSEC;

import android.annotation.NonNull;
import android.os.Message;
import android.os.RemoteException;

import com.android.internal.util.State;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.ota.google.OtaUsbUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.google.UsbOtaLog;
import com.mitsubishielectric.ahu.appservice.ota.google.ism.ISMAdapterProxy;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;

/**
 * Abstract parent class of all states of the Arbiter state machine
 */
public abstract class AbstractState extends State {
    private String mStateName = getClass().getSimpleName();
    private OuterFacade mOuterFacade;
    private USBAbstractSM mStateMachine;

    public AbstractState(@NonNull USBAbstractSM stateMachine, @NonNull OuterFacade outerFacade) {
        mStateMachine = stateMachine;
        mOuterFacade = outerFacade;
    }

    protected OuterFacade getFacade() {
        return mOuterFacade;
    }

    protected USBAbstractSM getStateMachine() {
        return mStateMachine;
    }

    @Override
    public void enter() {
        logState("Enter");
    }

    @Override
    public void exit() {
        logState("Exit");
    }

    @Override
    public boolean processMessage(Message msg) {
        logState("Processing message: " + SMMessage.from(msg.what));
        switch (SMMessage.from(msg.what)) {
        case SM_MESSAGE_ISM_CONNECTED:
            subscribeSystemState();
            boolean startABSync = getFacade().getPrevMCPUUpdateResolver().isPrevMCPUUpdatedByUSB() && isUpdateSyncIfRequired();
            getFacade().getUpdateStatusSetter().setABSyncStatus(startABSync);
            if (startABSync) {
                logState("Prev MCPU update performed by USB, start A/B sync immediately");
                startUpdateSync();
            }
            return NOT_HANDLED;
        case SM_MESSAGE_SYSTEM_STATE_FULL_ENTER:
            if (getFacade().getPrevMCPUUpdateResolver().isPrevMCPUUpdatedByFOTA() && isUpdateSyncIfRequired()) {
                logState("A/B sync start postponed for " + AB_SYNC_START_TIMEOUT_MSEC + " milliseconds");
                getFacade().getUpdateStatusSetter().setABSyncStatus(true); // we have delayed AB sync
                getStateMachine().sendSMMessageDelayed(SMMessage.SM_MESSAGE_TIMEOUT_FOR_AB_SYNC_START_PASSED,
                        AB_SYNC_START_TIMEOUT_MSEC);
            }
            return NOT_HANDLED;
        case SM_MESSAGE_SYSTEM_STATE_STANDBY_ENTER:
            if (getStateMachine().hasSMMessages(SMMessage.SM_MESSAGE_TIMEOUT_FOR_AB_SYNC_START_PASSED)) {
                getStateMachine().removeSMMessage(SMMessage.SM_MESSAGE_TIMEOUT_FOR_AB_SYNC_START_PASSED);
                logState("System state changed to STANDBY, postpone A/B sync");
            }
            return NOT_HANDLED;
        case SM_MESSAGE_TIMEOUT_FOR_AB_SYNC_START_PASSED:
            startUpdateSync();
            return NOT_HANDLED;
        case SM_MESSAGE_MCPU_UPDATE_AB_SYNC_START:
            getStateMachine().setABSyncInProgress(true);
            getFacade().getMCPUUpdater().startABSync();
            return HANDLED;
        case SM_MESSAGE_MCPU_UPDATE_AB_SYNC_HASH_VERIFY_SUCESS:
            getFacade().getUpdateStatusSetter().setABSyncStatus(false);
            getStateMachine().setABSyncInProgress(false);
            getFacade().getUpdateSync().finish();
            getFacade().getIsmAdapter().fotaUpdateStateChanged(EFotaUpdateState.NOT_AVAILABLE);
            return HANDLED;
        case SM_MESSAGE_MCPU_UPDATE_AB_SYNC_HASH_VERIFY_FAILED:
            getFacade().getUpdateStatusSetter().setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
            getFacade().getUpdateStatusSetter().setABSyncStatus(false);
            getStateMachine().setABSyncInProgress(false);
            getFacade().getUpdateSyncRetryCounter().addRetry();
            getFacade().getIsmAdapter().fotaUpdateStateChanged(EFotaUpdateState.NOT_AVAILABLE);
            return HANDLED;
        }

        return super.processMessage(msg);
    }

    private void subscribeSystemState() {
        try {
            ISMAdapterProxy usbIsmAdapter = (ISMAdapterProxy)getFacade().getIsmAdapter();
            usbIsmAdapter.subscribeSystemState();
            logState("Subscription request for ISM System state changes sent!");
        } catch (RemoteException | NullPointerException e) {
            logStateError("Subscription request for ISM System state change failed! ISM not connected. Exception: " + e.toString());
        }
    }

    public void logState(String msg) {
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.AbstractState, formatLogMessage(msg));
    }

    public void logStateError(String msg) {
        UsbOtaLog.e(OtaUsbUpdateLog.LogID.AbstractStateError, formatLogMessage(msg));
    }

    @Override
    public String getName() {
        String name = mStateName;
        if (mStateName == null) {
            name = super.getName();
        }
        return name;
    }

    public String getStateName() {
        return getName();
    }

    private String formatLogMessage(String msg) {
        return getStateName() + ". " + msg;
    }

    private boolean isUpdateSyncIfRequired() {
        if (!getFacade().getUpdateSyncRetryCounter().isSyncRetryReachedMaxValue()) {
            if (getFacade().getUpdateSync().isSyncRequired()
                    && !getFacade().getUpdateSyncLock().isUpdateSyncLocked()) {
                return true;
            }
        } else {
            logState("Update sync max attempt value already reached");
        }
        return false;
    }

    private void startUpdateSync() {
        logState("startUpdateSync()");
        getFacade().getIsmAdapter().fotaUpdateStateChanged(EFotaUpdateState.AVAILABLE_USER_OFF);
        getFacade().getUpdateSync().synchronize();
    }
}
