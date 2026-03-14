/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;

public final class GenericRequest implements Runnable {
    private final int mAudioSourceId;
    private final int mRequestType;
    private final Object mParameter;
    private final String mClientId;
    private final AmmService mAmmService;
    private final Runnable mCompletionCallback;
    private final DLog mDLog;

    public GenericRequest(final int audioSourceId, final int requestType, final DLog dLog,
            final AmmService ammService) {
        this(audioSourceId, requestType, dLog, null, "", ammService, null);
    }

    public GenericRequest(final int audioSourceId, final int requestType, final DLog dLog,
            final Object parameter, final AmmService ammService) {
        this(audioSourceId, requestType, dLog, parameter, "", ammService, null);
    }

    public GenericRequest(final int audioSourceId, final int requestType, final DLog dLog,
            final Object parameter, final String clientId, final AmmService ammService) {
        this(audioSourceId, requestType, dLog, parameter, clientId, ammService, null);
    }

    public GenericRequest(final int audioSourceId, final int requestType, final DLog dLog,
            final Object parameter, final String clientId, final AmmService ammService,
            final Runnable completionCallback) {
        mAudioSourceId = audioSourceId;
        mRequestType = requestType;
        mParameter = parameter;
        mClientId = clientId;
        mAmmService = ammService;
        mCompletionCallback = completionCallback;
        mDLog = dLog;
    }

    @Override
    public void run() {
        if (Thread.interrupted()) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21D2);
            return;
        }
        mAmmService.runRequest(mAudioSourceId, mRequestType, mParameter, mClientId);

        if (mCompletionCallback != null) {
            mCompletionCallback.run();
        }
    }
}
