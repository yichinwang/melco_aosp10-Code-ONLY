/**
 * @file      INumberPicker.java
 * @brief     INumberPicker This class provides interfaces to NumberPicker class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Elakiya R
 */

package com.mitsubishielectric.ahu.app.engmode.common.components;

/**
 * @brief INumberPicker This class provides interface to NumberPicker class.
 */
public interface INumberPicker {

    /**
     * @brief Method to handle long click event
     * @param viewId : view Id of the Button clicked
     * @param value : number picker value to update
     */
    void onLongClick(int viewId, String value);

}
