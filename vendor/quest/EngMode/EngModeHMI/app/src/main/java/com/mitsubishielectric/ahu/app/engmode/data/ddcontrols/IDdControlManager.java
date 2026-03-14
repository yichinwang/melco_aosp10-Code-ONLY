/**
 * @file        IDdControlManager.java
 * @brief       Interface implementation for DDControlManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Abhilash
 */

package com.mitsubishielectric.ahu.app.engmode.data.ddcontrols;

import android.os.IBinder;

/**
 * @brief Interface implementation for DdControlManager class.
 */
public interface IDdControlManager {

    /**
     * @brief Method to disable Vehicle Speed LockOut.
     */
    void disableVehicleSpeedLockOut();

    /**
     * @brief Method to enable Vehicle Speed LockOut.
     */
    void enableVehicleSpeedLockOut();

    /**
     * @brief Method to set binder of DDmService.
     * @param service : Binder instance of DDService.
     */
    void setDdBinder(IBinder service);

    /**
     * @brief Method to set binder of DDService.
     * @return boolean : true if enabled else false.
     */
    boolean isDdControlEnabled();

}
