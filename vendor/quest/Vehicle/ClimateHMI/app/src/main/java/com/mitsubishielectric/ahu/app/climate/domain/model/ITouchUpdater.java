/**
 * @file ITouchUpdater.java
 * @brief ITouchUpdater provides touch update structure.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

/**
 * @breif Interface structure of the click listener update.
 */
public interface ITouchUpdater {

    /**
     * @breif Method to update the touch queued message.
     * @param viewId Current view id.
     * @param status Button current status.
     */
    void  updateTouchQueue(int viewId, int status);
}
