/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

/** This is a concrete class to create display status changed CpuCommand */
public class DisplayStatusCommand extends MainStatusNotificationCommand {
    private static final byte DISPLAY_OFF = 0;
    private static final byte DISPLAY_NORMAL = 2;
    private static final byte DATA_TYPE = 7;

    public DisplayStatusCommand(boolean blackScreen) {
        final int DATA_TYPE_INDEX = 0;
        final int DATA_HIGH_BYTE_INDEX = 1;
        final int DATA_LOW_BYTE_INDEX = 2;

        data = new byte[DATA_LOW_BYTE_INDEX + 1];
        data[DATA_TYPE_INDEX] = DATA_TYPE;
        data[DATA_HIGH_BYTE_INDEX] = 0;
        data[DATA_LOW_BYTE_INDEX] = DISPLAY_NORMAL;

        if (blackScreen) {
            data[2] = DISPLAY_OFF;
        }
    }
}
