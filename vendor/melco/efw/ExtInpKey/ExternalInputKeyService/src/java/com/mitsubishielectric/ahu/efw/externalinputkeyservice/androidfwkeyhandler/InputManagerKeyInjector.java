/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice.androidfwkeyhandler;

import android.hardware.input.InputManager;
import android.view.KeyEvent;

/** This class is a wrapper around InputManager to send a key event to Android FW. */
public final class InputManagerKeyInjector implements IInputManagerKeyInjector {
    @Override
    public void injectKeyEvent(KeyEvent event) {
        InputManager.getInstance()
                .injectInputEvent(event, InputManager.INJECT_INPUT_EVENT_MODE_WAIT_FOR_FINISH);
    }
}
