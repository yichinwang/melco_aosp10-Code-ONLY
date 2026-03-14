/**
 * @file       INormalRvcServiceManager.java
 * @brief      INormalRvcServiceManager provides all functionality related to Camera Service.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vivek V T
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.normalrvc;

/**
 * @brief NormalRvcServiceManager provides all functionality related to Camera Service.
 */
public interface INormalRvcServiceManager {

    /**
     * @brief Method is called for setting Camera Service properties.
     * @param kind : integer kind
     * @param value : integer value
     */
    void setCameraStatus(int kind, int value);

    /**
     * @brief Method is called for getting Camera Service properties.
     * @param kind : integer kind
     * @return: status
     */
    int getCameraStatus(int kind);

    /**
     * @brief : This method is used to set trailer surround camera settings.
     * @param settingsData : integer array
     */
    void setTrailerSettings(int[] settingsData);

    /**
     * @brief : This method is used to return the trailer SVC program status
     * @return : boolean value
     */
    int getTrailerSvcSettingsProgramStatus();

    /**
     * @brief : This method is used to get the trailer SVC program status
     * @return : boolean
     */
    int getTrailerSvcConnectionStatus();

    /**
     * @brief : This method is used to get the trailer setting values.
     * @return : integer array
     */
    int getTrailerSettingsValue(int kind);

}
