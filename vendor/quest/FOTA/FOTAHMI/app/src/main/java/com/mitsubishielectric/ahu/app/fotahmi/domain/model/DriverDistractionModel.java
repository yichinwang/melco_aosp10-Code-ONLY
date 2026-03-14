/**
 * @file      DriverDistractionModel.java
 * @brief     Model class used for Driver Distraction related calls and events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nimitha
 */

package com.mitsubishielectric.ahu.app.fotahmi.domain.model;

import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaStringConstants;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.IDriverDistractionPresenter;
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
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);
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
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set iBinder the services.
     * @param service : Instance of IBinder.
     */
    @Override
    public void setBinder(IBinder service) {
        TraceLog.entryLog();
        if (mDdServiceInterface != null) {
            mDdServiceInterface.setDdControlServiceBinder(service);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onServiceDisconnected() {
        TraceLog.entryLog();
        if (mDdServiceInterface != null) {
            mDdServiceInterface.unSubscibeListeners();
        }
        TraceLog.exitLog();
    }

    /**
     * @param map : The service data
     * @brief Method to notify HMI when vehicle starts moving.
     */
    @Override
    public void onVehicleMotionStateChanged(Map map) {
        TraceLog.entryLog();
        if (map != null && !map.isEmpty()) {
            DriverDistractionInformation ddInfo = (DriverDistractionInformation) map
                    .get(FotaHmiConstants.KEY_DDSERVICE_DATA);
            if (ddInfo != null) {
                if (SoftwareUpdateData.getCountryCode() == FotaHmiConstants.HONG_KONG_COUNTRY_CODE) {
                    if (ddInfo.getJudgementType() == EJudgmentType.Type1) {
                        mDriverDistractionPresenter.onVehicleMotionStateChanged(ddInfo.getState());
                    }
                } else {
                    if ((ddInfo.getJudgementType() == EJudgmentType.Type4)) {
                        mDriverDistractionPresenter.onVehicleMotionStateChanged(ddInfo.getState());
                    }
                }
            } else {
                mLogUtility.info(FotaHmiLogIds.DDMODEL_ONVEHICLEMOTIONSTATECHANGED_INVALID_JUDGEMENT,
                        " Invalid Judgement Type",
                        FotaHmiConstants.TAG + " Invalid Judgement Type");
            }
        } else {
            mLogUtility.warn(FotaHmiLogIds.DDMODEL_ONVEHICLEMOTIONSTATECHANGED_INVALID_MAP,
                    " Invalid Map",
                    FotaHmiConstants.TAG + " Invalid Map");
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
        int state = FotaStringConstants.JudgmentState.NOT_RESTRICTED;
        ERestrictionState restrictionState = mDdServiceInterface.getVehicleJudgmentState();

        mLogUtility.info(FotaHmiLogIds.DDMODELDDSTATUS,
                " RestrictionState : " + restrictionState,
                FotaHmiConstants.TAG + " RestrictionState : " + restrictionState);
        if (ERestrictionState.RESTRICTED.equals(restrictionState)) {
            state = FotaStringConstants.JudgmentState.RESTRICTED;
        } else if (ERestrictionState.NOT_RESTRICTED.equals(restrictionState)) {
            state = FotaStringConstants.JudgmentState.NOT_RESTRICTED;
        } else {
            mLogUtility.warn(FotaHmiLogIds.DDMODELJUDGEMENTSTATE_INVALID,
                    " getJudgementState is invalid",
                    FotaHmiConstants.TAG + " getJudgementState is invalid");
        }
        mLogUtility.warn(FotaHmiLogIds.DDMODEL_GETDDSTATUS_RESTRICTION_STATE,
                  state,
                FotaHmiConstants.TAG + " Driver Distraction state " + state);
        TraceLog.exitLog();
        return state;
    }

}
