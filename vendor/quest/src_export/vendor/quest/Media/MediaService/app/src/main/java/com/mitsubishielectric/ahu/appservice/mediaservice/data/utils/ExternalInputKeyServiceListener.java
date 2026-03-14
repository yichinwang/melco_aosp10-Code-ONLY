/**
 * @file        ExternalInputKeyServiceListener.java
 * @brief       ExternalInputKeyServiceListener is used to receive ExternalKeyInput events.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief ExternalInputKeyServiceListener class used to receive ExternalKeyInput events.
 */
public class ExternalInputKeyServiceListener extends IExternalInputKeyServiceListener.Stub {

    /**
     * Member variable to keep the EIK Service single listener object.
     */
    private IExternalInputKeyServiceListener mListener;

    /**
     * @brief Default constructor
     */
    public ExternalInputKeyServiceListener() {
        //Empty constructor
    }

    /**
     * @brief Method to register EIK Service callback listener
     */
    public void registerEikServiceCallbackListener(IExternalInputKeyServiceListener listener) {
        TraceLog.entryLog();
        mListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Listener method for getting external input key press notifications.
     * @param key      : Pressed key name.
     * @param value    : Pressed key action.
     * @param priority : pressed key priority.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void onKeyCB(int key, int value, int priority) throws RemoteException {
        TraceLog.entryLog();
        if (mListener != null) {
            mListener.onKeyEvent(key, value, priority);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Listener method for getting external input long key press notifications.
     * @param key : Pressed key name.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void onKeyLongPressCB(int key) throws RemoteException {
        TraceLog.entryLog();
        if (mListener != null) {
            mListener.onKeyLongPressEvent(key);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Listener method for getting external input short key press notifications.
     * @param key : Pressed key name.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void onKeyShortPressCB(int key) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief IExternalInputKeyServiceListener class used to receive ExternalKeyInput events.
     */
    public interface IExternalInputKeyServiceListener {
        /**
         * @brief Listener method for getting external input key press notifications.
         * @param key      : Pressed key name.
         * @param value    : Pressed key action.
         * @param priority : pressed key priority.
         * @throws RemoteException : Throws when binder remote-invocation fails.
         */
        void onKeyEvent(int key, int value, int priority) throws RemoteException;

        /**
         * @brief Listener method for getting external input long key press notifications.
         * @param key : Pressed key name.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        void onKeyLongPressEvent(int key) throws RemoteException;
    }
}
