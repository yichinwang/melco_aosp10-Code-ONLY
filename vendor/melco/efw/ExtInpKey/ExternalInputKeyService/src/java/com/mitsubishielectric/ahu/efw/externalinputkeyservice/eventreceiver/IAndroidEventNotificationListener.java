/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice.eventreceiver;

import android.view.KeyEvent;

/** This interface is intended for notify internal listeners about KeyEvent notification */
public interface IAndroidEventNotificationListener {

    /**
     * Method to be called when KeyEvent notification has been received
     *
     * @param event
     */
    void onEvent(KeyEvent event);
}
