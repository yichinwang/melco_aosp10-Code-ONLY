/**
 * @file       IAppManager.java
 * @brief      IAppManager interface provides all functionality related to AppManager
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.appmanager;

import android.content.Context;

/**
 * @brief IAppManager interface provides all functionality related to AppManager
 */
public interface IAppManager {

    /**
     * @brief Method to set application context.
     * @param context : instance of Context.
     */
    void setContext(Context context);

    /**
     * @brief Method to set CmsBinder.
     * @param context : instance of Context.
     */
    void bindAppManagerService(Context context);

}
