/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice;

import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_ON_APP_RESTART;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_ON_APP_RESUME;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_ON_APP_START;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_ON_APP_STOP;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_RESTART_COMPLETE_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_RESTART_COMPLETE_SUCCESS;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_RESUME_COMPLETE_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_RESUME_COMPLETE_SUCCESS;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_START_COMPLETE_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_START_COMPLETE_SUCCESS;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_STOP_COMPLETE_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.VPS_LISTENER_STOP_COMPLETE_SUCCESS;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

public final class VPSListener extends IVehiclePowerServiceListener.Stub {

    private final PppLogWrapper mLog = new PppLogWrapper();
    private final VehiclePowerServiceManager mVpsManager;

    VPSListener(VehiclePowerServiceManager vpsManager) {
        mVpsManager = vpsManager;
    }

    @Override
    public void onAppStart() {
        mLog.i(VPS_LISTENER_ON_APP_START);
        try {
            mVpsManager.startComplete(PppConnectionService.class.getCanonicalName());
            mLog.i(VPS_LISTENER_START_COMPLETE_SUCCESS);
        } catch (RemoteException e) {
            mLog.e(VPS_LISTENER_START_COMPLETE_EXCEPTION, e);
        }
    }

    @Override
    public void onAppRestart() {
        mLog.i(VPS_LISTENER_ON_APP_RESTART);
        try {
            mVpsManager.restartCompleteEfw(PppConnectionService.class.getCanonicalName());
            mLog.i(VPS_LISTENER_RESTART_COMPLETE_SUCCESS);
        } catch (RemoteException e) {
            mLog.e(VPS_LISTENER_RESTART_COMPLETE_EXCEPTION, e);
        }
    }

    @Override
    public void onAppResume() {
        mLog.i(VPS_LISTENER_ON_APP_RESUME);
        try {
            mVpsManager.resumeCompleteEfw(PppConnectionService.class.getCanonicalName());
            mLog.i(VPS_LISTENER_RESUME_COMPLETE_SUCCESS);
        } catch (RemoteException e) {
            mLog.e(VPS_LISTENER_RESUME_COMPLETE_EXCEPTION, e);
        }
    }

    @Override
    public void onAppStop() {
        mLog.i(VPS_LISTENER_ON_APP_STOP);
        try {
            mVpsManager.stopCompleteEfw(PppConnectionService.class.getCanonicalName());
            mLog.i(VPS_LISTENER_STOP_COMPLETE_SUCCESS);
        } catch (RemoteException e) {
            mLog.e(VPS_LISTENER_STOP_COMPLETE_EXCEPTION, e);
        }
    }
}
