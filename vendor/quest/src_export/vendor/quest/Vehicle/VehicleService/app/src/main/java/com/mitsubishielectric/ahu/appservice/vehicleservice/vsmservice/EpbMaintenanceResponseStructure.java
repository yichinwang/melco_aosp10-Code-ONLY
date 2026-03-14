/**
 * @file       EpbMaintenanceResponseStructure.java
 * @brief      EpbMaintenanceResponseStructure class contains all the command structure for the EPB feature.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;

/**
 * @brief Class to provide the structure of the EPB response.
 * */
public class EpbMaintenanceResponseStructure {
    /**
     * Variable to store the value of Camera Dynamic Grid
     */
    private byte[] mData;

    /**
     * Instance of byte value for the MaintenanceMode Status.
     */
    private byte mMaintenanceModeStatus;

    /**
     * Instance of byte value for the HmiIndicationMode Status.
     */
    private byte mHmiIndicationModeStatus;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    EpbMaintenanceResponseStructure() {

        entryLog();
        mMaintenanceModeStatus = VsmServiceConstants.DEFAULT_INT_VALUE;
        mHmiIndicationModeStatus = VsmServiceConstants.DEFAULT_INT_VALUE;
        exitLog();
    }

    /**
     * @brief Method to set the response data. Before extracting mData checking mData is empty or not.
     * @param data Byte mData array.
     */
    public void setmData(byte[] data) {

        if (data != null) {
            this.mData = data.clone();
        }
        if (this.mData != null && this.mData.length > VsmServiceConstants.DEFAULT_INT_VALUE) {
            extractMaintenanceModeStatus();
        }
    }

    /**
     * Collecting the mData set from the mData array.
     */
    private void extractMaintenanceModeStatus() {
        mMaintenanceModeStatus = mData[VsmServiceConstants.EpbDataIndex.STATUS_DATA_INDEX];
        mHmiIndicationModeStatus = mData[VsmServiceConstants.EpbDataIndex.HMI_INDICATION_MODE_INDEX];
    }

    /**
     * @brief Method to get the Maintenance status.
     * @return integer mData value.
     */
    public int getMaintenanceModeStatus() {
        return mMaintenanceModeStatus;
    }

    /**
     * @brief Method to get the HMI indication mData value.
     * @return Integer mData value.
     */
    public int getHmiIndication() {
        return mHmiIndicationModeStatus;
    }
}
