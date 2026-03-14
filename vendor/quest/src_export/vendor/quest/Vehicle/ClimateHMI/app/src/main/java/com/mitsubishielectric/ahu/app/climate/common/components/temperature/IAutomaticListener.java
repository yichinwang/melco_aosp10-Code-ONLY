/**
 * @file IAutomaticListener.java
 * @brief IAutomaticListener class provides action listener.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh kispotta
 */

package com.mitsubishielectric.ahu.app.climate.common.components.temperature;

/**
 * @brteif Interface class to provide the listener event method.
 */
interface IAutomaticListener {

    /**
     * @breif Temperature view Up button clicked.
     * @param viewId Current View id.
     * @param action Current action.
     */
    void onUpArrowPressed(int viewId, int action);

    /**
     * @breif Temperature view Up button clicked.
     * @param viewId Current View id.
     * @param action Current action.
     */
    void onDownArrowPressed(int viewId, int action);

    /**
     * @breif Temperature view Up button clicked.
     * @param viewId Current View id.
     * @param index Current index.
     */
    void onProgressChanged(int viewId, int index);

    /**
     * @breif Temperature view Up button clicked.
     * @param viewId Current View id.
     * @param index Current index.
     */
    void onStatusProgressChanged(int viewId, int index);
}
