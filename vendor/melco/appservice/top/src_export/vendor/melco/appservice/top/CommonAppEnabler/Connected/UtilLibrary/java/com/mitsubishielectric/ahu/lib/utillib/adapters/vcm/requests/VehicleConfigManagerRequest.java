/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests;

import android.annotation.NonNull;
import android.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;

import java.nio.charset.StandardCharsets;

public abstract class VehicleConfigManagerRequest<ProxiType> {
    protected EDataType mType;
    protected CompletableResponse<ProxiType> mResponse;

    protected ProxiType mDefVal;

    public VehicleConfigManagerRequest(@NonNull EDataType dataType, @Nullable ProxiType defVal) {
        mDefVal = defVal;
        mType = dataType;
        mResponse = new CompletableResponse(mDefVal);
    }

    public final boolean execute(@NonNull VehicleConfigManager vcm) {
        ProxiType convertedData = null;

        // fetch valid value from the cache if available
        convertedData = getDataFromCache();

        if (convertedData == null) {
            // if a proxi-dependent key is not yet determined (null), execution is rejected
            String keyName = getProxiKeyResolver().resolveName(vcm);

            if (keyName != null) {
                if (keyName.isEmpty()) {
                    convertedData = getDataReceiver().receiveNotSupportedKey();
                } else {
                    convertedData = getDataFromVcm(vcm, keyName);
                }

                if (convertedData != null) {
                    submitDataToCache(convertedData);
                }
            }
        }

        if (convertedData != null) {
            MLog.i(UtilLibraryLog.FUNC_ID,
                    UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_EXECUTED,
                    this.hashCode(), mType == EDataType.BYTE_ARRAY ?
                    new String((byte[])convertedData, StandardCharsets.UTF_8) :
                    String.valueOf(convertedData));
            mResponse.complete(convertedData);
        }

        return convertedData != null;
    }

    /**
     * Returns either a response (completed or uncompleted). If previous "execute" request was not
     * completed or finished with failure, then an uncompleted response is returned.
     */
    @NonNull
    public final CompletableResponse<ProxiType> getResponse() {
        return mResponse;
    }

    /**
     * This repeating task will be started once a user invokes {@getPostponed} on the condition
     * the instant result is not available (repeated execution is required).
     */
    public void submitDeferredRepeatingTask(@NonNull IRepeatRequest repeatingTask) {
        mResponse.submitDeferredRepeatingTask(repeatingTask);
    }

    /**
     * Once the valid data is received, it is submitted to the corresponding child class
     * responsible for managing the related cache. Child class decides whether to cache it.
     */
    protected abstract void submitDataToCache(@NonNull ProxiType data);

    @Nullable
    protected abstract ProxiType getDataFromCache();

    @NonNull
    protected abstract IProxiKeyResolver getProxiKeyResolver();

    @NonNull
    protected abstract IDataReceiver<ProxiType> getDataReceiver();

    private ProxiType getDataFromVcm(@NonNull VehicleConfigManager vcm, @NonNull String keyName) {
        ProxiType res = null;

        switch (mType) {
            case BYTE:
                VCByte vcByte = new VCByte();
                if (vcm.getByte(keyName, vcByte) == Error.ERR_SUCCESS) {
                    res = getDataReceiver().receiveByte(vcByte.value);
                }
                break;
            case STRING:
                VCString vcStr = new VCString();
                if (vcm.getString(keyName, vcStr) == Error.ERR_SUCCESS) {
                    res = getDataReceiver().receiveStr(vcStr.value);
                }
                break;
            case INTEGER:
                VCInt vcInt = new VCInt();
                if (vcm.getInt(keyName, vcInt) == Error.ERR_SUCCESS) {
                    res = getDataReceiver().receiveInt(vcInt.value);
                }
                break;
            case BYTE_ARRAY:
                int byteArraySize = getDataReceiver().getByteArraySize();
                if (byteArraySize > 0) {
                    byte[] byteArray = new byte[byteArraySize];
                    if (vcm.getByteArray(keyName, byteArray) == Error.ERR_SUCCESS) {
                        res = getDataReceiver().receiveByteArray(byteArray);
                    }
                } else {
                    MLog.w(UtilLibraryLog.FUNC_ID,
                            UtilLibraryLog.LOG_ID_VCM_ADAPTER_INVALID_BYTE_ARRAY_SIZE);
                }
                break;
            default:
        }

        return res;
    }
}
