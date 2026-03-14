/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

/**
 * Audio mode state getting request
 * Information message for Audio mode state getting request
 */
public final class AudioModeStateGettingRequest extends AbstractSequenceNumberCommand {

    /**
     * Size of data field from CpuCommand
     *
     * @see #data
     */
    private static final int DATA_SIZE = 1;

    /**
     * Index of {@link #mSequenceNumber} in data field from CpuCommand
     *
     * @see #data
     */
    private static final int SEQUENCE_NUM_PARAMETER = 0;

    /**
     * Create new Audio mode state getting request command
     *
     * @param sequenceNumber 01h - FFh
     * @throws IllegalArgumentException in case of wrong Sequence number value
     */
    public AudioModeStateGettingRequest(int sequenceNumber) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_MODE_STATE_GETTING_REQUEST);
        setSequenceNumber(sequenceNumber);
        fillData();
    }

    /**
     * Fill data from CpuCommand
     *
     * @see #data
     */
    private void fillData() {
        data = new byte[DATA_SIZE];
        data[SEQUENCE_NUM_PARAMETER] = (byte) getSequenceNumber();
    }
}
