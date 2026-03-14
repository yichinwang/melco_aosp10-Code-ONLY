/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.scheduler;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.nio.ByteBuffer;

/**
 * Convenient class for the [0x82 0x86] command
 */
public class Command_0x82_0x86 {
    public byte mConfirmScheduleUpdate = 0x00;
    public boolean isSuitable;

    public Command_0x82_0x86(CpuCommand respCommand) {
        byte[] responseBuffer = respCommand.data;

        isSuitable = respCommand.cmd == 0x82 && respCommand.subCmd == 0x86;

        if (isSuitable) {
            // Command decoding
            //
            // [0x82, 0x86] replay message format is
            //
            // Data1 Result [ byte#0 ]
            // 0x00	:The set time has not passed yet
            // 0x01	:The set time has passed
            // 0xFF	:Not scheduled
            if (responseBuffer.length > 0) {
                mConfirmScheduleUpdate = ByteBuffer.wrap(responseBuffer).get(0);
            }
        }
    }
}
