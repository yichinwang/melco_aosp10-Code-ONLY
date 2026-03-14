/**
 * @file       UnitsCpuComConstants.java
 * @brief      UnitsCpuComConstants allows to get CAN values based on specific condition under units.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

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
            case VsmServiceInterfaceConstants.Units.FUEL_KM_PER_LITRE :
                consumptionValue = VsmServiceInterfaceConstants.ZERO_INDEX;
                break;
            case VsmServiceInterfaceConstants.Units.FUEL_LITRE_PER_HUNDRED_KM :
                consumptionValue = VsmServiceInterfaceConstants.FIRST_INDEX;
                break;
            case VsmServiceInterfaceConstants.Units.FUEL_MPG_UK :
                consumptionValue = VsmServiceInterfaceConstants.SECOND_INDEX;
                break;
            case VsmServiceInterfaceConstants.Units.FUEL_MPG_US :
                consumptionValue = VsmServiceInterfaceConstants.SECOND_INDEX;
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
        if (temperature == VsmServiceInterfaceConstants.Units.TEMPERATURE_CELSIUS) {
            temperatureValue = VsmServiceInterfaceConstants.ZERO_INDEX;
        } else {
            temperatureValue = VsmServiceInterfaceConstants.FIRST_INDEX;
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
            case VsmServiceInterfaceConstants.Units.PRESSURE_KPA :
                pressureValue = VsmServiceInterfaceConstants.ZERO_INDEX;
                break;
            case VsmServiceInterfaceConstants.Units.PRESSURE_PSI :
                pressureValue = VsmServiceInterfaceConstants.FIRST_INDEX;
                break;
            case VsmServiceInterfaceConstants.Units.PRESSURE_BAR :
                pressureValue = VsmServiceInterfaceConstants.SECOND_INDEX;
                break;
            default:
                break;
        }
        exitLog();
        return pressureValue;
    }

    /**
     * @brief Method to get Pnet CAN value based on Pressure Property.
     * @param pressure : Target Pressure property
     * @return int : CAN value
     */
    public int getPressurePnetValue(int pressure) {
        entryLog();
        int pressureValue = 0;

        switch (pressure) {
            case VsmServiceInterfaceConstants.Units.PRESSURE_PSI :
                pressureValue = VsmServiceInterfaceConstants.ZERO_INDEX;
                break;
            case VsmServiceInterfaceConstants.Units.PRESSURE_KPA :
                pressureValue = VsmServiceInterfaceConstants.FIRST_INDEX;
                break;
            case VsmServiceInterfaceConstants.Units.PRESSURE_BAR :
                pressureValue = VsmServiceInterfaceConstants.SECOND_INDEX;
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
        if (distance == VsmServiceInterfaceConstants.Units.DISTANCE_KM) {
            distanceValue = VsmServiceInterfaceConstants.ZERO_INDEX;
        } else {
            distanceValue = VsmServiceInterfaceConstants.FIRST_INDEX;
        }
        exitLog();
        return distanceValue;
    }

    /**
     * @brief Method to get CAN value based on speed Property.
     * @param speed : Target speed property
     * @return int : CAN value
     */
    public int getSpeedValue(int speed) {
        entryLog();
        int distanceValue;
        if (speed == VsmServiceInterfaceConstants.Units.MPH) {
            distanceValue = VsmServiceInterfaceConstants.ZERO_INDEX;
        } else {
            distanceValue = VsmServiceInterfaceConstants.FIRST_INDEX;
        }
        exitLog();
        return distanceValue;

    }
}
