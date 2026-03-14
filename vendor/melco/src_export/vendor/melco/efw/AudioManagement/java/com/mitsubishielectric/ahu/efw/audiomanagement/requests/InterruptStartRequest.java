/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import android.os.Process;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.audiomanagement.AudioStateMachine;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceInformationCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.RequestObject;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;

public final class InterruptStartRequest implements Runnable {

    private final int mAudioSourceId;
    private final IAudioModeServiceInformationCallback mCallback;
    private final String mClientId;
    private final DLog mDLog;
    private final AmmService mAmmService;
    private final AudioStateMachine mAudioStateMachine;

    public InterruptStartRequest(final int audioSourceId,
            final IAudioModeServiceInformationCallback callback,
            final String clientId,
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
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21C2);
            return;
        }
        Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO);

        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2072, mAudioSourceId, mClientId);
        RequestObject requestObject = mAudioStateMachine.findBySourceId(mAudioSourceId, mClientId);
        // check if obj is already present
        if (requestObject == null) {
            mAmmService.registerAudioCallback(mAudioSourceId, mCallback);

            mAmmService.runRequest(mAudioSourceId, RequestObject.REQUEST_TYPE_INTERRUPT_START, null,
                    mClientId);

            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2074, mAudioSourceId);
        } else {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2075, mAudioSourceId);
        }
    }
}
