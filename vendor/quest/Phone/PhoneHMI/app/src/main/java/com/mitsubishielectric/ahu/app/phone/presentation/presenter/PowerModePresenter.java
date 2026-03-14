/**
 * @file        PowerModePresenter.java
 * @brief       Presenter class used to handle power mode functionality related events.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Raneesh Ahmed
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPowerModeModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PowerModeModel;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Presenter class used to handle power mode functionality related events.
 */
public class PowerModePresenter implements IPowerModePresenter {

    /**
     * Static instance of IPowerModePresenter
     */
    private static IPowerModePresenter sPowerModePresenter;

    /**
     * instance of IPowerModeModel
     */
    private IPowerModeModel mPowerModeModel;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor method
     */
    private PowerModePresenter() {
        TraceLog.entryLog();
        mPowerModeModel = PowerModeModel.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to provide singleton instance of PowerModePresenter
     * @return instance of IPowerModePresenter
     */
    public static synchronized IPowerModePresenter getInstance() {
        TraceLog.entryLog();
        if (sPowerModePresenter == null) {
            sPowerModePresenter = new PowerModePresenter();
        }
        TraceLog.exitLog();
        return sPowerModePresenter;
    }

    /**
     * @brief Function used to notify model about the Yes button click event
     */
    @Override
    public void onPowerOffPopupYesPressed() {
        TraceLog.entryLog();
        if (mPowerModeModel != null) {
            mPowerModeModel.onPowerOffPopupYesPressed();
            mLogUtility.info(PhoneHmiLogIds.PWR_MODE_PRESENTER_POPUP_YES_PRESSED);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PMP_OPOPYP_MPWR_MODE_MDL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify model about the No button click event
     */
    @Override
    public void onPowerOffPopupNoPressed() {
        TraceLog.entryLog();
        if (mPowerModeModel != null) {
            mPowerModeModel.onPowerOffPopupNoPressed();
            mLogUtility.info(PhoneHmiLogIds.PWR_MODE_PRESENTER_POPUP_NO_PRESSED);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PMP_OPOPNP_MPWR_MODE_MDL_NULL);
        }
        TraceLog.exitLog();
    }
}
