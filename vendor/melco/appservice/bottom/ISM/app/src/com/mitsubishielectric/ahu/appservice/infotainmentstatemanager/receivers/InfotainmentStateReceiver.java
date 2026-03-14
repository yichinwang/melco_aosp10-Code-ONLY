/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.STATE_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.STATE_ON;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IInfotainmentStateProcessor;
import java.io.InvalidObjectException;
import java.util.ArrayList;
import java.util.List;

public class InfotainmentStateReceiver extends AbstractNotificationReceiver {
    private final IInfotainmentStateProcessor mProcessor;

    public InfotainmentStateReceiver(IInfotainmentStateProcessor processor) {
        mProcessor = processor;
    }

    @Override
    protected void notifyProcessor(byte[] data) throws InvalidObjectException {
        List<EISState> states = new ArrayList<>();
        states.add(EISState.Default);

        if (getDataState(data, InterCpuMessageIndexes.ABNORMAL_INDEX)) {
            states.add(EISState.Abnormal);
        }

        if (getDataState(data, InterCpuMessageIndexes.LOAD_SHED_INDEX)) {
            states.add(EISState.LoadShed);
        }

        mProcessor.onInfotainmentState(states);
    }

    private boolean getDataState(byte[] data, int index) throws InvalidObjectException {
        switch (data[index]) {
            case STATE_ON:
                return true;
            case STATE_OFF:
                return false;
        }

        throw new InvalidObjectException(
                "ISM. InfotainmentStateReceiver. "
                        + "Incorrect CPU command data: "
                        + data[index]
                        + ", data index: "
                        + index);
    }
}
