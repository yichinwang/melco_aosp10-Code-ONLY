/*
* COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
* ALL RIGHTS RESERVED
*/

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests;

import android.annotation.NonNull;
import android.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;

import java.util.concurrent.atomic.AtomicReference;

public class EcuPartNumberRequest extends VehicleConfigManagerRequest<String> {
    private static AtomicReference<String> sCachedEcuPartNumber = new AtomicReference<>(null);

    private final String mRegionName;

    private final IProxiKeyResolver mProxiKeyResolver = new IProxiKeyResolver() {
        @Override
        @Nullable
        public String resolveName(@NonNull VehicleConfigManager vcm) {
            if (mRegionName.equals("NAFTA")) {
                return "ECU_PART_NUMBER";
            } else {
                return "ECU_SPARE_PART_NUMBER";
            }
        }
    };

    private final static String ECU_PART_NUMBER_DEFAULT_VALUE = "";

    private final IDataReceiver mDataReceiver = new IDataReceiver<String>() {
        @Override
        @NonNull
        public String receiveStr(@NonNull String data) {
            return data;
        }
    };

    public EcuPartNumberRequest(@NonNull String regionName) {
        super(EDataType.STRING, ECU_PART_NUMBER_DEFAULT_VALUE);
        mRegionName = regionName;
    }

    @Override
    @Nullable
    protected String getDataFromCache() {
        return sCachedEcuPartNumber.get();
    }

    @Override
    protected void submitDataToCache(@NonNull String data) {
        sCachedEcuPartNumber.set(data);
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
