/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.vcpu;

/**
 * Abstract class for Sequence Number get/set methods
 */
public abstract class AbstractSequenceNumberCommand extends AbstractCommand {

    /**
     * Get Sequence number
     * Sequence number, range 01h - FFh
     */
    private int mSequenceNumber;

    /**
     * @return Sequence number
     */
    public int getSequenceNumber() {
        return mSequenceNumber;
    }

    /**
     * Set Sequence number
     *
     * @param sequenceNumber Sequence number, range 01h - FFh
     * @throws IllegalArgumentException in case of wrong Sequence number
     */
    public void setSequenceNumber(int sequenceNumber) {
        if ((sequenceNumber < SEQUENCE_NUMBER_BOTTOM_RANGE) || (sequenceNumber
                > SEQUENCE_NUMBER_TOP_RANGE)) {
            throw new IllegalArgumentException(
                    String.format("Sequence number value can not be [%d]", sequenceNumber));
        }
        mSequenceNumber = sequenceNumber;
    }
}
