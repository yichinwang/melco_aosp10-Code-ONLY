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
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteStateGettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteStateGettingResponse;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

import java.util.concurrent.BlockingQueue;

public final class MuteStateRequest implements Runnable {

    private final IAudioModeServiceIntegerCallback mCallback;
    private final CpuComManager mCpuComManager;
    private final QueuePoller<MuteStateGettingResponse> mMuteStateGettingResponsePoller;
    private final DLog mDLog;
    private final AmmService mAmmService;

    public MuteStateRequest(final IAudioModeServiceIntegerCallback callback,
            final CpuComManager cpuComManager,
            final BlockingQueue<MuteStateGettingResponse> muteStateGettingResponseQueue,
            final DLog dLog,
            final AmmService ammService) {

        mCallback = callback;
        mCpuComManager = cpuComManager;
        mMuteStateGettingResponsePoller = new QueuePoller<>(muteStateGettingResponseQueue, dLog);
        mDLog = dLog;
        mAmmService = ammService;
    }

    @Override
    public void run() {
        if (Thread.interrupted()) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21C5);
            try {
                mCallback.onFailure("AMM not started");
            } catch (RemoteException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21D0, e);
            }
            return;
        }
        MuteStateGettingRequest request = new MuteStateGettingRequest();
        request.sendCmd(mCpuComManager);

        /* wait for a response with timeout */
        MuteStateGettingResponse notification =
                mMuteStateGettingResponsePoller.pollWithTimeout(VCPU_TIMEOUT_SECONDS,
                        DLog.LOG_ID_AUDIOMODESERVICE_2084);

        try {
            if (mAmmService.isAudioModeManagerStarted() && notification != null) {
                mCallback.onSuccess(notification.getMuteStateGettingStatus());
            } else {
                mCallback.onFailure(
                        "Couldn't handle MuteStateGettingResponse: Timeout or "
                                + "InterruptException, or IllegalArgumentException");
            }
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2085, e);
        }
    }
}
