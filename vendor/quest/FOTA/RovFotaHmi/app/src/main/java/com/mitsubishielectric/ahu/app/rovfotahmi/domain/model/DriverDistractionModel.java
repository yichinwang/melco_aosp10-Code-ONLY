/**
 * @file DriverDistractionModel.java
 * @brief Model class used for Driver Distraction related calls and events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.domain.model;

import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiLogIds;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaStringConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.IDriverDistractionPresenter;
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
     * DriverDistractionPresenter instance
     */
    private final IDriverDistractionPresenter mDriverDistractionPresenter;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;
    private DdServiceInterface mDdServiceInterface;


    /**
     * @brief DriverDistractionModel constructor
     * @param driverDistractionPresenter : Interface reference to update driver distraction
     *                                  details to DriverDistractionPresenter
     */
    public DriverDistractionModel(IDriverDistractionPresenter driverDistractionPresenter) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);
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
        if (mDdServiceInterface != null && service != null) {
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
     * @brief Method to notify HMI when vehicle starts moving.
     * @param map : The service data
     */
    @Override
    public void onVehicleMotionStateChanged(Map map) {
        TraceLog.entryLog();
        if (map != null && !map.isEmpty()) {
            DriverDistractionInformation ddInfo = (DriverDistractionInformation) map
                    .get(RovFotaHmiConstants.KEY_DDSERVICE_DATA);
            if (ddInfo != null && ddInfo.getJudgementType() == EJudgmentType.Type4) {
                mDriverDistractionPresenter.onVehicleMotionStateChanged(ddInfo.getState());
            } else {
                mLogUtility.info(RovFotaHmiLogIds.DDMODEL_ONVEHICLEMOTIONSTATECHANGED_INVALID_JUDGEMENT,
                        " Invalid Judgement Type",
                        RovFotaHmiConstants.TAG + " Invalid Judgement Type");
            }
        } else {
            mLogUtility.warn(RovFotaHmiLogIds.DDMODEL_ONVEHICLEMOTIONSTATECHANGED_INVALID_MAP,
                    " Invalid Map",
                    RovFotaHmiConstants.TAG + " Invalid Map");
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
        int state = RovFotaStringConstants.JudgmentState.NOT_RESTRICTED;
        ERestrictionState restrictionState = mDdServiceInterface.getVehicleJudgmentState();

        mLogUtility.info(RovFotaHmiLogIds.DDMODELDDSTATUS,
                " RestrictionState : " + restrictionState,
                RovFotaHmiConstants.TAG + " RestrictionState : " + restrictionState);
        if (ERestrictionState.RESTRICTED.equals(restrictionState)) {
            state = RovFotaStringConstants.JudgmentState.RESTRICTED;
        } else if (ERestrictionState.NOT_RESTRICTED.equals(restrictionState)) {
            state = RovFotaStringConstants.JudgmentState.NOT_RESTRICTED;
        } else {
            mLogUtility.warn(RovFotaHmiLogIds.DDMODELJUDGEMENTSTATE_INVALID,
                    " getJudgementState is invalid",
                    RovFotaHmiConstants.TAG + " getJudgementState is invalid");
        }
        mLogUtility.warn(RovFotaHmiLogIds.DDMODEL_GETDDSTATUS_RESTRICTION_STATE, state,
                RovFotaHmiConstants.TAG + " Driver Distraction state " + state);
        TraceLog.exitLog();
        return state;
    }

}
