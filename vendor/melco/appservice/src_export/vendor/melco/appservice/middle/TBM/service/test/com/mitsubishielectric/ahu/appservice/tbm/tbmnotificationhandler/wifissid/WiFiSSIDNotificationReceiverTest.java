/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class WiFiSSIDNotificationReceiverTest {

    private static final int ATL_HI_SSID_FRAME_SIZE = 54;
    private final String mTargetSSID = "Some_Fancy_SSID";
    private WiFiSSIDNotificationReceiver mReceiver;

    private WifiSsidNotificationProcessorMock mProcessorMock =
            new WifiSsidNotificationProcessorMock();

    @Before
    public void setUp() throws Exception {
        mReceiver = new WiFiSSIDNotificationReceiver(mProcessorMock, EArchitectureType.ATL_MI);
    }

    @Test
    public void onCpuCommandAtlMiCorrectCommand() {
        mReceiver.onCpuCommand(prepareSSIDCommand(mTargetSSID, EArchitectureType.ATL_MI));
        assertEquals(mTargetSSID, mProcessorMock.getNotifiedSsid());
    }

    @Test
    public void onCpuCommandAtlHiCorrectCommand() {
        mReceiver = new WiFiSSIDNotificationReceiver(mProcessorMock, EArchitectureType.ATL_HI);
        mReceiver.onCpuCommand(prepareSSIDCommand(mTargetSSID, EArchitectureType.ATL_HI));
        assertEquals(mTargetSSID, mProcessorMock.getNotifiedSsid());
    }

    @Test
    public void onCpuCommandInvalidArchitecture() {
        mReceiver = new WiFiSSIDNotificationReceiver(mProcessorMock, EArchitectureType.ATL_LO);
        mReceiver.onCpuCommand(prepareSSIDCommand("Hello", EArchitectureType.ATL_HI));
        assertTrue(mProcessorMock.getNotifiedSsid().isEmpty());
    }

    @Test
    public void onCpuCommandNullData() {
        mReceiver = new WiFiSSIDNotificationReceiver(mProcessorMock, EArchitectureType.ATL_MI);
        mReceiver.onCpuCommand(new CpuCommand());
        assertTrue(mProcessorMock.getNotifiedSsid().isEmpty());

        mReceiver = new WiFiSSIDNotificationReceiver(mProcessorMock, EArchitectureType.ATL_HI);
        mReceiver.onCpuCommand(new CpuCommand());
        assertTrue(mProcessorMock.getNotifiedSsid().isEmpty());

        mReceiver = new WiFiSSIDNotificationReceiver(mProcessorMock, EArchitectureType.ATL_LO);
        mReceiver.onCpuCommand(new CpuCommand());
        assertTrue(mProcessorMock.getNotifiedSsid().isEmpty());
    }

    @Test
    public void onCpuCommandCmdIsNull() {
        mReceiver.onCpuCommand(null);
        assertTrue(mProcessorMock.getNotifiedSsid().isEmpty());
    }

    @Test
    public void onCpuCommandDataArrayIsEmpty() {
        CpuCommand command = new CpuCommand();
        command.data = new byte[0];
        mReceiver.onCpuCommand(command);
        assertTrue(mProcessorMock.getNotifiedSsid().isEmpty());
    }

    private CpuCommand prepareSSIDCommand(String ssid, EArchitectureType architecture) {
        CpuCommand cmd = new CpuCommand();
        if (architecture == EArchitectureType.ATL_MI) {
            int octets = (ssid.length() / 8);
            int framesCount = ssid.length() % 8 == 0 ? octets : octets + 1;
            int dataSize = framesCount * 8 + 1;
            cmd.data = new byte[dataSize];
            cmd.data[0] = (byte) framesCount;
            for (int i = 1; i < dataSize; i++) {
                cmd.data[i] = i < ssid.length() + 1
                        ? (byte) (0xFF & (int) ssid.charAt(i - 1))
                        : 0;
            }
        } else if (architecture == EArchitectureType.ATL_HI) {
            cmd.data = new byte[ATL_HI_SSID_FRAME_SIZE];
            System.arraycopy(ssid.getBytes(), 0, cmd.data, 0, ssid.getBytes().length);
        }
        return cmd;
    }

    private class WifiSsidNotificationProcessorMock implements IWiFiSsidNotificationProcessor {

        private String mNotifiedSsid;

        @Override
        public void onSsidReceive(String ssid) {
            mNotifiedSsid = ssid;
        }

        String getNotifiedSsid() {
            return mNotifiedSsid;
        }
    }
}
