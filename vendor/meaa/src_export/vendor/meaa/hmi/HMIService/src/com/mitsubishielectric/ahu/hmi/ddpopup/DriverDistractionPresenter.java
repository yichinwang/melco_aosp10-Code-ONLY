/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

import android.content.Context;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief This is a presenter class used to pass DriverDistraction details.
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */

public class DriverDistractionPresenter implements IDriverDistractionPresenter,
        IDriverDistractionModel.IDriverDistractionStatusChange {

    private static final String TAG = DriverDistractionPresenter.class.getSimpleName();
    /**
     * DriverDistractionPresenter instance
     */
    private static IDriverDistractionPresenter sInstance;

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
    private DriverDistractionPresenter(Context context) {
        mDriverDistractionModel = DriverDistractionModel.getInstance(context);
        mDriverDistractionView = new CopyOnWriteArrayList<>();
        setListener();
    }

    /**
     * @brief Method used to set Listener.
     */
    private void setListener() {
        mDriverDistractionModel.setStateChangedListener(this);
    }

    /**
     * @brief To get the instance of DriverDistractionPresenter.
     * @return sInstance : DriverDistractionPresenter instance.
     */
    public static IDriverDistractionPresenter getInstance(Context context) {
        if (sInstance == null) {
            synchronized (DriverDistractionPresenter.class) {
                sInstance = new DriverDistractionPresenter(context);
            }
        }
        return sInstance;
    }

    /**
     * @brief Override method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 3
     * @param state : State of Driver Distraction zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        for (IDriverDistractionView driverDistractionView : mDriverDistractionView) {
            if (driverDistractionView != null) {
                driverDistractionView.onDdStateChanged(judgementType, state);
            }
        }
    }

    /**
     * @brief The function is to add the view.
     * @param driverDistractionView : View class reference
     */
    public void addDdStateChangeListener(IDriverDistractionView driverDistractionView) {
        if (driverDistractionView != null) {
            mDriverDistractionView.add(driverDistractionView);
        }
    }

    /**
     * @brief The function is to remove the view
     * @param driverDistractionView : View class object to be removed.
     */
    public void removeDdStateChangeListener(IDriverDistractionView driverDistractionView) {
        if (driverDistractionView != null) {
            mDriverDistractionView.remove(driverDistractionView);
        }
    }

    /**
     * @brief Method to get the Driver Distraction state
     * @return judgementState : state of Driver Distraction
     */
    @Override
    public int getDdState() {
        return mDriverDistractionModel.getDdState();
    }

    /**
     * @breif Method is called for playing rejection tone for driver distraction.
     */
    @Override
    public void playRejectionTone() {
        if (mDriverDistractionModel != null) {
            mDriverDistractionModel.playRejectionTone();
        } else {
            GLog.d(TAG, "mDriverDistractionModel is null");
        }
    }

    /**
     * @brief Method to set the Driver Distraction popup display status
     * @param ddPopupDisplayStatus : set boolean status of dd popup display to mDdPopupStatus
     */
    @Override
    public void setDdPopupDisplayStatus(boolean ddPopupDisplayStatus) {
        mDdPopupStatus = ddPopupDisplayStatus;
        GLog.d(TAG, "set ddPopupStatus as " + mDdPopupStatus);
    }

    /**
     * @brief Method to get the Driver Distraction popup display status
     * @return mDdPopupStatus : boolean status of dd popup display
     */
    @Override
    public boolean getDdPopupDisplayStatus() {
        return mDdPopupStatus;
    }
}
