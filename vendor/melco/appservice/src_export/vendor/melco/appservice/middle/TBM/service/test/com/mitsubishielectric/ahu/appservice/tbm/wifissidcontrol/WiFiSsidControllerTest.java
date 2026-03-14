/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@RunWith(MockitoJUnitRunner.class)
public class WiFiSsidControllerTest {

    private final String mTargetSSID = "Some_Fancy_SSID";
    private final String mAnotherSSID = "Some_Another_SSID";
    private final String mWrongLengthSSID = "0123456789!@#$%^&*()01234567890123";
    private final CpuCommand mTargetSSIDCommand = WiFiSsidSettingRequest.getWiFiSSIDSetCommand(
            mTargetSSID, EArchitectureType.ATL_MI);

    private WiFiSsidController mController;

    @Mock
    private ICpuComSender mCpuComSenderMock;

    @Before
    public void setUp() throws Exception {
        mController = new WiFiSsidController(mCpuComSenderMock, EArchitectureType.ATL_MI);
    }

    @Test
    public void setWifiSsidWithWrongLenght() throws InterruptedException {
        final boolean result = mController.setWifiSSID(mWrongLengthSSID);
        verify(mCpuComSenderMock, times(0)).sendCommand(
                WiFiSsidSettingRequest.getWiFiSSIDSetCommand(
                        mWrongLengthSSID, EArchitectureType.ATL_MI));
        Assert.assertFalse(result);
    }

    @Test
    public void setWifiSsidWithCorrectLength() throws  InterruptedException {
        TbmThread tbmThread = new TbmThread();
        VcpuThread vcpuThread = new VcpuThread();
        tbmThread.start();
        vcpuThread.start();
        tbmThread.join();
        vcpuThread.join();
        verify(mCpuComSenderMock, times(1)).sendCommand(mTargetSSIDCommand);
        Assert.assertTrue(mController.setWifiSSID(mTargetSSID));
    }

    @Test
    public void setEmptyWifiSsid() throws InterruptedException {
        final String emptySsid = "";
        final boolean result = mController.setWifiSSID(emptySsid);
        verify(mCpuComSenderMock, times(0)).sendCommand(
                WiFiSsidSettingRequest.getWiFiSSIDSetCommand(
                        emptySsid, EArchitectureType.ATL_MI));
        Assert.assertFalse(result);
    }

    @Test
    public void getWifiSSID() throws InterruptedException {
        TbmThread tbmThread = new TbmThread();
        VcpuThread vcpuThread = new VcpuThread();
        tbmThread.start();
        vcpuThread.start();
        tbmThread.join();
        vcpuThread.join();
        assert (mController.getWifiSSID().equals(mTargetSSID));
    }

    @Test
    public void getWifiSsidWithRequest() {
        String ssid = mController.getWifiSSID();
        Assert.assertEquals("", ssid);

        new SsidNotifier(1000).start();
        Assert.assertEquals(mTargetSSID, mController.getWifiSSID());
    }

    @Test
    public void setWifiSSIDTrue() throws InterruptedException {
        TbmThread tbmThread = new TbmThread();
        VcpuThread vcpuThread = new VcpuThread();
        tbmThread.start();
        vcpuThread.start();
        tbmThread.join();
        vcpuThread.join();
        verify(mCpuComSenderMock, times(1)).sendCommand(mTargetSSIDCommand);
    }

    @Test
    public void setWifiSSIDTimeout() throws InterruptedException {
        VcpuThread vcpuThread = new VcpuThread();
        vcpuThread.setTimeout_millis(6000);
        vcpuThread.start();
        boolean set_result = mController.setWifiSSID(mTargetSSID);
        assert (!set_result);
        vcpuThread.join();
    }

    @Test
    public void setWifiSSIDFalse() throws InterruptedException {
        VcpuThread vcpuThread = new VcpuThread();
        vcpuThread.setSetAnotherSsid(true);
        vcpuThread.start();
        boolean set_result = mController.setWifiSSID(mTargetSSID);
        assert (!set_result);
        vcpuThread.join();
    }

    @Test
    public void setWifiSSIDLock() throws InterruptedException {
        final int SENDER_TIMEOUT_MS = 50;
        doAnswer(invocation -> {
            Thread.sleep(SENDER_TIMEOUT_MS);
            return null;
        }).when(mCpuComSenderMock).sendCommand(any(CpuCommand.class));

        TbmThread tbmThread = new TbmThread();
        tbmThread.start();

        LockThread lockThread = new LockThread();
        lockThread.start();

        tbmThread.join();
        lockThread.join();

        //As we can't guarantee which thread will start first, we can't check correct argument
        //Therefore we check that only one thread will send command and other thread - won't.
        verify(mCpuComSenderMock, times(1)).sendCommand(any(CpuCommand.class));
        verifyNoMoreInteractions(mCpuComSenderMock);
    }

    private class VcpuThread extends Thread {
        private long timeout_millis = -1;
        private boolean setAnotherSsid = false;

        @Override
        public void run() {
            if (timeout_millis > 0) {
                try {
                    Thread.sleep(timeout_millis);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            if (!setAnotherSsid) {
                mController.onSsidChanged(mTargetSSID);
            } else {
                mController.onSsidChanged(mAnotherSSID);
            }
        }

        public void setTimeout_millis(long timeout_millis) {
            this.timeout_millis = timeout_millis;
        }

        public void setSetAnotherSsid(boolean setAnotherSsid) {
            this.setAnotherSsid = setAnotherSsid;
        }
    }

    private class TbmThread extends Thread {
        @Override
        public void run() {
            mController.setWifiSSID(mTargetSSID);
        }
    }

    private class LockThread extends Thread {
        @Override
        public void run() {
            mController.setWifiSSID(mAnotherSSID);
        }
    }

    private class SsidNotifier extends Thread {

        private final long mSleepTime;

        SsidNotifier(long sleepTime) {
            mSleepTime = sleepTime;
        }

        @Override
        public void run() {
            try {
                Thread.sleep(mSleepTime);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            mController.onSsidChanged(mTargetSSID);
        }
    }
}
