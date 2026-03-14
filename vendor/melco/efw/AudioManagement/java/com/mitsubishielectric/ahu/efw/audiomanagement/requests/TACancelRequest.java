/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.audiomanagement.AudioStateMachine;
import com.mitsubishielectric.ahu.efw.audiomanagement.RequestObject;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;

public final class TACancelRequest implements Runnable {

    private final DLog mDLog;
    private final AmmService mAmmService;
    private final AudioStateMachine mAudioStateMachine;

    public TACancelRequest(final DLog dLog,
            final AmmService ammService,
            final AudioStateMachine audioStateMachine) {

        mDLog = dLog;
        mAmmService = ammService;
        mAudioStateMachine = audioStateMachine;
    }

    @Override
    public void run() {
        if (Thread.interrupted()) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21C6);
            return;
        }
        RequestObject requestObject = mAudioStateMachine.findActiveTASource();
        if (requestObject != null) {
            mAmmService.runRequest(requestObject.getAudioSourceId(),
                    RequestObject.REQUEST_TYPE_TA_CANCEL, null, requestObject.getSessionId());
        } else {
            mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2195);
        }
    }
}
