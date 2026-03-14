/**
 * @file        ClimateSeatMessageHandler.java
 * @brief       ClimateSeatMessageHandler class to handel message of the climate seat to handle
 *              the communication between the service and the different part of the seat climate fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This Class provides implementation details of ClimateFrontModelHandler class.
 *        This Class extends Handler class to get the functions of message handling.
 */
public class ClimateSeatMessageHandler extends Handler {

    /**
     * Instance climate seat base instance notifier.
     */
    private IClimateSeatBaseModelNotify mPresenterInstance;

    /**
     * Instance of the log utility.
     */
    private LogUtility mLogUtility;

    /**
     * @brief Parameterized constructor for Front Model handler.
     * @param presenter Object of IClimateFrontModelNotify interface.
     */
    ClimateSeatMessageHandler(IClimateSeatBaseModelNotify presenter) {
        mPresenterInstance = presenter;
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @brief Message handler method
     * @param msg  Message from handler
     */
    @Override
    public void handleMessage(Message msg) {
        TraceLog.entryLog();

        Bundle bundle = msg.getData();
        int propertyType = bundle.getInt(Constants.KEY_PROPERTY_TYPE);
        int status = bundle.getInt(Constants.KEY_STATUS);

        TraceLog.log(TAG, "propertyType = " + propertyType + " value = " + status);

        if (mPresenterInstance != null) {

            switch (propertyType) {
                case Constants.CLIMATE_SEAT_SERVICE_INITIALIZED:
                    mPresenterInstance.onServiceConnected();
                    break;

                case Constants.COMFORT_FEATURE_UPDATED:
                    try {
                        mPresenterInstance.statusUpdateCompleted(status);
                    } catch (IllegalStateException e) {
                        mLogUtility.debug(Constants.LOG_COMFORT_FEATURE_UPDATED_ERROR,
                                e.getMessage());
                    }
                    break;
                default:
                    //do nothing
                    break;
            }
        }
    }
}
