/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice.eventreceiver;

import static com.mitsubishielectric.ahu.efw.externalinputkeyservice.ExternalInputKeyServiceLog.EIKS;
import static com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.KeyPressType.LONG_PRESS_EVENT;
import static com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.KeyPressType.PRESS_EVENT;
import static com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.KeyPressType.RELEASE_EVENT;

import android.view.KeyEvent;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.ExternalInputKeyServiceLog.LogID;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.IExternalInputKeyServiceImpl;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.HashMap;
import java.util.Map;

// import static
// com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.SecondPartyAppKey.OFF_HOOK;

/** This class notifies EIK daemon about unhandled SecondPartyApp event received from AndroidFW. */
public final class AndroidKeyEventNotificationListener
        implements IAndroidEventNotificationListener {

    private final IExternalInputKeyServiceImpl mServiceImpl;

    private Map<Integer, Integer> mSecondPartyKeyMap = new HashMap<>();

    public AndroidKeyEventNotificationListener(IExternalInputKeyServiceImpl serviceImpl) {
        mServiceImpl = serviceImpl;
        //        mSecondPartyKeyMap.put(KeyEvent.KEYCODE_STRG_REMO_HANGUP_BACK, OFF_HOOK);
    }

    @Override
    public void onEvent(KeyEvent event) {
        final int keyCode = event.getKeyCode();
        final int actions = event.getAction();
        int value = 0;
        MLog.i(EIKS, LogID.AndroidKeyListener_onEvent_Enter, keyCode, actions);

        if (actions == KeyEvent.ACTION_UP) {
            value = RELEASE_EVENT;
        } else if (actions == KeyEvent.ACTION_DOWN) {
            if (event.isLongPress()) {
                value = LONG_PRESS_EVENT;
            } else {
                value = PRESS_EVENT;
            }
        }

        if (mSecondPartyKeyMap.containsKey(keyCode)) {
            MLog.i(EIKS, LogID.AndroidKeyListener_onEvent_requestEventProcessing, keyCode, value);
            mServiceImpl.requestKeyEventProcessing(mSecondPartyKeyMap.get(keyCode), value);
        }
        MLog.i(EIKS, LogID.AndroidKeyListener_onEvent_Exit);
    }
}
