/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.USER_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.USER_ON;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IUserNotificationProcessor;
import java.io.InvalidObjectException;

public class UserNotificationReceiver extends AbstractNotificationReceiver {
    private final IUserNotificationProcessor mProcessor;

    public UserNotificationReceiver(IUserNotificationProcessor processor) {
        mProcessor = processor;
    }

    @Override
    protected void notifyProcessor(byte[] data) throws InvalidObjectException {
        int value = data[InterCpuMessageIndexes.USER_MODE_INDEX];
        switch (value) {
            case USER_OFF:
                mProcessor.onUserNotification(false);
                break;
            case USER_ON:
                mProcessor.onUserNotification(true);
                break;
            default:
                throw new InvalidObjectException(
                        "ISM. UserNotificationReceiver. " + "Incorrect CPU command data: " + value);
        }
    }
}
