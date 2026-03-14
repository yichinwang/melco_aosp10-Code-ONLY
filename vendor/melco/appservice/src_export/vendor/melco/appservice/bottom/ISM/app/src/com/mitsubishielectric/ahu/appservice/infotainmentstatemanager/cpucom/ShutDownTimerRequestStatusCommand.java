/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest;

/** This is a concrete class to create shutdown timer request status changed CpuCommand */
public final class ShutDownTimerRequestStatusCommand extends MainStatusNotificationCommand {
    private static final byte NO_WAIT = 0;
    private static final byte WAIT_REQUIRED = 1;
    private static final byte SHUTDOWN_TIMER_REQUEST_STATE_MESSAGE_TYPE = 0x10;

    public ShutDownTimerRequestStatusCommand(EShutDownTimerRequest shutDownTimerRequest) {
        final int DATA_TYPE_INDEX = 0;
        final int DATA_HIGH_BYTE_INDEX = 1;
        final int DATA_LOW_BYTE_INDEX = 2;

        data = new byte[DATA_LOW_BYTE_INDEX + 1];
        data[DATA_TYPE_INDEX] = SHUTDOWN_TIMER_REQUEST_STATE_MESSAGE_TYPE;
        data[DATA_HIGH_BYTE_INDEX] = 0;

        if (shutDownTimerRequest == EShutDownTimerRequest.NO_WAIT) {
            data[DATA_LOW_BYTE_INDEX] = NO_WAIT;
        } else if (shutDownTimerRequest == EShutDownTimerRequest.WAIT_REQUIRED) {
            data[DATA_LOW_BYTE_INDEX] = WAIT_REQUIRED;
        } else {
            throw new IllegalArgumentException("Illegal shutdown timer request status");
        }
    }
}
