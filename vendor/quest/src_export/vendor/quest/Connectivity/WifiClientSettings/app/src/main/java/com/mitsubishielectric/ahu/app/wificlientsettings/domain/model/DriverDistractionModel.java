/**
 * @file      DriverDistractionModel.java
 * @brief     Model class used for Driver Distraction related calls and events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nimitha
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.DdServiceInterface;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.DriverDistractionInformation;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Map;

/**
 * @brief Model class used for Driver Distraction related calls and events.
 */
public class DriverDistractionModel implements IDriverDistractionModel {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance of DdServiceInterface
     */
    private DdServiceInterface mDdServiceInterface;

    /**
     * DriverDistractionPresenter instance
     */
    private final IDriverDistractionPresenter mDriverDistractionPresenter;


    /**
     * @brief DriverDistractionModel constructor
     * @param driverDistractionPresenter : Interface reference to update driver distraction
     *                                  details to DriverDistractionPresenter
     */
    public DriverDistractionModel(IDriverDistractionPresenter driverDistractionPresenter) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
        mDriverDistractionPresenter = driverDistractionPresenter;
    }

    /**
     * @brief Method used to initialize the services.
     * @param context : Instance of Context.
     */
    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        mDdServiceInterface = new DdServiceInterface(this);
        mDdServiceInterface.bindExtendedService(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify HMI when vehicle starts moving.
     * @param map : The service data
     */
    @Override
    public void onVehicleMotionStateChanged(Map map) {
        TraceLog.entryLog();
        if (map != null && !map.isEmpty()) {
            DriverDistractionInformation ddInfo = (DriverDistractionInformation) map
                    .get(WifiClientSettingsHmiConstants.KEY_DDSERVICE_DATA);
            if (ddInfo != null) {
                mLogUtility.info(WifiClientSettingsLogIds.DDMODEL_ONVEHICLEMOTIONSTATECHANGED,
                        " ddInfo JudgementType: " + ddInfo.getJudgementType(),
                        WifiClientSettingsHmiConstants.TAG + " ddInfo JudgementType: " + ddInfo.getJudgementType());
                if (WifiClientData.getCountryCode() == WifiClientSettingsHmiConstants.HONG_KONG_COUNTRY_CODE) {
                    if (ddInfo.getJudgementType() == EJudgmentType.Type1) {
                        mDriverDistractionPresenter.onVehicleMotionStateChanged(ddInfo.getState());
                    }
                } else {
                    if ((ddInfo.getJudgementType() == EJudgmentType.Type4)) {
                        mDriverDistractionPresenter.onVehicleMotionStateChanged(ddInfo.getState());
                    }
                }
            }
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.DDMODEL_ONVEHICLEMOTIONSTATECHANGED_INVALID_MAP,
                    " Invalid Map",
                    WifiClientSettingsHmiConstants.TAG + " Invalid Map");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get driver distraction status.
     * @return int : Restriction state RESTRICTED/NOT_RESTRICTED
     */
    @Override
    public int getDriverDistractionStatus() {
        TraceLog.entryLog();
        int state = WifiClientSettingsHmiConstants.JudgmentState.NOT_RESTRICTED;
        ERestrictionState restrictionState = mDdServiceInterface.getVehicleJudgmentState();
        mLogUtility.info(WifiClientSettingsLogIds.DDMODELDDSTATUS,
                " RestrictionState : " + restrictionState,
                WifiClientSettingsHmiConstants.TAG + " RestrictionState : " + restrictionState);
        if (ERestrictionState.RESTRICTED.equals(restrictionState)) {
            state = WifiClientSettingsHmiConstants.JudgmentState.RESTRICTED;
        } else if (ERestrictionState.NOT_RESTRICTED.equals(restrictionState)) {
            state = WifiClientSettingsHmiConstants.JudgmentState.NOT_RESTRICTED;
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.DDMODELJUDGEMENTSTATE_INVALID,
                    " getJudgementState is invalid",
                    WifiClientSettingsHmiConstants.TAG + " getJudgementState is invalid");
        }
        mLogUtility.warn(WifiClientSettingsLogIds.DDMODEL_GETDDSTATUS_RESTRICTION_STATE,
                " Driver Distraction state" + state,
                WifiClientSettingsHmiConstants.TAG + " Driver Distraction state " + state);
        TraceLog.exitLog();
        return state;
    }
}
