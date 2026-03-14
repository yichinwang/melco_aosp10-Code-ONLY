/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.scheduler;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.nio.ByteBuffer;

/**
 * Convenient class for the [0x82 0x8B] command
 */
public class Command_0x82_0x8B {
    public byte mComfirmScheduleInstallation = 0x00;
    public boolean isSuitable;

    public Command_0x82_0x8B(CpuCommand respCommand) {
        byte[] responseBuffer = respCommand.data;

        isSuitable = respCommand.cmd == 0x82 && respCommand.subCmd == 0x8B;

        if (isSuitable) {
            // Command decoding
            //
            // [0x82, 0x8B] replay message format is
            //
            // Data1 Result [ byte#0 ]
            // NG: 0
            // OK: 1
            if (responseBuffer.length > 0) {
                mComfirmScheduleInstallation = ByteBuffer.wrap(responseBuffer).get(0);
            }
        }
    }
}
