package com.mitsubishielectric.ahu.android.carplay;

import com.mitsubishielectric.ahu.android.carplay.CarPlayResourceManager.AppFocus;

public class VoiceFocus extends CarPlayResourceManager.AppFocus {

    public VoiceFocus() {
        mNative = CarPlayNative.getInstance();
    }

    @Override
    public int request() throws java.lang.Exception {
        if (mNative != null)
            return mNative.appstate(CarPlayResourceManager.APPSTATE_SPEECH, CarPlayResourceManager.SPEECH_NONE, true);
        else
            throw new Exception("mNative is null");
    }

    public int request(int initialSpeechMode) throws java.lang.Exception {
        if (mNative != null)
            return mNative.appstate(CarPlayResourceManager.APPSTATE_SPEECH, initialSpeechMode, true);
        else
            throw new Exception("mNative is null");
    }

    public int changeMode(int speechMode) throws java.lang.Exception {
        if (mNative != null)
            return mNative.appstate(CarPlayResourceManager.APPSTATE_SPEECH, speechMode, true);
        else
            throw new Exception("mNative is null");
    }

    @Override
    public int release() throws java.lang.Exception {
        if (mNative != null)
            return mNative.appstate(CarPlayResourceManager.APPSTATE_SPEECH, CarPlayResourceManager.SPEECH_NONE, false);
        else
            throw new Exception("mNative is null");
    }

}
