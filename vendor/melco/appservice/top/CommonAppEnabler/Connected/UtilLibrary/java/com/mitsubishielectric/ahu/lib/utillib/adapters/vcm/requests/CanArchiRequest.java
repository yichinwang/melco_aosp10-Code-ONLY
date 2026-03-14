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
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EVehicleLine;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;

import java.lang.Byte;
import java.util.concurrent.atomic.AtomicReference;

public class CanArchiRequest extends VehicleConfigManagerRequest<ECanArchi> {
    private static AtomicReference<ECanArchi> sCachedCanArchi
            = new AtomicReference<>(null);
    private final boolean mToResolvePnet;

    private final IProxiKeyResolver mProxiKeyResolver = new IProxiKeyResolver() {
        @Override
        @Nullable
        public String resolveName(@Nullable VehicleConfigManager vcm) {
            return "CAN_ARCHI";
        }
    };

    private final IDataReceiver<ECanArchi> mDataReceiver = new IDataReceiver<ECanArchi>() {
        @Override
        public ECanArchi receiveByte(byte data) {
            ECanArchi convertedData = null;

            if (ECanArchi.PNET.PROXI_VALUES.contains(data)) {
                if (!mToResolvePnet) {
                    convertedData = ECanArchi.PNET;
                } else {
                    convertedData = resolvePnet();
                }
            } else if (ECanArchi.ATL_M.PROXI_VALUES.contains(data)) {
                convertedData = ECanArchi.ATL_M;
            } else if (ECanArchi.ATL_H.PROXI_VALUES.contains(data)) {
                convertedData = ECanArchi.ATL_H;
            } else if (ECanArchi.UNSUPPORTED.PROXI_VALUES.contains(data)) {
                convertedData = ECanArchi.UNSUPPORTED;
            } else {
                MLog.w(UtilLibraryLog.FUNC_ID,
                        UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_INVALID,
                        this.hashCode(), new Byte(data).intValue());
                convertedData = null;
            }

            return convertedData;
        }
    };

    public CanArchiRequest(boolean toResolvePnet) {
        super(EDataType.BYTE, ECanArchi.PNET);
        mToResolvePnet = toResolvePnet;
    }

    @Override
    @Nullable
    protected ECanArchi getDataFromCache() {
        return sCachedCanArchi.get();
    }

    @Override
    @Nullable
    protected void submitDataToCache(@NonNull ECanArchi data) {
        if (mToResolvePnet) {
            sCachedCanArchi.set(data);
            MLog.i(UtilLibraryLog.FUNC_ID,
                    UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_CACHED,
                    this.hashCode(), data.ordinal());
        }
    }

    @Override
    @NonNull
    protected IProxiKeyResolver getProxiKeyResolver() {
        return mProxiKeyResolver;
    }

    @Override
    @NonNull
    protected IDataReceiver<ECanArchi> getDataReceiver() {
        return mDataReceiver;
    }

    @NonNull
    private ECanArchi resolvePnet() {
        ECanArchi res = ECanArchi.PNET;

        CompletableResponse<EVehicleLine> vehLineRes =
                VehicleConfigManagerAdapter.getInstance().getVehicleLine();
        if (vehLineRes.isDone() && (vehLineRes.getNow() == EVehicleLine.DT23)) {
            res = ECanArchi.PNET2;
        }

        return res;
    }
}
