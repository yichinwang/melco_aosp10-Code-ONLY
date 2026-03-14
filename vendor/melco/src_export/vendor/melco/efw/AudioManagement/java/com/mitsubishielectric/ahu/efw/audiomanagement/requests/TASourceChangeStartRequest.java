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

public final class TASourceChangeStartRequest implements Runnable {

    private final int mAudioSourceId;
    private final IAudioModeServiceTACallback mCallback;
    private final String mClientId;
    private final DLog mDLog;
    private final AmmService mAmmService;
    private final AudioStateMachine mAudioStateMachine;

    public TASourceChangeStartRequest(final int audioSourceId,
            final IAudioModeServiceTACallback callback,
            final String clientId, final DLog dLog,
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
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21C8);
            return;
        }
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2066, mAudioSourceId, mClientId);
        RequestObject requestObject = mAudioStateMachine.findBySourceId(mAudioSourceId, mClientId);
        if (requestObject == null) {
            mAmmService.registerAudioCallback(mAudioSourceId, mCallback);

            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2213, mAudioSourceId);

            mAmmService.runRequest(mAudioSourceId, RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START,
                    null, mClientId);

            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2214, mAudioSourceId);
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2069, mAudioSourceId);
        }
    }
}
