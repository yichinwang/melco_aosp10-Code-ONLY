package com.mitsubishielectric.ahu.android.carplay;

import com.mitsubishielectric.ahu.android.carplay.CarPlayInputManager.InputDevice;

public class CarPlayTelephoneKey extends CarPlayInputManager.InputDevice {

    public static final int KEY_0 = 5;
    public static final int KEY_1 = 6;
    public static final int KEY_2 = 7;
    public static final int KEY_3 = 8;
    public static final int KEY_4 = 9;
    public static final int KEY_5 = 10;
    public static final int KEY_6 = 11;
    public static final int KEY_7 = 12;
    public static final int KEY_8 = 13;
    public static final int KEY_9 = 14;
    public static final int KEY_DELETE = 0;
    public static final int KEY_DROP = 3;
    public static final int KEY_FLASH = 2;
    public static final int KEY_HOOKSWITCH = 1;
    public static final int KEY_MUTE = 4;
    public static final int KEY_POUND = 16;
    public static final int KEY_STAR = 15;

    public CarPlayTelephoneKey() {
        mNative = CarPlayNative.getInstance();
    }

    @Override
    public  int getType() {
        int type = CarPlayInputManager.TELKEYS;
        return type;
    }

    public int sendInput(int key, boolean pressed) throws java.lang.Exception {
        if (mNative != null)
            return mNative.inputTelKeys(key, pressed);
        else
            throw new Exception("mNative is null");
    }


}
