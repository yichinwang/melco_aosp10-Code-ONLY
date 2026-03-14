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

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

public class PackageVersionRequest extends VehicleConfigManagerRequest<byte []> {
    private static AtomicReference<byte[]> sCachedPackageVersion = new AtomicReference<>(null);

    private final static int RESULT_ARRAY_SIZE = 8;

    private final IProxiKeyResolver mProxiKeyResolver = new IProxiKeyResolver() {
        @Override
        @NonNull
        public String resolveName(@NonNull VehicleConfigManager vcm) {
            return "UPDATE_PKG_VERSION";
        }
    };

    private final IDataReceiver<byte[]> mDataReceiver = new IDataReceiver<byte[]>() {
        @Override
        @NonNull
        public byte[] receiveByteArray(@NonNull byte[] data) {
            return data;
        }

        @Override
        public int getByteArraySize() {
            return RESULT_ARRAY_SIZE;
        }
    };

    public PackageVersionRequest() {
        super(EDataType.BYTE_ARRAY, new byte[RESULT_ARRAY_SIZE]);
    }

    @Override
    @Nullable
    protected byte[] getDataFromCache() {
        return sCachedPackageVersion.get();
    }

    @Override
    protected void submitDataToCache(@NonNull byte[] data) {
        sCachedPackageVersion.set(data);
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_CACHED_STR,
                this.hashCode(), new String(data, StandardCharsets.UTF_8));
    }

    @Override
    @NonNull
    protected IProxiKeyResolver getProxiKeyResolver() {
        return mProxiKeyResolver;
    }

    @Override
    @NonNull
    protected IDataReceiver<byte[]> getDataReceiver() {
        return mDataReceiver;
    }
}
