/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceAudioSettingsCallback;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;

/**
 * Requests Audio Settings from V-CPU {@link AudioModeService#requestAudioSettingFromVCPU()}
 * and returns {@link AudioModeManager.AudioSettings} to AudioModeManager
 *
 * @see AudioModeManager#requestAudioSetting(AudioModeManager.Callback)
 */
public final class AudioSettingRequest implements Runnable {

    private final IAudioModeServiceAudioSettingsCallback mCallback;
    private final AmmService mAmmService;
    private final DLog mDLog;

    public AudioSettingRequest(final IAudioModeServiceAudioSettingsCallback callback,
            final AmmService ammService,
            final DLog dLog) {
        mCallback = callback;
        mAmmService = ammService;
        mDLog = dLog;
    }

    @Override
    public void run() {
        if (Thread.interrupted()) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_21BF);
            try {
                mCallback.onFailure("AMM not started");
            } catch (RemoteException e) {
                mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21CC, e);
            }

            return;
        }
        try {
            if (mAmmService.requestAudioSettingFromVCPU()) {
                mCallback.onSuccess(mAmmService.getAudioSettings());
            } else {
                mCallback.onFailure("Failed to get audio settings from V-CPU");
            }
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_2049, e);
        }
    }
}
