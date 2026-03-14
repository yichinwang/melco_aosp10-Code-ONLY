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

 import java.lang.Byte;
 import java.util.concurrent.atomic.AtomicReference;

public class EcuSerialNumberRequest extends VehicleConfigManagerRequest<String> {
    private static AtomicReference<String> sCachedEcuSerialNumber = new AtomicReference<>(null);

    private final static String ECU_SERIAL_NUMBER_DEFAULT_VALUE = "";

    private final IProxiKeyResolver mProxiKeyResolver = new IProxiKeyResolver() {
        @Override
        @NonNull
        public String resolveName(@NonNull VehicleConfigManager vcm) {
            return "ECUSERIALNUMBER";
        }
    };

    private final IDataReceiver<String> mDataReceiver = new IDataReceiver<String>() {
        @Override
        @NonNull
        public String receiveStr(@NonNull String data) {
            return data;
        }
    };

    public EcuSerialNumberRequest() {
        super(EDataType.STRING, ECU_SERIAL_NUMBER_DEFAULT_VALUE);
    }

    @Override
    @Nullable
    protected String getDataFromCache() {
        return sCachedEcuSerialNumber.get();
    }

    @Override
    protected void submitDataToCache(@NonNull String data) {
        sCachedEcuSerialNumber.set(data);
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
