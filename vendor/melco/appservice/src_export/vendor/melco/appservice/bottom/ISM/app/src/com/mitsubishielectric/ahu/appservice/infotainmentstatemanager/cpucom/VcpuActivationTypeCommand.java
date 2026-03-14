/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

/** This class is used to create V-CPU activation type acquisition request to V-CPU */
public class VcpuActivationTypeCommand extends EngineeringModeRequestCommand {
    private static final byte ENG_MODE_ID = 7;

    public VcpuActivationTypeCommand() {
        final int ENG_MODE_ID_HIGH_BYTE_INDEX = 0;
        final int ENG_MODE_ID_LOW_BYTE_INDEX = 1;

        data = new byte[ENG_MODE_ID_LOW_BYTE_INDEX + 1];
        data[ENG_MODE_ID_HIGH_BYTE_INDEX] = 0;
        data[ENG_MODE_ID_LOW_BYTE_INDEX] = ENG_MODE_ID;
    }
}
