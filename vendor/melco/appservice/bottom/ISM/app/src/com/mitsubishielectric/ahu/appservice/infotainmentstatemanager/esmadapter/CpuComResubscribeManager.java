/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.esmadapter;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CCRM_FW_SERVICE_RESTARTED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;

import android.os.IBinder;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuCommSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.restart.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IInteractionStatusSubscriber;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class is responsible for restore subscription to CpuCom Service in case when it crashed
 * before.
 */
public final class CpuComResubscribeManager implements IFwServiceRestartEventReceiver {

    private final CpuCommSubscription mCpuCommSubscription;
    private final IInteractionStatusSubscriber mInteractionStatusSubscriber;

    public CpuComResubscribeManager(
            CpuCommSubscription cpuCommSubscription,
            IInteractionStatusSubscriber interactionStatusSubscriber) {
        mCpuCommSubscription =
                Objects.requireNonNull(
                        cpuCommSubscription,
                        "ISM.CpuComResubscribeManager: CpuCommSubscription should be not null");
        mInteractionStatusSubscriber =
                Objects.requireNonNull(
                        interactionStatusSubscriber,
                        "ISM.CpuComResubscribeManager: IInteractionStatusSubscriber should be not null");
    }

    @Override
    public void onFwServiceRestarted(String serviceName, IBinder binder) {
        if (serviceName.equals(CPU_COM_SERVICE)) {
            MLog.i(ISM_FUNCTION_ID, CCRM_FW_SERVICE_RESTARTED);

            mCpuCommSubscription.registerListeners();
            mCpuCommSubscription.registerErrorListener();

            mInteractionStatusSubscriber.subscribeInteractionStatusNotification();

            mCpuCommSubscription.registerCommands();
        }
    }
}
