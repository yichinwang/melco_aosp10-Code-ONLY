/**
 * @file      StatusTempProgressHandler.java
 * @brief     This is class for the manage the temp progress.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to handle the temp progress bar from the remote view,
 *         For progress bar change we need to send the jump value, to handle the jum value,
 *         Using the timer to handle the user touch up condition.
 *         @see android.widget.RemoteViews
 *         @see com.mitsubishielectric.ahu.efw.lib.popupservice.PopupSeekBar*/

public class StatusTempProgressHandler extends Handler implements ITimerCallBack {

    /**
     * Instance of the zone
     */
    public static final String ZONE = "zone";

    /**
     * Instance of the status.
     */
    public static final String STATUS = "status";

    /**
     *Instance for the duration.
     */
    private static final int DURATION = 700;

    /**
     * @brief Instance of the temp zone.
     */
    private int mLastUpdatedZone;

    /**
     * @brief Instance of the temp zone.
     */
    private int mLastStatus;

    /**
     * @brief Method to handle the message and data details.
     * @param msg Current message.
     */
    @Override
    public void handleMessage(Message msg) {
        if (msg != null) {
            Bundle bundle = msg.getData();
            int zoneId = bundle.getInt(ZONE);
            int status = bundle.getInt(STATUS);
            checkTempUpdate(zoneId, status);
        }
    }

    /**
     * @brief Method to update the temp status on , Jump value
     * @see MessageTimer For handeling the timer.
     */
    private void checkTempUpdate(int zone, int status) {
        if (MessageTimer.getInstance().isMessageTimerRunning()) {
            if (mLastUpdatedZone != zone) {
                MessageTimer.getInstance().cancel();
                updateProgressTemp(mLastUpdatedZone, mLastStatus);
                reset(zone, status);
                MessageTimer.getInstance().start(DURATION, status, this);
            } else {
                reset(zone, status);
                MessageTimer.getInstance().reStart(status);
            }
        } else {
            reset(zone, status);
            MessageTimer.getInstance().start(DURATION, status, this);
        }
    }

    /**
     * @breif Method to reset the new value.
     * @param zone New Zone,
     * @param status New status.
     */
    private void reset(int zone, int status) {
        mLastStatus = status;
        mLastUpdatedZone = zone;
    }

    /**
     * @brief Method to provide current tick time.
     * @param millisLeft contains the current tick time of the MessageTimer.
     */
    @Override
    public void onTick(long millisLeft) {
        entryLog();
        exitLog();
    }

    /**
     * @brief Method get call on MessageTimer finish.
     * @param tag contains starting given tag.
     */
    @Override
    public void onFinish(int tag) {
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "onActualFinishedProgress :"
                + tag + "Zone :" + mLastUpdatedZone);
        updateProgressTemp(mLastUpdatedZone, tag);
    }

    /**
     * @breif Method to update the temp status details.
     * @param zone Current temp zone.
     * @param status Temp index.
     */
    private void updateProgressTemp(int zone, int status) {
        if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "onActualPopupProgress :"
                    + status + "Zone : Drver");
            ClimatePopUpEventHandler.getInstance()
                    .handleDrvTemperatureProgress(status);
        } else if (zone == HvacServiceInterfaceConstants.TempZone.PASSENGER) {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "onActualPopupProgress :"
                    + status + "Zone : Passenger");
            ClimatePopUpEventHandler.getInstance()
                    .handlePsgTemperatureProgress(status);
        } else {
            TraceLog.log(ClimatePopUpConstant.TAG, "Zone not supported : " + zone);
        }
    }
}
