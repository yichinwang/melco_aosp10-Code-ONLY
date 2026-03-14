/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice.androidfwkeyhandler;

import android.view.KeyEvent;

/** This interface shall provide a wrapper around InputManager to send a key event to Android FW. */
public interface IInputManagerKeyInjector {
    /** Inject a Key event to Android FW. */
    void injectKeyEvent(KeyEvent event);
}
