/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ASR_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.STATE_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.STATE_ON;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAntitheftNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.InvalidObjectException;

/** Parse VCPU data vector for ANTI_THEFT_INDEX and make work that depends for it's value */
public final class AntitheftStateReceiver extends AbstractNotificationReceiver {
    private final IAntitheftNotificationProcessor mIAnthitheftProcessor;
    private boolean mAntitheftState = false;

    public AntitheftStateReceiver(IAntitheftNotificationProcessor anthitheftProcessor) {
        if (null == anthitheftProcessor) {
            throw new IllegalArgumentException("IAntitheftNotificationProcessor argument is NULL");
        }
        mIAnthitheftProcessor = anthitheftProcessor;
    }

    @Override
    protected void notifyProcessor(byte[] data) throws InvalidObjectException {
        boolean newAntitheftState = getDataState(data, InterCpuMessageIndexes.ANTI_THEFT_INDEX);
        if (mAntitheftState != newAntitheftState) {
            mAntitheftState = newAntitheftState;
            MLog.i(ISM_FUNCTION_ID, ASR_STATE_CHANGED, mAntitheftState ? "true" : "false");
            mIAnthitheftProcessor.onAntitheftStateChanged(mAntitheftState);
        }
    }

    private boolean getDataState(byte[] data, int index) throws InvalidObjectException {
        switch (data[index]) {
            case STATE_ON:
                return true;
            case STATE_OFF:
                return false;
        }

        throw new InvalidObjectException(
                "ISM. AntitheftStateReceiver. " + "Incorrect CPU command data: " + data[index]);
    }
}
