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
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ETbmPresence;

import java.lang.Byte;
import java.util.concurrent.atomic.AtomicReference;

public class TbmPresenceRequest extends VehicleConfigManagerRequest<ETbmPresence> {
    private static AtomicReference<ETbmPresence> sCachedTbmPresence = new AtomicReference<>(null);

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
                        res = "PNET_PROXI_TBM";
                        break;
                    case ATL_M:
                    case ATL_H:
                        res = "PROXI_CAN_NODE_35";
                        break;
                    default:
                        res = "";
                }
            }

            return res;
        }
    };

    private final IDataReceiver mDataReceiver = new IDataReceiver<ETbmPresence>() {
        @Override
        @Nullable
        public ETbmPresence receiveByte(byte data) {
            ETbmPresence convertedData = null;

            if (data == ETbmPresence.OFF.PROXI_VAL) {
                convertedData = ETbmPresence.OFF;
            } else if (data == ETbmPresence.ON.PROXI_VAL) {
                convertedData = ETbmPresence.ON;
            } else {
                MLog.w(UtilLibraryLog.FUNC_ID,
                        UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_INVALID,
                        this.hashCode(), new Byte(data).intValue());
            }

            return convertedData;
        }

        @Override
        @NonNull
        public ETbmPresence receiveNotSupportedKey() {
            return mDefVal;
        }
    };

    public TbmPresenceRequest() {
        super(EDataType.BYTE, ETbmPresence.OFF);
    }

    @Override
    @Nullable
    protected ETbmPresence getDataFromCache() {
        return sCachedTbmPresence.get();
    }

    @Override
    protected void submitDataToCache(@NonNull ETbmPresence data) {
        sCachedTbmPresence.set(data);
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
    protected IDataReceiver<ETbmPresence> getDataReceiver() {
        return mDataReceiver;
    }
}
