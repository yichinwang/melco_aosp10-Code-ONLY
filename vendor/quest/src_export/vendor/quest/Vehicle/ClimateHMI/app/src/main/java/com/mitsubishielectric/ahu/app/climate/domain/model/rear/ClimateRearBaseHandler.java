/**
 * @file        ClimateRearBaseHandler.java
 * @brief       ClimateRearBaseHandler class for the  fragment for Climate Rear base tab view..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_PROPERTY_TYPE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_STATUS;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @breif Class of the handler of the base class of the base fragment.
 */
public class ClimateRearBaseHandler extends Handler {

    /**
     * Weak reference object*/
    private WeakReference<IClimateRearBaseModelNotifier> mPresenterInstance;

    /**
     * @breif Default constructor.
     * @param notifier Instance of the notifier.
     */
    ClimateRearBaseHandler(IClimateRearBaseModelNotifier notifier) {
        mPresenterInstance = new WeakReference<>(notifier);
    }

    /**
     * @breif Method gets called on message received.
     * @param msg Current message data.
     */
    @Override
    public void handleMessage(Message msg) {
        super.handleMessage(msg);
        TraceLog.entryLog();
        Bundle bundle = msg.getData();
        int propertyType = bundle.getInt(KEY_PROPERTY_TYPE);
        int status = bundle.getInt(KEY_STATUS);
        TraceLog.log(Log.WARN, TAG, "propertyType = " + propertyType + " value = " + status);

        IClimateRearBaseModelNotifier notifier = mPresenterInstance.get();
        if (notifier != null && status != Constants.FEATURE_NOT_AVAILABLE) {
            if (propertyType == HvacServiceInterfaceConstants.FeatureKind.REAR_HVAC_POWER) {
                notifier.onRearPowerStatusChanged(status);
            }

            if (propertyType == HvacServiceInterfaceConstants.FeatureKind.ALTERNATE_REAR_BLOWER_STATUS) {
                notifier.onClimateRearBlowerStatusChange(status);
            }
        }
    }
}
