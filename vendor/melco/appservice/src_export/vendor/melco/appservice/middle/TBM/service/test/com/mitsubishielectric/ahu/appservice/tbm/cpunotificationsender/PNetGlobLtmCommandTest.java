/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.appservice.tbm.GlobLtmDataStorage;

import org.junit.Assert;
import org.junit.Test;

public class PNetGlobLtmCommandTest {

    @Test
    public void testCommandCreation() {
        GlobLtmDataStorage.setWifiReq((byte) 1);
        PNetGlobLtmCommand wifiOnCmd = new PNetGlobLtmCommand(true);
        PNetGlobLtmCommand wifiOffCmd = new PNetGlobLtmCommand(false);
        PNetGlobLtmCommand callRequestCmd = new PNetGlobLtmCommand();
        GlobLtmDataStorage.setWifiReq((byte) 0);

        final int wifiReqIndex = 3;
        Assert.assertEquals(1, wifiOnCmd.data[wifiReqIndex]);
        Assert.assertEquals(0, wifiOffCmd.data[wifiReqIndex]);
        Assert.assertEquals(1, callRequestCmd.data[wifiReqIndex]);
    }
}
