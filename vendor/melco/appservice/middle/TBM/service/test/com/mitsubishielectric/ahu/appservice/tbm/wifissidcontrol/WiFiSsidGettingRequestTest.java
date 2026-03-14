/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class WiFiSsidGettingRequestTest {
    private static final int TBM_CMD_ID = 0x40;
    private static final int TBM_SUBCMD_ID = 0x0A;

    @Test
    public void getWiFiSSIDGetCommand() {
        CpuCommand ssidCommand = WiFiSsidGettingRequest.getWiFiSSIDGetCommand();
        assert (ssidCommand.cmd == TBM_CMD_ID);
        assert (ssidCommand.subCmd == TBM_SUBCMD_ID);
    }

}