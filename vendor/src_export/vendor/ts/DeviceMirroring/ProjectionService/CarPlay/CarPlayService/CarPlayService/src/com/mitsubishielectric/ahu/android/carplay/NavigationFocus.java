package com.mitsubishielectric.ahu.android.carplay;

import com.mitsubishielectric.ahu.android.carplay.CarPlayResourceManager.AppFocus;

public class NavigationFocus  extends CarPlayResourceManager.AppFocus {

    public NavigationFocus() {
        mNative = CarPlayNative.getInstance();
    }

    public  int release() throws java.lang.Exception {
        if (mNative != null)
            return mNative.appstate(CarPlayResourceManager.APPSTATE_TURNBYTURN, CarPlayResourceManager.SPEECH_INVALID, false);
        else
            throw new Exception("mNative is null");
    }

    public  int request() throws java.lang.Exception {
        if (mNative != null)
            return mNative.appstate(CarPlayResourceManager.APPSTATE_TURNBYTURN, CarPlayResourceManager.SPEECH_INVALID, true);
        else
            throw new Exception("mNative is null");
    }


}
