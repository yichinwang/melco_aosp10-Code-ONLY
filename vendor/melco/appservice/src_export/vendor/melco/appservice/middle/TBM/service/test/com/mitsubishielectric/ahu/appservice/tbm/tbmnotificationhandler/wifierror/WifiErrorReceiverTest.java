/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror;

import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Test;

public class WifiErrorReceiverTest {

    private MockWifiErrorProcessor mErrorProcessor = new MockWifiErrorProcessor();
    private ICpuCommandValidator mValidator = new WifiErrorNotificationValidator();
    private WifiErrorReceiver mWifiErrorReceiver =
            new WifiErrorReceiver(mErrorProcessor, mValidator);

    @Test
    public void testWifiErrorNotificationNullCpuCmd() {
        mWifiErrorReceiver.onCpuCommand(null);
        Assert.assertEquals(EWifiErrorReason.INVALID, mErrorProcessor.getCurrentReason());
    }

    @Test
    public void testWifiErrorNotificationInvalidCpuCmd() {
        CpuCommand invalidCmdId = new CpuCommand(0x42, 0x42, new byte[] {0});
        CpuCommand invalidSubCmdId = new CpuCommand(0x40, 0x42, new byte[] {0});
        CpuCommand nullCmdData = new CpuCommand(0x40, 0x92, null);
        CpuCommand invalidCmdDataLength = new CpuCommand(0x40, 0x92, new byte[2]);

        mWifiErrorReceiver.onCpuCommand(invalidCmdId);
        Assert.assertEquals(EWifiErrorReason.INVALID, mErrorProcessor.getCurrentReason());

        mWifiErrorReceiver.onCpuCommand(invalidSubCmdId);
        Assert.assertEquals(EWifiErrorReason.INVALID, mErrorProcessor.getCurrentReason());

        mWifiErrorReceiver.onCpuCommand(nullCmdData);
        Assert.assertEquals(EWifiErrorReason.INVALID, mErrorProcessor.getCurrentReason());

        mWifiErrorReceiver.onCpuCommand(invalidCmdDataLength);
        Assert.assertEquals(EWifiErrorReason.INVALID, mErrorProcessor.getCurrentReason());
    }

    @Test
    public void testWifiErrorNotificationValidCpuCmd() {
        CpuCommand wifiErrorTimeout = new CpuCommand(0x40, 0x92, new byte[] {0});
        CpuCommand wifiErrorNonExceptedFrame = new CpuCommand(0x40, 0x92, new byte[] {1});
        CpuCommand wifiErrorUnknown = new CpuCommand(0x40, 0x92, new byte[] {2});

        mWifiErrorReceiver.onCpuCommand(wifiErrorTimeout);
        Assert.assertEquals(EWifiErrorReason.TIMEOUT, mErrorProcessor.getCurrentReason());

        mWifiErrorReceiver.onCpuCommand(wifiErrorNonExceptedFrame);
        Assert.assertEquals(EWifiErrorReason.NON_EXPECTED_FRAME,
                mErrorProcessor.getCurrentReason());

        mWifiErrorReceiver.onCpuCommand(wifiErrorUnknown);
        Assert.assertEquals(EWifiErrorReason.INVALID, mErrorProcessor.getCurrentReason());
    }

    private class MockWifiErrorProcessor extends WifiErrorProcessor {

        private EWifiErrorReason mErrorReason = EWifiErrorReason.INVALID;

        @Override
        public void onWifiError(EWifiErrorReason reason) {
            super.onWifiError(reason);
            mErrorReason = reason;
        }

        EWifiErrorReason getCurrentReason() {
            return mErrorReason;
        }
    }
}
