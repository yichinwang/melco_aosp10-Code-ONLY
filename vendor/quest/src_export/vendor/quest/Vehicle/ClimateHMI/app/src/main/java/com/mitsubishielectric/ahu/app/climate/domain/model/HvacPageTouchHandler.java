/**
 * @file HvacPageTouchHandler.java
 * @brief HvacPageTouchHandler provides data for front fragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief Class to manage the touch click queue sequence and manage the touch
 *         perform the action sequence.
 */
public class HvacPageTouchHandler extends Handler {

    /**
     * Instance of the listener.
     */
    private final WeakReference<ITouchUpdater> mListenerWeakReference;

    /**
     * Instance of the Utility.
     */
    private LogUtility mLogUtility;

    /**
     * @breif Instance of the fragment updater.
     */
    public HvacPageTouchHandler(ITouchUpdater listener) {
        mListenerWeakReference = new WeakReference<>(listener);
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @breif Handle message of the Handler listener.
     * @param msg Current process message.
     */
    @Override
    public void handleMessage(Message msg) {
        Bundle bundle = msg.getData();
        int viewId = bundle.getInt(Constants.TouchHandler.VIEW_ID);
        boolean status = bundle.getBoolean(Constants.TouchHandler.KEY_STATUS);

        int buttonActualStatus;
        if (status) {
            buttonActualStatus = HvacServiceInterfaceConstants.PressStatus.PRESSED;
        } else {
            buttonActualStatus = HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED;
        }

        final ITouchUpdater mListener = mListenerWeakReference.get();

        if (mListener != null) {
            mListener.updateTouchQueue(viewId, buttonActualStatus);
        }

        String message = "View id = " + viewId + " value = " + buttonActualStatus;
        TraceLog.log(Log.INFO, Constants.TAG, message);
        mLogUtility.warn(Constants.LOG_CLIMATE_FRONT_PAGE_TOUCH_STATUS, message);
    }
}
