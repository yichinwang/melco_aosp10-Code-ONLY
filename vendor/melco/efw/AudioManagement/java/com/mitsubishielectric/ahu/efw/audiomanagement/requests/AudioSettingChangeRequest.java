/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService.VCPU_TIMEOUT_SECONDS;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.QueuePoller;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioSettingControlRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioSettingNotification;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

import java.util.concurrent.BlockingQueue;

/**
 * @see AudioModeManager#requestChangeAudioSetting(int, int, AudioModeManager.Callback)
 */
public final class AudioSettingChangeRequest implements Runnable {

    private final int mSetting;
    private final int mValue;
    private final IAudioModeServiceCallback mCallback;
    private final AmmService mAmmService;
    private final DLog mDLog;
    private final CpuComManager mCpuComManager;
    private final QueuePoller<AudioSettingNotification> mAudioSettingNotificationPoller;

    public AudioSettingChangeRequest(final int setting, final int value,
            final IAudioModeServiceCallback callback,
            final AmmService ammService,
            final DLog dLog,
            final CpuComManager cpuComManager,
            final BlockingQueue<AudioSettingNotification> audioSettingNotificationQueue) {
        mSetting = setting;
        mValue = value;
        mCallback = callback;
        mAmmService = ammService;
        mDLog = dLog;
        mCpuComManager = cpuComManager;
        mAudioSettingNotificationPoller = new QueuePoller<>(audioSettingNotificationQueue, dLog);
    }

    @Override
    public void run() {
        if (Thread.interrupted()) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21BE);
            try {
                mCallback.onFailure("AMM not started");
            } catch (RemoteException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21CB, e);
            }

            return;
        }
        AudioModeManager.AudioSettings audioSettings = mAmmService.getAudioSettings();

        try {
            if (audioSettings == null && !mAmmService.requestAudioSettingFromVCPU()) {
                mCallback.onFailure("Failed to get audio settings from V-CPU");
                return;
            }
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2054, e);
            return;
        }

        audioSettings = mAmmService.getAudioSettings();

        /* send AudioSettingControlRequest to V-CPU */
        try {
            if (audioSettings.isSettingAbsent(mSetting)) {
                throw new IllegalArgumentException(
                        String.format("Parameter [%d] not supported", mSetting));
            }
            AudioSettingControlRequest request = new AudioSettingControlRequest(mSetting,
                    mValue);
            request.sendCmd(mCpuComManager);
        } catch (IllegalArgumentException e) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2053);
            try {
                mCallback.onFailure(e.getMessage());
            } catch (RemoteException except) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2054, except);
            }
            return;
        }

        /* wait for a response with timeout */
        AudioSettingNotification notification = mAudioSettingNotificationPoller.pollWithTimeout(
                VCPU_TIMEOUT_SECONDS, DLog.LOG_ID_AUDIOMODESERVICE_2055);

        try {
            if (mAmmService.isAudioModeManagerStarted() && notification != null) {
                mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2056);
                mCallback.onSuccess();
                audioSettings.updateSetting(mSetting, mValue);
            } else {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2057);
                mCallback.onFailure(
                        "Couldn't handle AudioSettingNotification: Timeout or "
                                + "InterruptException, or IllegalArgumentException");
            }
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2058, e);
        }
    }
}
