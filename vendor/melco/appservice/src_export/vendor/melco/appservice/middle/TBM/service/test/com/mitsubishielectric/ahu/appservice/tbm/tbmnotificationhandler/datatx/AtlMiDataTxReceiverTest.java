/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;

public class AtlMiDataTxReceiverTest {

    private AtlMiDataTxReceiver mAtlMiDataTxReceiver = new AtlMiDataTxReceiver();

    @Test (expected = IllegalStateException.class)
    public void onCpuCommand() {
        final CpuCommand cpuCommand = new CpuCommand(1, 2, new byte[]{});
        mAtlMiDataTxReceiver.onCpuCommand(cpuCommand);
    }
}
