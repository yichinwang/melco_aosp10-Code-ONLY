/**
 * @file        FcaAppInfo.java
 * @brief       FcaAppInfo class provides data of FCA app.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;

/**
 * @brief FcaAppInfo class provides data of FCA app.
 */
public class FcaAppInfo implements Comparable {

    /**
     * Member variable to hold the value of Tab sequence no.
     */
    private int mTabSeqNo;

    /**
     * Member variable to hold the value of Tab name.
     */
    private String mTabName = VehicleHmiConstants.DEFAULT_STRING_VALUE;

    /**
     * Member variable to hold the value of Package name.
     */
    private String mPackageName = VehicleHmiConstants.DEFAULT_STRING_VALUE;

    /**
     * Member variable to hold the value of Activity name.
     */
    private String mActivityName = VehicleHmiConstants.DEFAULT_STRING_VALUE;

    /**
     * @brief Default Constructor
     */
    public FcaAppInfo() {
        //Default Constructor
    }

    /**
     * @brief Method to get tab sequence no
     * @return int : tab sequence no
     */
    public int getTabSeqNo() {
        return mTabSeqNo;
    }

    /**
     * @brief Method to set tab sequence no
     * @param tabSeqNo : tab sequence no
     */
    public void setTabSeqNo(int tabSeqNo) {
        this.mTabSeqNo = tabSeqNo;
    }

    /**
     * @brief Method to get tab name
     * @return String : tab name
     */
    public String getTabName() {
        return mTabName;
    }

    /**
     * @brief Method to set tab name
     * @param tabName : tab name
     */
    public void setTabName(String tabName) {
        this.mTabName = tabName;
    }

    /**
     * @brief Method to get Package name
     * @return String : Package name
     */
    public String getPackageName() {
        return mPackageName;
    }

    /**
     * @brief Method to set Package name
     * @param packageName : Package name
     */
    public void setPackageName(String packageName) {
        this.mPackageName = packageName;
    }

    /**
     * @brief Method to get Activity name
     * @return String : Activity name
     */
    public String getActivityName() {
        return mActivityName;
    }

    /**
     * @brief Method to set Activity name
     * @param activityName : Activity name
     */
    public void setActivityName(String activityName) {
        this.mActivityName = activityName;
    }

    /**
     * @brief Method to sort object based on Tab seq no
     * @param o : FcaAppInfo object
     * @return int : compare status
     */
    @Override
    public int compareTo(@NonNull Object o) {
        int status = VehicleHmiConstants.INVALID_INT_VALUE;
        if (o != null) {
            status = this.mTabSeqNo - ((FcaAppInfo) o).mTabSeqNo;

        }
        return status;
    }
}
