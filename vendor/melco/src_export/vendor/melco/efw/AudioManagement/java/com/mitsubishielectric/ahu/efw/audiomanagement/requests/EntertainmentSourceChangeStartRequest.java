/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.audiomanagement.AudioStateMachine;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceEntertainmentCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.RequestObject;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;

public final class EntertainmentSourceChangeStartRequest implements Runnable {

    private final int mAudioSourceId;
    private final IAudioModeServiceEntertainmentCallback mCallback;
    private final String mClientId;
    private final DLog mDLog;
    private final AudioStateMachine mAudioStateMachine;
    private final AmmService mAmmService;
    private final int mRequestType;

    public EntertainmentSourceChangeStartRequest(
            final int audioSourceId,
            final IAudioModeServiceEntertainmentCallback callback,
            final String clientId,
            final DLog dLog,
            final AudioStateMachine audioStateMachine,
            final AmmService ammService,
            final int requestType) {

        mAudioSourceId = audioSourceId;
        mCallback = callback;
        mClientId = clientId;
        mDLog = dLog;
        mAudioStateMachine = audioStateMachine;
        mAmmService = ammService;
        mRequestType = requestType;
    }

    @Override
    public void run() {
        if (Thread.interrupted()) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21C0);
            try {
                mCallback.unregisterEntertainmentRequest(mClientId);
            } catch (RemoteException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21CD, e);
            }
            return;
        }
        mDLog.d(DLog.LOG_ID_AUDIOMODESERVICE_2066, mAudioSourceId, mClientId);
        RequestObject requestObject = mAudioStateMachine.findBySourceId(mAudioSourceId, mClientId);

        if (requestObject == null) {
            mAmmService.registerAudioCallback(mAudioSourceId, mCallback);
            mAmmService.runRequest(mAudioSourceId, mRequestType, null, mClientId);
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2068, mAudioSourceId);
        } else {
            // in case when object exists, check status
            // when status not ACTION_START then send request
            // when status in ACTION_START ignore request and unregister
            // entertainment callback from AudioModeManager
            if (!requestObject.isStartOrResume()) {
                mAmmService.runRequest(mAudioSourceId, mRequestType, null, mClientId);
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2068, mAudioSourceId);
            } else {
                try {
                    mCallback.unregisterEntertainmentRequest(mClientId);
                } catch (RemoteException e) {
                    mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2198, e);
                }
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2069, mAudioSourceId);
            }
        }
    }
}
