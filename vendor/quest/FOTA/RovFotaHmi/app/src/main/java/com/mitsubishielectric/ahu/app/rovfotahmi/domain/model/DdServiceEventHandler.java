/**
 * @file DdServiceEventHandler.java
 * @brief Handler class for driver distraction events
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.domain.model;

import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief Handler class for driver distraction related events.
 */
public class DdServiceEventHandler extends Handler {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance of IDriverDistractionModel.
     */
    private IDriverDistractionModel mDriverDistractionModel = null;

    /**
     * @brief Default constructor of the class DdServiceEventHandler.
     */
    private DdServiceEventHandler() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Constructor of the class DdServiceEventHandler.
     * @param driverDistractionModel : Interface reference to update call details from WifiDetailModel
     */
    public DdServiceEventHandler(IDriverDistractionModel driverDistractionModel) {
        TraceLog.entryLog();
        if (driverDistractionModel != null) {
            mDriverDistractionModel = driverDistractionModel;
        }
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is invoked when handler send message.
     * @param msg : Message
     */
    @Override
    public void handleMessage(Message msg) {
        TraceLog.entryLog();
        int type = msg.what;
        mLogUtility.info(RovFotaHmiLogIds.DDSERVICEEVENTHANDLER_TYPE,
                type,
                RovFotaHmiConstants.TAG + " handleMessage Type : " + type);
        HashMap hashMap = (HashMap) msg.obj;
        if (type == RovFotaHmiConstants.TYPE_DRIVER_DISTRACTION_STATUS && hashMap != null) {
            if (mDriverDistractionModel != null) {
                mDriverDistractionModel.onVehicleMotionStateChanged(hashMap);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        " DdServiceEventHandler handleMessage mDriverDistractionModel : null",
                        RovFotaHmiConstants.TAG
                                + " DdServiceEventHandler handleMessage mDriverDistractionModel : null");
            }
        } else {
            mLogUtility.warn(RovFotaHmiLogIds.DDSERVICEEVENTHANDLER_INVALID_MAP,
                    " Unhandled message",
                    RovFotaHmiConstants.TAG + " Unhandled message");
        }

        TraceLog.exitLog();
    }
}
