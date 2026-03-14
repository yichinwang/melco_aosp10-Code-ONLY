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
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EGpsPresence;

import java.lang.Byte;
import java.util.concurrent.atomic.AtomicReference;

public class GpsPresenceRequest extends VehicleConfigManagerRequest<EGpsPresence> {
    private static AtomicReference<EGpsPresence> sCachedGpsPresence = new AtomicReference<>(null);

    private final IProxiKeyResolver mProxiKeyResolver = new IProxiKeyResolver() {
        @Override
        @Nullable
        public String resolveName(@NonNull VehicleConfigManager vcm) {
            String res = null;
            final CanArchiRequest canArchiReq = new CanArchiRequest(false);

            if (canArchiReq.execute(vcm) && canArchiReq.getResponse().getNow() != null) {
                switch (canArchiReq.getResponse().getNow()) {
                    case PNET:
                    case PNET2:
                        res = "PNET_PROXI_GPS_PRESENCE";
                        break;
                    case ATL_M:
                    case ATL_H:
                        res = "PROXI_GPS_PRESENCE";
                        break;
                    default:
                        res = "";
                }
            }

            return res;
        }
    };

    private final IDataReceiver mDataReceiver = new IDataReceiver<EGpsPresence>() {
        @Override
        @Nullable
        public EGpsPresence receiveByte(byte data) {
            EGpsPresence convertedData = null;

            if (data == EGpsPresence.OFF.PROXI_VAL) {
                convertedData = EGpsPresence.OFF;
            } else if (data == EGpsPresence.ON.PROXI_VAL) {
                convertedData = EGpsPresence.ON;
            } else {
                MLog.w(UtilLibraryLog.FUNC_ID,
                        UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_INVALID,
                        this.hashCode(), new Byte(data).intValue());
            }

            return convertedData;
        }

        @Override
        public EGpsPresence receiveNotSupportedKey() {
            return mDefVal;
        }
    };

    public GpsPresenceRequest() {
        super(EDataType.BYTE, EGpsPresence.OFF);
    }

    @Override
    @Nullable
    protected EGpsPresence getDataFromCache() {
        return sCachedGpsPresence.get();
    }

    @Override
    protected void submitDataToCache(@NonNull EGpsPresence data) {
        sCachedGpsPresence.set(data);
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
    protected IDataReceiver<EGpsPresence> getDataReceiver() {
        return mDataReceiver;
    }
}
