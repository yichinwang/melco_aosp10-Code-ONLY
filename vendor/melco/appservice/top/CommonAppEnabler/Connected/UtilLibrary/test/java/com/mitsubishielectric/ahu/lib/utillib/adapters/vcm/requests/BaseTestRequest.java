/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import android.system.OsConstants;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;

import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.reflect.Whitebox;

import java.lang.Byte;
import java.lang.String;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

@PrepareForTest(fullyQualifiedNames = {"com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.*"},
        value = {MLog.class, UtilLibraryLog.class, VehicleConfigManager.class, VCByte.class,
        VCInt.class, VCString.class, VehicleConfigManagerAdapter.class})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.system.OsConstants"})
class BaseTestRequest<ProxiType> {

    // use this value (-1 used by CountryCodeRequest) to mark broken behavior - never cached
    final int ANY_STRING_FOR_VALUE_CACHE = -2;

    private final int BYTE_ARRAY_ARGUMENT_PLACEMENT = 1;

    @Mock CompletableResponse<ProxiType> mCompletableResponseMock;
    @Mock CompletableResponse<ECanArchi> mCompletableResponseECanArchiMock;

    VehicleConfigManager mVehicleConfigManagerMock = mock(VehicleConfigManager.class);
    CanArchiRequest mCanArchiRequestMock = mock(CanArchiRequest.class);

    VCByte mVCByteMock = mock(VCByte.class);
    VCString mVCStringMock = mock(VCString.class);

    void resetStatic(ProxiType cachedClusterDisplayType, Class<?> cls, String fieldName) {
        Whitebox.setInternalState(cls, fieldName, new AtomicReference<>(cachedClusterDisplayType));
    }

    void verifyRequestCompleted(int times, ProxiType expectedData) {
        verify(mCompletableResponseMock, times(times)).complete(expectedData);

        verifyStatic(MLog.class, times(times));
        if (expectedData instanceof byte[]) {
            MLog.i(eq(UtilLibraryLog.FUNC_ID),
                    eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_EXECUTED),
                    anyInt(), eq(new String((byte[])expectedData, StandardCharsets.UTF_8)));
        } else {
            MLog.i(eq(UtilLibraryLog.FUNC_ID),
                    eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_EXECUTED),
                    anyInt(), eq(String.valueOf(expectedData)));
        }
    }

    void setupVcmByte(int err, byte providedData, String proxiKeyName) {
        when(mVehicleConfigManagerMock.getByte(proxiKeyName, mVCByteMock))
                .thenReturn(err);
        mVCByteMock.value = providedData;
    }

    void setupVcmString(int err, String providedData, String proxiKeyName) {
        when(mVehicleConfigManagerMock.getString(proxiKeyName, mVCStringMock))
                .thenReturn(err);
        mVCStringMock.value = providedData;
    }

    void setupVcmByteArray(int err, byte[] providedData, String proxiKeyName) {
        doAnswer(inv -> {
            byte[] receiveData = inv.getArgument(BYTE_ARRAY_ARGUMENT_PLACEMENT, byte[].class);
            System.arraycopy(providedData, 0, receiveData, 0, 8);
            return err;
        }).when(mVehicleConfigManagerMock).getByteArray(eq(proxiKeyName), any());
    }

    void verifyRequestNeverCompleted() {
        verify(mCompletableResponseMock, never()).complete(any());
        verifyStatic(MLog.class, never());
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_EXECUTED),
                anyInt(), anyString());
    }

    void verifyValueCache(int times, int ordinalValue) {
        verifyStatic(MLog.class, times(times));
        MLog.i(eq(UtilLibraryLog.FUNC_ID),
                eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_CACHED),
                anyInt(), ordinalValue == ANY_STRING_FOR_VALUE_CACHE ? anyString()
                : eq(ordinalValue));
    }

    void verifyValueCache(int times, ProxiType value) {
        verifyStatic(MLog.class, times(times));
        if (value == null) {
            MLog.i(eq(UtilLibraryLog.FUNC_ID),
                    eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_CACHED_STR),
                    anyInt(), anyString());
        } else if (value instanceof byte[]) {
            MLog.i(eq(UtilLibraryLog.FUNC_ID),
                    eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_CACHED_STR),
                    anyInt(), eq(new String((byte[])value, StandardCharsets.UTF_8)));
        } else {
            MLog.i(eq(UtilLibraryLog.FUNC_ID),
                    eq(UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_DATA_CACHED_STR),
                    anyInt(), eq(value));
        }
    }

    void verifyByteRequestedInVcm(int times, String proxiKeyName) {
        verify(mVehicleConfigManagerMock, times(times)).getByte(proxiKeyName, mVCByteMock);
    }

    void verifyStringRequestedInVcm(int times, String proxiKeyName) {
        verify(mVehicleConfigManagerMock, times(times)).getString(proxiKeyName, mVCStringMock);
    }

    void verifyByteArrayRequestedInVcm(int times, byte[] byteArray, String proxiKeyName) {
        verify(mVehicleConfigManagerMock, times(times)).getByteArray(proxiKeyName, byteArray);
    }

    void setupCanArchi(boolean executed, ECanArchi canArchi) {
        when(mCanArchiRequestMock.execute(mVehicleConfigManagerMock)).thenReturn(executed);
        when(mCompletableResponseECanArchiMock.getNow()).thenReturn(canArchi);
    }
}
