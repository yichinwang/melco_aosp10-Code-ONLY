/**
 * @file TemperatureEventHandler.java
 * @brief TemperatureEventHandler responsible to handle the event action in temperature view
 *        and manage the is data changed, Manage event sequence queue.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh kispotta
 */

package com.mitsubishielectric.ahu.app.climate.common.components.temperature;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import java.lang.ref.WeakReference;

/**
 * @breif Class to provide the handler for the click events.
 */
class TemperatureEventHandler extends Handler {
    /**
     * Internal constant.
     */
    static String sAction = "action";

    /**
     * Internal constant.
     */
    static String sStatus = "status";

    /**
     * Internal constant.
     */
    private int mViewId;

    /**
     * Instance of the listener.
     */
    private final WeakReference<ITemperatureListener> mListenerWeakReference;

    /**
     * @breif Instance of the fragment updater.
     */
    TemperatureEventHandler(Looper looper, ITemperatureListener listener, int id) {
        super(looper);
        mListenerWeakReference = new WeakReference<>(listener);
        mViewId = id;
    }

    /**
     * @breif Method ot handle the message update.
     * @param msg Current message changed.
     */
    @Override
    public void handleMessage(Message msg) {
        super.handleMessage(msg);
        Bundle bundle = msg.getData();
        int action = bundle.getInt(sAction);
        int status = bundle.getInt(sStatus);
        final ITemperatureListener mListener = mListenerWeakReference.get();
        if (mListener != null) {
            if (action == IInternalConstant.ACTION_UP_ARROW) {
                mListener.onUpArrowPressed(mViewId, status);
            } else if (action == IInternalConstant.ACTION_DOWN_ARROW) {
                mListener.onDownArrowPressed(mViewId, status);
            } else if (action == IInternalConstant.ACTION_PROGRESS) {
                mListener.onProgressChanged(mViewId, status);
            } else {
                mListener.onStatusProgressChanged(mViewId, status);
            }
        }
    }
}
