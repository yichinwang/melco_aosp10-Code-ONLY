/**
 * @file      DriverDistractionInformation.java
 * @brief     This file is used get Driver Distraction information.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

/**
 * @brief This class is used get the DriverDistraction information.
 */
public class DriverDistractionInformation {

    /**
     * To store the Driver Distraction Type
     */
    int mJudgementType;

    /**
     * To store the Driver Distraction State
     */
    int mState;

    /**
     * @brief Method to get the Driver Distraction Type
     * @return Driver Distraction Type
     */
    public int getJudgementType() {

        return mJudgementType;
    }

    /**
     * @brief Method to set the Driver Distraction Type
     * @param judgementType : Driver Distraction Type
     */
    public void setJudgementType(int judgementType) {

        this.mJudgementType = judgementType;
    }

    /**
     * @brief  Method to get the Driver Distraction state
     * @return int : Judgement state zero/one
     */
    public int getState() {

        return mState;
    }

    /**
     * @brief Method to set the Driver Distraction state
     * @param state : Judgement state zero/one
     */
    public void setState(int state) {

        this.mState = state;
    }

    /**
     * @brief Method for storing Driver Distraction details
     * @param judgementType : Driver Distraction Type
     * @param state : Driver Distraction state
     */
    public void setDdStateChangeDetails(int judgementType, int state) {
        mJudgementType = judgementType;
        mState = state;
    }

}
