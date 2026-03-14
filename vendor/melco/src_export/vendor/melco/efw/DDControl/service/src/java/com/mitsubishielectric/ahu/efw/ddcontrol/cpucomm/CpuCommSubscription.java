/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_CCS_ON_FW_RESTARTED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_CCS_REGISTER_ERROR_CALLBACK;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_CCS_UNREGISTER_ERROR_CALLBACK;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;

import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.receiver.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

public class CpuCommSubscription implements IFwServiceRestartEventReceiver {
    private CpuComManager mCpuComManager;
    private final CpuCommandAbstractHandler mCommandHandler;
    private final CpuComServiceErrorListener mCpuComServiceErrorListener;

    public CpuCommSubscription(
            CpuCommandAbstractHandler listener,
            CpuComManager cpuComManager,
            CpuComServiceErrorListener errorListener) {
        mCommandHandler = Objects.requireNonNull(listener, "CpuCommandAbstractHandler is null");

        mCpuComManager = Objects.requireNonNull(cpuComManager, "CpuComManager is null");

        mCpuComServiceErrorListener =
                Objects.requireNonNull(errorListener, "CpuComServiceErrorListener is null");
    }

    public void registerCpuCommandCallbacks() {
        mCpuComManager.subscribeListCB(mCommandHandler.getSubscriptionList(), mCommandHandler);
        for (CpuCommand command : mCommandHandler.getRequestList()) {
            mCpuComManager.sendCmd(command);
        }
    }

    public void unregisterCpuCommandCallbacks() {
        for (CpuCommand cpuCommand : mCommandHandler.getSubscriptionList()) {
            mCpuComManager.unsubscribeCB(cpuCommand, mCommandHandler);
        }
    }

    /**
     * Register {@link com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener}
     * to {@link CpuComManager} which responsible for process errors from CpuCom
     */
    public void registerErrorCallback() {
        MLog.i(DDC_SRV_FUNCTION_ID, DDC_CCS_REGISTER_ERROR_CALLBACK);

        mCpuComManager.subscribeErrorCB(mCpuComServiceErrorListener);
    }

    /**
     * Unregister {@link
     * com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener} to {@link
     * CpuComManager}
     */
    public void unregisterErrorCallback() {
        MLog.i(DDC_SRV_FUNCTION_ID, DDC_CCS_UNREGISTER_ERROR_CALLBACK);

        mCpuComManager.unsubscribeErrorCB(mCpuComServiceErrorListener);
    }

    @Override
    public void onFwServiceRestarted(String serviceName, IBinder binder) {
        if (serviceName.equals(CPU_COM_SERVICE)) {
            MLog.i(DDC_SRV_FUNCTION_ID, DDC_CCS_ON_FW_RESTARTED);

            registerCpuCommandCallbacks();
            registerErrorCallback();
        }
    }
}
