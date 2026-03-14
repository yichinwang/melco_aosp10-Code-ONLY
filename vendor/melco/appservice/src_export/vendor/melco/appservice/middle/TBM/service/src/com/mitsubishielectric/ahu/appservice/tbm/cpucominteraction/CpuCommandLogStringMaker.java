/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * CpuCommandLogStringMaker class serve to create string for LogDog from CpuCommand
 * in format [Command, SubCommand][data]
 */
final class CpuCommandLogStringMaker {

    private static final int TBM_CMD = 0x40;
    private static final int TBM_SCHEDULE_FD_2_SUB_CMD = 0x82;
    private static final int LOCATION_DATA_START_INDEX = 5;
    private static final int LOCATION_DATA_END_INDEX = 20;
    private static final String LOCATION_DATA_SUBSTITUTION = "XX";

    private CpuCommandLogStringMaker() {
    }

    static String cpuCommandToLogString(CpuCommand cpuCommand) {
        String dataRepresentation = containsLocationData(cpuCommand)
                ? hideLocationDataInPayload(cpuCommand)
                : dataToString(cpuCommand.data);
        return cpuCommand.toString() + dataRepresentation;
    }

    private static String hideLocationDataInPayload(CpuCommand cpuCommand) {
        List<String> commandDataItems = new ArrayList<>();
        for (int i = 0; i < cpuCommand.data.length; i++) {
            if (i >= LOCATION_DATA_START_INDEX && i <= LOCATION_DATA_END_INDEX) {
                commandDataItems.add(LOCATION_DATA_SUBSTITUTION);
            } else {
                commandDataItems.add(String.format("%02X", cpuCommand.data[i]));
            }
        }
        return "[" + String.join(",", commandDataItems) + "]";
    }

    private static boolean containsLocationData(CpuCommand command) {
        return command.cmd == TBM_CMD && command.subCmd == TBM_SCHEDULE_FD_2_SUB_CMD;
    }

    /**
     * method creates string from cpuCommand.data.
     *
     * @param data - command data to log
     * @return String in format [0x00, 0x00, ...]
     */
    private static String dataToString(byte[] data) {
        String result = "";
        if (data != null) {
            result = Arrays.stream(convertToByte(data))
                    .map(s -> String.format("%02X", s))
                    .collect(Collectors.joining(","));
        }
        return "[" + result + "]";
    }

    /**
     * byte[] doesn't have stream-function
     * this method convert byte [] to Byte[] for future using
     *
     * @param data - command data to log
     * @return Byte[]
     */
    private static Byte[] convertToByte(byte[] data) {
        Byte[] bytes = new Byte[data.length];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = data[i];
        }
        return bytes;
    }
}
