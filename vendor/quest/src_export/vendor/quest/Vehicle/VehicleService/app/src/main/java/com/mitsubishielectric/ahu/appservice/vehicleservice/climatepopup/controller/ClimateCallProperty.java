/**
 * @file       ClimatePopUpController.java
 * @brief      ClimatePopUpController class provides all functionality related to HvacService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Method to update the climate initial call for all the pop ups or not.
 */
public class ClimateCallProperty implements IInitialCallUpdater, IClimateCallProperty {

    /**
     * Instance of the class reference
     */
    private static final ClimateCallProperty CLIMATE_CALL_PROPERTY
            = new ClimateCallProperty();

    /**
     * Instance of the handler class with main looper.
     */
    private Handler mHandler = new Handler(Looper.getMainLooper());

    /**
     * Instance of the boolean tracker
     */
    private boolean mIsInitialCall = false;

    /**
     * Instance of the boolean tracker
     */
    private boolean mHvacPopupInitialCall = false;

    /**
     * Instance of the boolean tracker
     */
    private boolean mIsSeatInitialCall = false;

    /**
     * Instance of the boolean tracker
     */
    private int mIndex;

    /**
     * Instance of the boolean tracker
     */
    private boolean mRearTabAvailable;

    /**
     * Instance of the boolean tracker
     */
    private boolean mSeatTabAvailable;

    /**
     * Instance for the log dog.
     */
    private LogUtility mLogUtility;

    /**
     * Instance for the Runnable.
     */
    private Runnable mRunnable = new Runnable() {
        @Override
        public void run() {
            mHandler.removeCallbacks(mRunnable);
            mHvacPopupInitialCall = false;
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_INITIATION_COMPLETED,
                    " Service initial data collection completed");
        }
    };

    /**
     * @brief Default constrictor.
     */
    private ClimateCallProperty() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @breif Method to get the instance of the ClimateProperty class
     * @return Class reference
     */
    public static IClimateCallProperty getInstance() {
        return CLIMATE_CALL_PROPERTY;
    }

    /**
     * @breif Method to get the instance of the Updater class
     * @return Class reference
     */
    public static IInitialCallUpdater getUpdater() {
        return CLIMATE_CALL_PROPERTY;
    }

    /**
     * @brief Method to update the initial call.
     * @param isInitialCall Initial call status.
     */
    @Override
    public void updateInitialCall(boolean isInitialCall) {
        log(Log.INFO, HvacServiceConstants.TAG, "Update initial status changed : " + isInitialCall);
        mLogUtility.info(ClimatePopUpConstant.LOG_CLIMATE_UPDATE_INITIALCALL_STATUS,
                "initial status : " + isInitialCall);
        mIsInitialCall = isInitialCall;
        mIsSeatInitialCall = true;
        mHvacPopupInitialCall = true;
        mHandler.removeCallbacks(mRunnable);
        mHandler.postDelayed(mRunnable, VehicleServiceConstants.CLIMATE_INITIAL_COLLECTION_TIME);

        if (!isInitialCall) {
            mLogUtility.debug(ClimatePopUpConstant.LOG_CLIMATE_INITIATION_COMPLETED,
                    " Service initial data collection completed");
        }
    }

    /**
     * @breif Method to get the status.
     * @return status.
     */
    @Override
    public boolean ismIsInitialCall() {
        return mIsInitialCall;
    }

    /**
     * @return status.
     * @breif Method to get the status.
     */
    @Override
    public boolean isSeatInitialCall() {
        return mIsSeatInitialCall;
    }

    /**
     * @breif Method to get the status.
     */
    @Override
    public void resetSeatInitialCallStatus() {
        mIsSeatInitialCall = false;
    }

    /**
     * @breif Method to set the current index.
     * @param index current page index.
     */
    @Override
    public void setUserCurrentIndex(int index) {
        this.mIndex = index;
    }

    /**
     * @breif Method to set the rear tab available or not.
     * @param isAvailable rear tab available or not.
     */
    @Override
    public void setRearTabAvailable(boolean isAvailable) {
        this.mRearTabAvailable = isAvailable;
    }

    /**
     * @breif Method to set the seat tab available or not.
     * @param isAvailable seat tab available or not.
     */
    @Override
    public void setSeatTabAvailable(boolean isAvailable) {
        this.mSeatTabAvailable = isAvailable;
    }

    /**
     * @breif Method to show the popup in screen.
     * @return Current screen check.
     */
    @Override
    public boolean showInScreen() {
        boolean isInScreen;
        if (mIndex == ClimatePopUpConstant.TAB_PAGE_INDEX_FIRST
                && mSeatTabAvailable) {
            isInScreen = false;
        } else if (mIndex == ClimatePopUpConstant.TAB_PAGE_INDEX_SECOND
                && mRearTabAvailable) {
            isInScreen = false;
        } else {
            isInScreen = true;
        }
        mLogUtility.info(ComfortSeatServiceLogId.COMFORT_SEAT_POPUP_CONDITIONS, "showInScreen Index "
                + mIndex + " mRearTabAvailable " + mRearTabAvailable + " mSeatTabAvailable"
                + mSeatTabAvailable + " isInScreen " + isInScreen);
        return isInScreen;
    }

    /**
     * @breif Method to get the status for HVAC-Popup.
     * @return status.
     */
    @Override
    public boolean isPopupInitialCall() {
        return (mHvacPopupInitialCall || mIsInitialCall);
    }

    /**
     * @breif Method to reset the timer.
     */
    @Override
    public void resetTimerDuringIgnition() {
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "resetTimerDuringIgnition entry");
        if (null != mHandler) {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "resetTimerDuringIgnition "
                    + VehicleServiceConstants.CLIMATE_IGNITION_ON_OFF_TIME);
            mHvacPopupInitialCall = true;
            mHandler.removeCallbacks(mRunnable);
            mHandler.postDelayed(mRunnable, VehicleServiceConstants.CLIMATE_IGNITION_ON_OFF_TIME);
        }
    }
}
