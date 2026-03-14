/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSP_APP_RESTART_RECV;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSP_APP_RESUME_RECV;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSP_APP_START_RECV;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSP_APP_STOP_RECV;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSP_FW_SERVICE_RESTARTED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSP_LISTENER_ERROR_RESTART;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSP_LISTENER_ERROR_RESUME;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSP_LISTENER_ERROR_START;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSP_LISTENER_ERROR_STOP;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSP_VPS_SUBSCR;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSP_VPS_SUBSCR_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VPSP_VPS_SUBSCR_SUCCESS;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.restart.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.List;
import java.util.Objects;

/**
 * This class listens to VehiclePowerService events and performs actions, defined in the design,
 * when corresponding event occures.
 */
public final class VehiclePowerServiceProcessor extends IVehiclePowerServiceListener.Stub
        implements IFwServiceRestartEventReceiver {

    private final List<IVehiclePowerServiceStateListener> mListeners;
    private final VehiclePowerServiceManager mVpsManager;

    public VehiclePowerServiceProcessor(
            List<IVehiclePowerServiceStateListener> inListeners,
            VehiclePowerServiceManager inVpsManager) {
        mListeners =
                Objects.requireNonNull(
                        inListeners,
                        "ISM: VehiclePowerServiceProcessor: pointer to list of listeners is null");
        mVpsManager =
                Objects.requireNonNull(
                        inVpsManager,
                        "ISM: VehiclePowerServiceProcessor: pointer to VPS manager is null");
        if (mListeners.contains(null)) {
            throw new NullPointerException("ISM: VehiclePowerServiceProcessor: list contains null");
        }
    }

    @Override
    public void onAppStart() throws RemoteException {
        MLog.i(ISM_FUNCTION_ID, VPSP_APP_START_RECV);

        for (int i = 0; i < mListeners.size(); i++) {
            try {
                mListeners.get(i).onAppStart();
            } catch (Exception e) {
                MLog.w(
                        ISM_FUNCTION_ID,
                        VPSP_LISTENER_ERROR_START,
                        i,
                        mListeners.get(i).getClass().getSimpleName());
            }
        }
    }

    @Override
    public void onAppRestart() throws RemoteException {
        MLog.i(ISM_FUNCTION_ID, VPSP_APP_RESTART_RECV);

        for (int i = 0; i < mListeners.size(); i++) {
            try {
                mListeners.get(i).onAppRestart();
            } catch (Exception e) {
                MLog.w(
                        ISM_FUNCTION_ID,
                        VPSP_LISTENER_ERROR_RESTART,
                        i,
                        mListeners.get(i).getClass().getSimpleName());
            }
        }
    }

    @Override
    public void onAppStop() throws RemoteException {
        MLog.i(ISM_FUNCTION_ID, VPSP_APP_STOP_RECV);

        for (int i = 0; i < mListeners.size(); i++) {
            try {
                mListeners.get(i).onAppStop();
            } catch (Exception e) {
                MLog.w(
                        ISM_FUNCTION_ID,
                        VPSP_LISTENER_ERROR_STOP,
                        i,
                        mListeners.get(i).getClass().getSimpleName());
            }
        }
    }

    @Override
    public void onAppResume() throws RemoteException {
        MLog.i(ISM_FUNCTION_ID, VPSP_APP_RESUME_RECV);

        for (int i = 0; i < mListeners.size(); i++) {
            try {
                mListeners.get(i).onAppResume();
            } catch (Exception e) {
                MLog.w(
                        ISM_FUNCTION_ID,
                        VPSP_LISTENER_ERROR_RESUME,
                        i,
                        mListeners.get(i).getClass().getSimpleName());
            }
        }
    }

    public void subscribeToVehiclePowerService() {
        MLog.i(ISM_FUNCTION_ID, VPSP_VPS_SUBSCR);
        try {
            mVpsManager.subscribeApp(this, InfotainmentStateService.class.getCanonicalName());
            MLog.i(ISM_FUNCTION_ID, VPSP_VPS_SUBSCR_SUCCESS);
        } catch (RemoteException e) {
            MLog.i(ISM_FUNCTION_ID, VPSP_VPS_SUBSCR_FAIL);
        }
    }

    @Override
    public void onFwServiceRestarted(String serviceName, IBinder binder) {
        if (serviceName.equals(VEHICLE_POWER_SERVICE)) {
            MLog.i(ISM_FUNCTION_ID, VPSP_FW_SERVICE_RESTARTED);
            subscribeToVehiclePowerService();
        }
    }
}
