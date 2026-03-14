/**
 * @file      CameraResponseStructure.java
 * @brief     This class represents the structure for  Camera response
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Ramzi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;

public class CameraResponseStructure {

    /**
     * Variable to store the value of Camera Dynamic Grid
     */
    private byte mCameraDynamicGrid;

    /**
     * Variable to store the value of Camera Dynamic Grid fail status
     */
    private byte mCameraDynamicGridFailStatus;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public CameraResponseStructure() {

        entryLog();
        mCameraDynamicGrid = VsmServiceConstants.DEFAULT_INT_VALUE;
        mCameraDynamicGridFailStatus = VsmServiceConstants.DEFAULT_INT_VALUE;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Camera Dynamic Grid.
     * @return int : Camera Dynamic Grid value.
     */
    public int getCameraDynamicGridValue() {

        entryLog();
        int cameraDynamicGrid = (int) mCameraDynamicGrid;
        exitLog();
        return cameraDynamicGrid;
    }


    /**
     * @brief Getter method to get the value of Camera Dynamic Grid fail status.
     * @return int : Camera Dynamic Grid fail status value.
     */
    public int getCameraDynamicGridFailStatusValue() {

        entryLog();
        int cameraDynamicGridFailStatus = (int) mCameraDynamicGridFailStatus;
        exitLog();
        return cameraDynamicGridFailStatus;
    }

    /**
     * @brief Getter method to get the value of Camera Dynamic Grid.
     * @return int : Camera Dynamic Grid value.
     */
    public byte getCameraDynamicGrid() {
        entryLog();
        exitLog();
        return mCameraDynamicGrid;
    }

    /**
     * @brief Getter method to get the value of Camera Dynamic Grid fail status.
     * @return int : Camera Dynamic Grid value.
     */
    public byte getCameraDynamicGridFailStatus() {
        entryLog();
        exitLog();
        return mCameraDynamicGridFailStatus;
    }

    /**
     * @brief Setter method to set the value of Camera Dynamic Grid.
     * @param cameraDynamicGrid : Camera Dynamic Grid value.
     */
    public void setCameraDynamicGrid(byte cameraDynamicGrid) {
        entryLog();
        mCameraDynamicGrid = cameraDynamicGrid;
        exitLog();
    }

    /**
     * @brief Setter method to set the value of Camera Dynamic Grid fail status.
     * @param cameraDynamicGridFailStatus : Camera Dynamic Grid fail status value.
     */
    public void setCameraDynamicGridFailStatus(byte cameraDynamicGridFailStatus) {

        entryLog();
        mCameraDynamicGrid = cameraDynamicGridFailStatus;
        exitLog();
    }

}
