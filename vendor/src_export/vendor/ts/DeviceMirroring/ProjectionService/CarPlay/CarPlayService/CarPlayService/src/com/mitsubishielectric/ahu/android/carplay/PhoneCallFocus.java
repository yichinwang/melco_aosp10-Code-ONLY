package com.mitsubishielectric.ahu.android.carplay;

import com.mitsubishielectric.ahu.android.carplay.CarPlayResourceManager.AppFocus;


public class PhoneCallFocus extends CarPlayResourceManager.AppFocus {
    public PhoneCallFocus() {
        mNative = CarPlayNative.getInstance();
    }

    public  int release() throws java.lang.Exception {
        if (mNative != null)
            return mNative.appstate(CarPlayResourceManager.APPSTATE_PHONECALL, CarPlayResourceManager.SPEECH_INVALID, false);
        else
            throw new Exception("mNative is null");
    }
    public  int request() throws java.lang.Exception {
        if (mNative != null)
            return mNative.appstate(CarPlayResourceManager.APPSTATE_PHONECALL, CarPlayResourceManager.SPEECH_INVALID, true);
        else
            throw new Exception("mNative is null");
    }
}
