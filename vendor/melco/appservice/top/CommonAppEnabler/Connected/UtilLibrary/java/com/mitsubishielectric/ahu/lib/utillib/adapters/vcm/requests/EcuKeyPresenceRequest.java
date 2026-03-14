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
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EEcuPresence;

import java.lang.Byte;
import java.util.concurrent.atomic.AtomicReference;

public class EcuKeyPresenceRequest extends VehicleConfigManagerRequest<EEcuPresence>  {
    private AtomicReference<EEcuPresence> sCachedEcuKeyPresence = new AtomicReference<>(null);

    private final String mProkikey;

    private final IProxiKeyResolver mProxiKeyResolver = new IProxiKeyResolver() {
        @Override
        @NonNull
        public String resolveName(@NonNull VehicleConfigManager vcm) {
            return mProkikey;
        }
    };

    private final IDataReceiver mDataReceiver = new IDataReceiver<EEcuPresence>() {
        @Override
        @Nullable
        public EEcuPresence receiveByte(byte data) {
            EEcuPresence convertedData = null;

            if (data == EEcuPresence.NOT_PRESENT.PROXI_VAL) {
                convertedData = EEcuPresence.NOT_PRESENT;
            } else if (data == EEcuPresence.PRESENT.PROXI_VAL) {
                convertedData = EEcuPresence.PRESENT;
            } else {
                MLog.w(UtilLibraryLog.FUNC_ID,
                        UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_INVALID,
                        this.hashCode(), new Byte(data).intValue());
            }

            return convertedData;
        }
    };

    public EcuKeyPresenceRequest(@NonNull String proxiKey) {
        super(EDataType.BYTE, EEcuPresence.NOT_PRESENT);
        mProkikey = proxiKey;
    }

    @Override
    @Nullable
    protected EEcuPresence getDataFromCache() {
        return sCachedEcuKeyPresence.get();
    }

    @Override
    protected void submitDataToCache(@NonNull EEcuPresence data) {
        sCachedEcuKeyPresence.set(data);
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
    protected IDataReceiver<EEcuPresence> getDataReceiver() {
        return mDataReceiver;
    }
}
