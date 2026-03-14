/**
 * @file      ServiceExternalInputKeyListener.java
 * @brief     This class contains radio service external input key event listener implementation.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Arjun M R
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import android.os.Bundle;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for ServiceExternalInputKeyListener class.
 *        Contains the implementations for listening the external input key events from Service.
 */
public class ServiceExternalKeyListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Variable to store object of ServiceEventHandler.
     */
    private ServiceEventHandler mServiceEventHandler;

    private final IExternalInputKeyCallback mExternalInputKeyCallback = new
            IExternalInputKeyCallback.Stub() {

        /**
         * @brief Function to get the listener of external input key for preset.
         * @param key                  : ExternalInputKey value of key.
         * @throws RemoteException     : Thrown when binder remote-invocation fails.
         */
        @Override
        public void onPresetHardKeyPress(int key) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.DEBUG, RadioConstants.TAG, "Preset HardKey pressed key: " + key);
            presetBundle(key);
            TraceLog.exitLog();
        }

        /**
         * @brief     Function to get the listener of screen off/on pressed.
         * @param     screenStatus : screen status , screen on/off
         * @exception RemoteException : thrown when binder remote-invocation fails.
         */
        @Override
        public void onScreenOnOFF(boolean screenStatus) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.DEBUG, RadioConstants.TAG, "Screen off/on event listened");
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_SCREEN_ON_OFF, screenStatus);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }
    };

    private final ISiriusxmExternalInputKeyCallback  mSiriusxmExternalInputKeyCallback =
            new ISiriusxmExternalInputKeyCallback.Stub() {

        /**
         * @brief Function to get the listener of screen on/off event.
         * @param screenStatus : Screen on/off status.
         * @throws RemoteException : thrown when binder remote-invocation fails.
         */
        @Override
        public void onScreenOnOFF(boolean screenStatus) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.DEBUG, RadioConstants.TAG, "Screen off/on event listened");
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_SCREEN_ON_OFF, screenStatus);
            mServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Function to get the listener of external input key for preset.
         * @param key                  : ExternalInputKey value of key.
         * @throws RemoteException     : Thrown when binder remote-invocation fails.
         */
        @Override
        public void onPresetHardKeyPress(int key) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "Preset HardKey pressed key: " + key);
            presetBundle(key);
            TraceLog.exitLog();
        }
    };

    /**
     * @brief ServiceEventListener constructor.
     * @param serviceEventHandler : object of ServiceEventHandler.
     */
    public ServiceExternalKeyListener(ServiceEventHandler serviceEventHandler) {
        mServiceEventHandler = serviceEventHandler;
    }

    /**
     * @brief  Function to get the listener object.
     * @return ExternalInputKeyCallback : external key service listener.
     */
    IExternalInputKeyCallback getExternalInputKeyCallback() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mExternalInputKeyCallback;
    }

    /**
     * @brief  Function to get the listener object.
     * @return SiriusxmExternalInputKeyCallback : external key service listener.
     */
    ISiriusxmExternalInputKeyCallback getSiriusxmExternalInputKeyCallback() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSiriusxmExternalInputKeyCallback;
    }

    /**
     * @brief Method to pass preset details through bundle.
     * @param key         : External input key.
     */
    private void presetBundle(int key) {
        Bundle bundle = new Bundle();
        bundle.putInt(MediaConstants.BUNDLE_EXTERNAL_KEY, key);
        Message msg = mServiceEventHandler.obtainMessage(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_PRESET_BUTTON_PRESSED, bundle);
        mServiceEventHandler.sendMessage(msg);
    }
}