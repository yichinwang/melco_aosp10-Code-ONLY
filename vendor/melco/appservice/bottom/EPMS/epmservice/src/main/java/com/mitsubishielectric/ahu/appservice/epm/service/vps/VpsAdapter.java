/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.vps;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSA_NOTIFY_RESTART_COMP_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSA_NOTIFY_RESTART_COMP_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSA_NOTIFY_RESUME_COMP_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSA_NOTIFY_RESUME_COMP_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSA_NOTIFY_START_COMP_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSA_NOTIFY_START_COMP_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSA_NOTIFY_STOP_COMP_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSA_NOTIFY_STOP_COMP_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.logException;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.epm.service.EndPointManagerService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.Objects;

public final class VpsAdapter implements IVehiclePowerService {
    private final VehiclePowerServiceManager mVehiclePowerServiceManager;
    private static final String EPMS_CLASS_NAME = EndPointManagerService.class.getCanonicalName();

    public VpsAdapter(VehiclePowerServiceManager vpsManager) {
        mVehiclePowerServiceManager =
                Objects.requireNonNull(
                        vpsManager,
                        "EPMS. VehiclePowerServiceAdapter: vpsManager should be not null");
    }

    @Override
    public void notifyStartComplete() {
        try {
            mVehiclePowerServiceManager.startComplete(EPMS_CLASS_NAME);
            MLog.i(EPMS_FUNCTION_ID, VPSA_NOTIFY_START_COMP_SUCCESS);
        } catch (final RemoteException e) {
            logException(VPSA_NOTIFY_START_COMP_REMOTE_EXCEPTION, e);
        }
    }

    @Override
    public void notifyStopComplete() {
        try {
            mVehiclePowerServiceManager.stopCompleteApp(EPMS_CLASS_NAME);
            MLog.i(EPMS_FUNCTION_ID, VPSA_NOTIFY_STOP_COMP_SUCCESS);
        } catch (final RemoteException e) {
            logException(VPSA_NOTIFY_STOP_COMP_REMOTE_EXCEPTION, e);
        }
    }

    @Override
    public void notifyResumeComplete() {
        try {
            mVehiclePowerServiceManager.resumeCompleteApp(EPMS_CLASS_NAME);
            MLog.i(EPMS_FUNCTION_ID, VPSA_NOTIFY_RESUME_COMP_SUCCESS);
        } catch (final RemoteException e) {
            logException(VPSA_NOTIFY_RESUME_COMP_REMOTE_EXCEPTION, e);
        }
    }

    @Override
    public void notifyRestartComplete() {
        try {
            mVehiclePowerServiceManager.restartCompleteApp(EPMS_CLASS_NAME);
            MLog.i(EPMS_FUNCTION_ID, VPSA_NOTIFY_RESTART_COMP_SUCCESS);
        } catch (final RemoteException e) {
            logException(VPSA_NOTIFY_RESTART_COMP_REMOTE_EXCEPTION, e);
        }
    }
}
