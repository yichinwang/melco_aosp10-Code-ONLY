/**
 * @file        CallBackgroundGrayOut.java
 * @brief       Singleton class to add listener for changing background.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jayesh J Nair
 */

package com.mitsubishielectric.ahu.app.phone;

import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;


/**
 * @brief  Singleton class to add listener for changing background.
 */

public class CallBackgroundGrayOut {

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of CallBackgroundGrayOut.
     */
    private static CallBackgroundGrayOut sCallBackgroundInstance = new CallBackgroundGrayOut();

    /**
     * ArrayList to store the objects of BackgroundChangeListener.
     */
    private ArrayList<BackgroundChangeListener> mBackgroundChangeListeners = new ArrayList<>();

    /**
     * @brief Constructor used to create the objects of BackgroundChangeListener.
     */
    private CallBackgroundGrayOut() {
        //Empty Constructor
    }

    /**
     * @brief Method used for getting instance of BackgroundChangeListener.
     */
    public static synchronized CallBackgroundGrayOut getInstance() {
        return sCallBackgroundInstance;
    }

    /**
     * @brief Method used to register listener.
     * @param backgroundChangeListener : Object of BackgroundChangeListener
     */
    public void registerListener(BackgroundChangeListener backgroundChangeListener) {
        TraceLog.entryLog();
        mBackgroundChangeListeners.add(backgroundChangeListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister listener.
     * @param backgroundChangeListener : Object of BackgroundChangeListener
     */
    public void unRegisterListener(BackgroundChangeListener backgroundChangeListener) {
        TraceLog.entryLog();
        mBackgroundChangeListeners.remove(backgroundChangeListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to disable background.
     */
    public void disableBackground() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.DISABLE_BACKGROUND);
        for (BackgroundChangeListener backgroundChangeListener : mBackgroundChangeListeners) {
            if (backgroundChangeListener != null) {
                backgroundChangeListener.displayBackgroundGrayOut();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mBackgroundChangeListener null");
                sLogUtility.warn(PhoneHmiLogIds.DISABLE_BGND_LISTENER_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to enable background.
     */
    public void enableBackground() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.ENABLE_BACKGROUND);
        for (BackgroundChangeListener backgroundChangeListener : mBackgroundChangeListeners) {
            if (backgroundChangeListener != null) {
                backgroundChangeListener.removeBackgroundGrayOut();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mBackgroundChangeListener null");
                sLogUtility.warn(PhoneHmiLogIds.ENABLE_BGND_LISTENER_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface class used for notifying when incoming popup arrives.
     */
    public interface BackgroundChangeListener {
        /**
         * @brief This function is triggered when background click is disabled
         */
        void displayBackgroundGrayOut();

        /**
         * @brief This function is triggered when background click is enabled
         */
        void removeBackgroundGrayOut();

    }

}