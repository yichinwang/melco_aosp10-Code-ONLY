/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror;

import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public final class WifiErrorNotificationValidator implements ICpuCommandValidator {

    private static final int TBM_CPU_CMD_ID = 0x40;
    private static final int WIFI_ERROR_SUBCMD_ID = 0x92;
    private static final int EXPECTED_WIFI_ERROR_DATA_LENGTH = 0x1;

    @Override
    public boolean validate(CpuCommand command) {
        boolean result;
        if (command == null || command.data == null) {
            result = false;
        } else {
            result = command.cmd == TBM_CPU_CMD_ID
                    && command.subCmd == WIFI_ERROR_SUBCMD_ID
                    && command.data.length == EXPECTED_WIFI_ERROR_DATA_LENGTH;
        }
        return result;
    }
}
