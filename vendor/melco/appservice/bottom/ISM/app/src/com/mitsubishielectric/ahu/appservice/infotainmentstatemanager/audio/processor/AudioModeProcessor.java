/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.audio.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.AMP_NEW_AU_MODE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAudioModeNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class AudioModeProcessor
        implements IAudioModeNotificationProcessor, IVcpuActivationTypeListener {

    private final List<IAudioModeProcessorListener> mListeners = new ArrayList<>();
    private EAudioMode mLastMode = null;
    private EVcpuActivationType mVcpuType;

    public void addListener(IAudioModeProcessorListener listener) {
        mListeners.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. AudioModeProcessor" + "(): IAudioModeProcessorListener is NULL."));
    }

    @Override
    public synchronized void onAudioModeNotification(EAudioMode mode) {
        if (mVcpuType != EVcpuActivationType.PBL && mode != mLastMode) {
            MLog.i(ISM_FUNCTION_ID, AMP_NEW_AU_MODE, mode.toString());

            mLastMode = mode;
            for (IAudioModeProcessorListener listener : mListeners) {
                listener.onStateChanged(mode);
            }
        }
    }

    @Override
    public synchronized void onVcpuActivationTypeChanged(EVcpuActivationType vcpuActivationType) {
        if (vcpuActivationType == EVcpuActivationType.PBL) {
            onAudioModeNotification(EAudioMode.Off);
            mVcpuType = vcpuActivationType;
        }
    }
}
