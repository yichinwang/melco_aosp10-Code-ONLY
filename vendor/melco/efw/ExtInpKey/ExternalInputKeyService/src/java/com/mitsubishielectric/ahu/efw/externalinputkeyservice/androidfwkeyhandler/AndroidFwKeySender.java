/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice.androidfwkeyhandler;

import static com.mitsubishielectric.ahu.efw.externalinputkeyservice.ExternalInputKeyServiceLog.EIKS;

import android.os.SystemClock;
import android.view.InputDevice;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.ExternalInputKeyServiceLog.LogID;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** This class is responsible for sending key events to Android FW. */
public final class AndroidFwKeySender implements IAndroidFwKeySender {
    private final IInputManagerKeyInjector mInputManagerKeyInjector;

    public AndroidFwKeySender(IInputManagerKeyInjector inputManagerKeyInjector) {
        mInputManagerKeyInjector =
                Objects.requireNonNull(
                        inputManagerKeyInjector,
                        "EIK. AndroidFwKeySender. inputManagerKeyInjector is null");
    }

    @Override
    public void sendKeyPress(int key) {
        int inputSource = InputDevice.SOURCE_KEYBOARD;
        long now = SystemClock.uptimeMillis();

        MLog.i(EIKS, LogID.AndroidFwKeySender_SendKeyPress_SendPressEventToAndroid, key);
        injectKeyEvent(
                new KeyEvent(
                        now,
                        now,
                        KeyEvent.ACTION_DOWN,
                        key,
                        0,
                        0,
                        KeyCharacterMap.VIRTUAL_KEYBOARD,
                        0,
                        0,
                        inputSource));
    }

    @Override
    public void sendKeyLongPress(int key) {
        int inputSource = InputDevice.SOURCE_KEYBOARD;
        long now = SystemClock.uptimeMillis();

        MLog.i(EIKS, LogID.AndroidFwKeySender_SendKeyLongPress_SendLongPressEventToAndroid, key);
        injectKeyEvent(
                new KeyEvent(
                        now,
                        now,
                        KeyEvent.ACTION_DOWN,
                        key,
                        1,
                        0,
                        KeyCharacterMap.VIRTUAL_KEYBOARD,
                        0,
                        KeyEvent.FLAG_LONG_PRESS,
                        inputSource));
    }

    @Override
    public void sendKeyRelease(int key) {
        int inputSource = InputDevice.SOURCE_KEYBOARD;
        long now = SystemClock.uptimeMillis();

        MLog.i(EIKS, LogID.AndroidFwKeySender_SendKeyRelease_SendKeyReleaseEventToAndroid, key);
        injectKeyEvent(
                new KeyEvent(
                        now,
                        now,
                        KeyEvent.ACTION_UP,
                        key,
                        0,
                        0,
                        KeyCharacterMap.VIRTUAL_KEYBOARD,
                        0,
                        0,
                        inputSource));
    }

    private void injectKeyEvent(KeyEvent event) {
        mInputManagerKeyInjector.injectKeyEvent(event);
    }
}
