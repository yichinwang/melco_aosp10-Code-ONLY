/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.voicerecognitionmanagerlib;

import com.mitsubishielectric.ahu.appservice.fcavoicerecognitionserviceinterface.IVoiceRecognitionService;

import com.fca.uconnect.managers.IVoiceRecognitionManager;

import java.util.HashMap;

public final class VoiceRecognitionManager implements IVoiceRecognitionManager {

    private final String mVersion = "3.1";

    private final IVoiceRecognitionService mService;

    public VoiceRecognitionManager(IVoiceRecognitionService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return mVersion;
    }

    public boolean getProjectionStatus() {
        return true;
    }

    public long getNumTTSMessageReceived() {
        return 0;
    }

    public long getTTSMessageInitiated() {
        return 0;
    }

    public boolean getVRStatus() {
        return true;
    }

    public HashMap<String,VRSessionStatus> getExtDeviceVRStatus() {
        return null;
    }

    public VRSessionStatus getOnBoardVRStatus() {
        return null;
    }

    public boolean registerVoiceRecognitionCallback(FCAIVoiceRecognitionCallback callback) {
        return true;
    }

    public boolean unregisterVoiceRecognitionCallback(FCAIVoiceRecognitionCallback callback) {
        return true;
    }
}
