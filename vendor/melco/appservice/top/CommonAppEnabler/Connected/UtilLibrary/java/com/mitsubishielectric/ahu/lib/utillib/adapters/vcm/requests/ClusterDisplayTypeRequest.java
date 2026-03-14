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
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EClusterDisplayType;

import java.lang.Byte;
import java.util.concurrent.atomic.AtomicReference;

public class ClusterDisplayTypeRequest extends VehicleConfigManagerRequest<EClusterDisplayType> {
    private static AtomicReference<EClusterDisplayType> sCachedClusterDisplayType
            = new AtomicReference<>(null);

    private final IProxiKeyResolver mProxiKeyResolver = new IProxiKeyResolver() {
        @Override
        @NonNull
        public String resolveName(@NonNull VehicleConfigManager vcm) {
            return "PROXI_CLUSTER_DISPLAY_TYPE";
        }
    };

    private final IDataReceiver<EClusterDisplayType> mDataReceiver =
            new IDataReceiver<EClusterDisplayType>() {
        @Override
        @Nullable
        public EClusterDisplayType receiveByte(byte data) {
            EClusterDisplayType convertedData = null;

            if (EClusterDisplayType.NO_AVAILABLE.PROXI_VAL == data) {
                convertedData = EClusterDisplayType.NO_AVAILABLE;
            } else if (EClusterDisplayType.BASE.PROXI_VAL == data) {
                convertedData = EClusterDisplayType.BASE;
            } else if (EClusterDisplayType.MEDIUM.PROXI_VAL == data) {
                convertedData = EClusterDisplayType.MEDIUM;
            } else if (EClusterDisplayType.HIGH.PROXI_VAL == data) {
                convertedData = EClusterDisplayType.HIGH;
            } else if (EClusterDisplayType.TFT_B_W.PROXI_VAL == data) {
                convertedData = EClusterDisplayType.TFT_B_W;
            } else if (EClusterDisplayType.TFT_COLOR.PROXI_VAL == data) {
                convertedData = EClusterDisplayType.TFT_COLOR;
            } else {
                MLog.w(UtilLibraryLog.FUNC_ID,
                        UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_INVALID,
                        this.hashCode(), new Byte(data).intValue());
            }

            return convertedData;
        }
    };

    public ClusterDisplayTypeRequest() {
        super(EDataType.BYTE, EClusterDisplayType.NO_AVAILABLE);
    }

    @Override
    @Nullable
    protected EClusterDisplayType getDataFromCache() {
        return sCachedClusterDisplayType.get();
    }

    @Override
    protected void submitDataToCache(@NonNull EClusterDisplayType data) {
        sCachedClusterDisplayType.set(data);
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
    protected IDataReceiver<EClusterDisplayType> getDataReceiver() {
        return mDataReceiver;
    }
}
