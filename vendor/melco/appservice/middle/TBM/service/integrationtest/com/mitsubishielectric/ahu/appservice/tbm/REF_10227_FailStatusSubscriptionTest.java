/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.appservice.tbm.listeners.FailStatusListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

public class REF_10227_FailStatusSubscriptionTest extends TbmEnvironment {

    private static final byte FAIL_STS_PRESENT = 1;

    private ICpuComServiceListener mTbmNotificationHandler;

    @Override
    public void setExternalInteractions() throws Exception {
        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);

        Mockito.doAnswer(invocation -> {
            mTbmNotificationHandler = invocation.getArgument(1);
            return null;
        }).when(mCpuComService).subscribeListCB(anyList(), any(ICpuComServiceListener.class));
    }

    @Test
    public void testFailStatusSubscription() throws RemoteException {
        waitNotifyStartComplete();
        FailStatusListener listener = new FailStatusListener();
        Assert.assertTrue(getTbmService().registerErrorChange(listener));
        Assert.assertEquals(EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT, listener.getBubFailSts());
        Assert.assertEquals(EFailStatus.DEFAULT, listener.getGpsFailSts());
        Assert.assertEquals(EFailStatus.DEFAULT, listener.getSystemFailSts());
        Assert.assertEquals(EFailStatus.DEFAULT, listener.getSosFailSts());
        Assert.assertEquals(EFailStatus.DEFAULT, listener.getWiFiFailSts());

        // AtlMid verification
        byte[] payload = new byte[17];
        payload[1] = FAIL_STS_PRESENT;
        payload[4] = FAIL_STS_PRESENT;
        payload[13] = FAIL_STS_PRESENT;
        payload[14] = FAIL_STS_PRESENT;
        payload[15] = FAIL_STS_PRESENT;
        CpuCommand command = new CpuCommand(0x40, 0x81, payload);
        mTbmNotificationHandler.onReceiveCmd(command);
        verifyListenerNotification(listener);

        // AtlHigh verification
        restartTbmService(() -> setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL));
        waitNotifyStartComplete();
        listener.clear();
        Assert.assertTrue(getTbmService().registerErrorChange(listener));
        payload = new byte[33];
        payload[0] = FAIL_STS_PRESENT;
        payload[4] = FAIL_STS_PRESENT;
        payload[28] = FAIL_STS_PRESENT;
        payload[29] = FAIL_STS_PRESENT;
        payload[31] = FAIL_STS_PRESENT;
        command = new CpuCommand(0x40, 0x82, payload);
        mTbmNotificationHandler.onReceiveCmd(command);
        verifyListenerNotification(listener);

        // PNet verification
        restartTbmService(() -> setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22));
        waitNotifyStartComplete();
        listener.clear();
        Assert.assertTrue(getTbmService().registerErrorChange(listener));
        payload = new byte[10];
        payload[0] = FAIL_STS_PRESENT;
        payload[2] = FAIL_STS_PRESENT;
        payload[5] = FAIL_STS_PRESENT;
        payload[7] = FAIL_STS_PRESENT;
        payload[8] = FAIL_STS_PRESENT;
        command = new CpuCommand(0x40, 0x94, payload);
        mTbmNotificationHandler.onReceiveCmd(command);
        verifyListenerNotification(listener);
    }

    private void verifyListenerNotification(FailStatusListener listener) {
        Assert.assertEquals(
                EBUBFailStatus.BUB_FAIL_STATUS_MAINTENANCE_FAIL, listener.getBubFailSts());
        Assert.assertEquals(EFailStatus.FAIL_STATUS_PRESENT, listener.getGpsFailSts());
        Assert.assertEquals(EFailStatus.FAIL_STATUS_PRESENT, listener.getSystemFailSts());
        Assert.assertEquals(EFailStatus.FAIL_STATUS_PRESENT, listener.getSosFailSts());
        Assert.assertEquals(EFailStatus.FAIL_STATUS_PRESENT, listener.getWiFiFailSts());
    }
}
