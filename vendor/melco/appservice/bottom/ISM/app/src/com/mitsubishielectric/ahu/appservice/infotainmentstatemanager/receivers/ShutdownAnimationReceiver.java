/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAR_NOTIFY_CMD;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAR_NOTIFY_INVALID_COMMAND;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.CMD;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.SUB_CMD_CANCEL_DISPLAY_REQUEST;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.SUB_CMD_DISPLAY_REQUEST;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IShutdownAnimationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.InvalidObjectException;
import java.util.Objects;

/**
 * This class is responsible for process external notification from V-Cpu about show or cancel
 * shutdown animation.
 */
public final class ShutdownAnimationReceiver implements ICpuNotificationReceiver {
    private final IShutdownAnimationProcessor mShutdownAnimationProcessor;

    public ShutdownAnimationReceiver(IShutdownAnimationProcessor shutdownAnimationProcessor) {
        mShutdownAnimationProcessor =
                Objects.requireNonNull(
                        shutdownAnimationProcessor,
                        "ISM.ShutdownAnimationReceiver: IShutdownAnimationProcessor should be not null");
    }

    /** Notify internal listener about new request from V-Cpu. */
    @Override
    public void notify(CpuCommand cpuCommand) throws InvalidObjectException {
        MLog.i(ISM_FUNCTION_ID, SAR_NOTIFY_CMD, cpuCommand.cmd, cpuCommand.subCmd);

        if (validateCmd(cpuCommand)) {
            if (cpuCommand.subCmd == SUB_CMD_DISPLAY_REQUEST) {
                mShutdownAnimationProcessor.onShutdownAnimationRequest();
            } else {
                mShutdownAnimationProcessor.onShutdownAnimationCancel();
            }
        } else {
            MLog.w(ISM_FUNCTION_ID, SAR_NOTIFY_INVALID_COMMAND);
        }
    }

    private boolean validateCmd(CpuCommand cpuCommand) {
        return validateCommand(cpuCommand.cmd) && validateSubCommand(cpuCommand.subCmd);
    }

    private boolean validateCommand(int command) {
        return command == CMD;
    }

    private boolean validateSubCommand(int subCommand) {
        return (subCommand == SUB_CMD_DISPLAY_REQUEST)
                || (subCommand == SUB_CMD_CANCEL_DISPLAY_REQUEST);
    }
}
