/**
 * @file        CloudStatusDataClass.java
 * @brief       This class used to store cloud status model
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Ashil.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp;


/**
 * @brief CloudStatusDataClass Data class for cloud status.
 */
public class CloudStatusDataClass {

    /**
     * Variable used to store cloud change status from other module
     */
    private int mChangeStatus = -1;

    /**
     * Variable used to store key value status from other module
     */
    private boolean mStatus = false;

    /**
     * public constructor
     */
    public CloudStatusDataClass() {
    }

    /**
     * @brief constructor
     * @param status key value status
     */
    public CloudStatusDataClass(boolean status) {
        this.mStatus = status;
    }

    /**
     * @breif Method to get change status
     * @return change status
     */
    public int getChangeStatus() {
        return mChangeStatus;
    }

    /**
     * @breif Method to set change status
     */
    public void setChangeStatus(int changeStatus) {
        this.mChangeStatus = changeStatus;
    }

    /**
     * @breif Method to get status
     * @return status
     */
    public boolean isStatus() {
        return mStatus;
    }

    /**
     * @breif Method to set status
     */
    public void setStatus(boolean status) {
        this.mStatus = status;
    }
}
