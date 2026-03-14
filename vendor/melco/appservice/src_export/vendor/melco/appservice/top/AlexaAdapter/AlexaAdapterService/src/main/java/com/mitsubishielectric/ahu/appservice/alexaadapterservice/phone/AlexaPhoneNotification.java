/**
 * @file        AlexaPhoneNotification.java
 * Interface used to to send data to send broadcast to alexa phone application.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.phone;

import android.os.RemoteCallbackList;

/**
 * Interface used to to send data to send broadcast to alexa phone application.
 */

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaPhoneListener;

/**
 * Interface used to to send data to send broadcast to alexa phone application.
 */

public class AlexaPhoneNotification implements IAlexaPhoneNotification {

    /**
     * Variable to store the list of alexa app listeners.
     */
    private final RemoteCallbackList<IAlexaPhoneListener> mIAlexaPhoneListeners = new RemoteCallbackList<>();

    /**
     * Method to register alexa phone listener.
     * @param listener : listener
     */
    public void registerAlexaPhoneListener(IAlexaPhoneListener listener) {
        mIAlexaPhoneListeners.register(listener);
    }

    /**
     * Method to un-register alexa phone listener.
     * @param listener : listener
     */
    public void unRegisterAlexaPhoneListener(IAlexaPhoneListener listener) {
        mIAlexaPhoneListeners.unregister(listener);
    }
}
