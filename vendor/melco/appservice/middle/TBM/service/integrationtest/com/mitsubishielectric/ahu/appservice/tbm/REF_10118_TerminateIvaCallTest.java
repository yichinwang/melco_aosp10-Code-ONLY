/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.CALL_ACTION;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.CALL_REQUEST;

import static org.mockito.ArgumentMatchers.any;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;

public class REF_10118_TerminateIvaCallTest extends TbmEnvironment {

    private static final byte CALL_STS_LOADING = 9;
    private static final byte IVA_ACTIVE = 1;

    private static final byte[] ATL_MI_TERMINATE_IVA_DATA = new byte[] { 6, 4, 0 };
    private static final byte[] PNET_TERMINATE_IVA_DATA = new byte[] { 0, 1, 0, 0 };

    private CpuCommand mCallRequest;

    @Override
    public void setExternalInteractions() throws Exception {
        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);

        Mockito.doAnswer(invocation -> {
            mCallRequest = invocation.getArgument(0);
            return null;
        }).when(mCpuComService).sendCmd(any(CpuCommand.class));

        // Notify active IVA for AtlMid
        byte[] cmdPayload = new byte[17];
        cmdPayload[2] = CALL_STS_LOADING;
        cmdPayload[5] = IVA_ACTIVE;
        CpuCommand command = new CpuCommand(0x40, 0x81, cmdPayload);
        setInterCpuNotification(Collections.singletonList(command));
    }

    @Test
    public void testTerminateIvaCall() throws RemoteException {
        // Verification for AtlMid
        waitNotifyStartComplete();
        Assert.assertTrue(getTbmService().terminateIVACall());
        Assert.assertNotNull(mCallRequest);
        Assert.assertEquals(0x40, mCallRequest.cmd);
        Assert.assertEquals(0x02, mCallRequest.subCmd);
        Assert.assertArrayEquals(ATL_MI_TERMINATE_IVA_DATA, mCallRequest.data);

        // Verification for AtlHigh
        restartTbmService(this::setAtlHighEnvironment);
        waitNotifyStartComplete();
        Assert.assertTrue(getTbmService().terminateIVACall());
        Mockito.verify(mTelematicRequestInterface).setStatus(CALL_ACTION, 0x4);
        Mockito.verify(mTelematicRequestInterface).setStatus(CALL_REQUEST, 0x6);

        // Verification for PNet
        restartTbmService(this::setPNetEnvironment);
        waitNotifyStartComplete();
        Assert.assertTrue(getTbmService().terminateIVACall());
        Assert.assertNotNull(mCallRequest);
        Assert.assertEquals(0x40, mCallRequest.cmd);
        Assert.assertEquals(0x0D, mCallRequest.subCmd);
        Assert.assertArrayEquals(PNET_TERMINATE_IVA_DATA, mCallRequest.data);
    }

    private void setAtlHighEnvironment() {
        try {
            setVehicleParameters(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL);

            // Notify active IVA for AtlHigh
            byte[] callStsPayload = new byte[33];
            callStsPayload[1] = CALL_STS_LOADING;
            CpuCommand callStsCmd = new CpuCommand(0x40, 0x82, callStsPayload);
            byte[] ivaPayload = new byte[] { IVA_ACTIVE, 0 };
            CpuCommand ivaCmd = new CpuCommand(0x40, 0x89, ivaPayload);
            setInterCpuNotification(Arrays.asList(callStsCmd, ivaCmd));
        } catch (RemoteException e) {
            Assert.fail();
        }
    }

    private void setPNetEnvironment() {
        try {
            setVehicleParameters(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22);

            // Notify active IVA for PNet
            byte[] ivaPayload = new byte[4];
            ivaPayload[0] = CALL_STS_LOADING;
            ivaPayload[1] = IVA_ACTIVE;
            CpuCommand callTypeCmd = new CpuCommand(0x40, 0x94, new byte[10]);
            CpuCommand callStsCmd = new CpuCommand(0x40, 0x95, ivaPayload);
            setInterCpuNotification(Arrays.asList(callTypeCmd, callStsCmd));
        } catch (RemoteException e) {
            Assert.fail();
        }
    }
}
