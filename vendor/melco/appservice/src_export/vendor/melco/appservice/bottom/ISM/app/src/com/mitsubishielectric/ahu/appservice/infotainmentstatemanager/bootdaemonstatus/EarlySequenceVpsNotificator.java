/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ESVN_EARLY_SERVICES_COMPLETION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ESVN_EARLY_SERVICES_COMPLETION_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ESVN_END_EARLY_HMI;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ESVN_END_EARLY_HMI_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ESVN_HMI_NOTIFICATION_IGNORED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ESVN_ISM_READY;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ESVN_ISM_READY_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent.HmiEventListenerStub;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IBootDaemonStatusListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.Objects;

/**
 * This class notifies ISM ready to Vehicle Power Service Manager and subscribes for BootDaemon
 * status notifications
 */
public final class EarlySequenceVpsNotificator extends HmiEventListenerStub
        implements IEarlySequenceVpsNotificationSender {

    private final VehiclePowerServiceManager mVpsManager;
    private final IBootDaemonStatusListener mBootDaemonStatusListener;
    private boolean mEarlyHmiFinished;
    private boolean mIsmReady;

    public EarlySequenceVpsNotificator(
            VehiclePowerServiceManager vpsManager,
            IBootDaemonStatusListener bootDaemonStatusListener) {
        mVpsManager =
                Objects.requireNonNull(
                        vpsManager, "ISM: EarlySequenceVpsNotificator. VpsManager is null");
        mBootDaemonStatusListener =
                Objects.requireNonNull(
                        bootDaemonStatusListener,
                        "ISM: EarlySequenceVpsNotificator. BootDaemonStatusListener is null");
    }

    @Override
    public synchronized void notifyIsmReady() {
        MLog.i(ISM_FUNCTION_ID, ESVN_ISM_READY);

        try {
            mVpsManager.ismReady(mBootDaemonStatusListener);
        } catch (RemoteException e) {
            logException(ESVN_ISM_READY_FAIL, e);
        }
        mIsmReady = true;
    }

    @Override
    public synchronized void sendEarlyServicesForcedCompletionRequest() {
        MLog.i(ISM_FUNCTION_ID, ESVN_EARLY_SERVICES_COMPLETION);

        try {
            mVpsManager.forcedCompletionEarlyServices();
        } catch (RemoteException e) {
            logException(ESVN_EARLY_SERVICES_COMPLETION_FAIL, e);
        }
    }

    @Override
    public synchronized void fullHmiIsDisplayed() {
        sendEndEarlyHmi();
    }

    @Override
    public synchronized void blackScreenIsDisplayed() {
        sendEndEarlyHmi();
    }

    @Override
    public synchronized void blackScreenDateAndTimeDisplayed() {
        sendEndEarlyHmi();
    }

    @Override
    public synchronized void disclaimerDisplayed() {
        sendEndEarlyHmi();
    }

    private void sendEndEarlyHmi() {
        if (!mIsmReady) {
            MLog.w(ISM_FUNCTION_ID, ESVN_HMI_NOTIFICATION_IGNORED);
            return;
        }
        if (!mEarlyHmiFinished) {
            MLog.i(ISM_FUNCTION_ID, ESVN_END_EARLY_HMI);

            try {
                mVpsManager.requestEndEarlyHmi();
            } catch (RemoteException e) {
                logException(ESVN_END_EARLY_HMI_FAIL, e);
            }
            mEarlyHmiFinished = true;
        }
    }
}
