/**
 * @file DdServiceEventListener.java
 * @brief IJudgmentListener stub class for driver distraction notification.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.domain.model;

import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief IJudgmentListener stub class for driver distraction notification.
 */
public class DdServiceEventListener extends IJudgmentListener.Stub {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * variable to store object of DdServiceEventHandler
     */
    private DdServiceEventHandler mDdServiceEventHandler;

    /**
     * Instance of DriverDistractionInformation
     */
    private DriverDistractionInformation mDdInfo;

    /**
     * @brief DdServiceEventListener constructor
     * @param ddServiceEventHandler : object of DdServiceEventHandler.
     */
    public DdServiceEventListener(DdServiceEventHandler ddServiceEventHandler) {
        TraceLog.entryLog();
        if (ddServiceEventHandler != null) {
            mDdServiceEventHandler = ddServiceEventHandler;
        }

        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief override method to notify the driver distraction state changed
     * @param judgementType : Type of DriverDistraction
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     */
    @Override
    public void onStateChanged(EJudgmentType judgementType, ERestrictionState state) {
        TraceLog.entryLog();
        if (judgementType != null && state != null) {
            HashMap<String, DriverDistractionInformation> hashMap = new HashMap<>();
            mDdInfo = new DriverDistractionInformation();
            mDdInfo.setDdStateChangeDetails(judgementType, state);
            hashMap.put(RovFotaHmiConstants.KEY_DDSERVICE_DATA, mDdInfo);
            if (mDdServiceEventHandler != null) {
                mDdServiceEventHandler.sendMessage(mDdServiceEventHandler.obtainMessage(
                        RovFotaHmiConstants.TYPE_DRIVER_DISTRACTION_STATUS, hashMap));
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        " DdServiceEventListener onStateChanged DdServiceEventHandler : null",
                        RovFotaHmiConstants.TAG
                                + " DdServiceEventListener onStateChanged DdServiceEventHandler : null");
            }
        }

        TraceLog.exitLog();
    }
}
