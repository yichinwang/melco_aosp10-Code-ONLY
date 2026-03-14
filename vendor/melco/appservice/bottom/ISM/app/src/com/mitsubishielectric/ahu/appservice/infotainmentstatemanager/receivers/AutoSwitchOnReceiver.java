/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.USER_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.USER_ON;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAutoSwitchOnMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.autoswitchon.IAutoSwitchOnListener;
import java.io.InvalidObjectException;
import java.util.List;
import java.util.Objects;

/**
 * This class receives commands USER and AUTO_SWITCHON from V-CPU and passes them to subscribers.
 */
public final class AutoSwitchOnReceiver extends AbstractNotificationReceiver {

    private final List<IAutoSwitchOnListener> mListeners;

    public AutoSwitchOnReceiver(List<IAutoSwitchOnListener> inListeners) {
        mListeners =
                Objects.requireNonNull(
                        inListeners,
                        "ISM: AutoSwitchOnReceiver: pointer to list of listeners is null");
        if (mListeners.contains(null)) {
            throw new NullPointerException("ISM: AutoSwitchOnReceiver: list contains null");
        }
    }

    @Override
    public void notifyProcessor(byte[] data) throws InvalidObjectException {
        EAutoSwitchOnMode autoSwitchOn;
        boolean userOnOff;
        int value;

        value = data[InterCpuMessageIndexes.AUTO_SWITCHON_INDEX];
        try {
            autoSwitchOn = EAutoSwitchOnMode.fromInt(value);
        } catch (IllegalArgumentException e) {
            throw new InvalidObjectException(
                    "ISM: AutoSwitchOnReceiver: " + "Incorrect Auto_SwitchOn data: " + value);
        }

        value = data[InterCpuMessageIndexes.USER_MODE_INDEX];
        switch (value) {
            case USER_OFF:
                userOnOff = false;
                break;
            case USER_ON:
                userOnOff = true;
                break;
            default:
                throw new InvalidObjectException(
                        "ISM: AutoSwitchOnReceiver: " + "Incorrect UserOn data: " + value);
        }

        for (int i = 0; i < mListeners.size(); i++) {
            mListeners.get(i).onAutoSwitchOnNotification(autoSwitchOn, userOnOff);
        }
    }
}
