/**
 * @file RearOffModelMessageHandler.java
 * @brief RearOffModelMessageHandler handle message sending.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_PROPERTY_TYPE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.KEY_STATUS;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief This Class provides implementation details of RearOffModel class.
 */
public class RearOffModelMessageHandler extends Handler {

    /**
     * Weak reference object for presenter
     */
    private WeakReference<IRearOffModelNotifier> mPresenterInstance;

    /**
     * @brief Parameterized constructor for Front Model handler.
     * @param presenter : Object of IClimateFrontModelNotify interface.
     */
    RearOffModelMessageHandler(IRearOffModelNotifier presenter) {
        mPresenterInstance = new WeakReference<>(presenter);
    }

    /**
     * @brief Message handler method
     * @param msg : Message from handler
     */
    @Override
    public void handleMessage(Message msg) {
        Bundle bundle = msg.getData();
        int propertyType = bundle.getInt(KEY_PROPERTY_TYPE);
        int value = bundle.getInt(KEY_STATUS);

        TraceLog.log(TAG, "propertyType = " + propertyType + " value = " + value);

        IRearOffModelNotifier presenterInstance = mPresenterInstance.get();
        if (presenterInstance != null) {

            switch (propertyType) {
                case HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST:
                    presenterInstance.onMaxDefrostChanged(value);
                    break;

                case HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST:
                    presenterInstance.onRearDefrostChanged(value);
                    break;
                case HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK:
                    presenterInstance.onRearLockStateChanged(value);
                    break;

                default:
                    //do nothing
                    break;
            }
        }
    }
}
