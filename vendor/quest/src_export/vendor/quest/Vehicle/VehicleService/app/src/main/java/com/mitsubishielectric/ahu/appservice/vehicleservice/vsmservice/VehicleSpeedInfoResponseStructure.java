/**
 * @file      VehicleSpeedInfoResponseStructure.java
 * @brief     This class represents the structure for vehicle speed info response
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;

/**
 * @brief This class represents the structure for vehicle speed info response.
 */
public class VehicleSpeedInfoResponseStructure {

    /**
     * Variable to store the value of vehicle speed.
     */
    private byte[] mVehicleSpeed;

    /**
     * Variable to store the value of Speed unit
     */
    private byte mSpeedUnit;

    /**
     * Variable to store the value of Vehicle speed VSO fail status
     */
    private byte mVehicleSpeedVsoFail;

    /**
     * Variable to store the value of Vehicle speed VSO
     */
    private byte[] mVehicleSpeedVso;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public VehicleSpeedInfoResponseStructure() {

        entryLog();
        mVehicleSpeed = new byte[]{VsmServiceConstants.DEFAULT_BYTE_VALUE_FF,
            VsmServiceConstants.DEFAULT_BYTE_VALUE_FF,
        };
        mSpeedUnit = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mVehicleSpeedVsoFail = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mVehicleSpeedVso = new byte[]{VsmServiceConstants.DEFAULT_BYTE_VALUE_FF,
            VsmServiceConstants.DEFAULT_BYTE_VALUE_FF,
        };
        exitLog();

    }

    /**
     * @brief Getter method to get the value of vehicle speed.
     * @return byte[] : Vehicle speed value.
     */
    public int getVehicleSpeed() {
        return ((mVehicleSpeed[1] & 0XFF) | ((mVehicleSpeed[0] & 0XFF) << 8));
    }

    /**
     * @brief Setter method to set the value of Vehicle speed value.
     * @param vehicleSpeed : Vehicle speed value.
     */
    public void setVehicleSpeed(byte[] vehicleSpeed) {
        if (vehicleSpeed != null) {
            this.mVehicleSpeed = vehicleSpeed.clone();
        }
    }

    /**
     * @brief Getter method to get the value of Speed unit.
     * @return byte[] : Speed unit value.
     */
    public byte getSpeedUnit() {
        return mSpeedUnit;
    }

    /**
     * @brief Setter method to set the value of vehicle speed unit.
     * @param speedUnit : Vehicle speed unit value.
     */
    public void setSpeedUnit(byte speedUnit) {
        this.mSpeedUnit = speedUnit;
    }

    /**
     * @brief Getter method to get the value of Speed vso fail.
     * @return byte[] : speed vso fail.
     */
    public byte getVehicleSpeedVsoFail() {
        return mVehicleSpeedVsoFail;
    }

    /**
     * @brief Setter method to set the value of vehicle speed VSO fail.
     * @param vehicleSpeedVsoFail : Vehicle speed vso fail value.
     */
    public void setVehicleSpeedVsoFail(byte vehicleSpeedVsoFail) {
        this.mVehicleSpeedVsoFail = vehicleSpeedVsoFail;
    }

    /**
     * @brief Getter method to get the value of Vehicle speed vso.
     * @return int : vehicle speed vso value.
     */
    public int getVehicleSpeedVso() {
        return ((mVehicleSpeedVso[1] & 0XFF) | ((mVehicleSpeedVso[0] & 0XFF) << 8));
    }

    /**
     * @brief Setter method to set the value of vehicle speed VSO.
     * @param vehicleSpeedVso : Vehicle speed vso value.
     */
    public void setVehicleSpeedVso(byte[] vehicleSpeedVso) {
        if (vehicleSpeedVso != null)  {
            this.mVehicleSpeedVso = vehicleSpeedVso.clone();
        }
    }

}
