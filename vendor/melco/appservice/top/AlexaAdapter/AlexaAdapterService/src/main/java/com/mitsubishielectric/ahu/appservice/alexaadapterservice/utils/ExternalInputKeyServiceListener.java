/**
 * @file        ExternalInputKeyServiceListener.java
 * ExternalInputKeyServiceListener is used to receive ExternalKeyInput events.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;

/**
 * ExternalInputKeyServiceListener class used to receive ExternalKeyInput events.
 */
public class ExternalInputKeyServiceListener  extends IExternalInputKeyServiceListener.Stub {
    /**
     * Member variable to keep the EIK Service single listener object.
     */
    private IExternalInputKeyServiceListener mListener;

    /**
     * Default constructor
     */
    public ExternalInputKeyServiceListener() {
        //Empty constructor
    }

    /**
     * Method to register EIK Service callback listener
     */
    public void registerEikServiceCallbackListener(IExternalInputKeyServiceListener listener) {
        mListener = listener;
    }

    /**
     * Listener method for getting external input key press notifications.
     * @param key      : Pressed key name.
     * @param value    : Pressed key action.
     * @param priority : pressed key priority.
     */
    @Override
    public void onKeyCB(int key, int value, int priority) {
        if (mListener != null) {
            mListener.onKeyEvent(key, value, priority);
        }
    }

    /**
     * Listener method for getting external input long key press notifications.
     * @param key : Pressed key name.
     */
    @Override
    public void onKeyLongPressCB(int key) {
        if (mListener != null) {
            mListener.onKeyLongPressEvent(key);
        }
    }

    /**
     * Listener method for getting external input short key press notifications.
     * @param key : Pressed key name.
     */
    @Override
    public void onKeyShortPressCB(int key) {
        // API is not needed in short key press.
    }

    /**
     * IExternalInputKeyServiceListener class used to receive ExternalKeyInput events.
     */
    public interface IExternalInputKeyServiceListener {
        /**
         * Listener method for getting external input key press notifications.
         * @param key      : Pressed key name.
         * @param value    : Pressed key action.
         * @param priority : pressed key priority.
         */
        void onKeyEvent(int key, int value, int priority);

        /**
         * Listener method for getting external input long key press notifications.
         * @param key : Pressed key name.
         */
        void onKeyLongPressEvent(int key);
    }
}
