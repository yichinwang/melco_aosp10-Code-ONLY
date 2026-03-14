/**
 * @file TripResponseStructure.java
 * @brief This class represents the structure for Trip response.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Jayadev
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.util.Log;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice.constant.TripServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief This class represents the structure for Trip response.
 */
public class TripResponseStructure {

    /**
     * Member variable to hold the instance of Util class.
     */
    private Util mUtil = new Util();

    /**
     * Member variable to hold the value of Average Fuel Consumption.
     */
    private byte[] mAvgFuelConsumption;

    /**
     * Member variable to hold the value of Average Speed.
     */
    private byte mAvgSpeed;

    /**
     * Member variable to hold the value of Partial Odometer.
     */
    private byte[] mPartialOdometer;

    /**
     * Member variable to hold the value of Travel Time.
     */
    private byte[] mTravelTime;

    /**
     * Member variable to hold the value of Autonomy Distance.
     */
    private byte[] mAutonomyDistance;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the value of Fuel Consumption 1.
     */
    private byte mFuelConsumption1;

    /**
     * Member variable to hold the value of Fuel Consumption 2.
     */
    private byte mFuelConsumption2;

    /**
     * Member variable to hold the value of Fuel Consumption 3.
     */
    private byte mFuelConsumption3;

    /**
     * Member variable to hold the value of Total Odometer.
     */
    private byte[] mTotalOdometer;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public TripResponseStructure() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        setDefaultValue();
        exitLog();
    }

    /**
     * @param data : Data byte array.
     * @brief Parametrized constructor to initialize the variables based on the response.
     */
    public TripResponseStructure(@NonNull byte[] data) {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        if (data != null) {
            if (data.length == TripServiceConstants.TRIP_DATA_LENGTH) {
                mAvgFuelConsumption = new byte[]{data[TripServiceConstants
                    .AVERAGE_FUEL_CONSUMPTION_MSB], data[TripServiceConstants
                    .AVERAGE_FUEL_CONSUMPTION_LSB], };
                mAvgSpeed = data[TripServiceConstants.AVERAGE_SPEED];
                mPartialOdometer = new byte[]{data[TripServiceConstants.PARTIAL_ODOMETER_MSB],
                    data[TripServiceConstants.PARTIAL_ODOMETER_BYTE_2], data[TripServiceConstants
                    .PARTIAL_ODOMETER_LSB], };
                mTravelTime = new byte[]{data[TripServiceConstants.TRAVEL_TIME_HOUR_MSB],
                    data[TripServiceConstants.TRAVEL_TIME_HOUR_LSB], data[TripServiceConstants
                    .TRAVEL_TIME_MINUTE], data[TripServiceConstants.TRAVEL_TIME_SECOND], };
            }
            if (data.length == TripServiceConstants.CURRENT_TRIP_DATA_LENGTH) {
                mAutonomyDistance = new byte[]{data[TripServiceConstants.AUTONOMY_DISTANCE_MSB],
                    data[TripServiceConstants.AUTONOMY_DISTANCE_LSB], };
                mFuelConsumption1 = data[TripServiceConstants.FUEL_CONSUMPTION_1];
                mFuelConsumption2 = data[TripServiceConstants.FUEL_CONSUMPTION_2];
                mFuelConsumption3 = data[TripServiceConstants.FUEL_CONSUMPTION_3];
                mTotalOdometer = new byte[]{data[TripServiceConstants.TOTAL_ODOMETER_MSB],
                    data[TripServiceConstants.TOTAL_ODOMETER_BYTE_2], data[TripServiceConstants
                    .TOTAL_ODOMETER_LSB], };
            }
        }
        exitLog();
    }

    /**
     * @return byte[] : Fuel consumption value.
     * @brief Getter method to get the value of Average Fuel Consumption.
     */
    public byte[] getAvgFuelConsumption() {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_GETAVGFUELCONSUMPTION,
            "getAvgFuelConsumption - "
                + mAvgFuelConsumption);
        byte[] avgFuel;
        if (mAvgFuelConsumption != null) {
            avgFuel = mAvgFuelConsumption.clone();
        } else {
            avgFuel = null;
        }
        return avgFuel;
    }

    /**
     * @param avgFuelConsumption : Fuel consumption value.
     * @brief Setter method to set the value of Average Fuel Consumption.
     */
    public void setAvgFuelConsumption(byte[] avgFuelConsumption) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_SETAVGFUELCONSUMPTION,
            "setAvgFuelConsumption - "
                + avgFuelConsumption);
        if (avgFuelConsumption != null) {
            this.mAvgFuelConsumption = avgFuelConsumption.clone();
        }
    }

    /**
     * @return byte[] : Avg speed value.
     * @brief Getter method to get the value of Average Speed.
     */
    public byte getAvgSpeed() {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_GETAVGSPEED,
            "getAvgSpeed - " + mAvgSpeed);
        return mAvgSpeed;
    }

    /**
     * @param avgSpeed : Avg speed value.
     * @brief Setter method to set the value of Average Speed.
     */
    public void setAvgSpeed(byte avgSpeed) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_SETAVGSPEED,
            "setAvgSpeed - " + avgSpeed);
        this.mAvgSpeed = avgSpeed;
    }

    /**
     * @return byte[] : Partial Odometer value.
     * @brief Getter method to get the value of Partial Odometer.
     */
    public byte[] getPartialOdometer() {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_GETPARTIALODOMETER,
            "getPartialOdometer - "
                + mPartialOdometer);
        byte[] partialOdometer;
        if (mPartialOdometer != null) {
            partialOdometer = mPartialOdometer.clone();
        } else {
            partialOdometer = null;
        }
        return partialOdometer;
    }

    /**
     * @param partialOdometer : Partial Odometer value.
     * @brief Setter method to set the value of Partial Odometer.
     */
    public void setPartialOdometer(byte[] partialOdometer) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_SETPARTIALODOMETER,
            "setPartialOdometer - "
                + partialOdometer);
        if (partialOdometer != null) {
            this.mPartialOdometer = partialOdometer.clone();
        }
    }

    /**
     * @return byte[] : Travel Time value.
     * @brief Getter method to get the value of Travel Time.
     */
    public byte[] getTravelTime() {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_GETTRAVELTIME,
            "getTravelTime - " + mTravelTime);
        byte[] travelTime;
        if (mTravelTime != null) {
            travelTime = mTravelTime.clone();
        } else {
            travelTime = null;
        }
        return travelTime;
    }

    /**
     * @param travelTime : Travel Time value.
     * @brief Setter method to set the value of Travel Time.
     */
    public void setTravelTime(byte[] travelTime) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_SETTRAVELTIME,
            "setTravelTime - " + travelTime);
        if (travelTime != null) {
            this.mTravelTime = travelTime.clone();
        }
    }

    /**
     * @return byte[] : Autonomy Distance value.
     * @brief Getter method to get the value of Autonomy Distance.
     */
    public byte[] getAutonomyDistance() {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_GETAUTONOMYDISTANCE,
            "getAutonomyDistance - "
                + mAutonomyDistance);
        byte[] autonomyDistance;
        if (mAutonomyDistance != null) {
            autonomyDistance = mAutonomyDistance.clone();
        } else {
            autonomyDistance = null;
        }
        return autonomyDistance;

    }

    /**
     * @param autonomyDistance : Autonomy Distance value.
     * @brief Setter method to set the value of Autonomy Distance.
     */
    public void setAutonomyDistance(byte[] autonomyDistance) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_SETAUTONOMYDISTANCE,
            "setAutonomyDistance - "
                + autonomyDistance);
        if (autonomyDistance != null) {
            this.mAutonomyDistance = autonomyDistance.clone();
        }
    }

    /**
     * @return byte[] : Fuel Consumption1 value.
     * @brief Getter method to get the value of Fuel Consumption1.
     */
    public byte getFuelConsumption1() {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_GETFUELCONSUMPTION1,
            "getFuelConsumption1 - "
                + mFuelConsumption1);
        return mFuelConsumption1;
    }

    /**
     * @param fuelConsumption1 : Fuel Consumption1 value.
     * @brief Setter method to set the value of Fuel Consumption1.
     */
    public void setFuelConsumption1(byte fuelConsumption1) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_SETFUELCONSUMPTION1,
            "setFuelConsumption1 - "
                + fuelConsumption1);
        this.mFuelConsumption1 = fuelConsumption1;
    }

    /**
     * @return byte[] : Fuel Consumption2 value.
     * @brief Getter method to get the value of Fuel Consumption2.
     */
    public byte getFuelConsumption2() {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_GETFUELCONSUMPTION2,
            "getFuelConsumption2 - "
                + mFuelConsumption2);
        return mFuelConsumption2;
    }

    /**
     * @param fuelConsumption2 : Fuel Consumption1 value.
     * @brief Setter method to set the value of Fuel Consumption2.
     */
    public void setFuelConsumption2(byte fuelConsumption2) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_SETFUELCONSUMPTION2,
            "setFuelConsumption2 - "
                + fuelConsumption2);
        this.mFuelConsumption2 = fuelConsumption2;
    }

    /**
     * @return byte[] : Fuel Consumption3 value.
     * @brief Getter method to get the value of Fuel Consumption3.
     */
    public byte getFuelConsumption3() {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_GETFUELCONSUMPTION3,
            "getFuelConsumption3 - "
                + mFuelConsumption3);
        return mFuelConsumption3;
    }

    /**
     * @param fuelConsumption3 : Fuel Consumption1 value.
     * @brief Setter method to set the value of Fuel Consumption3.
     */
    public void setFuelConsumption3(byte fuelConsumption3) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_SETFUELCONSUMPTION3,
            "setFuelConsumption3 - "
                + mFuelConsumption3);
        this.mFuelConsumption3 = fuelConsumption3;
    }

    /**
     * @return byte[] : Total Odometer value.
     * @brief Getter method to get the value of Total Odometer.
     */
    public byte[] getTotalOdometer() {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_GETTOTALODOMETER,
            "getTotalOdometer - " + mTotalOdometer);
        byte[] totalOdometer;
        if (mTotalOdometer != null) {
            totalOdometer = mTotalOdometer.clone();
        } else {
            totalOdometer = null;
        }
        return totalOdometer;
    }

    /**
     * @param totalOdometer : Total Odometer value.
     * @brief Setter method to set the value of Total Odometer.
     */
    public void setTotalOdometer(byte[] totalOdometer) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_SETTOTALODOMETER,
            "setTotalOdometer - " + totalOdometer);
        if (totalOdometer != null) {
            this.mTotalOdometer = totalOdometer.clone();
        }
    }

    /**
     * @return String : Autonomy Distance value.
     * @brief Method to get converted value of Autonomy Distance.
     */
    public String getAutonomyDistanceValue() {
        entryLog();
        String value = "";
        if (mAutonomyDistance != null) {
            //Converting byte value to int
            int decimalValue = (mAutonomyDistance[1] & 0xFF) | ((mAutonomyDistance[0] & 0xFF) << 8);
            if (decimalValue == TripServiceConstants.MAXIMUM_AUTONOMY_DISTANCE_VALUE) {
                value = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
            } else {
                value = mUtil.convertToString(decimalValue);
            }
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_AUTONOMYDISTANCE);
            value = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
        }
        exitLog();
        return value;
    }

    /**
     * @return String : Fuel Consumption1 value.
     * @brief Method to get converted value of Fuel Consumption1.
     */
    public String getFuelConsumption1Value() {
        entryLog();
        //Converting byte value to int
        int decimalValue = (mFuelConsumption1 & 0xFF);
        String value;
        if (decimalValue >= TripServiceConstants.INST_FUEL_CONSUMPTION_SNA_RANGE_1 && decimalValue
            <= TripServiceConstants.INST_FUEL_CONSUMPTION_SNA_RANGE_2) {
            value = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
        } else {
            value = mUtil.convertToString(decimalValue);
        }
        exitLog();
        return value;
    }

    /**
     * @return String : Fuel Consumption2 value.
     * @brief Method to get converted value of Fuel Consumption2.
     */
    public String getFuelConsumption2Value() {
        entryLog();
        //Converting byte value to int
        int decimalValue = (mFuelConsumption2 & 0xFF);
        String value;
        if (decimalValue >= TripServiceConstants.INST_FUEL_CONSUMPTION_SNA_RANGE_1 && decimalValue
            <= TripServiceConstants.INST_FUEL_CONSUMPTION_SNA_RANGE_2) {
            value = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
        } else {
            value = mUtil.convertToString(decimalValue);
        }
        exitLog();
        return value;
    }

    /**
     * @return String : Fuel Consumption3 value.
     * @brief Method to get converted value of Fuel Consumption3.
     */
    public String getFuelConsumption3Value() {
        entryLog();
        //Converting byte value to int
        int decimalValue = (mFuelConsumption3 & 0xFF);
        String value;
        if (decimalValue >= TripServiceConstants.INST_FUEL_CONSUMPTION_SNA_RANGE_1 && decimalValue
            <= TripServiceConstants.INST_FUEL_CONSUMPTION_SNA_RANGE_2) {
            value = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
        } else {
            value = mUtil.convertToString(decimalValue);
        }
        exitLog();
        return value;
    }

    /**
     * @return String : Total Odometer value.
     * @brief Method to get converted value of Total Odometer.
     */
    public String getTotalOdometerValue() {
        entryLog();
        String value = "";
        if (mTotalOdometer != null) {
            //Converting byte value to int
            value = mUtil.convertToString(((mTotalOdometer[2] & 0xFF)
                | ((mTotalOdometer[1] & 0xFF) << 8) | ((mTotalOdometer[0] & 0xFF) << 16)));
        } else {
            value = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_TOTAL_ODO_METER_VALUE, value);
        }
        exitLog();
        return value;
    }

    /**
     * @return String : Avg Fuel Consumption value.
     * @brief Method to get converted value of Avg Fuel Consumption.
     */
    public String getAvgFuelConsumptionValue() {
        entryLog();
        //Converting byte value to float
        String value = "";
        if (mAvgFuelConsumption != null) {
            int decimalValue = (mAvgFuelConsumption[1] & 0xFF) | ((mAvgFuelConsumption[0] & 0xFF) << 8);
            value = mUtil.convertToString(decimalValue);
            if (!TripServiceConstants.PROPERTY_RESET_VALUE.equals(value)) {
                if (decimalValue == TripServiceConstants.MAXIMUM_AVERAGE_FUEL_CONSUMPTION_VALUE) {
                    value = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
                } else {
                    double valueInDouble = Double.parseDouble(getFloatData(value));
                    if (valueInDouble < TripServiceConstants.FUEL_CONSUMPTION_MIN_VALUE
                        || valueInDouble > TripServiceConstants.FUEL_CONSUMPTION_MAX_VALUE) {
                        value = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
                    } else {
                        value = getFloatData(value);
                    }
                }
            }
        } else {
            value = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_NULL_AVG_FUEL_CONSUMPTION, value);
        }
        exitLog();
        return value;
    }

    /**
     * @return String : Avg Speed value.
     * @brief Method to get converted value of Avg Speed.
     */
    public String getAvgSpeedValue() {
        entryLog();
        String value = "";
        //Converting byte value to int
        int decimalValue = (mAvgSpeed & 0xFF);

        if (decimalValue == TripServiceConstants.MAXIMUM_AVERAGE_SPEED_VALUE) {
            value = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
        } else {
            value = mUtil.convertToString(decimalValue);
        }
        exitLog();
        return value;
    }

    /**
     * @return String : Partial Odometer value.
     * @brief Method to get converted value of Partial Odometer.
     */
    public String getPartialOdometerValue() {
        entryLog();
        String value = "";
        //Converting byte value to float
        if (mPartialOdometer != null) {
            int decimalValue = ((mPartialOdometer[2] & 0xFF) | ((mPartialOdometer[1] & 0xFF) << 8)
                | ((mPartialOdometer[0] & 0xFF) << 16));
            value = mUtil.convertToString(decimalValue);
            if (!TripServiceConstants.PROPERTY_RESET_VALUE.equals(value)) {
                if (decimalValue == TripServiceConstants.MAXIMUM_PARTIAL_ODOMETER_VALUE) {
                    value = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
                } else {
                    value = getFloatData(value);
                }
            }
        } else {
            value = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_NULL_PARTIAL_ODO_METER_VALUE, value);
        }
        exitLog();
        return value;
    }

    /**
     * @return String : Travel Time Hour value.
     * @brief Method to get converted Hour value of Travel Time.
     */
    public String getTravelTimeHourValue() {
        entryLog();
        //Converting byte value to int
        String travelTimeValue = "";
        if (mTravelTime != null) {
            String hourValue = mUtil.convertToString((mTravelTime[1] & 0xFF)
                | ((mTravelTime[0] & 0xFF) << 8));
            travelTimeValue = hourValue;
        } else {
            travelTimeValue = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
            mLoggerInstance.warn(VehicleServiceLogId
                .VEHICLE_SERVICE_NULL_TRAVEL_TIME_HOUR_VALUE, travelTimeValue);
        }
        exitLog();
        return travelTimeValue;
    }

    /**
     * @return String : Travel Time Minute value.
     * @brief Method to get converted Minute value of Travel Time.
     */
    public String getTravelTimeMinuteValue() {
        entryLog();
        //Converting byte value to int
        String travelTimeValue = "";
        if (mTravelTime != null) {
            if ((mTravelTime[2] & 0xFF) >= TripServiceConstants.TT_MIN_SEC_SNA_RANGE_1
                && (mTravelTime[2] & 0xFF) <= TripServiceConstants.TT_MIN_SEC_SNA_RANGE_2) {
                travelTimeValue = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
            } else {
                String minuteValue = mUtil.convertToString((mTravelTime[2] & 0xFF));

                travelTimeValue = minuteValue;
            }
        } else {
            travelTimeValue = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
            mLoggerInstance.warn(VehicleServiceLogId
                .VEHICLE_SERVICE_NULL_TRAVEL_TIME_MINUTE_VALUE, travelTimeValue);
        }
        exitLog();
        return travelTimeValue;
    }

    /**
     * @return String : Travel Time Second value.
     * @brief Method to get converted Second value of Travel Time.
     */
    public String getTravelTimeSecondValue() {
        entryLog();
        //Converting byte value to int
        String travelTimeValue = "";
        if (mTravelTime != null) {
            if ((mTravelTime[3] & 0xFF) >= TripServiceConstants.TT_MIN_SEC_SNA_RANGE_1
                && (mTravelTime[3] & 0xFF) <= TripServiceConstants.TT_MIN_SEC_SNA_RANGE_2) {
                travelTimeValue = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
            } else {
                String secondValue = mUtil.convertToString((mTravelTime[3] & 0xFF));

                travelTimeValue = secondValue;
            }
        } else {
            travelTimeValue = TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE;
            mLoggerInstance.warn(VehicleServiceLogId
                .VEHICLE_SERVICE_NULL_TRAVEL_TIME_SEC_VALUE, travelTimeValue);
        }
        exitLog();
        return travelTimeValue;
    }


    /**
     * @return String : Float type value.
     * @brief Method the value in float.
     */
    private String getFloatData(String value) {
        //adding decimal value before last digit
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_TRIP_RESPONSE_GETFLOATDATA,
            "getFloatData");
        String floatValue;
        if (value.length() != TripServiceConstants.SINGLE_POSITION_INT_VALUE) {
            floatValue = value.substring(TripServiceConstants.DEFAULT_INT_VALUE,
                value.toCharArray().length - TripServiceConstants.SINGLE_POSITION_INT_VALUE)
                + TripServiceConstants.DECIMAL_STRING_VALUE
                + value.substring(value.toCharArray().length - TripServiceConstants
                .SINGLE_POSITION_INT_VALUE, value.toCharArray().length);
        } else {
            floatValue = TripServiceConstants.DEFAULT_INT_VALUE
                + value.substring(TripServiceConstants.DEFAULT_INT_VALUE, value.toCharArray()
                .length - TripServiceConstants.SINGLE_POSITION_INT_VALUE)
                + TripServiceConstants.DECIMAL_STRING_VALUE + value.substring(value.toCharArray()
                    .length - TripServiceConstants.SINGLE_POSITION_INT_VALUE,
                value.toCharArray().length);
        }
        return floatValue;
    }

    /**
     * @brief Method to set Default value.
     */
    public void setDefaultValue() {
        entryLog();
        mAvgFuelConsumption = new byte[]{
            TripServiceConstants.DEFAULT_BYTE_VALUE_THREE,
            TripServiceConstants.DEFAULT_BYTE_VALUE_FF,
        };
        mAvgSpeed = TripServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mPartialOdometer = new byte[]{
            TripServiceConstants.DEFAULT_BYTE_VALUE_F,
            TripServiceConstants.DEFAULT_BYTE_VALUE_FF,
            TripServiceConstants.DEFAULT_BYTE_VALUE_FF,
        };
        mTravelTime = new byte[]{
            TripServiceConstants.DEFAULT_BYTE_VALUE_FF, TripServiceConstants.DEFAULT_BYTE_VALUE_FF,
            TripServiceConstants.DEFAULT_BYTE_VALUE_FF,
            TripServiceConstants.DEFAULT_BYTE_VALUE_FF,
        };

        mAutonomyDistance = new byte[]{
            TripServiceConstants.DEFAULT_BYTE_VALUE_SEVEN,
            TripServiceConstants.DEFAULT_BYTE_VALUE_FF,
        };
        mFuelConsumption1 = TripServiceConstants.DEFAULT_BYTE_VALUE_F;
        mFuelConsumption2 = TripServiceConstants.DEFAULT_BYTE_VALUE_F;
        mFuelConsumption3 = TripServiceConstants.DEFAULT_BYTE_VALUE_F;
        mTotalOdometer = new byte[]{
            TripServiceConstants.DEFAULT_BYTE_VALUE_F, TripServiceConstants.DEFAULT_BYTE_VALUE_FF,
            TripServiceConstants.DEFAULT_BYTE_VALUE_FF,
        };
        exitLog();
    }

    /**
     * @return boolean : Valid status.
     * @brief Method to check if Trip data is valid.
     */
    public boolean isValidData(int tripId) {
        entryLog();
        boolean validStatus = false;
        if (tripId == VsmServiceInterfaceConstants.TripId.TRIP_A_ID || tripId
            == VsmServiceInterfaceConstants.TripId.TRIP_B_ID) {
            if (getAvgFuelConsumptionValue() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE
                || getAvgSpeedValue() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE
                || getPartialOdometerValue() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE
                || getTravelTimeHourValue() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE
                || getTravelTimeMinuteValue() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE
                || getTravelTimeSecondValue() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                validStatus = true;
            }
        } else if (tripId == VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID) {
            if (getFuelConsumption1Value() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE
                || getFuelConsumption2Value() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE
                || getFuelConsumption3Value() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE
                || getAutonomyDistanceValue() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE
                || getTotalOdometerValue() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                validStatus = true;
            }
        } else if (tripId == VsmServiceInterfaceConstants.TripId.FUEL_ID) {
            if (getFuelConsumption1Value() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE
                || getFuelConsumption2Value() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE
                || getFuelConsumption3Value() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE
                || getAutonomyDistanceValue() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE
                || getTotalOdometerValue() != TripServiceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                validStatus = true;
            }
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "VALID DATA, VALUE :" + tripId);
        }
        exitLog();
        return validStatus;
    }
}