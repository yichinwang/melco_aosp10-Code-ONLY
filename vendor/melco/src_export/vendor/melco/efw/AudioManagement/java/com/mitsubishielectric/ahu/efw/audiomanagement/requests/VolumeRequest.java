/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService.VCPU_TIMEOUT_SECONDS;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceVolumeInfoCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.QueuePoller;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeGettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeGettingResponse;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

import java.util.concurrent.BlockingQueue;

/**
 * Requests Volume Info from V-CPU
 *
 * @see AudioModeManager#requestVolume(AudioModeManager.Callback)
 */
public final class VolumeRequest implements Runnable {

    private final IAudioModeServiceVolumeInfoCallback mCallback;
    private final CpuComManager mCpuComManager;
    private final QueuePoller<VolumeGettingResponse> mVolumeGettingResponsePoller;
    private final DLog mDLog;
    private final AmmService mAmmService;

    public VolumeRequest(final IAudioModeServiceVolumeInfoCallback callback,
            final CpuComManager cpuComManager,
            final BlockingQueue<VolumeGettingResponse> volumeGettingResponseQueue,
            final DLog dLog, final AmmService ammService) {

        mCallback = callback;
        mCpuComManager = cpuComManager;
        mVolumeGettingResponsePoller = new QueuePoller<>(volumeGettingResponseQueue, dLog);
        mDLog = dLog;
        mAmmService = ammService;
    }

    @Override
    public void run() {
        if (Thread.interrupted()) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21C9);
            try {
                mCallback.onFailure("AMM not started");
            } catch (RemoteException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21D1, e);
            }
            return;
        }
        /* send VolumeGettingRequest */
        VolumeGettingRequest request = new VolumeGettingRequest();
        request.sendCmd(mCpuComManager);

        /* wait for a response with timeout */
        VolumeGettingResponse response =
                mVolumeGettingResponsePoller.pollWithTimeout(VCPU_TIMEOUT_SECONDS,
                        DLog.LOG_ID_AUDIOMODESERVICE_2042);

        try {
            if (mAmmService.isAudioModeManagerStarted() && response != null) {
                AudioModeManager.VolumeInfo volumeInfo = new AudioModeManager.VolumeInfo();
                volumeInfo.volume = new int[5];
                volumeInfo.volume[0] = response.getVolumeLevelEntertainment();
                volumeInfo.volume[1] = response.getVolumeLevelNavi();
                volumeInfo.volume[2] = response.getVolumeLevelTel();
                volumeInfo.volume[3] = response.getVolumeLevelVR();
                volumeInfo.volume[4] = response.getVolumeLevelRingtone();
                volumeInfo.currentVolumeGroup = response.getVolumeGroup();
                mCallback.onSuccess(volumeInfo);
            } else {
                mCallback.onFailure(
                        "Couldn't handle VolumeGettingResponse: Timeout or "
                                + "InterruptException, or IllegalArgumentException");
            }
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2043, e);
        }
    }
}
