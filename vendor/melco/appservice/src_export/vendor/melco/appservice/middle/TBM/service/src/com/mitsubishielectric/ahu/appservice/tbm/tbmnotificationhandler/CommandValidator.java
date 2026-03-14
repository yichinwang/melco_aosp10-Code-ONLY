/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.ArrayList;
import java.util.List;


import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMCV_COMMAND_DATA_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMCV_COMMAND_NOT_ALLOWED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMCV_COMMAND_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * Performs validation of TbmNotification CpuCommand for Atl High and Atl Mid
 */
public final class CommandValidator implements ICpuCommandValidator {

    private final List<CmdValidatorConstants.CommandId> mCommands;

    public CommandValidator(List<CmdValidatorConstants.CommandId> commands) {
        mCommands = new ArrayList<>(commands);
    }

    @Override
    public boolean validate(CpuCommand command) {
        boolean validationResult = false;
        if (command != null) {
            CmdValidatorConstants.CommandId cmdProperty = getCommand(command);
            if (cmdProperty != null) {
                validationResult = validateCommandData(command, cmdProperty.dataLength);
            } else {
                MLog.w(TBM_FUNCTION_ID, TBMCV_COMMAND_NOT_ALLOWED, command.cmd, command.subCmd);
            }
        } else {
            MLog.w(TBM_FUNCTION_ID, TBMCV_COMMAND_NULL);
        }
        return validationResult;
    }

    /**
     * Check if CPU command is allowed for Atl Mi or Atl Hi type.
     * If Allowed - return {@link CmdValidatorConstants.CommandId}, else - null
     */
    private CmdValidatorConstants.CommandId getCommand(CpuCommand command) {
        return mCommands.stream()
                .filter(cmd -> cmd.cmdId == command.cmd)
                .filter(cmd -> cmd.subId == command.subCmd)
                .findFirst()
                .orElse(null);
    }

    /**
     * Check if  command data is represented and has correct size
     */
    private boolean validateCommandData(CpuCommand command, int subCmdSize) {
        boolean result = false;
        if (command.data != null) {
            if (subCmdSize != CmdValidatorConstants.IGNORE_DATA_LENGTH_FLAG) {
                result = command.data.length == subCmdSize;
            } else {
                result = true;
            }
        } else {
            MLog.w(TBM_FUNCTION_ID, TBMCV_COMMAND_DATA_NULL, command.cmd, command.subCmd);
        }
        return result;
    }
}
