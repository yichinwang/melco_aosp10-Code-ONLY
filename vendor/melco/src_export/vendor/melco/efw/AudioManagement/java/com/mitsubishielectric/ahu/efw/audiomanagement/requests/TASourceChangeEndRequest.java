/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.audiomanagement.AudioStateMachine;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceTACallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.RequestObject;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;

public final class TASourceChangeEndRequest implements Runnable {

    private final int mAudioSourceId;
    private final IAudioModeServiceTACallback mCallback;
    private final String mClientId;
    private final DLog mDLog;
    private final AmmService mAmmService;
    private final AudioStateMachine mAudioStateMachine;

    public TASourceChangeEndRequest(final int audioSourceId,
            final IAudioModeServiceTACallback callback, final String clientId,
            final DLog dLog,
            final AmmService ammService,
            final AudioStateMachine audioStateMachine) {

        mAudioSourceId = audioSourceId;
        mCallback = callback;
        mClientId = clientId;
        mDLog = dLog;
        mAmmService = ammService;
        mAudioStateMachine = audioStateMachine;
    }

    @Override
    public void run() {
        if (Thread.interrupted()) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21C7);
            return;
        }
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2215, mAudioSourceId, mClientId);
        RequestObject requestObject = mAudioStateMachine.findBySourceId(mAudioSourceId, mClientId);

        if (requestObject != null) {
            boolean found = mAmmService.unregisterAudioCallback(mAudioSourceId, mCallback);
            if (found) {
                mAmmService.runRequest(mAudioSourceId, RequestObject.REQUEST_TYPE_SOURCE_CHANGE_END,
                        null, mClientId);
            }
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2071, mAudioSourceId);
        }
    }
}
