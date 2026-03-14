/**
 * @file       BcmFd10ResponseStructure.java
 * @brief      BcmFd10ResponseStructure is the response structure of BcmFd10 command.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita Sahu
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.constant.EtServiceConstants;
import com.mitsubishielectric.ahu.lib.etserviceinterface.EtServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;



/**
 * @brief BhBcm2ResponseStructure is the response structure of BHBCM2 command.
 */
public class BcmFd10ResponseStructure {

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
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Constructor
     */
    public BcmFd10ResponseStructure() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mExternalTemperatureCelsiusValue = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
        mExternalTemperatureFahrenheitValue = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
        exitLog();
    }

    /**
     * @brief This method sets the external temperature value
     * @param data : Data array of BcmFd10 Notification.
     */
    public void setData(byte[] data) {
        entryLog();
        if (mUtil.isPNetArchitecture()) {
            if (data.length == EtServiceConstants.AMB_TEMP_DISP_DATA_LENGTH) {
                //Setting External Temperature Value in C
                float tempCValue = getConvertedTemperatureValue(data[EtServiceConstants.AMB_TEMP_DISP_EXT_TEMP_C_BSM],
                        data[EtServiceConstants.AMB_TEMP_DISP_EXT_TEMP_C_LSM]);
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SETDATA_EXT_TEMP_C_VALUE,
                        String.valueOf(tempCValue));
                if (tempCValue >= EtServiceConstants.EXT_TEMP_MINIMUM_VALUE
                        && tempCValue < EtServiceConstants.AMB_TEMP_DISP_EXT_TEMP_FAULTED_VALUE) {

                    mExternalTemperatureCelsiusValue = checkCelsiusRange((float) (tempCValue
                            + EtServiceConstants.ET_MINIMUM_VALUE));
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TEMP_VALUE_IN_C,
                            String.valueOf(mExternalTemperatureCelsiusValue));
                } else {
                    mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_EXT_TEMP_VALUE,
                            String.valueOf(tempCValue));
                    mExternalTemperatureCelsiusValue = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
                }

                //Setting External Temperature Value in F
                float tempFValue = getConvertedTemperatureValue(data[EtServiceConstants.AMB_TEMP_DISP_EXT_TEMP_F_BSM],
                        data[EtServiceConstants.AMB_TEMP_DISP_EXT_TEMP_F_LSM]);
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SETDATA_EXT_TEMP_F_VALUE,
                        String.valueOf(tempFValue));
                if (tempFValue >= EtServiceConstants.EXT_TEMP_MINIMUM_VALUE
                        && tempFValue < EtServiceConstants.AMB_TEMP_DISP_EXT_TEMP_FAULTED_VALUE) {
                    mExternalTemperatureFahrenheitValue = checkFahrenheitRange((float) (tempFValue
                            + EtServiceConstants.ET_MINIMUM_VALUE));
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TEMP_VALUE_IN_F,
                            String.valueOf(mExternalTemperatureFahrenheitValue));
                } else {
                    mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_TEMP_F_VALUE,
                            String.valueOf(tempFValue));
                    mExternalTemperatureFahrenheitValue = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
                }

            } else {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_AMB_TEMP_DISP_INVALID_LENGTH, data.length);
            }
        } else {
            if (data.length == EtServiceConstants.BCM_FD10_DATA_LENGTH) {
                //Setting External Temperature Value in C
                float tempCValue = getConvertedTemperatureValue(data[EtServiceConstants.BCM_FD10_EXT_TEMP_C_BSM],
                        data[EtServiceConstants.BCM_FD10_EXT_TEMP_C_LSM]);
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SETDATA_EXT_TEMP_C_VALUE,
                        String.valueOf(tempCValue));
                if (tempCValue >= EtServiceConstants.EXT_TEMP_MINIMUM_VALUE
                        && tempCValue < EtServiceConstants.BCM_FD10_EXT_TEMP_FAULTED_VALUE) {


                    int oldRange = (EtServiceConstants.EXT_TEMP_MAXIMUM_VALUE
                            - EtServiceConstants.EXT_TEMP_MINIMUM_VALUE);
                    int newRange = (EtServiceConstants.EXT_TEMP_MAXIMUM_VALUE_IN_C
                            - EtServiceConstants.EXT_TEMP_MINIMUM_VALUE_IN_C);
                    double newValue = (((((double) tempCValue) - EtServiceConstants.EXT_TEMP_MINIMUM_VALUE)
                            * newRange) / oldRange)
                            + EtServiceConstants.EXT_TEMP_MINIMUM_VALUE_IN_C;

                    mExternalTemperatureCelsiusValue = checkCelsiusRange((float) newValue);

                } else {
                    mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_EXT_TEMP_VALUE,
                            String.valueOf(tempCValue));
                    mExternalTemperatureCelsiusValue = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
                }

                //Setting External Temperature Value in F
                double tempFValue = getConvertedTemperatureValue(data[EtServiceConstants.BCM_FD10_EXT_TEMP_F_BSM],
                        data[EtServiceConstants.BCM_FD10_EXT_TEMP_F_LSM]);
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SETDATA_EXT_TEMP_F_VALUE,
                        String.valueOf(tempFValue));
                if (tempFValue >= EtServiceConstants.EXT_TEMP_MINIMUM_VALUE
                        && tempFValue < EtServiceConstants.BCM_FD10_EXT_TEMP_FAULTED_VALUE) {
                    mExternalTemperatureFahrenheitValue = checkFahrenheitRange((float) (tempFValue
                            + EtServiceConstants.EXT_TEMP_MINIMUM_VALUE_IN_F));
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TEMP_VALUE_IN_F,
                            String.valueOf(mExternalTemperatureFahrenheitValue));
                } else {
                    mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_TEMP_F_VALUE,
                            String.valueOf(tempFValue));
                    mExternalTemperatureFahrenheitValue = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
                }

            } else {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_BCM_FD10_INVALID_LENGTH, data.length);
            }
        }
        exitLog();
    }

    /**
     * @brief Method to get Fahrenheit range.
     * @param fahrenheit : Fahrenheit
     * @return float : Fahrenheit value
     */
    private float checkFahrenheitRange(float fahrenheit) {
        if (fahrenheit <= EtServiceConstants.BCM_FD10_EXT_TEMP_MINIMUM_VALUE_IN_F) {
            fahrenheit = EtServiceConstants.BCM_FD10_EXT_TEMP_MINIMUM_VALUE_IN_F;
        } else if (fahrenheit >= EtServiceConstants.BCM_FD10_EXT_TEMP_MAXIMUM_VALUE_IN_F) {
            fahrenheit = EtServiceConstants.BCM_FD10_EXT_TEMP_MAXIMUM_VALUE_IN_F;
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_FAHRENHEIT_VAL, (int) fahrenheit);
        }
        return fahrenheit;
    }

    /**
     * @brief Method to get celsius range.
     * @param celsius : celsius
     * @return float : celsius value
     */
    private float checkCelsiusRange(float celsius) {
        if (celsius <= EtServiceConstants.BCM_FD10_EXT_TEMP_MINIMUM_VALUE_IN_C) {
            celsius = EtServiceConstants.BCM_FD10_EXT_TEMP_MINIMUM_VALUE_IN_C;
        } else if (celsius >= EtServiceConstants.BCM_FD10_EXT_TEMP_MAXIMUM_VALUE_IN_C) {
            celsius = EtServiceConstants.BCM_FD10_EXT_TEMP_MAXIMUM_VALUE_IN_C;
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_CELSIUS_VAL, (int) celsius);
        }
        return celsius;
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
                externalTemperatureCelsiusValue);
        this.mExternalTemperatureCelsiusValue = externalTemperatureCelsiusValue;
    }

    /**
     * @brief This method sets the value of external temperature in Fahrenheit.
     * @param externalTemperatureFahrenheitValue : Ext Temperature value in Fahrenheit.
     */
    public void setExternalTemperatureFahrenheitValue(int externalTemperatureFahrenheitValue) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SET_EXT_TEMP_VALUE_IN_F,
                externalTemperatureFahrenheitValue);
        this.mExternalTemperatureFahrenheitValue = externalTemperatureFahrenheitValue;
    }
}
