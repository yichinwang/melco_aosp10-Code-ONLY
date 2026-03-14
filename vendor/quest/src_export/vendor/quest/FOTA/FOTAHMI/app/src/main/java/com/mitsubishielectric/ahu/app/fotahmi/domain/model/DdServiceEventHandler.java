/**
 * @file      DdServiceEventHandler.java
 * @brief     Handler class for driver distraction events
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Binet B
 */

package com.mitsubishielectric.ahu.app.fotahmi.domain.model;

import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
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
        mDriverDistractionModel = driverDistractionModel;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);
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
        mLogUtility.info(FotaHmiLogIds.DDSERVICEEVENTHANDLER_TYPE,
                type,
                FotaHmiConstants.TAG + " handleMessage Type : " + type);
        HashMap hashMap = (HashMap) msg.obj;
        if (type == FotaHmiConstants.TYPE_DRIVER_DISTRACTION_STATUS) {
            if (mDriverDistractionModel != null) {
                mDriverDistractionModel.onVehicleMotionStateChanged(hashMap);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        " DdServiceEventHandler handleMessage mDriverDistractionModel : null",
                        FotaHmiConstants.TAG + " DdServiceEventHandler handleMessage mDriverDistractionModel : null");
            }
        } else {
            mLogUtility.warn(FotaHmiLogIds.DDSERVICEEVENTHANDLER_INVALID_MAP,
                    " Unhandled message",
                    FotaHmiConstants.TAG + " Unhandled message");
        }
        TraceLog.exitLog();
    }
}
