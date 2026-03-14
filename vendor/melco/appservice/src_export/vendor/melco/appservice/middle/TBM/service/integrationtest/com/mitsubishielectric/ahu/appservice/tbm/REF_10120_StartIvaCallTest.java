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

public class REF_10120_StartIvaCallTest extends TbmEnvironment {

    private static final byte[] ATL_MI_START_IVA_DATA = new byte[] { 6, 2, 0 };
    private static final byte[] PNET_START_IVA_DATA = new byte[] { 4, 0, 0, 0 };

    private CpuCommand mCallRequest;

    @Override
    public void setExternalInteractions() throws Exception {
        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);

        Mockito.doAnswer(invocation -> {
            mCallRequest = invocation.getArgument(0);
            return null;
        }).when(mCpuComService).sendCmd(any(CpuCommand.class));
    }

    @Test
    public void testStartIvaCall() throws RemoteException {
        // Verification for AtlMid
        waitNotifyStartComplete();
        Assert.assertTrue(getTbmService().startIVACall());
        Assert.assertNotNull(mCallRequest);
        Assert.assertEquals(0x40, mCallRequest.cmd);
        Assert.assertEquals(0x02, mCallRequest.subCmd);
        Assert.assertArrayEquals(ATL_MI_START_IVA_DATA, mCallRequest.data);

        // Verification for AtlHigh
        restartTbmService(() -> setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL));
        waitNotifyStartComplete();
        Assert.assertTrue(getTbmService().startIVACall());
        Mockito.verify(mTelematicRequestInterface).setStatus(CALL_ACTION, 0x2);
        Mockito.verify(mTelematicRequestInterface).setStatus(CALL_REQUEST, 0x6);

        // Verification for PNet
        restartTbmService(() -> setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22));
        waitNotifyStartComplete();
        Assert.assertTrue(getTbmService().startIVACall());
        Assert.assertNotNull(mCallRequest);
        Assert.assertEquals(0x40, mCallRequest.cmd);
        Assert.assertEquals(0x0D, mCallRequest.subCmd);
        Assert.assertArrayEquals(PNET_START_IVA_DATA, mCallRequest.data);
    }
}
