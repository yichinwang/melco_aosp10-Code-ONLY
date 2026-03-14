/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.abnormalstatus.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ASNP_NEW_ABNORM_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAbnormalStatusReason;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAbnormalStatusNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class AbnormalStatusNotificationProcessor
        implements IAbnormalStatusNotificationProcessor {

    private final List<IAbnormalStatusNotificationProcessorListener> mListeners = new ArrayList<>();

    private boolean mStatus = false;
    private EAbnormalStatusReason mReason = EAbnormalStatusReason.Unknown;

    public void addListener(IAbnormalStatusNotificationProcessorListener listener) {
        mListeners.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. AbnormalStatusNotificationProcessor"
                                + "(): IAbnormalStatusNotificationProcessorListener is NULL."));
    }

    @Override
    public void onAbnormalStatus(boolean status, EAbnormalStatusReason reason) {
        if (mStatus != status || mReason != reason) {
            mStatus = status;
            mReason = reason;

            MLog.i(
                    ISM_FUNCTION_ID,
                    ASNP_NEW_ABNORM_STATUS,
                    status ? "TRUE" : ("FALSE" + " Reason: " + reason.toString()));

            for (IAbnormalStatusNotificationProcessorListener listener : mListeners) {
                listener.onAbnormalStatusChanged(mStatus, mReason);
            }
        }
    }
}
