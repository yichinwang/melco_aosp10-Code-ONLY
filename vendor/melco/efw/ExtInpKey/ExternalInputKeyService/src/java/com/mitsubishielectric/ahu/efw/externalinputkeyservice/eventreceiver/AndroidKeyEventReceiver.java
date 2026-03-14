/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice.eventreceiver;

import static com.mitsubishielectric.ahu.efw.externalinputkeyservice.ExternalInputKeyServiceLog.EIKS;
import static com.mitsubishielectric.ahu.efw.externalinputkeyservice.ExternalInputKeyServiceLog.LogID;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.view.KeyEvent;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.ExternalInputKeyService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * This class receives unhandled SecondPartyApp key events from Android FW. This receiver registered
 * for explicit intent, it means that new AndroidKeyEventReceiver will be created each time when the
 * explicit intent received.
 */
public final class AndroidKeyEventReceiver extends BroadcastReceiver {

    private static final String mIntentExtrasKey = "KeyEvent";

    private List<IAndroidEventNotificationListener> mListeners;

    public AndroidKeyEventReceiver() {
        mListeners = Collections.emptyList();
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        MLog.d(EIKS, LogID.AndroidKeyEventReceiver_onReceive_Enter);
        if (intent.hasExtra(mIntentExtrasKey)) {
            KeyEvent event = intent.getParcelableExtra(mIntentExtrasKey);
            MLog.i(
                    EIKS,
                    LogID.AndroidKeyEventReceiver_onReceive_ReceivedUnhandledEventFromAndroid,
                    event.getKeyCode());

            mListeners =
                    new ArrayList<>(ExternalInputKeyService.getAndroidEventNotificationListener());
            if (!mListeners.isEmpty()) {
                MLog.i(EIKS, LogID.AndroidKeyEventReceiver_onReceive_NotifyAndroidEventListeners);
                for (IAndroidEventNotificationListener listener : mListeners) {
                    listener.onEvent(event);
                }
            } else {
                MLog.w(
                        EIKS,
                        LogID.AndroidKeyEventReceiver_onReceive_ListOfAndroidEventListenersIsEmpty);
            }
        } else {
            MLog.w(EIKS, LogID.AndroidKeyEventReceiver_UnexpectedEventReceivedFromAndroid);
        }
        MLog.d(EIKS, LogID.AndroidKeyEventReceiver_onReceive_Exit);
    }
}
