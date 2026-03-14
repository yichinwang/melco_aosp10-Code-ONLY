/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyByte;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({VehicleConfigManager.class, MLog.class, VCByte.class, VCString.class, VCInt.class,
        Error.class, VehicleConfigManagerRequest.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.efw.lib.common.Error"})
@RunWith(PowerMockRunner.class)
public class VehicleConfigManagerRequestTest {

    private final static String PROXI_NAME = "proxi name";
    private final static String EMPTY_STRING = "";
    private final static String CACHED_DATA_STR = "cached data";
    private final static String RECEIVED_DATA_STR = "received data";

    private final static int RECEIVED_BYTE_ARRAY_SIZE = 2;

    @Mock private CompletableResponse mCompletableResponseMock;
    @Mock private VehicleConfigManager mVehicleConfigManagerMock;
    @Mock private VCByte mVCByteMock;
    @Mock private VCString mVCStringMock;
    @Mock private VCInt mVCIntMock;
    @Mock private IRepeatRequest mIRepeatRequestMock;

    @Before
    public void setup() throws Exception {
        mockStatic(MLog.class);

        whenNew(CompletableResponse.class).withAnyArguments().thenReturn(mCompletableResponseMock);
        whenNew(VCByte.class).withAnyArguments().thenReturn(mVCByteMock);
        whenNew(VCString.class).withAnyArguments().thenReturn(mVCStringMock);
        whenNew(VCInt.class).withAnyArguments().thenReturn(mVCIntMock);
    }

    @Test
    public void REF_28855_UT_001_VehicleConfigManagerRequest_execute_byte_noCachedVal() {
        when(mVehicleConfigManagerMock.getByte(anyString(), any())).thenReturn(Error.ERR_SUCCESS);

        RequestItemTest<String> item =
                new RequestItemTest<String>(EDataType.BYTE, EMPTY_STRING, null);

        when(item.mIProxiKeyResolverMock.resolveName(any())).thenReturn(PROXI_NAME);
        when(item.mIDataReceiverMock.receiveByte(anyByte())).thenReturn(RECEIVED_DATA_STR);

        assertTrue(item.execute(mVehicleConfigManagerMock));
        verify(mCompletableResponseMock).complete(RECEIVED_DATA_STR);
    }

    @Test
    public void REF_28855_UT_002_VehicleConfigManagerRequest_execute_byte_cachedVal() {
        RequestItemTest<String> item =
                new RequestItemTest<String>(EDataType.BYTE, EMPTY_STRING, CACHED_DATA_STR);

        assertTrue(item.execute(mVehicleConfigManagerMock));
        verify(mCompletableResponseMock).complete(CACHED_DATA_STR);
    }

    @Test
    public void REF_28855_UT_003_VehicleConfigManagerRequest_execute_byte_errFailed() {
        when(mVehicleConfigManagerMock.getByte(anyString(), any())).thenReturn(Error.ERR_FAILED);

        RequestItemTest<String> item =
                new RequestItemTest<String>(EDataType.BYTE, EMPTY_STRING, null);

        when(item.mIProxiKeyResolverMock.resolveName(any())).thenReturn(PROXI_NAME);

        assertFalse(item.execute(mVehicleConfigManagerMock));
        verify(mCompletableResponseMock, never()).complete(anyString());
    }

    @Test
    public void REF_28855_UT_004_VehicleConfigManagerRequest_execute_int() {
        when(mVehicleConfigManagerMock.getInt(anyString(), any())).thenReturn(Error.ERR_SUCCESS);

        RequestItemTest<String> item =
                new RequestItemTest<String>(EDataType.INTEGER, EMPTY_STRING, null);

        when(item.mIProxiKeyResolverMock.resolveName(any())).thenReturn(PROXI_NAME);
        when(item.mIDataReceiverMock.receiveInt(anyInt())).thenReturn(RECEIVED_DATA_STR);

        assertTrue(item.execute(mVehicleConfigManagerMock));
        verify(mCompletableResponseMock).complete(RECEIVED_DATA_STR);
    }

    @Test
    public void REF_28855_UT_005_VehicleConfigManagerRequest_execute_int_errFailed() {
        when(mVehicleConfigManagerMock.getInt(anyString(), any())).thenReturn(Error.ERR_FAILED);

        RequestItemTest<String> item =
                new RequestItemTest<String>(EDataType.INTEGER, EMPTY_STRING, null);

        when(item.mIProxiKeyResolverMock.resolveName(any())).thenReturn(PROXI_NAME);

        assertFalse(item.execute(mVehicleConfigManagerMock));
        verify(mCompletableResponseMock, never()).complete(anyString());
    }

    @Test
    public void REF_28855_UT_006_VehicleConfigManagerRequest_execute_string() {
        when(mVehicleConfigManagerMock.getString(anyString(), any())).thenReturn(Error.ERR_SUCCESS);

        RequestItemTest<String> item =
                new RequestItemTest<String>(EDataType.STRING, EMPTY_STRING, null);

        when(item.mIProxiKeyResolverMock.resolveName(any())).thenReturn(PROXI_NAME);
        when(item.mIDataReceiverMock.receiveStr(any())).thenReturn(RECEIVED_DATA_STR);

        assertTrue(item.execute(mVehicleConfigManagerMock));
        verify(mCompletableResponseMock).complete(RECEIVED_DATA_STR);
    }

    @Test
    public void REF_28855_UT_007_VehicleConfigManagerRequest_execute_string_errFailed() {
        when(mVehicleConfigManagerMock.getString(anyString(), any())).thenReturn(Error.ERR_FAILED);

        RequestItemTest<String> item =
                new RequestItemTest<String>(EDataType.STRING, EMPTY_STRING, null);

        when(item.mIProxiKeyResolverMock.resolveName(any())).thenReturn(PROXI_NAME);

        assertFalse(item.execute(mVehicleConfigManagerMock));
        verify(mCompletableResponseMock, never()).complete(anyString());
    }

    @Test
    public void REF_28855_UT_008_VehicleConfigManagerRequest_execute_byteArrEmpty() {
        RequestItemTest<String> item =
                new RequestItemTest<String>(EDataType.BYTE_ARRAY, EMPTY_STRING, null);

        when(item.mIProxiKeyResolverMock.resolveName(any())).thenReturn(PROXI_NAME);

        assertFalse(item.execute(mVehicleConfigManagerMock));
        verify(mCompletableResponseMock, never()).complete(anyString());
    }

    @Test
    public void REF_28855_UT_009_VehicleConfigManagerRequest_execute_byteArr() {
        when(mVehicleConfigManagerMock.getByteArray(anyString(), any())).
                thenReturn(Error.ERR_SUCCESS);

        RequestItemTest<byte[]> item =
                new RequestItemTest<byte[]>(EDataType.BYTE_ARRAY, null, null);

        final byte[] receivedDataByte = {0, 0, 0};

        when(item.mIProxiKeyResolverMock.resolveName(any())).thenReturn(PROXI_NAME);
        when(item.mIDataReceiverMock.getByteArraySize()).thenReturn(RECEIVED_BYTE_ARRAY_SIZE);
        when(item.mIDataReceiverMock.receiveByteArray(any())).thenReturn(receivedDataByte);

        assertTrue(item.execute(mVehicleConfigManagerMock));
        verify(mCompletableResponseMock).complete(receivedDataByte);
    }

    @Test
    public void REF_28855_UT_010_VehicleConfigManagerRequest_execute_byteArr_errFailed() {
        when(mVehicleConfigManagerMock.getByteArray(anyString(), any())).
                thenReturn(Error.ERR_FAILED);

        RequestItemTest<byte[]> item =
                new RequestItemTest<byte[]>(EDataType.BYTE_ARRAY, null, null);

        when(item.mIProxiKeyResolverMock.resolveName(any())).thenReturn(PROXI_NAME);
        when(item.mIDataReceiverMock.getByteArraySize()).thenReturn(RECEIVED_BYTE_ARRAY_SIZE);

        assertFalse(item.execute(mVehicleConfigManagerMock));
        verify(mCompletableResponseMock, never()).complete(any());
    }

    @Test
    public void REF_28855_UT_011_VehicleConfigManagerRequest_execute_proxiNull() {
        RequestItemTest<byte[]> item =
                new RequestItemTest<byte[]>(EDataType.INTEGER, null, null);

        when(item.mIProxiKeyResolverMock.resolveName(any())).thenReturn(null);

        assertFalse(item.execute(mVehicleConfigManagerMock));
        verify(mCompletableResponseMock, never()).complete(any());
    }

    @Test
    public void REF_28855_UT_012_VehicleConfigManagerRequest_execute_proxiEmptyStr() {
        RequestItemTest<byte[]> item =
                new RequestItemTest<byte[]>(EDataType.INTEGER, null, null);

        when(item.mIProxiKeyResolverMock.resolveName(any())).thenReturn(EMPTY_STRING);
        when(item.mIDataReceiverMock.receiveNotSupportedKey()).thenReturn(RECEIVED_DATA_STR);

        assertTrue(item.execute(mVehicleConfigManagerMock));
        verify(mCompletableResponseMock).complete(RECEIVED_DATA_STR);
    }

    @Test
    public void REF_28855_UT_013_VehicleConfigManagerRequest_getResponse() {
        RequestItemTest<byte[]> item =
                new RequestItemTest<byte[]>(EDataType.INTEGER, null, null);

        assertEquals(item.getResponse(), mCompletableResponseMock);
    }

    @Test
    public void REF_28855_UT_014_VehicleConfigManagerRequest_submitDeferredRepeatingTask() {
        RequestItemTest<byte[]> item =
                new RequestItemTest<byte[]>(EDataType.INTEGER, null, null);

        item.submitDeferredRepeatingTask(mIRepeatRequestMock);
        verify(mCompletableResponseMock).submitDeferredRepeatingTask(mIRepeatRequestMock);
    }

}
