/**
 * @file       ICmsManager.java
 * @brief      ICmsManager provides all functionality related to ConnectionManagementService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vivek V T
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cms;

import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;

/**
 * @brief ICmsManager provides all functionality related to ConnectionManagementService.
 */
public interface ICmsManager {

    /**
     * @brief Method to set application context.
     * @param context : instance of Context.
     */
    void setContext(Context context);

    /**
     * @brief Method to set CmsBinder.
     * @param service : instance of IBinder.
     */
    void setCmsBinder(IBinder service);

    /**
     * @brief Method to set resetWifiPasswordForProjection.
     * @param iConnectionManagementServiceCallback : instance of IConnectionManagementServiceCallback.
     */
    void resetWifiPasswordForProjection(IConnectionManagementServiceCallback iConnectionManagementServiceCallback);
}
