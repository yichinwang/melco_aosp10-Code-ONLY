/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import android.media.AudioFocusInfo;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.audiomanagement.AudioStateMachine;
import com.mitsubishielectric.ahu.efw.audiomanagement.RequestObject;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;

public final class AudioFocusAbandonRequest implements Runnable {

    private final AudioFocusInfo mAudioFocusInfo;
    private final DLog mDLog;
    private final AudioStateMachine mAudioStateMachine;
    private final AmmService mAmmService;

    public AudioFocusAbandonRequest(final AudioFocusInfo afi, final DLog dLog,
            final AudioStateMachine audioStateMachine,
            final AmmService ammService) {

        mAudioFocusInfo = afi;
        mDLog = dLog;
        mAudioStateMachine = audioStateMachine;
        mAmmService = ammService;
    }

    @Override
    public void run() {
        if (Thread.interrupted()) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21BC);
            return;
        }
        String clientId = mAudioFocusInfo.getClientId();
        RequestObject requestObject = mAudioStateMachine.findByClientId(clientId);
        if (requestObject != null) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2116, requestObject.getAudioSourceId());
            mAmmService.runRequest(requestObject.getAudioSourceId(),
                    RequestObject.REQUEST_TYPE_3RD_ABANDON_FOCUS, mAudioFocusInfo, clientId);
        } else {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2117, clientId);
        }
    }
}
