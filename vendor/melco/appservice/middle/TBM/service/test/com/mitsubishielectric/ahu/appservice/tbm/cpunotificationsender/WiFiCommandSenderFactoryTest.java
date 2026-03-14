/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static junit.framework.TestCase.assertTrue;
import static org.junit.Assert.assertNull;

@RunWith(MockitoJUnitRunner.class)
public final class WiFiCommandSenderFactoryTest {
    private IWiFiCommandSender mSender;

    @Mock
    ICpuComSender mCpuComSenderMock;

    @Mock
    IIpcManagerAdapter mIpcManagerAdapterMock;

    @Test
    public void testAtlMi() {
        mSender = WiFiCommandSenderFactory.createWifiCommandSender(mCpuComSenderMock,
                mIpcManagerAdapterMock, EArchitectureType.ATL_MI);
        assertTrue(mSender instanceof AtlMiWiFiCommandSender);
    }

    @Test
    public void testAtlHi() {
        mSender = WiFiCommandSenderFactory.createWifiCommandSender(mCpuComSenderMock,
                mIpcManagerAdapterMock, EArchitectureType.ATL_HI);
        assertTrue(mSender instanceof AtlHiWiFiCommandSender);
    }

    @Test
    public void testPNet() {
        mSender = WiFiCommandSenderFactory.createWifiCommandSender(mCpuComSenderMock,
                mIpcManagerAdapterMock, EArchitectureType.PNET);
        assertTrue(mSender instanceof PNetWiFiCommandSender);
    }

    @Test
    public void testNull() {
        mSender = WiFiCommandSenderFactory.createWifiCommandSender(mCpuComSenderMock,
                mIpcManagerAdapterMock, EArchitectureType.UNKNOWN);
        assertNull(mSender);
    }
}
