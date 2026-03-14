/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.appservice.tbm.ServiceInfoDataStorage;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMAMCCF_CREATE_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class is responsible for creation Reset CPU cmd according to {@link ECallRequest}
 * and {@link ECallAction}
 */
public final class AtlMiCallCommandFactory implements ICallCommandFactory {

    /**
     * According to Appendix_A_TBMService_Interface_specification.xlsx [15-May-2019]
     * CPU command for CallRequest is:
     * 0x40, 0x02, data1, data2
     */
    private final int CMD = 0x40;
    private final int SUB_CMD = 0x02;

    /**
     * Create CPU command according to
     * Appendix_A_TBMService_Interface_specification.xlsx [15-May-2019]
     */
    @Override
    public CpuCommand createCallRequestCommand(ECallRequest callRequest, ECallAction callAction) {
        Objects.requireNonNull(callRequest, "TBM.AtlMiCallCommandFactory.createCallRequestCommand: " +
                "ECallRequest shouldn't be null");

        Objects.requireNonNull(callAction, "TBM.AtlMiCallCommandFactory.createCallRequestCommand: " +
                "ECallAction shouldn't be null");

        MLog.i(TBM_FUNCTION_ID, TBMAMCCF_CREATE_COMMAND,
                String.format("Invoke createCallRequestCommand with ECallRequest: %s, " +
                        "ECallAction: %s", callRequest, callAction));

        return new CpuCommand(CMD, SUB_CMD, new byte[] {
                getData1(callRequest), getData2(callAction), ServiceInfoDataStorage.getWifiReq()
        });
    }

    /**
     * For CallRequest command data1 should be generated from ECallRequest
     */
    private byte getData1(ECallRequest callRequest) {
        return callRequest.getByte();
    }

    /**
     * For CallRequest command data2 should be generated from ECallAction
     */
    private byte getData2(ECallAction callAction) {
        return callAction.getByte();
    }
}
