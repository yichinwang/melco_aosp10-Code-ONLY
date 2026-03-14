package com.mitsubishielectric.ahu.android.carplay;

import com.mitsubishielectric.ahu.android.carplay.CarPlayInputManager.InputDevice;

public class CarPlayTouchScreen extends CarPlayInputManager.InputDevice {

    public static final boolean EVENT_MOVED = true;
    public static final boolean EVENT_RELEASED = false;
    public static final boolean EVENT_TOUCHED = true;
    private CarPlayNative mNative = null;
    public  CarPlayTouchScreen() {
        mNative = CarPlayNative.getInstance();
    }
    @Override
    public  int getType() {
        int type = CarPlayInputManager.TOUCHSCREEN;
        return type;
    }

    public int sendInput(int x, int y, boolean pressed) throws java.lang.Exception {
        if (mNative != null)
            return mNative.inputTouch(x, y, pressed);
        else
            throw new Exception("mNative is null");
    }

    public int translateX(int x, int startCoordinate, int endCoordinate) {
        int ret = 0;
        return ret;
    }

    public int translateY(int y, int startCoordinate, int endCoordinate) {
        int ret = 0;
        return ret;
    }


    public static final class Touch extends java.lang.Object {
        public Touch(int x, int y, boolean touch) {
            mX = x;
            mY = y;
            mTouch = touch;
        }

        public int mX;
        public int mY;
        public boolean mTouch;
    }

}
