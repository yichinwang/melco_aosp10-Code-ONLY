/**
 * @file       IUtil.java
 * @brief      Interface for Util.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.common;

/**
 * @brief IUtil.java: This Interface interacts with Util.
 */
public interface IUtil {

    /**
     * @brief Method to get the vehicle service property constant.
     * @param propertyType : property type.
     * @param settingId : setting id.
     * @param propertyValue : property value.
     */
    void getVehicleServicePropertyConstant(int propertyType, int settingId, byte propertyValue);

    /**
     * @brief Method to get the cpucom service property constant.
     * @param settingId : setting id.
     * @param settingValue : property value.
     * @param propertyType : property type.
     * @return byte :byte value
     */
    byte getCpuComServicePropertyConstant(int settingId, int settingValue, int propertyType);

    /**
     * @brief Method to get the controls service property constant.
     * @param propertyType : property type.
     * @return byte :byte value
     */
    byte getControlsServicePropertyConstant(int propertyType);

    /**
     * @brief Method to convert the data to string.
     * @param value : Data which needs to be converted.
     * @return String : Converted data.
     */
    String convertToString(int value);
}
