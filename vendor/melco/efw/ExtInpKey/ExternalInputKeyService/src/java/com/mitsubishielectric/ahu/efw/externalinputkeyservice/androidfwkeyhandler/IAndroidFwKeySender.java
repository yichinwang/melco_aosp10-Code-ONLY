/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice.androidfwkeyhandler;

/** This interface shall provide a way for sending key events to Android FW. */
public interface IAndroidFwKeySender {
    /** Send KeyPress event to Android FW. */
    void sendKeyPress(int key);
    /** Send KeyLongPress event to Android FW. */
    void sendKeyLongPress(int key);
    /** Send KeyRelease event to Android FW. */
    void sendKeyRelease(int key);
}
