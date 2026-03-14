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
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EVehicleLine;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;

import java.lang.Byte;
import java.util.concurrent.atomic.AtomicReference;

public class VehicleLineRequest extends VehicleConfigManagerRequest<EVehicleLine> {
    private static AtomicReference<EVehicleLine> sCachedVehicleLine
            = new AtomicReference<>(null);

    private final IProxiKeyResolver mProxiKeyResolver = new IProxiKeyResolver() {
        @Override
        @Nullable
        public String resolveName(@Nullable VehicleConfigManager vcm) {
            String res = null;
            // IMPORTANT: use can archi request with unresolved pnet to avoid the "deadlock" case.
            final CanArchiRequest canArchiReq = new CanArchiRequest(false);

            if (canArchiReq.execute(vcm) && canArchiReq.getResponse().getNow() != null) {
                switch (canArchiReq.getResponse().getNow()) {
                    case PNET:
                    case PNET2:
                        res = "PNET_PROXI_VEHICLE_LINE";
                        break;
                    default:
                        res = "PROXI_VEHICLE_LINE_CONFIGURATION";
                }
            }

            return res;
        }
    };

    private final IDataReceiver<EVehicleLine> mDataReceiver = new IDataReceiver<EVehicleLine>() {
        @Override
        public EVehicleLine receiveByte(byte data) {
            EVehicleLine convertedData = null;

            if (data == EVehicleLine.DT25.PROXI_VAL) {
                convertedData = EVehicleLine.DT25;
            } else if (data == EVehicleLine.DT23.PROXI_VAL) {
                convertedData = EVehicleLine.DT23;
            } else if (data == EVehicleLine.DJ.PROXI_VAL) {
                convertedData = EVehicleLine.DJ;
            } else if (data == EVehicleLine.D2.PROXI_VAL) {
                convertedData = EVehicleLine.D2;
            } else if (data == EVehicleLine.RU.PROXI_VAL) {
                convertedData = EVehicleLine.RU;
            } else {
                MLog.w(UtilLibraryLog.FUNC_ID,
                        UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_INVALID,
                        this.hashCode(), new Byte(data).intValue());
                convertedData = null;
            }

            return convertedData;
        }
    };

    public VehicleLineRequest() {
        super(EDataType.BYTE, EVehicleLine.RU);
    }

    @Override
    @Nullable
    protected EVehicleLine getDataFromCache() {
        return sCachedVehicleLine.get();
    }

    @Override
    protected void submitDataToCache(@NonNull EVehicleLine data) {
        sCachedVehicleLine.set(data);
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
    protected IDataReceiver<EVehicleLine> getDataReceiver() {
        return mDataReceiver;
    }
}
