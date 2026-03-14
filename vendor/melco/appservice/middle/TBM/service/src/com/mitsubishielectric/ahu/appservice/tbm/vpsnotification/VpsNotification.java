/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.vpsnotification;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.TbmService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EVpsState;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMS_EXCEPT_IN_VPS_NOTIFICATION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.VPSADAPTER_VPS_SUBSCR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.VPSADAPTER_VPS_SUBSCR_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.VPSADAPTER_VPS_SUBSCR_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

/**
 * This class is intended to create all unit's classes and manage it's dependencies
 */
public final class VpsNotification implements IVpsNotification {

    private final VehiclePowerServiceManager mVehiclePowerServiceManager;

    private final List<IAppResumeListener> mResumeListenerList = new CopyOnWriteArrayList<>();
    private final List<IAppRestartListener> mRestartListenerList = new CopyOnWriteArrayList<>();
    private final List<IAppStartListener> mStartListenerList = new CopyOnWriteArrayList<>();
    private final List<IAppStopListener> mStopListenerList = new CopyOnWriteArrayList<>();

    public VpsNotification(VehiclePowerServiceManager vehiclePowerServiceManager,
            IStartupListener startupListener) {
        mVehiclePowerServiceManager = Objects.requireNonNull(vehiclePowerServiceManager,
                "TBM.VpsNotification: VehiclePowerServiceManager should be not null");
        VpsAdapter vpsAdapter = new VpsAdapter(mResumeListenerList,
                mRestartListenerList,
                mStartListenerList,
                mStopListenerList,
                mVehiclePowerServiceManager,
                startupListener);
        subscribeToVehiclePowerService(vpsAdapter);
    }

    @Override
    public void subscribeAppResume(IAppResumeListener listener) {
        mResumeListenerList.add(listener);
        try {
            if (mVehiclePowerServiceManager.getNotifiedEvent() == EVpsState.APP_RESUME) {
                listener.onAppResume();
            }
        } catch (RemoteException e) {
            logException(TBMS_EXCEPT_IN_VPS_NOTIFICATION, e);
        }
    }

    @Override
    public void subscribeAppRestart(IAppRestartListener listener) {
        mRestartListenerList.add(listener);
        try {
            if (mVehiclePowerServiceManager.getNotifiedEvent() == EVpsState.APP_RESTART) {
                listener.onAppRestart();
            }
        } catch (RemoteException e) {
            logException(TBMS_EXCEPT_IN_VPS_NOTIFICATION, e);
        }
    }

    @Override
    public void subscribeAppStart(IAppStartListener listener) {
        mStartListenerList.add(listener);
        try {
            if (mVehiclePowerServiceManager.getNotifiedEvent() == EVpsState.APP_START_COLDBOOT) {
                listener.onAppStart();
            }
        } catch (RemoteException e) {
            logException(TBMS_EXCEPT_IN_VPS_NOTIFICATION, e);
        }
    }

    @Override
    public void subscribeAppStop(IAppStopListener listener) {
        mStopListenerList.add(listener);
        try {
            if (mVehiclePowerServiceManager.getNotifiedEvent() == EVpsState.APP_STOP) {
                listener.onAppStop();
            }
        } catch (RemoteException e) {
            logException(TBMS_EXCEPT_IN_VPS_NOTIFICATION, e);
        }
    }

    private void subscribeToVehiclePowerService(IVehiclePowerServiceListener listener) {
        MLog.i(TBM_FUNCTION_ID, VPSADAPTER_VPS_SUBSCR);
        try {
            mVehiclePowerServiceManager.subscribeApp(listener, TbmService.class.getCanonicalName());
            MLog.i(TBM_FUNCTION_ID, VPSADAPTER_VPS_SUBSCR_SUCCESS);
        } catch (RemoteException e) {
            logException(VPSADAPTER_VPS_SUBSCR_FAIL, e);
        }
    }
}
