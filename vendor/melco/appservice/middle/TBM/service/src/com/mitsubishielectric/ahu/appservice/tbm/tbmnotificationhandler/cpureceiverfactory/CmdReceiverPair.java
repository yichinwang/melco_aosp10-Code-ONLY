/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.cpureceiverfactory;

import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * This class is intended to substitute Pair which simply doesn't work in android framework.
 */
public class CmdReceiverPair {
    private final CpuCommand mCmd;
    private final ICpuNotificationReceiver mReceiver;

    public CmdReceiverPair(CpuCommand cmd, ICpuNotificationReceiver receiver) {
        mCmd = cmd;
        mReceiver = receiver;
    }

    /**
     * returns cpu command
     * @return CpuCommand
     */
    public CpuCommand getCmd() {
        return mCmd;
    }

    /**
     * returns receiver
     * @return ICpuNotificationReceiver
     */
    public ICpuNotificationReceiver getReceiver() {
        return mReceiver;
    }
}
