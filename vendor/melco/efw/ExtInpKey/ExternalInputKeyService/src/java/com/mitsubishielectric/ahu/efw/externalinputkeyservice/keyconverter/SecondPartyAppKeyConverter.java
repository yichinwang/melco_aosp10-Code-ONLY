/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter;

import java.util.HashMap;
import java.util.Map;

public final class SecondPartyAppKeyConverter implements ISecondPartyAppKeyConverter {
    private final Map<Integer, Integer> mSecondPartyAppKeyMap = new HashMap<>();

    public SecondPartyAppKeyConverter() {
        //         mSecondPartyAppKeyMap.put(SecondPartyAppKey.OFF_HOOK,
        // KeyEvent.KEYCODE_STRG_REMO_HANGUP_BACK);
    }

    @Override
    public Integer toAndroidKeyCode(int key) {
        if (mSecondPartyAppKeyMap.containsKey(key)) {
            return mSecondPartyAppKeyMap.get(key);
        } else {
            return null;
        }
    }
}
