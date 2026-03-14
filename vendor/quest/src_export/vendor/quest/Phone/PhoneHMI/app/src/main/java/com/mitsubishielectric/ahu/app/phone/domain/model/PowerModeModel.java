/**
 * @file        PowerModeModel.java
 * @brief       Model class to handle power mode functionality related events, method and data.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Raneesh Ahmed
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Model class used to handle power mode functionality related events, method and data.
 */
public class PowerModeModel implements IPowerModeModel {

    /**
     * Static instance of IPowerModeModel
     */
    private static IPowerModeModel sPowerModeModel;

    /**
     * variable to store object of PhoneServiceInterface
     */
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor method
     */
    private PowerModeModel() {
        mPhoneServiceInterface = PhoneServiceInterface.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to provide singleton instance of PowerModeModel
     * @return instance of PowerModeModel
     */
    public static synchronized IPowerModeModel getInstance() {
        TraceLog.entryLog();
        if (sPowerModeModel == null) {
            sPowerModeModel = new PowerModeModel();
        }
        TraceLog.exitLog();
        return sPowerModeModel;
    }

    /**
     *  @brief Function used to notify Phone Service about the Yes button click event
     */
    @Override
    public void onPowerOffPopupYesPressed() {
        TraceLog.entryLog();
        if (mPhoneServiceInterface != null) {
            mPhoneServiceInterface.setPowerOffState(PhoneConstants.PowerOffState.POWER_OFF);
            mLogUtility.info(PhoneHmiLogIds.PWR_MODE_MODEL_POPUP_YES_PRESSED,
                    "PowerModeModel onPowerOffPopupYesPressed");
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PMM_OPOPYP_MPHN_SRVC_INTERFACE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify Phone Service about the No button click event
     */
    @Override
    public void onPowerOffPopupNoPressed() {
        TraceLog.entryLog();
        if (mPhoneServiceInterface != null) {
            mPhoneServiceInterface.setPowerOffState(PhoneConstants.PowerOffState.NOT_POWER_OFF);
            mLogUtility.info(PhoneHmiLogIds.PWR_MODE_MODEL_POPUP_NO_PRESSED);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PMM_OPOPNP_MPHN_SRVC_INTERFACE_NULL);
        }
        TraceLog.exitLog();
    }
}
