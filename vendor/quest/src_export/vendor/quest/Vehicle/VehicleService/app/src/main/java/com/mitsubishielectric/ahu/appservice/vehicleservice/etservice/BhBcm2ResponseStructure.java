/**
 * @file       BhBcm2ResponseStructure.java
 * @brief      BhBcm2ResponseStructure is the response structure of BHBCM2 command.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.constant.EtServiceConstants;
import com.mitsubishielectric.ahu.lib.etserviceinterface.EtServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;


/**
 * @brief BhBcm2ResponseStructure is the response structure of BHBCM2 command.
 */
public class BhBcm2ResponseStructure {

    /**
     * Member variable to hold the external temperature value in celsius.
     */
    private float mExternalTemperatureCelsiusValue;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the external temperature value in Fahrenheit.
     */
    private float mExternalTemperatureFahrenheitValue;

    /**
     * Constructor
     */
    public BhBcm2ResponseStructure() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mExternalTemperatureCelsiusValue = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
        mExternalTemperatureFahrenheitValue = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
        exitLog();
    }

    /**
     * @brief This method sets the external temperature value
     * @param data : Data array of BHBCM2 Notification.
     */
    public void setData(byte[] data) {
        entryLog();
        if (data.length == EtServiceConstants.BH_BCM2_DATA_LENGTH) {
            //Setting External Temperature Value in C
            float tempCValue = getConvertedTemperatureValue(data[EtServiceConstants.EXT_TEMP_C_BSM],
                    data[EtServiceConstants.EXT_TEMP_C_LSM]);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SETDATA_EXT_TEMP_C_VALUE,
                    String.valueOf(tempCValue));
            if (tempCValue >= EtServiceConstants.EXT_TEMP_MINIMUM_VALUE
                    && tempCValue <= EtServiceConstants.EXT_TEMP_MAXIMUM_VALUE) {


                int oldRange = (EtServiceConstants.EXT_TEMP_MAXIMUM_VALUE
                        - EtServiceConstants.EXT_TEMP_MINIMUM_VALUE);
                int newRange = (EtServiceConstants.EXT_TEMP_MAXIMUM_VALUE_IN_C
                        - EtServiceConstants.EXT_TEMP_MINIMUM_VALUE_IN_C);
                double newValue = (((((double) tempCValue) - EtServiceConstants.EXT_TEMP_MINIMUM_VALUE)
                        * newRange) / oldRange)
                        + EtServiceConstants.EXT_TEMP_MINIMUM_VALUE_IN_C;


                mExternalTemperatureCelsiusValue = (float) newValue;
            } else {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_EXT_TEMP_VALUE,
                        String.valueOf(tempCValue));
                mExternalTemperatureCelsiusValue = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
            }

            //Setting External Temperature Value in F
            double tempFValue = getConvertedTemperatureValue(data[EtServiceConstants.EXT_TEMP_F_BSM],
                    data[EtServiceConstants.EXT_TEMP_F_LSM]);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SETDATA_EXT_TEMP_F_VALUE,
                    String.valueOf(tempFValue));
            if (tempFValue >= EtServiceConstants.EXT_TEMP_MINIMUM_VALUE
                    && tempFValue <= EtServiceConstants.EXT_TEMP_MAXIMUM_VALUE) {
                mExternalTemperatureFahrenheitValue = (float) (tempFValue + EtServiceConstants
                        .EXT_TEMP_MINIMUM_VALUE_IN_F);
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TEMP_VALUE_IN_F,
                        String.valueOf(mExternalTemperatureFahrenheitValue));
            } else {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_TEMP_F_VALUE,
                        String.valueOf(tempFValue));
                mExternalTemperatureFahrenheitValue = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
            }
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_LENGTH, data.length);
        }
        exitLog();
    }

    /**
     * @brief Method to get converted byte value.
     * @param bsm : BSM byte value
     * @param lsm : LSM byte value
     * @return int : Temperature value
     */
    private float getConvertedTemperatureValue(byte bsm, byte lsm) {
        entryLog();
        float temperatureValue;
        try {
            temperatureValue = (bsm << 8) | lsm & 0xFF;
        } catch (NumberFormatException exception) {
            temperatureValue = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_NUMBER_FORMAT_EXCEPTION,
                    exception.getMessage());
        }
        exitLog();
        return temperatureValue;
    }

    /**
     * @brief This method provides the value in external temperature in celsius.
     * @return int : External temperature value.
     */
    public int getExternalTemperatureCelsiusValue() {
        return Math.round(mExternalTemperatureCelsiusValue);
    }

    /**
     * @brief This method provides the value in external temperature in Fahrenheit.
     * @return int : External temperature value.
     */
    public int getExternalTemperatureFahrenheitValue() {
        return Math.round(mExternalTemperatureFahrenheitValue);
    }

    /**
     * @brief This method sets the value of external temperature in celsius.
     * @param externalTemperatureCelsiusValue : Ext Temperature value in Celsius.
     */
    public void setExternalTemperatureCelsiusValue(int externalTemperatureCelsiusValue) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SET_EXT_TEMP_VALUE_IN_C,
                String.valueOf(externalTemperatureCelsiusValue));
        this.mExternalTemperatureCelsiusValue = externalTemperatureCelsiusValue;
    }

    /**
     * @brief This method sets the value of external temperature in Fahrenheit.
     * @param externalTemperatureFahrenheitValue : Ext Temperature value in Fahrenheit.
     */
    public void setExternalTemperatureFahrenheitValue(int externalTemperatureFahrenheitValue) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SET_EXT_TEMP_VALUE_IN_F,
                String.valueOf(externalTemperatureFahrenheitValue));
        this.mExternalTemperatureFahrenheitValue = externalTemperatureFahrenheitValue;
    }
}
