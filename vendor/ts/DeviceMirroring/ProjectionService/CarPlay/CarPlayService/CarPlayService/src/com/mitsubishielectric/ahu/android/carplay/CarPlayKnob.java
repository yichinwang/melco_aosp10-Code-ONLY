package com.mitsubishielectric.ahu.android.carplay;

import com.mitsubishielectric.ahu.android.carplay.CarPlayInputManager.InputDevice;

public class CarPlayKnob extends CarPlayInputManager.InputDevice {

    public static final int KEY_BACK = 3;
    public static final int KEY_HOME = 2;
    public static final int KEY_SELECT = 1;
    public static final int TURNLEFT = -1;
    public static final int TURNRIGHT = 1;

    public CarPlayKnob() {
        mNative = CarPlayNative.getInstance();
    }


    @Override
    public  int getType() {
        int type = CarPlayInputManager.KNOB;
        return type;
    }

    public int sendInput(int knobKey, int x, int y, int wheelMovement)
    throws java.lang.Exception {
        if (mNative != null)
            return mNative.inputKnob(knobKey, x, y, wheelMovement);
        else
            throw new Exception("mNative is null");
    }

    /**
     * knobTurnLeft.
     * @throws Exception when this exceptional condition happens.
     */
    public void knobTurnLeft() throws java.lang.Exception {
        if (mNative != null) {
            mNative.inputKnob(0, 0, 0, TURNLEFT);
        } else {
            throw new Exception("mNative is null");
        }
    }

    /**
     * knobTurnRight.
     * @throws Exception when this exceptional condition happens.
     */
    public void knobTurnRight() throws java.lang.Exception {
        if (mNative != null) {
            mNative.inputKnob(0, 0, 0, TURNRIGHT);
        } else {
            throw new Exception("mNative is null");
        }
    }

    /**
     * knobSelect.
     * @param isPreed press: true release: false
     * @throws Exception when this exceptional condition happens.
     */
    public void knobSelect(boolean isPreed) throws java.lang.Exception {
        if (mNative != null) {
            if (isPreed) {
                mNative.inputKnob(KEY_SELECT, 0, 0, 0);
            } else {
                mNative.inputKnob(0, 0, 0, 0);
            }
        } else {
            throw new Exception("mNative is null");
        }
    }
}
