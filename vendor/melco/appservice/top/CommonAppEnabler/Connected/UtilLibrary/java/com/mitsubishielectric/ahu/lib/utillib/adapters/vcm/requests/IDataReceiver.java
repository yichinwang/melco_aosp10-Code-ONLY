/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests;

import android.annotation.NonNull;
import android.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;

import java.lang.Byte;
import java.nio.charset.StandardCharsets;

/**
 * Is used to validate retrieved from vcm data. If it is valid,
 * then a non-null validated and converted value is returned.
 */
interface IDataReceiver<ProxiType> {
    @Nullable
    default ProxiType receiveByte(byte data) {
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_BYTE,
                new Byte(data).intValue());
        return null;
    }

    @Nullable
    default ProxiType receiveInt(int data) {
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_INT, data);
        return null;
    }

    @Nullable
    default ProxiType receiveStr(@NonNull String data) {
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_STRING, data);
        return null;
    }

    @Nullable
    default ProxiType receiveByteArray(@NonNull byte[] data) {
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_BYTE_ARRAY,
                new String(data, StandardCharsets.UTF_8));
        return null;
    }

    /*
     * Is invoked when a byte array should be returned for the
     * corresponding PROXI key.
     */
    default int getByteArraySize() {
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_BYTE_ARRAY_SIZE);
        return 0;
    }

    /**
     * Is invoked when it is determined that the requested key is not supported in
     * the current system's configuration. The receiver must set the corresponding value.
     */
    @Nullable
    default ProxiType receiveNotSupportedKey() {
        MLog.w(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_NOT_SUPPORTED);
        return null;
    }
}
