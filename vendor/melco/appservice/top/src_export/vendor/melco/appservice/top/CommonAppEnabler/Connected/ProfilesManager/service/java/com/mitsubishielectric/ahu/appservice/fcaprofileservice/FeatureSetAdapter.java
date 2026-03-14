/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT;

import android.annotation.NonNull;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcaprofileservice.FcaProfileServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;

public final class FeatureSetAdapter implements ICaeAdapter<IFeatureSetService> {

    public static final int AUTO_ON_DRIVER_COMFORT_INVALID = 0;
    public static final int AUTO_ON_DRIVER_COMFORT_SECOND_OPTION = 1;
    public static final int AUTO_ON_DRIVER_COMFORT_THIRD_OPTION = 2;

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

    public int getAutoOnDriverComfortStatus() {
        // Default value is invalid that corresponds 0
        int res = AUTO_ON_DRIVER_COMFORT_INVALID;

        if (isAdapterInitialized()) {
            try {
                res = mFeatureSetInterface.getIntFeature(
                        FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId());
            } catch (RemoteException e) {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_REMOTE_EXCEPTION);
            }
        }

        return res;
    }
}
