/**
 * @file        OnFastScrollStateChangeListener.java
 * @brief       This interface is to get the call back when Scrollbar start and stop
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Suhail KK
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view;

public interface OnFastScrollStateChangeListener {

    /**
     * @brief : Called when fast scrolling begins
     */
    void onFastScrollStart();

    /**
     * @brief : Called when fast scrolling ends
     */
    void onFastScrollStop();
}