/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;

import org.junit.Test;
import org.mockito.ArgumentMatcher;

import java.util.Arrays;

public class REF_10241_SetWifiSSIDTest extends TbmEnvironment {

    private static final String VALID_SSID = "Valid SSID _ _ _ _ _ _ _ _ _ _ _"; // 32 chars
    private static final String INVALID_SSID = "Invalid SSID _ _ _ _ _ _ _ _ _ _ "; // 33 chars

    @Override
    public void setExternalInteractions() throws RemoteException {
        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);
        enablePNetWifi();
        setUpNotificationHandler();
    }

    @Test
    public void testSetWifiSSID() throws Exception {
        byte[] dataAtlMiPNet = new byte[VALID_SSID.length() + 1];
        System.arraycopy(VALID_SSID.getBytes(), 0, dataAtlMiPNet, 1, VALID_SSID.length());
        CpuCommand cmdAtlMiPNet = new CpuCommand(0x40, 0x0B, new byte[VALID_SSID.length() + 1]);
        CpuCommand notifAtlMiPNet = new CpuCommand(0x40, 0x84, dataAtlMiPNet);

        byte[] dataAtlHi = new byte[54];
        System.arraycopy(VALID_SSID.getBytes(), 0, dataAtlHi, 0, VALID_SSID.length());
        CpuCommand cmdAtlHi = new CpuCommand(0x40, 0x0C, dataAtlHi);
        CpuCommand notifAtlHi = new CpuCommand(0x40, 0x91, dataAtlHi);

        waitNotifyStartComplete();
        testSetWifiSSIDSuccess(cmdAtlMiPNet, notifAtlMiPNet);
        testSetWifiSSIDFail();

        restartTbmService(() -> setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22));
        waitNotifyStartComplete();
        testSetWifiSSIDSuccess(cmdAtlMiPNet, notifAtlMiPNet);
        testSetWifiSSIDFail();

        restartTbmService(() -> setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL));
        waitNotifyStartComplete();
        testSetWifiSSIDSuccess(cmdAtlHi, notifAtlHi);
        testSetWifiSSIDFail();
    }

    private void testSetWifiSSIDSuccess(CpuCommand setSSIDCmd, CpuCommand notifCmd)
            throws Exception {

        clearInvocations(mCpuComService);
        doAnswer(invocation -> {
            mTbmNotificationHandler.onReceiveCmd(notifCmd);
            return null;
        }).when(mCpuComService).sendCmd(eq(setSSIDCmd));

        ITbmService tbmService = getTbmService();
        assertTrue(tbmService.setWifiSSID(VALID_SSID));

        verify(mCpuComService).sendCmd(eq(setSSIDCmd));
        assertEquals(VALID_SSID, tbmService.getWifiSSID());
    }

    private void testSetWifiSSIDFail() throws RemoteException {
        ITbmService tbmService = getTbmService();
        assertFalse(tbmService.setWifiSSID(INVALID_SSID));
        assertNotEquals(INVALID_SSID, tbmService.getWifiSSID());
    }
}
