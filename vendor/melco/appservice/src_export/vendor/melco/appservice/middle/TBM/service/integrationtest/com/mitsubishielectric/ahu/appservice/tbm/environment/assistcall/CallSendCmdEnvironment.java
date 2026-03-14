/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.environment.assistcall;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.SystemStateProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;

import org.mockito.stubbing.Answer;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

public abstract class CallSendCmdEnvironment extends TbmEnvironment {

    private static final String PNET_TBM_PRESENCE_KEY_DEFAULT =
                "PNET_PROXI_TBM_SECOND_GENERATION";
    protected static final String TBM_PRESENT_KEY = "PROXI_CAN_NODE_35";
    protected static final String ACALL_BUTTON_CONFIG_KEY = "PROXI_ASSIST_CALL_BUTTON_CONFIG";
    protected static final String PNET_ACALL_BUTTON_CONFIG_KEY =
                "PNET_PROXI_ASSIST_CALL_BUTTON_CONFIG";

    protected final Answer<Void> mDefaultVcByteAnswer = invocation -> {
        VCByte vcByte = invocation.getArgument(1);
        vcByte.value = (byte) 1;
        return null;
    };
    protected CpuCommand mCallRequest;
    protected ISystemStateListener mSystemStateListener;

    @Override
    public void setExternalInteractions() throws RemoteException {
        notifyAppStartWithDelay(100);
        setVehicle(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);

        doAnswer(invocation -> {
            mCallRequest = invocation.getArgument(0);
            return null;
        }).when(mCpuComService).sendCmd(any(CpuCommand.class));

        try {
            doAnswer(invocation -> {
                ISystemStateListener listener = invocation.getArgument(0);
                if (listener instanceof SystemStateProcessor) {
                    mSystemStateListener = (SystemStateProcessor) listener;
                    mSystemStateListener.onSystemStateChange(ESystemState.FULL);
                }
                return null;
            }).when(mIsmService).subscribeSystemState(any(ISystemStateListener.class));
        } catch (RemoteException e) {
            e.printStackTrace();
            fail();
        }

        doAnswer(mDefaultVcByteAnswer).when(mVehicleConfigServiceReader).getByte(
                eq(PNET_TBM_PRESENCE_KEY_DEFAULT),
                any(VCByte.class));
        doAnswer(mDefaultVcByteAnswer).when(mVehicleConfigServiceReader).getByte(
                eq(TBM_PRESENT_KEY),
                any(VCByte.class));
        doAnswer(mDefaultVcByteAnswer).when(mVehicleConfigServiceReader).getByte(
                eq(ACALL_BUTTON_CONFIG_KEY),
                any(VCByte.class));
    }
}
