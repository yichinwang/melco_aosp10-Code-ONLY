/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter;

/*
 * This interface shall provide a map with ExternalInputKeyDaemon key codes mapped to Android
 * KeyEvent codes.
 */
public interface IAndroidFwKeyConverter {
    /** Converts EIK AndroidFwKey to Android KeyCode */
    Integer toAndroidKeyCode(int keyCode);
}
