/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.vpsnotification;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.VPSADAPTER_RESTART_RECEIVED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.VPSADAPTER_RESUME_RECEIVED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.VPSADAPTER_START_RECEIVED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.VPSADAPTER_STOP_RECEIVED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.VPS_NOTIFY_RESTART_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.VPS_NOTIFY_RESUME_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.VPS_NOTIFY_START_COMPLETE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.VPS_NOTIFY_START_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.VPS_NOTIFY_STOP_PROCESSING_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.TbmService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import java.util.List;
import java.util.Objects;

/**
 * This class receives notifications from Vehicle Power Service (VPS)
 * and notifies all listeners about changes
 */
public final class VpsAdapter extends IVehiclePowerServiceListener.Stub {

    private final List<IAppResumeListener> mResumeListeners;
    private final List<IAppRestartListener> mRestartListeners;
    private final List<IAppStartListener> mStartListeners;
    private final List<IAppStopListener> mStopListeners;
    private final VehiclePowerServiceManager mVpsManager;
    private final IStartupListener mStartupListener;
    private boolean mStartNotifiedToVps;
    private boolean mServiceLaunched;

    public VpsAdapter(List<IAppResumeListener> inResumeListeners,
            List<IAppRestartListener> inRestartListeners,
            List<IAppStartListener> inStartListeners,
            List<IAppStopListener> inStopListeners,
            VehiclePowerServiceManager inVpsManager,
            IStartupListener startupListener) {
        mVpsManager = Objects.requireNonNull(inVpsManager,
                "TBM: VpsAdapter: pointer to VPS Manager is null");
        mResumeListeners = Objects.requireNonNull(inResumeListeners,
                "TBM: VpsAdapter: pointer to list of ResumeListeners is null");
        mRestartListeners = Objects.requireNonNull(inRestartListeners,
                "TBM: VpsAdapter: pointer to list of RestartListeners is null");
        mStartListeners = Objects.requireNonNull(inStartListeners,
                "TBM: VpsAdapter: pointer to list of StartListeners is null");
        mStopListeners = Objects.requireNonNull(inStopListeners,
                "TBM: VpsAdapter: pointer to list of StopListeners is null");
        mStartupListener = startupListener;

        if (mResumeListeners.contains(null)) {
            throw new IllegalArgumentException("TBM: VpsAdapter: " +
                    "ResumeListeners list contains null");
        }
        if (mRestartListeners.contains(null)) {
            throw new IllegalArgumentException("TBM: VpsAdapter: " +
                    "RestartListeners list contains null");
        }
        if (mStartListeners.contains(null)) {
            throw new IllegalArgumentException("TBM: VpsAdapter: " +
                    "StartListeners list contains null");
        }
        if (mStopListeners.contains(null)) {
            throw new IllegalArgumentException("TBM: VpsAdapter: " +
                    "StopListeners list contains null");
        }
    }

    @Override
    public void onAppStart() {
        MLog.i(TBM_FUNCTION_ID, VPSADAPTER_START_RECEIVED);
        handleServiceLaunching();
        mStartListeners.forEach(IAppStartListener::onAppStart);
        if (!mStartNotifiedToVps) {
            try {
                MLog.i(TBM_FUNCTION_ID, VPS_NOTIFY_START_COMPLETE, Const.TBM_SERVICE);
                mVpsManager.startComplete(TbmService.class.getCanonicalName());
                mStartNotifiedToVps = true;
            } catch (RemoteException e) {
                logException(VPS_NOTIFY_START_REMOTE_EXCEPTION, e);
            }
        }
    }

    @Override
    public void onAppRestart() {
        MLog.i(TBM_FUNCTION_ID, VPSADAPTER_RESTART_RECEIVED);
        handleServiceLaunching();
        mRestartListeners.forEach(IAppRestartListener::onAppRestart);
        try {
            mVpsManager.restartCompleteApp(TbmService.class.getCanonicalName());
        } catch (RemoteException e) {
            logException(VPS_NOTIFY_RESTART_REMOTE_EXCEPTION, e);
        }
    }

    @Override
    public void onAppStop() {
        MLog.i(TBM_FUNCTION_ID, VPSADAPTER_STOP_RECEIVED);
        mStopListeners.forEach(IAppStopListener::onAppStop);
        try {
            mVpsManager.stopCompleteApp(TbmService.class.getCanonicalName());
        } catch (RemoteException e) {
            logException(VPS_NOTIFY_STOP_PROCESSING_REMOTE_EXCEPTION, e);
        }
    }

    @Override
    public void onAppResume() {
        MLog.i(TBM_FUNCTION_ID, VPSADAPTER_RESUME_RECEIVED);
        handleServiceLaunching();
        mResumeListeners.forEach(IAppResumeListener::onAppResume);
        try {
            mVpsManager.resumeCompleteApp(TbmService.class.getCanonicalName());
        } catch (RemoteException e) {
            logException(VPS_NOTIFY_RESUME_REMOTE_EXCEPTION, e);
        }
    }

    private void handleServiceLaunching() {
        if (!mServiceLaunched) {
            mStartupListener.onStartUp();
            mServiceLaunched = true;
        }
    }
}
