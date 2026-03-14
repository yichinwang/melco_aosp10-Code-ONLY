/**
 * @file      DriverDistractionPresenter.java
 * @brief     Presenter class used for Driver Distraction related calls and events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nimitha
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.DriverDistractionModel;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief Presenter class used for Driver Distraction related calls and events.
 */
public class DriverDistractionPresenter implements IDriverDistractionPresenter {

    /**
     * Instance of DriverDistractionPresenter.
     */
    private static IDriverDistractionPresenter sInstance;

    /**
     * List of IDriverDistractionView.
     */
    private final CopyOnWriteArrayList<IDriverDistractionView> mDriverDistractionViews = new CopyOnWriteArrayList<>();

    /**
     * Instance of DriverDistractionModel.
     */
    private DriverDistractionModel mDriverDistractionModel;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructor of DriverDistractionPresenter.
     */
    private DriverDistractionPresenter() {
        mDriverDistractionModel = new DriverDistractionModel(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
    }

    /**
     * @brief To get the instance of DriverDistractionPresenter
     * @return DriverDistractionPresenter : DriverDistractionPresenter instance
     */
    public static synchronized IDriverDistractionPresenter getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new DriverDistractionPresenter();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method used to initialize the services.
     * @param context : Instance of Context.
     */
    @Override
    public void initialize(Context context) {
        if (mDriverDistractionModel != null) {
            mDriverDistractionModel.initialize(context);
        }
    }

    /**
     * @brief The function is to add the view.
     * @param driverDistractionView : View class reference.
     */
    @Override
    public void addView(IDriverDistractionView driverDistractionView) {
        TraceLog.entryLog();
        if (driverDistractionView != null) {
            mDriverDistractionViews.add(driverDistractionView);
            mLogUtility.warn(WifiClientSettingsLogIds.DDPRESENTER_ADDVIEW,
                    " ADDVIEW success" + driverDistractionView + mDriverDistractionViews.size(),
                    WifiClientSettingsHmiConstants.TAG
                            + " ADDVIEW success" + driverDistractionView + mDriverDistractionViews.size());
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.DDPRESENTER_ADDVIEW,
                    " DriverDistractionView null",
                    WifiClientSettingsHmiConstants.TAG + " DriverDistractionView null");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief The function is to remove the view.
     * @param driverDistractionView : View class reference.
     */
    @Override
    public void removeView(IDriverDistractionView driverDistractionView) {
        TraceLog.entryLog();
        if (driverDistractionView != null) {
            mDriverDistractionViews.remove(driverDistractionView);
            mLogUtility.info(WifiClientSettingsLogIds.DDPRESENTER_REMOVEVIEW,
                    "REMOVEVIEW success" + mDriverDistractionViews.size(),
                    WifiClientSettingsHmiConstants.TAG + "REMOVEVIEW success" + mDriverDistractionViews.size());
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.DDPRESENTER_REMOVEVIEW,
                    " DriverDistractionView null",
                    WifiClientSettingsHmiConstants.TAG + " DriverDistractionView null");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to notify HMI when vehicle starts moving.
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     */
    @Override
    public void onVehicleMotionStateChanged(ERestrictionState state) {
        TraceLog.entryLog();
        for (IDriverDistractionView driverDistractionView : mDriverDistractionViews) {
            if (driverDistractionView != null) {
                driverDistractionView.onVehicleMotionStateChanged(state);
                mLogUtility.warn(WifiClientSettingsLogIds.DDPRESENTER_VEHICLEMOTIONSTATUSCHANGED,
                        " DriverDistractionView" + driverDistractionView + state,
                        WifiClientSettingsHmiConstants.TAG + " DriverDistractionView" + driverDistractionView + state);
            } else {
                mLogUtility.warn(WifiClientSettingsLogIds.WC_DDPRESENTER_VEHICLEMOTIONSTATUSCHANGED_VIEW_NULL,
                        " DriverDistractionView null",
                        WifiClientSettingsHmiConstants.TAG + " DriverDistractionView null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether vehicle is moving.
     * @return int : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     */
    @Override
    public int getDriverDistractionStatus() {
        TraceLog.entryLog();
        int distractionStatus = WifiClientSettingsHmiConstants.JudgmentState.NOT_RESTRICTED;
        if (mDriverDistractionModel != null) {
            distractionStatus = mDriverDistractionModel.getDriverDistractionStatus();
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.DDPRESENTER_DDSTATUS,
                    " mDriverDistractionModel null",
                    WifiClientSettingsHmiConstants.TAG + " mDriverDistractionModel null");
        }
        TraceLog.exitLog();
        return distractionStatus;
    }
}
