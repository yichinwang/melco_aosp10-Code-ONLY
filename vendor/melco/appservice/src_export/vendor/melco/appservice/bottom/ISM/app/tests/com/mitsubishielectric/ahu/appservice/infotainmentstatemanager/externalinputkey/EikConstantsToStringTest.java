/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey.EikConstantsToString.keyActionToString;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey.EikConstantsToString.keyToString;
import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

public class EikConstantsToStringTest {
    private static final Map<Integer, String> mKeyActions = new HashMap<>();
    private static final Map<Integer, String> mKeys = new HashMap<>();
    private EikConstantsToString mEikConstantsToString;

    @Before
    public void setUp() {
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

        mEikConstantsToString = new EikConstantsToString();
    }

    @Test
    public void convertKeyToString() {
        for (Integer i : mKeys.keySet()) {
            assertEquals(mKeys.get(i), keyToString(i));
        }

        assertEquals("20", keyToString(20)); // default case
    }

    @Test
    public void convertKeyActionToString() {
        for (Integer i : mKeyActions.keySet()) {
            assertEquals(mKeyActions.get(i), keyActionToString(i));
        }

        assertEquals("20", keyActionToString(20)); // default case
    }
}
