/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.appservice.tbm.listeners.CallStateListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

public class REF_10072_RvcArbitrationTest extends TbmEnvironment {

    private static final byte ACTIVE_AUDIO_REQUEST = 1;
    private static final byte A_CALL_TYPE_ATLANTIS = 3;
    private static final byte LOADING_CALL_STATE = 9;

    private IRearCameraDisplayStateListener mCameraDisplayStateListener;

    @Override
    public void setExternalInteractions() throws Exception {
        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);

        setUpNotificationHandler();

        Mockito.doAnswer(invocation -> {
            mCameraDisplayStateListener = invocation.getArgument(0);
            return null;
        }).when(mIsmService).subscribeRearCameraDisplayState(
                any(IRearCameraDisplayStateListener.class));
    }

    @Test
    public void testRvcArbitrationForAssistCall() throws RemoteException {
        waitNotifyStartComplete();
        CallStateListener callStateListener = new CallStateListener();
        Assert.assertTrue(getTbmService().registerCallChange(callStateListener));
        mCameraDisplayStateListener.onRearCameraDisplayStateChanged(
                ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);

        byte[] cmdPayload = new byte[17];
        cmdPayload[0] = ACTIVE_AUDIO_REQUEST;
        cmdPayload[2] = LOADING_CALL_STATE;
        cmdPayload[3] = A_CALL_TYPE_ATLANTIS;
        CpuCommand command = new CpuCommand(0x40, 0x81, cmdPayload);
        mTbmNotificationHandler.onReceiveCmd(command);
        Assert.assertEquals(ECallType.TYPE_CALL_SNA, callStateListener.getCallType());
        Assert.assertEquals(ECallStatus.STATE_CALL_SNA, callStateListener.getCallStatus());

        mCameraDisplayStateListener.onRearCameraDisplayStateChanged(
                ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        Assert.assertEquals(ECallType.TYPE_CALL_ASSIST, callStateListener.getCallType());
        Assert.assertEquals(ECallStatus.STATE_CALL_LOADING, callStateListener.getCallStatus());
    }
}
