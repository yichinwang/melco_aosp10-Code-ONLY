/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey;

import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import java.util.HashMap;
import java.util.Map;

/**
 * This class serves to convert int value of key and key_value from ExternalInputKey into string
 * based on {@link EKeyAction} and {@link EKey} constants
 */
public final class EikConstantsToString {
    private static final Map<Integer, String> mKeyActions = new HashMap<>();
    private static final Map<Integer, String> mKeys = new HashMap<>();

    static {
        mKeyActions.put(EKeyAction.RELEASE, "RELEASE");
        mKeyActions.put(EKeyAction.PRESS, "PRESS");
        mKeyActions.put(EKeyAction.SHORT_PRESS, "SHORT_PRESS");
        mKeyActions.put(EKeyAction.LONG_PRESS, "LONG_PRESS");

        mKeys.put(EKey.BROWSE_ENTER, "BROWSE_ENTER");
        mKeys.put(EKey.SCREEN_OFF, "SCREEN_OFF");
        mKeys.put(EKey.TUNE_SCROLL, "TUNE_SCROLL");
        mKeys.put(EKey.SEEK_UP, "SEEK_UP");
        mKeys.put(EKey.SEEK_DOWN, "SEEK_DOWN");
        mKeys.put(EKey.PHONE_ANSWER, "PHONE_ANSWER");
        mKeys.put(EKey.PHONE_HANGUP, "PHONE_HANGUP");
        mKeys.put(EKey.MODE_ADVANCE, "MODE_ADVANCE");
        mKeys.put(EKey.VOICE_RECOGNITION, "VOICE_RECOGNITION");
        mKeys.put(EKey.PRESET, "PRESET");
        mKeys.put(EKey.RIGHT, "RIGHT");
        mKeys.put(EKey.LEFT, "LEFT");
        mKeys.put(EKey.OK, "OK");
    }

    /**
     * This method creates readable string of key action
     *
     * @param value, int value of EKeyAction
     */
    public static String keyActionToString(int value) {
        String result;
        if (mKeyActions.get(value) != null) {
            result = mKeyActions.get(value);
        } else {
            result = String.valueOf(value);
        }
        return result;
    }

    /**
     * This method creates readable string of key value
     *
     * @param key, EKey type
     */
    public static String keyToString(int key) {
        String result;
        if (mKeys.get(key) != null) {
            result = mKeys.get(key);
        } else {
            result = String.valueOf(key);
        }
        return result;
    }
}
