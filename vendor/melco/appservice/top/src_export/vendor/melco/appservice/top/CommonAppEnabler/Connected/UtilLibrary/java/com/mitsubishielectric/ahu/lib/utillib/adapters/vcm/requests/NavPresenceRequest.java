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
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ENavPresence;

import java.lang.Byte;
import java.util.concurrent.atomic.AtomicReference;

public class NavPresenceRequest extends VehicleConfigManagerRequest<ENavPresence> {
    private static AtomicReference<ENavPresence> sCachedNavPresence = new AtomicReference<>(null);

    private final IProxiKeyResolver mProxiKeyResolver = new IProxiKeyResolver() {
        @Override
        @NonNull
        public String resolveName(@NonNull VehicleConfigManager vcm) {
            return "PROXI_NAV_PRESENCE";
        }
    };

    private final IDataReceiver mDataReceiver = new IDataReceiver<ENavPresence>() {
        @Override
        @Nullable
        public ENavPresence receiveByte(byte data) {
            ENavPresence convertedData = null;

            if (data == ENavPresence.NOT_PRESENT.PROXI_VAL) {
                convertedData = ENavPresence.NOT_PRESENT;
            } else if (data == ENavPresence.PRESENT.PROXI_VAL) {
                convertedData = ENavPresence.PRESENT;
            } else {
                MLog.w(UtilLibraryLog.FUNC_ID,
                        UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_INVALID,
                        this.hashCode(), new Byte(data).intValue());
            }

            return convertedData;
        }
    };

    public NavPresenceRequest() {
        super(EDataType.BYTE, ENavPresence.NOT_PRESENT);
    }

    @Override
    @Nullable
    protected ENavPresence getDataFromCache() {
        return sCachedNavPresence.get();
    }

    @Override
    protected void submitDataToCache(@NonNull ENavPresence data) {
        sCachedNavPresence.set(data);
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
    protected IDataReceiver<ENavPresence> getDataReceiver() {
        return mDataReceiver;
    }
}
