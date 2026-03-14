/**
 * @file      ExternalTempResponseStructure.java
 * @brief     This class represents the structure for EXternal Temperature response
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Sarita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;

/**
 * @brief This class represents the structure for Trip response.
 */
public class ExternalTempResponseStructure {

    /**
     * Variable to store the value of Ign status
     */
    private byte mCmdIgnSts;
    /**
     * Variable to store the value of Ign  fail status
     */
    private byte mCmdIgnFailSts;
    /**
     * Variable to store the value of external temperature in celsius
     */
    private byte[] mExternalTemperatureC;
    /**
     * Variable to store the value of external temperature in fahrenheit
     */
    private byte[] mExternalTemperatureF;
    /**
     * Variable to store the value of external temperature fail status
     */
    private byte mExternalTemperatureFailSts;
    /**
     * Variable to store the value of drive style status
     */
    private byte mDriveStyleSts;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public ExternalTempResponseStructure() {

        entryLog();
        mCmdIgnSts = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mCmdIgnFailSts = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mExternalTemperatureC = new byte[]{VsmServiceConstants.DEFAULT_BYTE_VALUE_FF,
            VsmServiceConstants.DEFAULT_BYTE_VALUE_FF,
        };
        mExternalTemperatureF = new byte[]{VsmServiceConstants.DEFAULT_BYTE_VALUE_FF,
            VsmServiceConstants.DEFAULT_BYTE_VALUE_FF,
        };
        mExternalTemperatureFailSts = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mDriveStyleSts = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        exitLog();
    }

    /**
     * @brief Parametrized constructor to initialize the variables based on the response.
     * @param data : Data byte array.
     */
    public ExternalTempResponseStructure(byte[] data) {

        entryLog();
        if (data.length == VsmServiceConstants.ETEMP_SIZE) {

            mCmdIgnSts = data[0];
            mCmdIgnFailSts = data[1];
            mExternalTemperatureC = new byte[]{data[2], data[3]};
            mExternalTemperatureF = new byte[]{data[4], data[5]};
            mExternalTemperatureFailSts = data[6];
            mDriveStyleSts = data[7];
        }
        exitLog();


    }

    /**
     * @return byte[] : ign status value.
     * @brief Getter method to get the value of ign status.
     */
    public byte getCmdIgnSts() {
        return mCmdIgnSts;
    }

    /**
     * @param cmdIgnSts : ign status value.
     * @brief Setter method to set the value of ign status.
     */
    public void setCmdIgnSts(byte cmdIgnSts) {
        this.mCmdIgnSts = cmdIgnSts;
    }

    /**
     * @return byte[] : ign fail status value.
     * @brief Getter method to get the value of ign fail status.
     */
    public byte getCmdIgnFailSts() {
        return mCmdIgnFailSts;
    }

    /**
     * @param cmdIgnFailSts : ign fail status value.
     * @brief Setter method to set the value of ign status.
     */
    public void setCmdIgnFailSts(byte cmdIgnFailSts) {
        this.mCmdIgnFailSts = cmdIgnFailSts;
    }

    /**
     * @return byte[] : celsius status value.
     * @brief Getter method to get the value of external temperature in celsius.
     */
    public byte[] getExternalTemperatureC() {
        byte[] externalTemperature;
        if (mExternalTemperatureC != null) {
            externalTemperature =  mExternalTemperatureC.clone();
        } else {
            externalTemperature = null;
        }
        return externalTemperature;
    }

    /**
     * @param externalTemperatureC : celsius value.
     * @brief Setter method to set the value of external temperatue in celsius.
     */
    public void setExternalTemperatureC(byte[] externalTemperatureC) {
        if (externalTemperatureC != null) {
            this.mExternalTemperatureC = externalTemperatureC.clone();
        }
    }

    /**
     * @return byte[] : celsius  value.
     * @brief Getter method to get the value of external temperature in fahrenheit.
     */
    public byte[] getExternalTemperatureF() {
        byte[] externalTemperatureF;
        if (mExternalTemperatureF != null) {
            externalTemperatureF =  mExternalTemperatureF.clone();
        } else {
            externalTemperatureF = null;
        }
        return externalTemperatureF;
    }

    /**
     * @param externalTemperatureF : fahrenheit value.
     * @brief Setter method to set the value of external temperatue in fahrenheit.
     */
    public void setExternalTemperatureF(byte[] externalTemperatureF) {
        if (externalTemperatureF != null) {
            this.mExternalTemperatureF = externalTemperatureF.clone();
        }
    }

    /**
     * @return byte[] :  fail status value.
     * @brief Getter method to get the value of external temperature fail status.
     */
    public byte getExternalTemperatureFailSts() {
        return mExternalTemperatureFailSts;
    }

    /**
     * @param externalTemperatureFailSts : fail status value.
     * @brief Setter method to set the value of external temperatue in fahrenheit.
     */
    public void setExternalTemperatureFailSts(byte externalTemperatureFailSts) {
        this.mExternalTemperatureFailSts = externalTemperatureFailSts;
    }

    /**
     * @return byte[] : drive style status value.
     * @brief Getter method to get the value of drive style status.
     */
    public byte getDriveStyleSts() {
        return mDriveStyleSts;
    }

    /**
     * @param driveStyleSts : drive style status status value.
     * @brief Setter method to set the value of drive style status.
     */
    public void setDriveStyleSts(byte driveStyleSts) {
        this.mDriveStyleSts = driveStyleSts;
    }

    /**
     * @return int : celsius value.
     * @brief Getter method to get the value of EXternal temperature in celsius.
     */
    public int getExternalTemperatureCVal() {
        return ((mExternalTemperatureC[1] & 0XFF) | ((mExternalTemperatureC[0] & 0XFF) << 8));
    }

    /**
     * @return int : fahrenheit value.
     * @brief Getter method to get the value of EXternal temperature in fahrenheit.
     */
    public int getExternalTemperatureFVal() {
        return ((mExternalTemperatureF[1] & 0XFF) | ((mExternalTemperatureF[0] & 0XFF) << 8));
    }


}
