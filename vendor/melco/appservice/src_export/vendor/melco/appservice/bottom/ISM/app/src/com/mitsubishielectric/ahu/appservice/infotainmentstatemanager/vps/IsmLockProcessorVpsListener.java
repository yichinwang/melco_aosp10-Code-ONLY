/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ILPVL_ON_BOOTD_FINISH;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateServiceImpl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus.IBootDaemonStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuCommSubscription;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

public final class IsmLockProcessorVpsListener
        implements IVehiclePowerServiceStateListener, IBootDaemonStatusProcessorListener {
    private InfotainmentStateServiceImpl mIsmImpl;
    private CpuCommSubscription mCpuCommSubscription;

    private AtomicBoolean mLkFinish = new AtomicBoolean(false);

    public IsmLockProcessorVpsListener(CpuCommSubscription cpuCommSubscription) {
        mCpuCommSubscription =
                Objects.requireNonNull(
                        cpuCommSubscription,
                        "ISM. " + "IsmLockProcessorVpsListener. CpuCommSubscription is null");
    }

    public void setIsmImpl(InfotainmentStateServiceImpl ismImpl) {
        mIsmImpl = ismImpl;
    }

    @Override
    public void onAppStart() {
        // do nothing
    }

    @Override
    public void onAppRestart() {
        mCpuCommSubscription.registerListeners();
        mIsmImpl.lockApiCalls(false);
    }

    @Override
    public void onAppStop() {
        mCpuCommSubscription.unregisterCpuCommandCallbacks();
        mIsmImpl.lockApiCalls(true);
    }

    @Override
    public void onAppResume() {
        mCpuCommSubscription.registerListeners();
        if (mLkFinish.get()) {
            mCpuCommSubscription.sendInteractionRequest();
        }
        mCpuCommSubscription.registerCommands();
        mIsmImpl.lockApiCalls(false);
    }

    @Override
    public void bootDaemonFinished(EScreenProgress screenProgress) {
        MLog.i(ISM_FUNCTION_ID, ILPVL_ON_BOOTD_FINISH);
        mLkFinish.set(true);
    }
}
