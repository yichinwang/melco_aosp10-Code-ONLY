/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.CALL_ACTION;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.CALL_REQUEST;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.ECallEnvironment;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

public class REF_10229_InitiateEmergencyCallTest extends ECallEnvironment {
    private static final byte[] ATL_MI_MAKE_ECALL_DATA = new byte[] {1, 1, 0};
    private static final byte[] PNET_MAKE_ECALL_DATA = new byte[] {1, 0, 0, 0};
    private CpuCommand mCallRequest;

    @Override
    public void setExternalInteractions() throws Exception {
        super.setExternalInteractions();

        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);

        Mockito.doAnswer(
                        invocation -> {
                            mCallRequest = invocation.getArgument(0);
                            return null;
                        })
                .when(mCpuComService)
                .sendCmd(Mockito.any(CpuCommand.class));
    }

    @Test
    public void testInitiateECall() throws RemoteException {
        // Verification for AtlMi
        waitNotifyStartComplete();
        Assert.assertTrue(getTbmService().makeECall());
        Assert.assertNotNull(mCallRequest);
        Assert.assertEquals(0x40, mCallRequest.cmd);
        Assert.assertEquals(0x02, mCallRequest.subCmd);
        Assert.assertArrayEquals(ATL_MI_MAKE_ECALL_DATA, mCallRequest.data);

        // Verification for AtlHi
        restartTbmService(() -> setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL));
        waitNotifyStartComplete();
        Assert.assertTrue(getTbmService().makeECall());
        Mockito.verify(mTelematicRequestInterface).setStatus(CALL_ACTION, 1);
        Mockito.verify(mTelematicRequestInterface).setStatus(CALL_REQUEST, 1);

        // Verification for PNet
        restartTbmService(() -> setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22));
        waitNotifyStartComplete();
        Assert.assertTrue(getTbmService().makeECall());
        Assert.assertNotNull(mCallRequest);
        Assert.assertEquals(0x40, mCallRequest.cmd);
        Assert.assertEquals(0x0D, mCallRequest.subCmd);
        Assert.assertArrayEquals(PNET_MAKE_ECALL_DATA, mCallRequest.data);
    }
}
