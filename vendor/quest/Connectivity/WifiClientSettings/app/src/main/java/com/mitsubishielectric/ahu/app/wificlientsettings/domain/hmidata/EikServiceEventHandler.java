/**
 * @file      EikServiceEventHandler.java
 * @brief     Handler class for EIKServiceEvent
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Krishnendhu
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.IWiFiDetailsModel;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Handler class for EIKService related events.
 */
public class EikServiceEventHandler extends Handler {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance of IDriverDistractionModel.
     */
    private IWiFiDetailsModel mIWiFiDetailsModel = null;

    /**
     * @brief Default constructor of the class DdServiceEventHandler.
     */
    private EikServiceEventHandler() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Constructor of the class DdServiceEventHandler.
     * @param iWiFiDetailsModel : Interface reference to update call details from WifiDetailModel
     */
    public EikServiceEventHandler(IWiFiDetailsModel iWiFiDetailsModel) {
        TraceLog.entryLog();
        mIWiFiDetailsModel = iWiFiDetailsModel;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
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
        mLogUtility.info(WifiClientSettingsLogIds.DDSERVICEEVENTHANDLER_TYPE,
                " Type : " + type,
                WifiClientSettingsHmiConstants.TAG + " Type : " + type);
        if (type == WifiClientSettingsHmiConstants.BACK_BUTTON_EVENT) {
            if (mIWiFiDetailsModel != null) {
                mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                        "EIKHandler mIWiFiDetailsModel.onHkBackBtnPressed()",
                        WifiClientSettingsHmiConstants.TAG + "EIKHandler mIWiFiDetailsModel.onHkBackBtnPressed()");
                mIWiFiDetailsModel.onHkBackBtnPressed();
            } else {
                mLogUtility.warn(WifiClientSettingsLogIds.DDSERVICEEVENTHANDLER_DETAILMODEL,
                        "mIWiFiDetailsModel is null",
                        WifiClientSettingsHmiConstants.TAG + " mIWiFiDetailsModel is null");
            }
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.DDSERVICEEVENTHANDLER_INVALID_MAP,
                    "Unhandled message",
                    WifiClientSettingsHmiConstants.TAG + " Unhandled message");
        }

        TraceLog.exitLog();
    }
}
