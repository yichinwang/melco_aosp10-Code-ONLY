/**
 * @file DriverDistractionInformation.java
 * @brief This class is used store Driver Distraction related information.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.domain.model;

import android.util.Log;

import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiLogIds;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is used get the DriverDistraction information.
 */
public final class DriverDistractionInformation {

    /**
     * To store the Driver Distraction Type
     */
    private EJudgmentType mJudgementType;

    /**
     * To store the Driver Distraction State
     */
    private ERestrictionState mState;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);

    /**
     * @brief Method to get the Driver Distraction Type
     * @return EJudgmentType : Driver Distraction Type
     */
    public EJudgmentType getJudgementType() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mJudgementType;
    }

    /**
     * @brief Method to set the Driver Distraction Type
     * @param judgementType : Driver Distraction Type
     */
    public void setJudgementType(EJudgmentType judgementType) {
        TraceLog.entryLog();
        this.mJudgementType = judgementType;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the restriction state
     * @return ERestrictionState : Restriction state RESTRICTED/NOT_RESTRICTED
     */
    public ERestrictionState getState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mState;
    }

    /**
     * @brief Method to set the restriction state
     * @param state : Restriction state zero/one
     */
    public void setState(ERestrictionState state) {
        TraceLog.entryLog();
        this.mState = state;
        TraceLog.log(Log.INFO, RovFotaHmiConstants.TAG, " Restriction state: " + state);
        mLogUtility.info(RovFotaHmiLogIds.SWUPDATEDDINFORMATION_SETSTATE,
                "Restriction state: " + state,
                RovFotaHmiConstants.TAG + " Restriction state: " + state);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for storing Driver Distraction details
     * @param judgementType : Driver Distraction Type
     * @param state : Driver Distraction restriction state
     */
    public void setDdStateChangeDetails(EJudgmentType judgementType, ERestrictionState state) {
        TraceLog.entryLog();
        mJudgementType = judgementType;
        mState = state;
        TraceLog.exitLog();
    }
}
