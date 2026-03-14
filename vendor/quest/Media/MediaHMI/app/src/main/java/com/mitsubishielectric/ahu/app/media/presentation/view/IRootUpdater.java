/**
 * @file       IRootUpdater.java
 * @brief      IRootUpdater is used as an interface for
 *             calling the views to update themes in child fragment.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

/**
 * @brief   This class contains interface of for Theme change
 *          Once {@link com.mitsubishielectric.ahu.lib.resources.ResourceManager#ACTION_OVERLAY_CHANGED}
 *          broadcast has received this interface will notify all child fragment to update it's theme.
 */
public interface IRootUpdater {
    /**
     * @brief  Method to update the resources and adapter of R1Views.
     */
    default void onRootViewUpdate() {
    }
}
