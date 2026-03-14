package com.mitsubishielectric.ahu.android.carplay;

import java.lang.Object;

public class CarPlayInputManager extends Object {

    public static final int GENERIC  = 5;
    public static final int INVALID  = 0;
    public static final int KNOB = 2;
    public static final int LIMITEDUI_JAPANMAPS  = 4;
    public static final int LIMITEDUI_MUSICLISTS = 3;
    public static final int LIMITEDUI_NONMUSICLISTS = 2;
    public static final int LIMITEDUI_SOFTKEYBOARD = 0;
    public static final int LIMITEDUI_SOFTPHONEKEYPAD = 1;
    public static final int MAX_GENERIC_HID = 10;
    public static final int MODE_CHARACTER = 1;
    public static final int MODE_DEFAULT = 0;
    public static final int MODE_DIAL = 4;
    public static final int MODE_SCROLL = 2;
    public static final int MODE_SCROLLCHAR = 3;
    public static final int PLAYKEYS = 3;
    public static final int TELKEYS = 4;
    public static final int TOUCHPAD = 6;
    public static final int TOUCHSCREEN = 1;

    public abstract static class InputDevice extends Object {
        protected CarPlayNative mNative = null;
        public abstract int getType();
    }

    private static CarPlayInputManager mInstance = null;
    private CarPlayTouchScreen screen = null;
    private CarPlayKnob knob = null;
    private CarPlayTelephoneKey telkey = null;
    private CarPlayPlayKey playKey = null;
    private CarPlayTouchPad touchPad = null;
    private CarPlayNative mNative = null;

    private CarPlayInputManager() {
        screen = new CarPlayTouchScreen();
        knob = new CarPlayKnob();
        telkey = new CarPlayTelephoneKey();
        playKey = new CarPlayPlayKey();
        touchPad = new CarPlayTouchPad();
        mNative = CarPlayNative.getInstance();
    }

    public static CarPlayInputManager getInstance() {
        if (mInstance == null)
            mInstance = new CarPlayInputManager();
        return mInstance;
    }

    public static final int BIT(int inputType) {
        return 1 << inputType;
    }

    public CarPlayTouchScreen getTouchScreen() {
        if (screen == null)
            screen = new CarPlayTouchScreen();
        return screen;
    }

    public CarPlayKnob getKnob() {
        if (knob == null)
            knob = new CarPlayKnob();
        return knob;
    }

    public CarPlayTelephoneKey getTelKey() {
        if (telkey == null)
            telkey = new CarPlayTelephoneKey();
        return telkey;
    }

    public CarPlayPlayKey getPlayKey() {
        if (playKey == null)
            playKey = new CarPlayPlayKey();
        return playKey;
    }

    public CarPlayTouchPad getTouchPad() {
        if (touchPad == null)
            touchPad = new CarPlayTouchPad();
        return touchPad;
    }

    /**
     * setLimitedUi.
     */
    public int setLimitedUi(boolean enable) throws java.lang.Exception {
        if (mNative != null) {
            return mNative.setLimitedUi(enable);
        } else {
            throw new Exception("mNative is null");
        }
    }

}
