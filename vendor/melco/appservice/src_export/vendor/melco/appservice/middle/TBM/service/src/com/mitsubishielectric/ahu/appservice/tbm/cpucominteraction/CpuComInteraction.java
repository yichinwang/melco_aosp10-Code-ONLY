/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbm.fwrestart.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppRestartListener;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppResumeListener;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppStartListener;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppStopListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_CCI_ON_APP_RESTART;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_CCI_ON_APP_START;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_CCI_ON_APP_STOP;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_CCI_ON_FW_RESTARTED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;

/**
 * This class is intended to create all unit's classes and manage their dependencies
 */
public final class CpuComInteraction implements IFwServiceRestartEventReceiver,
        IAppStartListener, IAppStopListener, IAppResumeListener, IAppRestartListener {

    private final CpuComAdapter mCpuComAdapter;
    private AtomicBoolean mAppStarted = new AtomicBoolean(false);

    public CpuComInteraction(CpuComManager cpuComManager,
            HashMap<CpuCommand, LinkedHashSet<ICpuNotificationReceiver>> receivers) {
        CpuCommandHandler cpuCommandHandler = new CpuCommandHandler(receivers);
        mCpuComAdapter = new CpuComAdapter(cpuCommandHandler, cpuComManager);
    }

    public ICpuComSubscription getCpuComSubscription() {
        return mCpuComAdapter;
    }

    public ICpuComSender getCpuComSender() {
        return mCpuComAdapter;
    }

    @Override
    public void onFwServiceRestarted(String serviceName, IBinder binder) {
        MLog.i(TBM_FUNCTION_ID, TBM_CCI_ON_FW_RESTARTED,
                String.format("serviceName: '%s', isAppStarted: '%b'",
                        serviceName, mAppStarted.get()));
        if (mAppStarted.get() && serviceName.equals(CPU_COM_SERVICE)) {
            mCpuComAdapter.registerCallbacks();
        }
    }

    @Override
    public void onAppStart() {
        if (!mAppStarted.get()) {
            MLog.i(TBM_FUNCTION_ID, TBM_CCI_ON_APP_START);
            mCpuComAdapter.registerCallbacks();
            mCpuComAdapter.updateCpuComAvailability(true);
            mAppStarted.set(true);
        }
    }

    @Override
    public void onAppRestart() {
        MLog.i(TBM_FUNCTION_ID, TBM_CCI_ON_APP_RESTART);
        if (!mAppStarted.get()) {
            mCpuComAdapter.registerCallbacks();
            mAppStarted.set(true);
        }
        mCpuComAdapter.updateCpuComAvailability(true);
    }

    @Override
    public void onAppResume() {
        onAppRestart();
    }

    @Override
    public void onAppStop() {
        MLog.i(TBM_FUNCTION_ID, TBM_CCI_ON_APP_STOP);
        mCpuComAdapter.updateCpuComAvailability(false);
    }
}
