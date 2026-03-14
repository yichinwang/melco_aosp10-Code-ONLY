/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

// TODO: Dynamic behavior ID shall be updated after spec change
public class REF_10079_PNetEnableWiFiOnResumeTest extends TbmEnvironment {

    private static final String PNET_USB_CONNECTION_KEY = "PNET_PROXI_USB_CONNECTION_PRESENCE";
    private static final byte[] PNET_WIFI_ON_REQUEST = new byte[] { 0, 0, 0, 1 };
    private CpuCommand mSetWifiStateRequest;

    @Override
    public void setExternalInteractions() throws Exception {
        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.PNET, EVehicleModel.R1L_HDCC23);

        Mockito.doAnswer(invocation -> {
            mSetWifiStateRequest = invocation.getArgument(0);
            return null;
        }).when(mCpuComService).sendCmd(any(CpuCommand.class));

        Mockito.doAnswer(invocation -> {
            VCByte vcByte = invocation.getArgument(1);
            vcByte.value = 1;
            return 0;
        }).when(mVehicleConfigServiceReader)
                .getByte(eq(PNET_USB_CONNECTION_KEY), any(VCByte.class));
    }

    @Test
    public void testPNetShouldAutoEnableWiFiOnResuming() throws RemoteException {
        waitNotifyStartComplete();
        Assert.assertTrue(getTbmService().setWiFiOnOff(true));
        Assert.assertNotNull(mSetWifiStateRequest);
        Mockito.verify(mCpuComService).sendCmd(mSetWifiStateRequest);
        Assert.assertEquals(0x40, mSetWifiStateRequest.cmd);
        Assert.assertEquals(0x0D, mSetWifiStateRequest.subCmd);
        Assert.assertArrayEquals(PNET_WIFI_ON_REQUEST, mSetWifiStateRequest.data);

        CpuCommand firstRequestCache = mSetWifiStateRequest;
        mVpsAdapter.onAppStop();
        mVpsAdapter.onAppRestart();
        Assert.assertNotSame(firstRequestCache, mSetWifiStateRequest);
        Mockito.verify(mCpuComService, Mockito.times(2)).sendCmd(mSetWifiStateRequest);
    }
}
