/**
 * @file      IPersonalAccountCloudDataManager.java
 * @brief     Interface of PersonalAccountCloudDataManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Binet B
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount;

import android.content.Context;

/**
 * @brief Interface of PersonalAccountCloudDataManager class.
 */
public interface IPersonalAccountCloudDataManager {

    /**
     * @brief Method to register callback for cloud profile data.
     * @param context : Instance of Context.
     */
    void registerCallbackForCloudProfileData(Context context);

    /**
     * @brief Method to unregister callback for cloud profile data.
     */
    void unregisterCallbackForCloudProfileData();

    /**
     * @brief Method to add changed settings details to list.
     * @param cloudSettingItemData  : Instance of CloudSettingItemData.
     */
    void addResponseReceivedCloudSettingDetails(CloudSettingItemData cloudSettingItemData);

    /**
     * @brief Method to add changed settings details to list.
     * @param kind  : Changed settings id.
     */
    void addResponseReceivedCloudSettingsForDT25(int kind);

    /**
     * @brief Method for getting the CloudSettingItemData instance.
     * @return Cloud setting item details : CloudSettingItemData instance.
     */
    CloudSettingItemData getCloudSettingDetails();

    /**
     * @brief Method for getting cloud setting timer status.
     * @return timer status : boolean type.
     */
    boolean isCloudSettingTimerRunning();


    /**
     * @brief Method for getting telematic cloud setting timer status.
     * @return timer status : boolean type.
     */
    boolean isTelematicCloudSettingTimerRunning();

    /**
     * @brief Method to stop cloud setting timer.
     */
    void stopCloudSettingTimer();

}
