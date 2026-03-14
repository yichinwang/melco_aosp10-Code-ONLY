/**
 * @file        AlexaPhoneListener.java.java
 * Class used to send phone application relates actions.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import androidx.annotation.NonNull;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Class used to send phone application relates actions.
 */
public class AlexaPhoneListener extends IAlexaPhoneListener.Stub {

    /**
     * Instance of AlexaAdapter phone listeners.
     */
    @NonNull
    private final List<IAlexaAdapterPhoneListener> mAlexaAdapterPhoneListeners = new CopyOnWriteArrayList<>();

    /**
     * Constructor for alexa  phone listener.
     */
    public AlexaPhoneListener() {
        // Empty constructor.
    }

    /**
     * Method used to add new phone listener.
     * @param listener : listener object.
     */
    public void addPhoneListener(IAlexaAdapterPhoneListener listener) {
        synchronized (mAlexaAdapterPhoneListeners) {
            if (listener != null) {
                mAlexaAdapterPhoneListeners.add(listener);
            }
        }
    }

    /**
     * Method used to remove phone listener.
     * @param listener : listener object.
     */
    public void removePhoneListener(IAlexaAdapterPhoneListener listener) {
        synchronized (mAlexaAdapterPhoneListeners) {
            mAlexaAdapterPhoneListeners.remove(listener);
        }
    }

    /**
     * Method to check if media item list is empty or not.
     * @return true of media list is empty or not.
     */
    public boolean isPhoneListEmpty() {
        return mAlexaAdapterPhoneListeners.isEmpty();
    }
}
