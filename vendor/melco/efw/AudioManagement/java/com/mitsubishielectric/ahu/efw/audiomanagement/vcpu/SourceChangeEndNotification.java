/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

/**
 * Source change end notification
 * Information message for Source change end notification
 */
public final class SourceChangeEndNotification extends AbstractSequenceNumberCommand {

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
     * Default constructor. Enables to subscribe for this notification
     */
    public SourceChangeEndNotification() {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_END_NOTIFICATION);
    }

    /**
     * Create new Source change end notification command
     *
     * @param sequenceNumber 01h - FFh
     * @throws IllegalArgumentException in case of wrong Sequence number value
     */
    public SourceChangeEndNotification(int sequenceNumber) {
        setSubCmdValue(VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_END_NOTIFICATION);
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
