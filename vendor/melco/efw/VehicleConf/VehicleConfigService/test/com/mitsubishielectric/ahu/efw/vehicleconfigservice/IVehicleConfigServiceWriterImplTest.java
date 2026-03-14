/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.vehicleconfigservice;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.powermock.api.mockito.PowerMockito.doReturn;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.content.pm.PackageManager;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IVehicleConfigServiceWriterImpl.class})
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
    "com.mitsubishielectric.ahu.efw.vehicleconfigservice.IVehicleConfigServiceWriterImpl"
})
public class IVehicleConfigServiceWriterImplTest {
    private final String WRITE_PERMISSION =
            "com.mitsubishielectric.ahu.efw.vehicleconfigservice.permission.WRITE_ACCESS";
    private static final String KEY = "key";
    private static final String STRING = "str";
    private static final byte BYTE = 1;
    private static final byte[] BYTE_ARRAY = new byte[2];
    private static final int INT = 2;
    private static final int STATUS_SUCCESS = 0;

    @Mock private Context mContextMock;

    private IVehicleConfigServiceWriterImpl readerImpl;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        Whitebox.setInternalState(
                MLog.class, "VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID", 0); // Dummy value

        when(mContextMock.checkCallingPermission(eq(WRITE_PERMISSION)))
                .thenReturn(PackageManager.PERMISSION_GRANTED);

        readerImpl = spy(new IVehicleConfigServiceWriterImpl(mContextMock));
    }

    @Test
    public void setByteIfWritePermissionGranted() throws Exception {
        doReturn(STATUS_SUCCESS).when(readerImpl, "setByteNative", KEY, BYTE);
        assertEquals(STATUS_SUCCESS, readerImpl.setByte(KEY, BYTE));
    }

    @Test
    public void setByteIfWritePermissionDenied() {
        when(mContextMock.checkCallingPermission(eq(WRITE_PERMISSION)))
                .thenReturn(PackageManager.PERMISSION_DENIED);

        assertEquals(Error.ERR_FAILED, readerImpl.setByte(KEY, BYTE));
    }

    @Test
    public void setByteArrayIfWritePermissionGranted() throws Exception {
        doReturn(STATUS_SUCCESS).when(readerImpl, "setByteArrayNative", KEY, BYTE_ARRAY);
        assertEquals(STATUS_SUCCESS, readerImpl.setByteArray(KEY, BYTE_ARRAY));
    }

    @Test
    public void setByteArrayIfWritePermissionDenied() {
        when(mContextMock.checkCallingPermission(eq(WRITE_PERMISSION)))
                .thenReturn(PackageManager.PERMISSION_DENIED);

        assertEquals(Error.ERR_FAILED, readerImpl.setByteArray(KEY, BYTE_ARRAY));
    }

    @Test
    public void setIntIfWritePermissionGranted() throws Exception {
        doReturn(STATUS_SUCCESS).when(readerImpl, "setIntNative", KEY, INT);
        assertEquals(STATUS_SUCCESS, readerImpl.setInt(KEY, INT));
    }

    @Test
    public void setIntIfWritePermissionDenied() {
        when(mContextMock.checkCallingPermission(eq(WRITE_PERMISSION)))
                .thenReturn(PackageManager.PERMISSION_DENIED);

        assertEquals(Error.ERR_FAILED, readerImpl.setInt(KEY, INT));
    }

    @Test
    public void setStringIfWritePermissionGranted() throws Exception {
        doReturn(STATUS_SUCCESS).when(readerImpl, "setStringNative", KEY, STRING);
        assertEquals(STATUS_SUCCESS, readerImpl.setString(KEY, STRING));
    }

    @Test
    public void setStringIfWritePermissionDenied() {
        when(mContextMock.checkCallingPermission(eq(WRITE_PERMISSION)))
                .thenReturn(PackageManager.PERMISSION_DENIED);

        assertEquals(Error.ERR_FAILED, readerImpl.setString(KEY, STRING));
    }

    @Test
    public void initializeAllConfigIfWritePermissionGranted() throws Exception {
        doReturn(STATUS_SUCCESS).when(readerImpl, "initializeAllConfigNative");
        assertEquals(STATUS_SUCCESS, readerImpl.initializeAllConfig());
    }

    @Test
    public void initializeAllConfigIfWritePermissionDenied() throws Exception {
        when(mContextMock.checkCallingPermission(eq(WRITE_PERMISSION)))
                .thenReturn(PackageManager.PERMISSION_DENIED);

        assertEquals(Error.ERR_FAILED, readerImpl.initializeAllConfig());
    }

    @Test
    public void initializeAllConfigIfContextIsNull() {
        readerImpl = new IVehicleConfigServiceWriterImpl(null);
        assertEquals(Error.ERR_FAILED, readerImpl.initializeAllConfig());
    }
}
