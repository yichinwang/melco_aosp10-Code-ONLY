/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.ANTITHEFT_STATE_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.ANTITHEFT_STATE_ON;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.USER_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.USER_ON;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAntitheftUserOnNotificationProcessor;
import java.io.InvalidObjectException;
import java.util.Objects;

/**
 * Parse VCPU data vector for ANTI_THEFT_INDEX and USER_MODE_INDEX, validate data and call
 * corresponding processor
 */
public final class AntitheftUserNotificationReceiver extends AbstractNotificationReceiver {
    private final IAntitheftUserOnNotificationProcessor mProcessor;

    public AntitheftUserNotificationReceiver(IAntitheftUserOnNotificationProcessor processor) {
        mProcessor =
                Objects.requireNonNull(
                        processor, "IAntitheftUserOnNotificationProcessor argument is NULL");
    }

    @Override
    protected void notifyProcessor(byte[] data) throws InvalidObjectException {
        boolean newAntitheftState =
                getAntitheftState(data[InterCpuMessageIndexes.ANTI_THEFT_INDEX]);
        boolean newUserState = getUserState(data[InterCpuMessageIndexes.USER_MODE_INDEX]);
        mProcessor.onAntitheftUserOnStateChanged(newAntitheftState, newUserState);
    }

    private boolean getAntitheftState(byte data) throws InvalidObjectException {
        switch (data) {
            case ANTITHEFT_STATE_ON:
                return true;
            case ANTITHEFT_STATE_OFF:
                return false;
        }

        throw new InvalidObjectException(
                "ISM. AntitheftUserNotificationReceiver. " + "Incorrect 'antiTheft' data: " + data);
    }

    private boolean getUserState(byte data) throws InvalidObjectException {
        switch (data) {
            case USER_ON:
                return true;
            case USER_OFF:
                return false;
        }

        throw new InvalidObjectException(
                "ISM. AntitheftUserNotificationReceiver. " + "Incorrect 'user' data: " + data);
    }
}
