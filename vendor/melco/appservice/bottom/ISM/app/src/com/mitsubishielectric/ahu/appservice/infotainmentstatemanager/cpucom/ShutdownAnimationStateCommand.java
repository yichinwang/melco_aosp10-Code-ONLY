/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

/**
 * This is a concrete class to create self shutdown animation status CpuCommand V-Cpu command:
 * 0x858F
 */
public class ShutdownAnimationStateCommand extends MainStatusNotificationCommand {

    private static final byte SHUTDOWN_ANIMATION_STATUS_DATA_TYPE = 13;
    private static final byte SHUTDOWM_ANIMATION_STATUS_SHOW = 1;
    private static final byte SHUTDOWM_ANIMATION_STATUS_HIDE = 0;

    public ShutdownAnimationStateCommand(boolean showHide) {
        final int DATA_TYPE_INDEX = 0;
        final int DATA_HIGH_BYTE_INDEX = 1;
        final int DATA_LOW_BYTE_INDEX = 2;

        data = new byte[DATA_LOW_BYTE_INDEX + 1];

        data[DATA_TYPE_INDEX] = SHUTDOWN_ANIMATION_STATUS_DATA_TYPE;

        data[DATA_HIGH_BYTE_INDEX] = 0;
        if (showHide) {
            data[DATA_LOW_BYTE_INDEX] = SHUTDOWM_ANIMATION_STATUS_SHOW;
        } else {
            data[DATA_LOW_BYTE_INDEX] = SHUTDOWM_ANIMATION_STATUS_HIDE;
        }
    }
}
