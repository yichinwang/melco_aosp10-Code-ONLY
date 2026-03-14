/**
 * @file       UnitsCpuComConstants.java
 * @brief      UnitsCpuComConstants allows to get CAN values based on specific condition under units.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

public class UnitsCpuComConstants {

    /**
     * @brief Method to get CAN value based on Fuel Consumption Property.
     * @param fuelConsumption : Target Fuel Consumption property.
     * @return int : CAN value
     */
    public int getConsumptionValue(int fuelConsumption) {
        entryLog();
        int consumptionValue = 0;
        switch (fuelConsumption) {
            case IpcManagerConstants.Units.FUEL_KM_PER_LITRE :
                consumptionValue = IpcManagerConstants.ZERO_INDEX;
                break;
            case IpcManagerConstants.Units.FUEL_LITRE_PER_HUNDRED_KM :
                consumptionValue = IpcManagerConstants.FIRST_INDEX;
                break;
            case IpcManagerConstants.Units.FUEL_MPG_UK :
                consumptionValue = IpcManagerConstants.SECOND_INDEX;
                break;
            case IpcManagerConstants.Units.FUEL_MPG_US :
                consumptionValue = IpcManagerConstants.THIRD_INDEX;
                break;
            default:
                break;
        }
        exitLog();
        return consumptionValue;
    }

    /**
     * @brief Method to get CAN value based on Temperature Property.
     * @param temperature : Target Temperature property
     * @return int : CAN value
     */
    public int getTemperatureValue(int temperature) {
        entryLog();
        int temperatureValue;
        if (temperature == IpcManagerConstants.Units.TEMPERATURE_CELSIUS) {
            temperatureValue = IpcManagerConstants.ZERO_INDEX;
        } else {
            temperatureValue = IpcManagerConstants.FIRST_INDEX;
        }
        exitLog();
        return temperatureValue;
    }

    /**
     * @brief Method to get CAN value based on Pressure Property.
     * @param pressure : Target Pressure property
     * @return int : CAN value
     */
    public int getPressureValue(int pressure) {
        entryLog();
        int pressureValue = 0;
        switch (pressure) {
            case IpcManagerConstants.Units.PRESSURE_KPA :
                pressureValue = IpcManagerConstants.ZERO_INDEX;
                break;
            case IpcManagerConstants.Units.PRESSURE_PSI :
                pressureValue = IpcManagerConstants.FIRST_INDEX;
                break;
            case IpcManagerConstants.Units.PRESSURE_BAR :
                pressureValue = IpcManagerConstants.SECOND_INDEX;
                break;
            default:
                break;
        }
        exitLog();
        return pressureValue;
    }

    /**
     * @brief Method to get CAN value based on Distance Property.
     * @param distance : Target Distance property
     * @return int : CAN value
     */
    public int getDistanceValue(int distance) {
        entryLog();
        int distanceValue;
        if (distance == IpcManagerConstants.Units.DISTANCE_KM) {
            distanceValue = IpcManagerConstants.ZERO_INDEX;
        } else {
            distanceValue = IpcManagerConstants.FIRST_INDEX;
        }
        exitLog();
        return distanceValue;
    }

}
