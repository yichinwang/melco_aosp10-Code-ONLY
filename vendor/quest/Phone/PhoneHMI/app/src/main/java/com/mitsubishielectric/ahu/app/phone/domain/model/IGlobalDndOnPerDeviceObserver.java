/**
 * @file        IGlobalDndOnPerDeviceObserver.java
 * @brief       Observer Interface class for handling global DND change upon per device dnd status
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Joel Joseph
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

/**
 * @brief  Interface for handling global DND status change upon per device dnd status change.
 */
public interface IGlobalDndOnPerDeviceObserver extends IPhoneBaseObserver {

    /**
     * @brief Function used to set Global DND status upon per device dnd changes
     */
    void notifyGlobalDndUponPerDeviceChange();
}
