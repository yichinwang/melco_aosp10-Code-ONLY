/**
 * @file       IApplicationSupportManager.java
 * @brief      ApplicationSupportManager class provide drawer application status.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.applicationsupport;

import android.content.Context;

public interface IApplicationSupportManager {

    /**
     * @breif Method to update the current context.
     * @param context Current context instance.
     */
    void setContext(Context context);

    /**
     * @brief Method to enable application.
     * @param appName Application Name.
     */
    void enableApplicationsByName(String appName);

    /**
     * @brief Method to disable Application.
     * @param appName Application Name.
     */
    void disableApplicationByName(String appName);

    /**
     * Set Camera Favorite status to Apps
     * @param packageName application package
     * @param isFavorite favorite status
     */
    void setApplicationFavoriteStatus(String packageName, boolean isFavorite);

    /**
     * Gets application favorite status
     * @param packageName - application package
     * @return true if camera is favorite
     */
    boolean getApplicationFavoriteStatus(String packageName);
}
