/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService.VCPU_TIMEOUT_SECONDS;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmConnector;
import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIntegerCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.QueuePoller;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioModeStateGettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioModeStateNotification;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

import java.util.concurrent.BlockingQueue;

public final class AudioModeStateRequest implements Runnable {

    private final IAudioModeServiceIntegerCallback mCallback;
    private final AmmConnector mAmmConnector;
    private final AmmService mAmmService;
    private final CpuComManager mCpuComManager;
    private final QueuePoller<AudioModeStateNotification> mAudioModeStateNotificationPoller;
    private final DLog mDLog;

    public AudioModeStateRequest(final IAudioModeServiceIntegerCallback callback,
            final AmmConnector ammConnector,
            final AmmService ammService,
            final CpuComManager cpuComManager,
            final BlockingQueue<AudioModeStateNotification> audioModeStateNotificationQueue,
            final DLog dLog) {
        mCallback = callback;
        mAmmConnector = ammConnector;
        mAmmService = ammService;
        mCpuComManager = cpuComManager;
        mAudioModeStateNotificationPoller = new QueuePoller<>(audioModeStateNotificationQueue,
                dLog);
        mDLog = dLog;
    }

    @Override
    public void run() {
        if (Thread.interrupted()) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21BD);
            try {
                mCallback.onFailure("AMM not started");
            } catch (RemoteException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21CA, e);
            }
            return;
        }
        int sequenceNumber = mAmmConnector.getSequenceNumber();
        AudioModeStateGettingRequest request = new AudioModeStateGettingRequest(
                sequenceNumber);
        request.sendCmd(mCpuComManager);

        // wait for a response with timeout
        AudioModeStateNotification notification =
                mAudioModeStateNotificationPoller.pollWithTimeout(VCPU_TIMEOUT_SECONDS,
                        DLog.LOG_ID_AUDIOMODESERVICE_2064);

        try {
            if (mAmmService.isAudioModeManagerStarted() && notification != null) {
                mCallback.onSuccess(notification.getAudioMode());
            } else {
                mCallback.onFailure(
                        "Couldn't handle AudioModeStateNotification: Timeout or "
                                + "InterruptException, or IllegalArgumentException");
            }
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2065, e);
        }
    }
}
