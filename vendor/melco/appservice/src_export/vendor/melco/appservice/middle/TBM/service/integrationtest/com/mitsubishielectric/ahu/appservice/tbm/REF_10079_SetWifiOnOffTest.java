/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.WIFI;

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

public class REF_10079_SetWifiOnOffTest extends TbmEnvironment {

    private static final String PNET_USB_CONNECTION_KEY = "PNET_PROXI_USB_CONNECTION_PRESENCE";
    private static final byte[] ATL_MI_WIFI_ON_REQUEST = new byte[] { 0, 0, 1 };
    private static final byte[] ATL_MI_WIFI_OFF_REQUEST = new byte[] { 0, 0, 0 };
    private static final byte[] PNET_WIFI_ON_REQUEST = new byte[] { 0, 0, 0, 1 };
    private static final byte[] PNET_WIFI_OFF_REQUEST = new byte[] { 0, 0, 0, 0 };
    private CpuCommand mSetWifiStateRequest;

    @Override
    public void setExternalInteractions() throws Exception {
        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);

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
    public void testWifiOnOffRequest() throws RemoteException {
        // Verification for AtlMid
        waitNotifyStartComplete();
        Assert.assertTrue(getTbmService().setWiFiOnOff(true));
        Assert.assertNotNull(mSetWifiStateRequest);
        Assert.assertEquals(0x40, mSetWifiStateRequest.cmd);
        Assert.assertEquals(0x02, mSetWifiStateRequest.subCmd);
        Assert.assertArrayEquals(ATL_MI_WIFI_ON_REQUEST, mSetWifiStateRequest.data);
        Assert.assertTrue(getTbmService().setWiFiOnOff(false));
        Assert.assertEquals(0x40, mSetWifiStateRequest.cmd);
        Assert.assertEquals(0x02, mSetWifiStateRequest.subCmd);
        Assert.assertArrayEquals(ATL_MI_WIFI_OFF_REQUEST, mSetWifiStateRequest.data);

        // Verification for AtlHigh
        restartTbmService(() -> setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL));
        waitNotifyStartComplete();
        Assert.assertTrue(getTbmService().setWiFiOnOff(true));
        Mockito.verify(mTelematicRequestInterface).setStatus(WIFI, 0x1);
        Assert.assertTrue(getTbmService().setWiFiOnOff(false));
        Mockito.verify(mTelematicRequestInterface).setStatus(WIFI, 0x0);

        // Verification for PNet
        restartTbmService(() -> setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22));
        waitNotifyStartComplete();
        Assert.assertTrue(getTbmService().setWiFiOnOff(true));
        Assert.assertNotNull(mSetWifiStateRequest);
        Assert.assertEquals(0x40, mSetWifiStateRequest.cmd);
        Assert.assertEquals(0x0D, mSetWifiStateRequest.subCmd);
        Assert.assertArrayEquals(PNET_WIFI_ON_REQUEST, mSetWifiStateRequest.data);
        Assert.assertTrue(getTbmService().setWiFiOnOff(false));
        Assert.assertEquals(0x40, mSetWifiStateRequest.cmd);
        Assert.assertEquals(0x0D, mSetWifiStateRequest.subCmd);
        Assert.assertArrayEquals(PNET_WIFI_OFF_REQUEST, mSetWifiStateRequest.data);
    }
}
