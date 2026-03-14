/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService.VCPU_TIMEOUT_SECONDS;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIgnoringVolumeChangeCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.QueuePoller;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeIgnoringRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeIgnoringResponse;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

import java.util.concurrent.BlockingQueue;

public final class IgnoringVolumeChangeRequest implements Runnable {

    private final int mMute;
    private final int mVolumeGroup;
    private final IAudioModeServiceIgnoringVolumeChangeCallback mCallback;
    private final CpuComManager mCpuComManager;
    private final DLog mDLog;
    private final QueuePoller<VolumeChangeIgnoringResponse> mVolumeChangeIgnoringResponsePoller;
    private final AmmService mAmmService;

    public IgnoringVolumeChangeRequest(final int mute, final int volumeGroup,
            final IAudioModeServiceIgnoringVolumeChangeCallback callback,
            final CpuComManager cpuComManager,
            final DLog dLog,
            final BlockingQueue<VolumeChangeIgnoringResponse> volumeChangeIgnoringResponseQueue,
            final AmmService ammService) {

        mMute = mute;
        mVolumeGroup = volumeGroup;
        mCallback = callback;
        mCpuComManager = cpuComManager;
        mDLog = dLog;
        mVolumeChangeIgnoringResponsePoller = new QueuePoller<>(volumeChangeIgnoringResponseQueue,
                dLog);
        mAmmService = ammService;
    }

    @Override
    public void run() {
        if (Thread.interrupted()) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21C1);
            try {
                mCallback.onFailure("AMM not started");
            } catch (RemoteException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21CE, e);
            }
            return;
        }
        VolumeChangeIgnoringRequest request =
                new VolumeChangeIgnoringRequest(mMute, mVolumeGroup);
        request.sendCmd(mCpuComManager);

        /* wait for a response with timeout */
        VolumeChangeIgnoringResponse response =
                mVolumeChangeIgnoringResponsePoller.pollWithTimeout(VCPU_TIMEOUT_SECONDS,
                        DLog.LOG_ID_AUDIOMODESERVICE_2170);

        try {
            if (mAmmService.isAudioModeManagerStarted() && response != null) {
                AudioModeManager.ResultIgnoringVolumeChange resultIgnoringVolumeChange =
                        new AudioModeManager.ResultIgnoringVolumeChange();
                resultIgnoringVolumeChange.statusVolumeGroup =
                        response.getVolumeChangeIgnoringState();
                resultIgnoringVolumeChange.volumeGroup =
                        response.getVolumeChangeVolumeGroup();
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2171);
                mCallback.onSuccess(resultIgnoringVolumeChange);
            } else {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2172);
                mCallback.onFailure(
                        "Couldn't handle VolumeChangeIgnoringResponse: Timeout or "
                                + "InterruptException, or IllegalArgumentException");
            }
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2173, e);
        }
    }
}
