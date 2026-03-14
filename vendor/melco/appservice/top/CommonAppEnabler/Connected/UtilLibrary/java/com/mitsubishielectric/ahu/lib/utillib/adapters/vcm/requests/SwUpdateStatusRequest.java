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
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ESwUpdateStatus;

import java.lang.Byte;
import java.util.concurrent.atomic.AtomicReference;

public class SwUpdateStatusRequest extends VehicleConfigManagerRequest<ESwUpdateStatus> {
    private static AtomicReference<ESwUpdateStatus> sCachedSwUpdateStatus =
            new AtomicReference<>(null);

    private final IProxiKeyResolver mProxiKeyResolver = new IProxiKeyResolver() {
        @Override
        @NonNull
        public String resolveName(@NonNull VehicleConfigManager vcm) {
            return "SW_UPDATE_STATUS";
        }
    };

    private final IDataReceiver<ESwUpdateStatus> mDataReceiver =
            new IDataReceiver<ESwUpdateStatus>() {
        @Override
        @Nullable
        public ESwUpdateStatus receiveByte(byte data) {
            ESwUpdateStatus convertedData = null;

            if (ESwUpdateStatus.SUCCESSFUL.PROXI_VAL == data) {
                convertedData = ESwUpdateStatus.SUCCESSFUL;
            } else if (ESwUpdateStatus.FAILED.PROXI_VAL == data) {
                convertedData = ESwUpdateStatus.FAILED;
            } else if (ESwUpdateStatus.RUNNING.PROXI_VAL == data) {
                convertedData = ESwUpdateStatus.RUNNING;
            } else {
                MLog.w(UtilLibraryLog.FUNC_ID,
                        UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_INVALID,
                        this.hashCode(), new Byte(data).intValue());
            }

            return convertedData;
        }
    };

    public SwUpdateStatusRequest() {
        super(EDataType.BYTE, ESwUpdateStatus.SUCCESSFUL);
    }

    @Override
    @Nullable
    protected ESwUpdateStatus getDataFromCache() {
        return sCachedSwUpdateStatus.get();
    }

    @Override
    protected void submitDataToCache(@NonNull ESwUpdateStatus data) {
        sCachedSwUpdateStatus.set(data);
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_CACHED,
                this.hashCode(), data.ordinal());
    }

    @Override
    @NonNull
    protected IProxiKeyResolver getProxiKeyResolver() {
        return mProxiKeyResolver;
    }

    @Override
    @NonNull
    protected IDataReceiver<ESwUpdateStatus> getDataReceiver() {
        return mDataReceiver;
    }
}
