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
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EWifiPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;

import java.util.concurrent.atomic.AtomicReference;

public class WifiPresenceRequest extends VehicleConfigManagerRequest<EWifiPresence> {
    private static AtomicReference<EWifiPresence> sCachedWifiPresence
            = new AtomicReference<>(null);

    private final IProxiKeyResolver mProxiKeyResolver = new IProxiKeyResolver() {
        @Override
        @Nullable
        public String resolveName(@Nullable VehicleConfigManager vcm) {
            String res = null;

            // can archi request with the unresolved pnet is used
            // because pnet and pnet2 should not be distinguished.
            final CanArchiRequest canArchiReq = new CanArchiRequest(false);

            if (canArchiReq.execute(vcm) && canArchiReq.getResponse().getNow() != null) {
                switch (canArchiReq.getResponse().getNow()) {
                    case PNET:
                    case PNET2:
                        res = "PNET_PROXI_WIFI_PRESENCE";
                        break;
                    case ATL_M:
                    case ATL_H:
                        res = "PROXI_WIFI_CFG";
                        break;
                    default:
                        res = "";
                }
            }

            return res;
        }
    };

    private final IDataReceiver mDataReceiver = new IDataReceiver<EWifiPresence>() {
        @Override
        public EWifiPresence receiveByte(byte data) {
            EWifiPresence convertedData = null;

            if (data == EWifiPresence.NOT_PRESENT.PROXI_VAL) {
                convertedData = EWifiPresence.NOT_PRESENT;
            } else {
                convertedData = EWifiPresence.PRESENT;
            }

            return convertedData;
        }

        @Override
        public EWifiPresence receiveNotSupportedKey() {
            return EWifiPresence.NOT_PRESENT;
        }
    };

    public WifiPresenceRequest() {
        super(EDataType.BYTE, EWifiPresence.NOT_PRESENT);
    }

    @Override
    @Nullable
    protected EWifiPresence getDataFromCache() {
        return sCachedWifiPresence.get();
    }

    @Override
    protected void submitDataToCache(@NonNull EWifiPresence data) {
        sCachedWifiPresence.set(data);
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
    protected IDataReceiver<EWifiPresence> getDataReceiver() {
        return mDataReceiver;
    }
}
