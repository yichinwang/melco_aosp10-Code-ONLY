/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter;

import java.util.HashMap;
import java.util.Map;

/*
 * This class holds a map with ExternalInputKeyDaemon key codes mapped to Android KeyEvent codes.
 */
public final class AndroidFwKeyConverter implements IAndroidFwKeyConverter {
    private final Map<Integer, Integer> mAndroidKeyMap = new HashMap<>();

    public AndroidFwKeyConverter() {
        // mAndroidKeyMap.put(AndroidFwKey.HOME, KeyEvent.KEYCODE_HOME);
    }

    public Integer toAndroidKeyCode(int keyCode) {
        if (mAndroidKeyMap.containsKey(keyCode)) {
            return mAndroidKeyMap.get(keyCode);
        } else {
            return null;
        }
    }
}
