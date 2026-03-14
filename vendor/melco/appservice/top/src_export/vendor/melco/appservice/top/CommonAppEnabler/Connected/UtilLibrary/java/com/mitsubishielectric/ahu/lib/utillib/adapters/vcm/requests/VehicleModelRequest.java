/*
* COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
* ALL RIGHTS RESERVED
*/

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests;

import android.annotation.NonNull;
import android.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;

import java.util.concurrent.atomic.AtomicReference;

public class VehicleModelRequest extends VehicleConfigManagerRequest<String> {
    private static AtomicReference<String> sCachedVehicleModelStr = new AtomicReference<>(null);

    private static final String VEHICLE_MODEL_DEFAULT_VALUE = "";

    private final IProxiKeyResolver mProxiKeyResolver = new IProxiKeyResolver() {
        @Override
        @NonNull
        public String resolveName(@NonNull VehicleConfigManager vcm) {
            return "VEHICLE_MODEL";
        }
    };

    private final IDataReceiver mDataReceiver = new IDataReceiver<String>() {
        @Override
        @NonNull
        public String receiveStr(@NonNull String data) {
            return data;
        }
    };

    public VehicleModelRequest() {
        super(EDataType.STRING, VEHICLE_MODEL_DEFAULT_VALUE);
    }

    @Override
    @Nullable
    protected String getDataFromCache() {
        return sCachedVehicleModelStr.get();
    }

    @Override
    protected void submitDataToCache(@NonNull String data) {
        sCachedVehicleModelStr.set(data);
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_CACHED_STR,
                this.hashCode(), data);
    }

    @Override
    @NonNull
    protected IProxiKeyResolver getProxiKeyResolver() {
        return mProxiKeyResolver;
    }

    @Override
    @NonNull
    protected IDataReceiver<String> getDataReceiver() {
        return mDataReceiver;
    }
}
