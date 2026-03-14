/**
 * @file        IDispatchTouchEventListener.java
 * @brief       Interface class to handle the dispatchtouchEventListener.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Pooja Hari
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

import android.view.MotionEvent;

/**
 * @brief This is an interface class used to handle the dispatchtouchEventListener.
 */
public interface IDispatchTouchEventListener {

    /**
     * @brief  Method to handle dispatchTouchEvent.
     * @param event : Instance of MotionEvent.
     */
    void dispatchTouchEvent(MotionEvent event);
}