/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSLMC_VPS_RESTART_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSLMC_VPS_RESTART_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSLMC_VPS_RESUME_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSLMC_VPS_RESUME_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSLMC_VPS_START_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSLMC_VPS_START_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSLMC_VPS_STOP_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSLMC_VPS_STOP_SUCCESS;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus.IBootDaemonStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus.IEarlySequenceVpsNotificationSender;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.Objects;

/**
 * This class listens to notifications from Vehicle Power Service and notifies Vehicle Power Service
 * Manager.
 */
public final class VpsManagerControlVpsListener
        implements IVehiclePowerServiceStateListener, IBootDaemonStatusProcessorListener {

    private final VehiclePowerServiceManager mVpsManager;
    private final IEarlySequenceVpsNotificationSender mVpsNotificationSender;
    private boolean mLkFinished;
    private boolean mAppStopPhase;

    public VpsManagerControlVpsListener(
            VehiclePowerServiceManager inVpsManager,
            IEarlySequenceVpsNotificationSender vpsNotificationSender) {
        mVpsManager =
                Objects.requireNonNull(
                        inVpsManager, "ISM: VpsManagerControlVpsListener: inVpsManager is null");
        mVpsNotificationSender =
                Objects.requireNonNull(
                        vpsNotificationSender,
                        "ISM: VpsManagerControlVpsListener: vpsNotificationSender is null");
    }

    @Override
    public synchronized void bootDaemonFinished(EScreenProgress screenProgress) {
        mLkFinished = true;
        if (mAppStopPhase) {
            processAppStop();
        }
    }

    @Override
    public synchronized void onAppStart() {
        try {
            mVpsManager.startComplete(InfotainmentStateService.class.getCanonicalName());
            MLog.i(ISM_FUNCTION_ID, VPSLMC_VPS_START_SUCCESS);
            mVpsNotificationSender.notifyIsmReady();
        } catch (RemoteException e) {
            MLog.i(ISM_FUNCTION_ID, VPSLMC_VPS_START_FAIL);
        }
    }

    @Override
    public synchronized void onAppRestart() {
        mAppStopPhase = false;
        try {
            mVpsManager.restartCompleteApp(InfotainmentStateService.class.getCanonicalName());
            MLog.i(ISM_FUNCTION_ID, VPSLMC_VPS_RESTART_SUCCESS);
        } catch (RemoteException e) {
            MLog.i(ISM_FUNCTION_ID, VPSLMC_VPS_RESTART_FAIL);
        }
    }

    @Override
    public synchronized void onAppStop() {
        if (mLkFinished) {
            processAppStop();
        } else {
            mAppStopPhase = true;
            mVpsNotificationSender.sendEarlyServicesForcedCompletionRequest();
        }
    }

    @Override
    public synchronized void onAppResume() {
        mAppStopPhase = false;
        try {
            mVpsManager.resumeCompleteApp(InfotainmentStateService.class.getCanonicalName());
            MLog.i(ISM_FUNCTION_ID, VPSLMC_VPS_RESUME_SUCCESS);
        } catch (RemoteException e) {
            MLog.i(ISM_FUNCTION_ID, VPSLMC_VPS_RESUME_FAIL);
        }
    }

    private void processAppStop() {
        try {
            mVpsManager.stopCompleteApp(InfotainmentStateService.class.getCanonicalName());
            MLog.i(ISM_FUNCTION_ID, VPSLMC_VPS_STOP_SUCCESS);
        } catch (RemoteException e) {
            MLog.i(ISM_FUNCTION_ID, VPSLMC_VPS_STOP_FAIL);
        }
    }
}
