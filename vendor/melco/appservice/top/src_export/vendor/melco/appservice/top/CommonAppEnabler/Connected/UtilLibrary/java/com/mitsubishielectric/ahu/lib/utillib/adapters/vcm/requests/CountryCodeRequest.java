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

import java.lang.Byte;
import java.lang.Integer;
import java.util.concurrent.atomic.AtomicReference;

public class CountryCodeRequest extends VehicleConfigManagerRequest<Integer> {
    private static AtomicReference<Integer> sCachedCountryCode = new AtomicReference<>(null);

    private final static int UNSPECIFIED_REGION = -1;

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
                        res = "PNET_PROXI_DESTINATION";
                        break;
                    case ATL_M:
                    case ATL_H:
                        res = "PROXI_COUNTRY_CODE";
                        break;
                    default:
                        res = "";
                }
            }

            return res;
        }
    };

    private final IDataReceiver mDataReceiver = new IDataReceiver<Integer>() {
        @Override
        @NonNull
        public Integer receiveByte(byte data) {
            return (new Byte(data).intValue());
        }

        @Override
        @NonNull
        public Integer receiveNotSupportedKey() {
            return mDefVal;
        }
    };

    public CountryCodeRequest() {
        super(EDataType.BYTE, UNSPECIFIED_REGION);
    }

    @Override
    @Nullable
    protected Integer getDataFromCache() {
        return sCachedCountryCode.get();
    }

    @Override
    protected void submitDataToCache(@NonNull Integer data) {
        sCachedCountryCode.set(data);
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_CACHED,
                this.hashCode(), data);
    }

    @Override
    @NonNull
    protected IProxiKeyResolver getProxiKeyResolver() {
        return mProxiKeyResolver;
    }

    @Override
    @NonNull
    protected IDataReceiver<Integer> getDataReceiver() {
        return mDataReceiver;
    }
}
