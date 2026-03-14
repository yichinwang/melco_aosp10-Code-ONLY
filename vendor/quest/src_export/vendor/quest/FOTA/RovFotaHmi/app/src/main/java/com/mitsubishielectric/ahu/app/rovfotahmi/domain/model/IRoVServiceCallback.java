/**
 * @file IRoVServiceCallback.java
 * @brief Interface class for RovSoftwareUpdateService
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nidheesh
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.domain.model;

/**
 * @brief Interface class for {@link com.mitsubishielectric.ahu.app.rovfotahmi.RovSoftwareUpdateService}
 */
public interface IRoVServiceCallback {

    /**
     * @brief Method used to notify services that user interaction timer expired.
     */
    void onUserInteractionTimerExpired();
}
