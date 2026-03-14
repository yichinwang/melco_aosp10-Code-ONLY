/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.FUSP_APP_STOP;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.FUSP_NEW_FU_STATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IFotaUpdateStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class FotaUpdateStateProcessor
        implements IFotaUpdateStateProcessor,
                IVcpuActivationTypeListener,
                IVehiclePowerServiceStateListener {
    private final List<IFotaUpdateStateProcessorListener> mListeners = new ArrayList<>();
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;
    private EFotaUpdateState mState = EFotaUpdateState.UNKNOWN;
    private EVcpuActivationType mVcpuType;

    public FotaUpdateStateProcessor(
            ICpuComSender cpuComSender, ICpuCommandFactory cpuCommandFactory) {
        mCpuComSender = cpuComSender;
        mCpuCommandFactory = cpuCommandFactory;
    }

    public void addListener(IFotaUpdateStateProcessorListener listener) {
        mListeners.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "FotaUpdateStateProcessor(): "
                                + "IFotaUpdateStateProcessorListener is NULL."));
    }

    @Override
    public synchronized void onFotaUpdateStateNotification(EFotaUpdateState state) {
        if (mVcpuType != EVcpuActivationType.PBL && state != mState) {
            mState = state;
            MLog.i(ISM_FUNCTION_ID, FUSP_NEW_FU_STATE, state.toString());

            for (IFotaUpdateStateProcessorListener listener : mListeners) {
                listener.onFotaUpdateStateChanged(state);
            }
            mCpuComSender.sendCommand(mCpuCommandFactory.createFotaUpdateStateCommand(state));
        }
    }

    @Override
    public synchronized void onVcpuActivationTypeChanged(EVcpuActivationType vcpuActivationType) {
        if (vcpuActivationType == EVcpuActivationType.PBL) {
            onFotaUpdateStateNotification(EFotaUpdateState.NOT_AVAILABLE);
            mVcpuType = vcpuActivationType;
        }
    }

    @Override
    public void onAppStart() {}

    @Override
    public void onAppRestart() {}

    /** This method allows to set up transition parameter FOTA Update status as NOT_AVAILABLE */
    @Override
    public synchronized void onAppStop() {
        final EFotaUpdateState fotaUpdateState = EFotaUpdateState.NOT_AVAILABLE;
        MLog.i(ISM_FUNCTION_ID, FUSP_APP_STOP, fotaUpdateState.toString());
        onFotaUpdateStateNotification(fotaUpdateState);
    }

    @Override
    public void onAppResume() {}
}
