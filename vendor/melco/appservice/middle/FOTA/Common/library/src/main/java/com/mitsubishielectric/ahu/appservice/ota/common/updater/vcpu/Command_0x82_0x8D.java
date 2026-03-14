/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Convenient class for the [0x82 0x8D] command
 */
public class Command_0x82_0x8D {
    public byte    mSWDLResult = 0x00;
    public int     mSWDLResultCode = 0;
    public String  mSWDLResultMsg = null;
    public boolean isSuitable = false;

    public Command_0x82_0x8D(CpuCommand respCommand) {
        byte[] responseBuffer = respCommand.data;

        isSuitable = respCommand.cmd == 0x82 && respCommand.subCmd == 0x8D;

        if (isSuitable) {
            // Command decoding
            //
            // [0x82, 0x8D] replay message format is
            //
            // Data1 Result of SWDL [ byte#0 ]
            // Data2 Error code[]= [ byte#1 (MSB)
            // Data3 byte#2
            // Data4 byte#3
            // Data5 byte#4 ] (LSB)
            // Data6 Length [ byte#5 ]
            // Data7 Detail of Error code[] = [ byte#6 ]
            // ~ ~ ~
            // Data7+(n-1) byte#n ]
            if (responseBuffer.length > 0) {
                mSWDLResult = ByteBuffer.wrap(responseBuffer).get(0);
            }

            if (responseBuffer.length > 4) {
                mSWDLResultCode = ByteBuffer.wrap(responseBuffer).getInt(1);
            }

            if (responseBuffer.length > 5) {

                int len = (int)ByteBuffer.wrap(responseBuffer).get(5);
                if (len > 0) {
                    byte[] msg = new byte[len];
                    ByteBuffer.wrap(responseBuffer, 6, len).get(msg);
                    mSWDLResultMsg = new String(msg, StandardCharsets.UTF_8);
                } else {
                    mSWDLResultMsg = null;
                }
            }
        }
    }

    /*
     * Create full error message for the current command
     *
     * @return empty string if no error detected or full error message
     */
    public String getFullErrorMsg() {
        String msg = "";

        if (mSWDLResult != 0x01) {
            if (mSWDLResultCode > 0) {
                msg += "  0x" + Integer.toHexString(mSWDLResultCode) + ".";
            }
            if (mSWDLResultMsg != null) {
                msg += "  " + mSWDLResultMsg;
            }
        }
        return msg;
    }

    @Override
    public String toString() {
        return "[0x82 0x8D]\n"
               + "SWDL Result = " + mSWDLResult + "\n"
               + "SWDL Result code = " + mSWDLResultCode + "\n"
               + "SWDL Result msg  = " + mSWDLResultMsg + "\n";
    }
}
