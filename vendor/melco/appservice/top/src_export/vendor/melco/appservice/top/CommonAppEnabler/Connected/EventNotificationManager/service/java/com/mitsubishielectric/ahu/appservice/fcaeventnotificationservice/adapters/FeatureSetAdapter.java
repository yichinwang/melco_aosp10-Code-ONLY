/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters;

import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_PHONE_MARKETAREA;

import android.annotation.NonNull;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;
import com.mitsubishielectric.ahu.lib.utillib.Utils;

public final class FeatureSetAdapter implements ICaeAdapter<IFeatureSetService> {

    public final static int MARKET_AREA_EMEA = 1;

    // Early Loading Singletone
    private final static FeatureSetAdapter INSTANCE = new FeatureSetAdapter();

    public static FeatureSetAdapter getInstance() {
        return INSTANCE;
    }

    private FeatureSetAdapter() {}

    private IFeatureSetService mFeatureSetInterface = null;

    @Override
    public boolean initializeConnection(@NonNull IFeatureSetService binder) {
        if (isAdapterInitialized()) {
            terminateConnection();
        }

        mFeatureSetInterface = binder;
        return true;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            mFeatureSetInterface = null;
        }
        return true;
    }

    @Override
    public boolean isAdapterInitialized() {
        return mFeatureSetInterface != null;
    }

    public boolean isEceFeatureEnabled() {
        // ECE is only when MarketArea is EMEA, otherwise - non-ECE
        boolean eceStatus = false;

        if (isAdapterInitialized()) {
            try {
                eceStatus = mFeatureSetInterface.getIntFeature(
                        FEATURE_PHONE_MARKETAREA.getFeatureId()) == MARKET_AREA_EMEA;
            } catch (RemoteException e) {
                MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                        FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION,
                        Utils.getLastMethodFromThrowable(e));
            }
        }

        return eceStatus;
    }
}
