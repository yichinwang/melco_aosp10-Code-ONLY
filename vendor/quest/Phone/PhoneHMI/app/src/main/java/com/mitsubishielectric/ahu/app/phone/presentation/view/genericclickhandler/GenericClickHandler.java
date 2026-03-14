/**
 * @file      GenericClickHandler.java
 * @brief     Generic class handles click event logic
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nikhil Raj
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.genericclickhandler;

import android.os.SystemClock;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief Class handles click event logic
 * @param <T> Generic argument
 */
public class GenericClickHandler<T> {

    /**
     * Click time interval
     */
    private static final long CLICK_TIME_INTERVAL = 1000;

    /**
     * Last click time
     */
    private static long sLastPressedTime = 0L;

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Object of click handler interface
     */
    private IClickHandlerInterface<T> mClickHandlerListener;

    /**
     * @brief : Method to set #IClickHandlerInterface
     * @param clickHandlerInterface : object of #IClickHandlerInterface
     */
    public void registerClickHandlerInterface(IClickHandlerInterface<T> clickHandlerInterface) {
        this.mClickHandlerListener = clickHandlerInterface;
    }

    /**
     * @brief : Method to set #IClickHandlerInterface
     */
    public void unRegisterClickHandlerInterface() {
        this.mClickHandlerListener = null;
    }

    /**
     * @brief : Method to handle multiple click
     * @param type : Type of view clicked
     * @param clickData : Generic click data
     */
    public void clickHandler(int type, T clickData) {
        // Preventing multiple clicks, using threshold of CLICK_TIME_INTERVAL
        if ((SystemClock.elapsedRealtime() - sLastPressedTime) < CLICK_TIME_INTERVAL) {
            sLogUtility.info(PhoneHmiLogIds.GENERIC_CLICK_HANDLER_CLK_IGNORED_FOR, type);
            return;
        }
        sLastPressedTime = SystemClock.elapsedRealtime();
        if (mClickHandlerListener != null) {
            mClickHandlerListener.onClickTriggered(type, clickData);
        } else {
            sLogUtility.info(PhoneHmiLogIds.GENERIC_CLICK_HANDLER_NULL);

        }

    }

}