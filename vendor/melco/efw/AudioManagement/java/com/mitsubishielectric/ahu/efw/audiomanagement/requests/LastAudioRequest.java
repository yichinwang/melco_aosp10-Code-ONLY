/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService.VCPU_TIMEOUT_SECONDS;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIntegerCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.QueuePoller;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.LastAudioInformationGettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.LastAudioInformationNotification;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

import java.util.concurrent.BlockingQueue;

/**
 * Requests {@link LastAudioInformationGettingRequest} from V-CPU
 *
 * @see AudioModeManager#requestLastAudio(AudioModeManager.Callback)
 */
public final class LastAudioRequest implements Runnable {

    private IAudioModeServiceIntegerCallback mCallback;
    private CpuComManager mCpuComManager;
    private QueuePoller<LastAudioInformationNotification>
            mLastAudioInformationNotificationPoller;
    private DLog mDLog;
    private AmmService mAmmService;

    public LastAudioRequest(final IAudioModeServiceIntegerCallback callback,
            final CpuComManager cpuComManager,
            final BlockingQueue<LastAudioInformationNotification> lastAudioInformationNotificationQueue,
            final DLog dLog,
            final AmmService ammService) {
        mCallback = callback;
        mCpuComManager = cpuComManager;
        mLastAudioInformationNotificationPoller = new QueuePoller<>(
                lastAudioInformationNotificationQueue, dLog);
        mDLog = dLog;
        mAmmService = ammService;
    }

    @Override
    public void run() {
        if (Thread.interrupted()) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21C4);
            try {
                mCallback.onFailure("AMM not started");
            } catch (RemoteException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21CF, e);
            }
            return;
        }
        /* send LastAudioInformationGettingRequest to V-CPU */
        LastAudioInformationGettingRequest request =
                new LastAudioInformationGettingRequest();
        request.sendCmd(mCpuComManager);

        /* wait for a response with timeout */
        LastAudioInformationNotification notification =
                mLastAudioInformationNotificationPoller.pollWithTimeout(VCPU_TIMEOUT_SECONDS,
                        DLog.LOG_ID_AUDIOMODESERVICE_2038);

        try {
            if (mAmmService.isAudioModeManagerStarted() && notification != null) {
                mCallback.onSuccess(notification.getLastAudioInfo());
            } else {
                mCallback.onFailure(
                        "Couldn't handle LastAudioInformationNotification: Timeout or "
                                + "InterruptException, or IllegalArgumentException");
            }
        } catch (RemoteException e) {
            /* remote end died, nothing to do */
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2039, e);
        }
    }
}
