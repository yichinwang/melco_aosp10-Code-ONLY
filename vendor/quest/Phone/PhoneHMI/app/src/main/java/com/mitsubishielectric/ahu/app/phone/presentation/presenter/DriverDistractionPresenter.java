/**
 * @file      DriverDistractionPresenter.java
 * @brief     Class used to pass DriverDistraction values.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.model.DriverDistractionModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDriverDistractionModel;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief This is a presenter class used to pass DriverDistraction details.
 */
public class DriverDistractionPresenter implements IDriverDistractionPresenter,
        IDriverDistractionModel.IDriverDistractionStatusChange {

    /**
     * DriverDistractionPresenter instance
     */
    private static IDriverDistractionPresenter sInstance;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * List of IDriverDistractionView
     */
    private final CopyOnWriteArrayList<IDriverDistractionView> mDriverDistractionView;

    /**
     * DriverDistractionModel instance
     */
    private IDriverDistractionModel mDriverDistractionModel;

    /**
     * DriverDistractionPopup display status
     */
    private boolean mDdPopupStatus;

    /**
     * @brief Constructor used to set DriverDistraction presenter object.
     */
    private DriverDistractionPresenter() {
        mDriverDistractionModel = DriverDistractionModel.getInstance();
        mDriverDistractionView = new CopyOnWriteArrayList<>();
        setListener();
    }

    /**
     * @brief Method used to set Listener.
     */
    private void setListener() {
        TraceLog.entryLog();
        mDriverDistractionModel.setStateChangedListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief To get the instance of DriverDistractionPresenter.
     * @return sInstance : DriverDistractionPresenter instance.
     */
    public static IDriverDistractionPresenter getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            synchronized (DriverDistractionPresenter.class) {
                sInstance = new DriverDistractionPresenter();
            }
        } else {
            //do nothing
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Override method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 3
     * @param state : State of Driver Distraction zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        for (IDriverDistractionView driverDistractionView : mDriverDistractionView) {
            if (driverDistractionView != null) {
                driverDistractionView.onDdStateChanged(judgementType, state);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.DDPR_ODSC_DRVR_DSTRCTN_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to add the view.
     * @param driverDistractionView : View class reference
     */
    public void addDdStateChangeListener(IDriverDistractionView driverDistractionView) {
        TraceLog.entryLog();
        if (driverDistractionView != null) {
            mDriverDistractionView.add(driverDistractionView);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DDPR_ADSCL_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to remove the view
     * @param driverDistractionView : View class object to be removed.
     */
    public void removeDdStateChangeListener(IDriverDistractionView driverDistractionView) {
        TraceLog.entryLog();
        if (driverDistractionView != null) {
            mDriverDistractionView.remove(driverDistractionView);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DDPR_RDSCL_VIEW_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        mDriverDistractionModel.addListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Override
    public void removeListener() {
        TraceLog.entryLog();
        mDriverDistractionModel.removeListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Driver Distraction state
     * @return judgementState : state of Driver Distraction
     */
    @Override
    public int getDdState() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDriverDistractionModel.getDdState();
    }

    /**
     * @breif Method is called for playing rejection tone for driver distraction.
     */
    @Override
    public void playRejectionTone() {
        TraceLog.entryLog();
        if (mDriverDistractionModel != null) {
            mDriverDistractionModel.playRejectionTone();

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDriverDistractionModel is null");
            sLogUtility.warn(PhoneHmiLogIds.DDPR_PRT_DRVR_DSTRCTN_MODEL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the Driver Distraction popup display status
     * @param ddPopupDisplayStatus : set boolean status of dd popup display to mDdPopupStatus
     */
    @Override
    public void setDdPopupDisplayStatus(boolean ddPopupDisplayStatus) {
        TraceLog.entryLog();
        mDdPopupStatus = ddPopupDisplayStatus;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "set ddPopupStatus as " + mDdPopupStatus);
        sLogUtility.info(PhoneHmiLogIds.DD_PRESENTER_SET_POPUP_DISPLAY_STATUS, mDdPopupStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Driver Distraction popup display status
     * @return mDdPopupStatus : boolean status of dd popup display
     */
    @Override
    public boolean getDdPopupDisplayStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "get mDdPopupStatus is " + mDdPopupStatus);
        sLogUtility.info(PhoneHmiLogIds.DD_PRESENTER_GET_POPUP_DISPLAY_STATUS);
        TraceLog.exitLog();
        return mDdPopupStatus;
    }
}
