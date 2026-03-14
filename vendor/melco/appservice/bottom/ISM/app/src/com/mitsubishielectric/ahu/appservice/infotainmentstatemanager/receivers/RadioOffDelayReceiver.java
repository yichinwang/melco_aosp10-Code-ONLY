/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.RADIO_OFF_DELAY_MAX_VALUE;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.processor.IRadioOffDelayProcessor;
import java.io.InvalidObjectException;
import java.util.Objects;

/**
 * This class is responsible for parsing and validating of RadioOffDelay value from Interaction
 * status notification (8580h)
 */
public class RadioOffDelayReceiver extends AbstractNotificationReceiver {
    private final IRadioOffDelayProcessor mProcessor;

    public RadioOffDelayReceiver(IRadioOffDelayProcessor replyProcessor) {
        mProcessor =
                Objects.requireNonNull(
                        replyProcessor,
                        "ISM."
                                + " RadioOffDelayReceiver. IRadioOffDelayProcessor parameter is null");
    }

    @Override
    protected void notifyProcessor(byte[] data) throws InvalidObjectException {
        final int value =
                (data[InterCpuMessageIndexes.PWR_ACC_DELAY_ACT_HIGH_INDEX] & 0xFF) << 8
                        | (data[InterCpuMessageIndexes.PWR_ACC_DELAY_ACT_LOW_INDEX] & 0xFF);

        if (value > RADIO_OFF_DELAY_MAX_VALUE) {
            throw new InvalidObjectException(
                    "ISM. RadioOffDelayReceiver. " + "Incorrect CPU command data: " + value);
        }
        mProcessor.onRadioOffDelayNotification(value);
    }
}
