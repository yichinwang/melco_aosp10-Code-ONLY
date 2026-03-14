/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EVpsState;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

public class REF_10994_CpuComSubscriptionTest extends TbmEnvironment {

    private List<CpuCommand> mCpuCommands = new ArrayList<>();

    @Override
    public void setExternalInteractions() throws Exception {
        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);

        Mockito.doAnswer(invocation -> {
            mCpuCommands = invocation.getArgument(0);
            return null;
        }).when(mCpuComService).subscribeListCB(
                Mockito.anyList(),
                Mockito.any(ICpuComServiceListener.class));
        Mockito.when(mVehiclePowerService.getNotifiedEvent())
                .thenReturn(EVpsState.APP_START_COLDBOOT);
    }

    @Test
    public void testCpuComCallbackSubscription() {
        waitNotifyStartComplete();
        Assert.assertFalse(mCpuCommands.isEmpty());
        Assert.assertTrue(mCpuCommands.stream().allMatch(c -> c.cmd == 0x40));
        Assert.assertTrue(mCpuCommands.stream().anyMatch(c -> c.subCmd == 0x81));
        Assert.assertTrue(mCpuCommands.stream().anyMatch(c -> c.subCmd == 0x84));
        Assert.assertTrue(mCpuCommands.stream().anyMatch(c -> c.subCmd == 0x86));
        Assert.assertTrue(mCpuCommands.stream().anyMatch(c -> c.subCmd == 0x92));
    }
}
