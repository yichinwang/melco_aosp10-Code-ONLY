package com.mitsubishielectric.ahu.android.carplay;

import com.mitsubishielectric.ahu.android.carplay.CarPlayInputManager.InputDevice;

public class CarPlayTouchPad extends CarPlayInputManager.InputDevice {

    public CarPlayTouchPad() {
        mNative = CarPlayNative.getInstance();
    }

    @Override
    public  int getType() {
        int type = CarPlayInputManager.TOUCHPAD;
        return type;
    }


    public int sendInput(int x, int y, boolean touched) throws java.lang.Exception {
        return 0;
    }

}
