/**
 * @file DriverDistractionPresenter.java
 * @brief Presenter class used for Driver Distraction related calls and events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter;

import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaStringConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.DriverDistractionModel;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.IDriverDistractionView;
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
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);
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
        TraceLog.entryLog();
        if (mDriverDistractionModel != null) {
            mDriverDistractionModel.initialize(context);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set iBinder the services.
     * @param service : Instance of IBinder.
     */
    @Override
    public void setBinder(IBinder service) {
        TraceLog.entryLog();
        if (mDriverDistractionModel != null) {
            mDriverDistractionModel.setBinder(service);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onServiceDisconnected() {
        TraceLog.entryLog();
        if (mDriverDistractionModel != null) {
            mDriverDistractionModel.onServiceDisconnected();
        }
        TraceLog.exitLog();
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
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " DriverDistractionPresenter addView DriverDistractionView : null",
                    RovFotaHmiConstants.TAG + " DriverDistractionPresenter addView DriverDistractionView : null");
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
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " DriverDistractionPresenter removeView DriverDistractionView null",
                    RovFotaHmiConstants.TAG + " DriverDistractionPresenter removeView DriverDistractionView null");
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
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        " DriverDistractionPresenter onVehicleMotionStateChanged DriverDistractionView Null",
                        RovFotaHmiConstants.TAG
                                + " DriverDistractionPresenter onVehicleMotionStateChanged DriverDistractionView Null");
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
        int distractionStatus = RovFotaStringConstants.JudgmentState.NOT_RESTRICTED;
        if (mDriverDistractionModel != null) {
            distractionStatus = mDriverDistractionModel.getDriverDistractionStatus();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " DriverDistractionPresenter getDriverDistractionStatus mDriverDistractionModel : null",
                    RovFotaHmiConstants.TAG
                            + " DriverDistractionPresenter getDriverDistractionStatus mDriverDistractionModel : null");
        }
        TraceLog.exitLog();
        return distractionStatus;
    }


}
