/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.lang.reflect.Field;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.stubbing.Answer;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * Test class for VehicleConfigManager.
 *
 * @version %I%, %G%
 */
@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({IVehicleConfigServiceReader.Stub.class, IVehicleConfigServiceWriter.Stub.class})
public class VehicleConfigManagerTest {
    @Mock private IVehicleConfigServiceReader mServiceReaderMock;

    @Mock private IVehicleConfigServiceWriter mServiceWriterMock;

    @Mock private IBinder mIBinderMock;

    private VehicleConfigManager mManager;

    private static final int RESULT_SUCCESS = 0;
    private static final int INT = 1;
    private static final byte BYTE_MIN = -128;
    private static final byte BYTE_MAX = 127;
    private static final String STRING = "str";
    private static final String KEY = "key";

    @Before
    public void setup() throws NoSuchFieldException, IllegalAccessException {
        mockStatic(IVehicleConfigServiceReader.Stub.class);
        mockStatic(IVehicleConfigServiceWriter.Stub.class);
        mockStatic(MLog.class);

        Whitebox.setInternalState(
                MLog.class, "VEHICLECONFIG_MANAGER_FUNCTION_ID", 0); // Dummy value

        when(IVehicleConfigServiceReader.Stub.asInterface(mIBinderMock))
                .thenReturn(mServiceReaderMock);
        when(IVehicleConfigServiceWriter.Stub.asInterface(mIBinderMock))
                .thenReturn(mServiceWriterMock);

        setServiceReader(mServiceReaderMock);
        setServiceWriter(mServiceWriterMock);

        mManager = VehicleConfigManager.getInstance();
    }

    @Test
    public void getInstance() {
        assertNotNull(VehicleConfigManager.getInstance());
    }

    @Test
    public void getByte() throws RemoteException {
        VCByte value = new VCByte();
        when(mServiceReaderMock.getByte(KEY, value))
                .thenAnswer(
                        (Answer<Integer>)
                                invocation -> {
                                    VCByte arg = invocation.getArgument(1);
                                    arg.value = BYTE_MAX;
                                    return RESULT_SUCCESS;
                                });

        final int status = mManager.getByte(KEY, value);

        verify(mServiceReaderMock, times(1)).getByte(KEY, value);
        assertEquals("Data value", BYTE_MAX, value.value);
        assertEquals("Status value", RESULT_SUCCESS, status);
    }

    @Test
    public void getByteWithException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mServiceReaderMock)
                .getByte(anyString(), any(VCByte.class));
        assertEquals("Status value", Error.ERR_FAILED, mManager.getByte(KEY, new VCByte()));
    }

    @Test
    public void getByteWithNullServiceReader() throws NoSuchFieldException, IllegalAccessException {
        setServiceReader(null);
        assertEquals("Status value", Error.ERR_FAILED, mManager.getByte(KEY, new VCByte()));
    }

    @Test
    public void getByteArray() throws RemoteException {
        byte[] value = new byte[2];
        when(mServiceReaderMock.getByteArray(KEY, value))
                .thenAnswer(
                        (Answer<Integer>)
                                invocation -> {
                                    byte[] arg = invocation.getArgument(1);
                                    arg[0] = BYTE_MIN;
                                    arg[1] = BYTE_MAX;
                                    return RESULT_SUCCESS;
                                });

        final int status = mManager.getByteArray(KEY, value);

        verify(mServiceReaderMock, times(1)).getByteArray(KEY, value);

        assertEquals("Data value, byte 0", BYTE_MIN, value[0]);
        assertEquals("Data value, byte 1", BYTE_MAX, value[1]);
        assertEquals("Status value", RESULT_SUCCESS, status);
    }

    @Test
    public void getByteArrayWithException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mServiceReaderMock)
                .getByteArray(anyString(), any(byte[].class));
        assertEquals("Status value", Error.ERR_FAILED, mManager.getByteArray(KEY, new byte[2]));
    }

    @Test
    public void getByteArrayWithNullServiceReader()
            throws NoSuchFieldException, IllegalAccessException {
        setServiceReader(null);
        assertEquals("Status value", Error.ERR_FAILED, mManager.getByteArray(KEY, new byte[2]));
    }

    @Test
    public void getInt() throws RemoteException {
        VCInt value = new VCInt();
        when(mServiceReaderMock.getInt(KEY, value))
                .thenAnswer(
                        (Answer<Integer>)
                                invocation -> {
                                    VCInt arg = invocation.getArgument(1);
                                    arg.value = INT;
                                    return RESULT_SUCCESS;
                                });

        final int status = mManager.getInt(KEY, value);

        verify(mServiceReaderMock, times(1)).getInt(KEY, value);
        assertEquals("Data value", INT, value.value);
        assertEquals("Status value", RESULT_SUCCESS, status);
    }

    @Test
    public void getIntWithException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mServiceReaderMock)
                .getInt(anyString(), any(VCInt.class));
        assertEquals("Status value", Error.ERR_FAILED, mManager.getInt(KEY, new VCInt()));
    }

    @Test
    public void getIntWithNullServiceReader() throws NoSuchFieldException, IllegalAccessException {
        setServiceReader(null);
        assertEquals("Status value", Error.ERR_FAILED, mManager.getInt(KEY, new VCInt()));
    }

    @Test
    public void getString() throws RemoteException {
        VCString value = new VCString();
        when(mServiceReaderMock.getString(KEY, value))
                .thenAnswer(
                        (Answer<Integer>)
                                invocation -> {
                                    VCString arg = invocation.getArgument(1);
                                    arg.value = STRING;
                                    return RESULT_SUCCESS;
                                });

        final int status = mManager.getString(KEY, value);

        verify(mServiceReaderMock, times(1)).getString(KEY, value);
        assertEquals("Data value", STRING, value.value);
        assertEquals("Status value", RESULT_SUCCESS, status);
    }

    @Test
    public void getStringWithException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mServiceReaderMock)
                .getString(anyString(), any(VCString.class));
        assertEquals("Status value", Error.ERR_FAILED, mManager.getString(KEY, new VCString()));
    }

    @Test
    public void getStringWithNullServiceReader()
            throws NoSuchFieldException, IllegalAccessException {
        setServiceReader(null);
        assertEquals("Status value", Error.ERR_FAILED, mManager.getString(KEY, new VCString()));
    }

    @Test
    public void getValueSizeInBytes() throws RemoteException {
        VCInt value = new VCInt();
        when(mServiceReaderMock.getValueSizeInBytes(KEY, value))
                .thenAnswer(
                        (Answer<Integer>)
                                invocation -> {
                                    VCInt arg = invocation.getArgument(1);
                                    arg.value = INT;
                                    return RESULT_SUCCESS;
                                });

        final int status = mManager.getValueSizeInBytes(KEY, value);

        verify(mServiceReaderMock, times(1)).getValueSizeInBytes(KEY, value);
        assertEquals("Data value", INT, value.value);
        assertEquals("Status value", RESULT_SUCCESS, status);
    }

    @Test
    public void getValueSizeInBytesWithException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mServiceReaderMock)
                .getValueSizeInBytes(anyString(), any(VCInt.class));
        assertEquals(
                "Status value", Error.ERR_FAILED, mManager.getValueSizeInBytes(KEY, new VCInt()));
    }

    @Test
    public void getValueSizeInBytesWithNullServiceReader()
            throws NoSuchFieldException, IllegalAccessException {
        setServiceReader(null);
        assertEquals(
                "Status value", Error.ERR_FAILED, mManager.getValueSizeInBytes(KEY, new VCInt()));
    }

    @Test
    public void setByte() throws RemoteException {
        when(mServiceWriterMock.setByte(KEY, BYTE_MIN)).thenReturn(RESULT_SUCCESS);

        final int status = mManager.setByte(KEY, BYTE_MIN);

        verify(mServiceWriterMock, times(1)).setByte(KEY, BYTE_MIN);
        assertEquals("Status value", status, RESULT_SUCCESS);
    }

    @Test
    public void setByteWithException() throws RemoteException {
        doThrow(RemoteException.class).when(mServiceWriterMock).setByte(KEY, BYTE_MIN);
        assertEquals("Status value", Error.ERR_FAILED, mManager.setByte(KEY, BYTE_MIN));
    }

    @Test
    public void setByteWithNullWriter() throws NoSuchFieldException, IllegalAccessException {
        setServiceWriter(null);
        assertEquals("Status value", Error.ERR_FAILED, mManager.setByte(KEY, BYTE_MIN));
    }

    @Test
    public void setByteArray() throws RemoteException {
        when(mServiceWriterMock.setByteArray(eq(KEY), any(byte[].class)))
                .thenReturn(RESULT_SUCCESS);

        final int status = mManager.setByteArray(KEY, new byte[2]);

        verify(mServiceWriterMock, times(1)).setByteArray(eq(KEY), any(byte[].class));
        assertEquals("Status value", status, RESULT_SUCCESS);
    }

    @Test
    public void setByteArrayWithException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mServiceWriterMock)
                .setByteArray(eq(KEY), any(byte[].class));
        assertEquals("Status value", Error.ERR_FAILED, mManager.setByteArray(KEY, new byte[2]));
    }

    @Test
    public void setByteArrayWithNullWriter() throws NoSuchFieldException, IllegalAccessException {
        setServiceWriter(null);
        assertEquals("Status value", Error.ERR_FAILED, mManager.setByteArray(KEY, new byte[2]));
    }

    @Test
    public void setInt() throws RemoteException {
        when(mServiceWriterMock.setInt(KEY, INT)).thenReturn(RESULT_SUCCESS);

        final int status = mManager.setInt(KEY, INT);

        verify(mServiceWriterMock, times(1)).setInt(KEY, INT);
        assertEquals("Status value", status, RESULT_SUCCESS);
    }

    @Test
    public void setIntWithException() throws RemoteException {
        doThrow(RemoteException.class).when(mServiceWriterMock).setInt(eq(KEY), any(int.class));
        assertEquals("Status value", Error.ERR_FAILED, mManager.setInt(KEY, 0));
    }

    @Test
    public void setIntWithNullWriter() throws NoSuchFieldException, IllegalAccessException {
        setServiceWriter(null);
        assertEquals("Status value", Error.ERR_FAILED, mManager.setInt(KEY, 0));
    }

    @Test
    public void setString() throws RemoteException {
        when(mServiceWriterMock.setString(KEY, STRING)).thenReturn(RESULT_SUCCESS);

        final int status = mManager.setString(KEY, STRING);

        verify(mServiceWriterMock, times(1)).setString(KEY, STRING);
        assertEquals("Status value", status, RESULT_SUCCESS);
    }

    @Test
    public void setStringWithException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mServiceWriterMock)
                .setString(eq(KEY), any(String.class));
        assertEquals("Status value", Error.ERR_FAILED, mManager.setString(KEY, ""));
    }

    @Test
    public void setStringWithNullWriter() throws NoSuchFieldException, IllegalAccessException {
        setServiceWriter(null);
        assertEquals("Status value", Error.ERR_FAILED, mManager.setString(KEY, ""));
    }

    @Test
    public void initializeAllConfig() throws RemoteException {
        when(mServiceWriterMock.initializeAllConfig()).thenReturn(RESULT_SUCCESS);

        final int status = mManager.initializeAllConfig();

        verify(mServiceWriterMock, times(1)).initializeAllConfig();
        assertEquals("Status value", status, RESULT_SUCCESS);
    }

    @Test
    public void initializeAllConfigWithException() throws RemoteException {
        doThrow(RemoteException.class).when(mServiceWriterMock).initializeAllConfig();
        assertEquals("Status value", Error.ERR_FAILED, mManager.initializeAllConfig());
    }

    @Test
    public void initializeAllConfigWithNullWriter()
            throws NoSuchFieldException, IllegalAccessException {
        setServiceWriter(null);
        assertEquals("Status value", Error.ERR_FAILED, mManager.initializeAllConfig());
    }

    @Test
    public void setReaderBinder() {
        VehicleConfigManager.setReaderBinder(mIBinderMock);
        assertEquals(
                mServiceReaderMock,
                Whitebox.getInternalState(VehicleConfigManager.class, "sServiceReader"));
    }

    @Test
    public void setWriterBinder() {
        VehicleConfigManager.setWriterBinder(mIBinderMock);
        assertEquals(
                mServiceWriterMock,
                Whitebox.getInternalState(VehicleConfigManager.class, "sServiceWriter"));
    }

    private void setServiceReader(IVehicleConfigServiceReader reader)
            throws NoSuchFieldException, IllegalAccessException {
        Field serviceReaderField = VehicleConfigManager.class.getDeclaredField("sServiceReader");
        serviceReaderField.setAccessible(true);
        serviceReaderField.set(VehicleConfigManager.class, reader);
    }

    private void setServiceWriter(IVehicleConfigServiceWriter writer)
            throws NoSuchFieldException, IllegalAccessException {
        Field serviceReaderField = VehicleConfigManager.class.getDeclaredField("sServiceWriter");
        serviceReaderField.setAccessible(true);
        serviceReaderField.set(VehicleConfigManager.class, writer);
    }

    @Test
    public void testVehicleConfigManagerLogInstantiation() {
        new VehicleConfigManagerLog();
    }

    @Test
    public void testVehicleConfigManagerLogIdInstantiation() {
        new VehicleConfigManagerLog.LogID();
    }
}
