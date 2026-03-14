/**
 * @file       AutoModelHandler.java
 * @brief      AutoModelHandler model class to provide HVAC android auto page handler.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.androidauto;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief This Class provides implementation details of AutoModelHandler Class.
 */
public class AutoModelHandler extends Handler {

    /**
     * Weak reference object*/
    private WeakReference<IhvacAutoModelNotifier> mPresenterInstance;

    /**
     * Instance of the log utility.
     */
    private LogUtility mLogUtility;

    /**
     * @brief Parameterized constructor for Front Model handler.
     */
    AutoModelHandler() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @brief Method to enable listener.
     * @param presenter Object of IClimateFrontModelNotify interface.
     */
    void enableListener(IhvacAutoModelNotifier presenter) {
        mPresenterInstance = new WeakReference<>(presenter);
    }

    /**
     * @breif Method to disable listener.
     */
    void disableListener() {
        mPresenterInstance = null;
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
        TraceLog.log(Constants.TAG, "propertyType = " + propertyType + " value = " + status);
        mLogUtility.info(Constants.LOG_FRONT_MODEL_HANDLER, new Integer[]{propertyType, status});
        if (mPresenterInstance == null) {
            return;
        }
        IhvacAutoModelNotifier presenterInstance = mPresenterInstance.get();
        switch (propertyType) {
            case HvacServiceInterfaceConstants.FeatureKind.HVAC_AVAILABILITY_COMPLETE:
                presenterInstance.onAvailibilityUpdate(status);
                break;
            case Constants.FEATURE_AVAILABILITY_UPDATE_COMPLETED:
                presenterInstance.onAvailibilityCompleted();
                break;
            case HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER:
                presenterInstance.onHvacPowerStatusUpdate(status);
                break;
            default:
                TraceLog.log(Constants.TAG, "propertyType = " + propertyType
                        + " value = " + status);
        }
    }
}
