package com.mitsubishielectric.ahu.android.carplay;

import com.mitsubishielectric.ahu.android.carplay.CarPlayInputManager.InputDevice;

public class CarPlayPlayKey extends CarPlayInputManager.InputDevice {

    public static final int KEY_PLAY = 0;
    public static final int KEY_PAUSE = 1;
    public static final int KEY_NEXTTRACK = 2;
    public static final int KEY_PREVTRACK = 3;
    public static final int KEY_PLAYPAUSE = 4;
    public static final int KEY_ACHOME = 5;
    public static final int KEY_ACBACK = 6;
    public static final int KEY_ACNAVI = 7;

    public CarPlayPlayKey() {
        mNative = CarPlayNative.getInstance();
    }

    @Override
    public  int getType() {
        int type = CarPlayInputManager.PLAYKEYS;
        return type;
    }

    public int sendInput(int key, boolean pressed) throws java.lang.Exception {
        if (mNative != null)
            return mNative.inputKeys(key, pressed);
        else
            throw new Exception("mNative is null");
    }



}
