/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PDS_NEW_SYS_STATE;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IPhoneDisplayStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Process notification on PhoneDisplayState and calls listeners which implement {@link
 * IPhoneDisplayStateProcessorListener} interface. Implements {@link IPhoneDisplayStateProcessor}
 */
public final class PhoneDisplayStateProcessor
        implements IPhoneDisplayStateProcessor, IVcpuActivationTypeListener {
    private final List<IPhoneDisplayStateProcessorListener> mListenersList = new ArrayList<>();
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;
    private EVcpuActivationType mVcpuType;
    private EPhoneDisplayState mDisplayState = EPhoneDisplayState.UNKNOWN;

    /**
     * Constructor
     *
     * @param cpuComSender: reference to CpuCom sender for communicate with VCPU.
     * @param cpuCommandFactory: reference to cpu com command creator
     */
    public PhoneDisplayStateProcessor(
            ICpuComSender cpuComSender, ICpuCommandFactory cpuCommandFactory) {
        mCpuComSender = cpuComSender;
        mCpuCommandFactory = cpuCommandFactory;
    }

    public void addListener(IPhoneDisplayStateProcessorListener listener) {
        mListenersList.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "PhoneDisplayStateProcessor(): "
                                + "IPhoneDisplayStateProcessorListener is NULL."));
    }

    /**
     * onPhoneDisplayStateNotification responsible for notification listeners from listener and VCPU
     * list about new display state.
     *
     * @param displayState: new display state.
     */
    @Override
    public synchronized void onPhoneDisplayStateNotification(EPhoneDisplayState displayState) {
        if (mVcpuType != EVcpuActivationType.PBL && mDisplayState != displayState) {
            mDisplayState = displayState;
            MLog.i(ISM_FUNCTION_ID, PDS_NEW_SYS_STATE, displayState.toString());

            if (mListenersList != null) {
                for (int i = 0; i < mListenersList.size(); i++) {
                    mListenersList.get(i).onPhoneDisplayStateChanged(mDisplayState);
                }
            }

            mCpuComSender.sendCommand(
                    mCpuCommandFactory.createPhoneDisplayStateCommand(mDisplayState));
        }
    }

    @Override
    public synchronized void onVcpuActivationTypeChanged(EVcpuActivationType vcpuActivationType) {
        if (vcpuActivationType == EVcpuActivationType.PBL) {
            onPhoneDisplayStateNotification(EPhoneDisplayState.HIDE);
            mVcpuType = vcpuActivationType;
        }
    }
}
