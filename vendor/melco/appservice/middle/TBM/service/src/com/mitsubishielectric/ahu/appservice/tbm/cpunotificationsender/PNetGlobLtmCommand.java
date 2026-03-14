/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.PNET_CALL_REQUEST_CMD;
import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.PNetCallRequestConstants.PNET_CALL_REQUEST_SUB_CMD;

import com.mitsubishielectric.ahu.appservice.tbm.GlobLtmDataStorage;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public final class PNetGlobLtmCommand extends CpuCommand {

    private static final byte WIFI_ON = 1;

    public PNetGlobLtmCommand(boolean wifiOn) {
        super(PNET_CALL_REQUEST_CMD, PNET_CALL_REQUEST_SUB_CMD, new byte[] {
                GlobLtmDataStorage.getCallRequest(),
                GlobLtmDataStorage.getEndCall(),
                GlobLtmDataStorage.getPhoneNumber(),
                (byte) (wifiOn ? 1 : 0)
        });
    }

    public PNetGlobLtmCommand() {
        this(GlobLtmDataStorage.getWifiReq() == WIFI_ON);
    }
}
