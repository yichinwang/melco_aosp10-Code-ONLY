/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.vehicleconfigservice;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.doReturn;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IVehicleConfigServiceReaderImpl.class})
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
    "com.mitsubishielectric.ahu.efw.vehicleconfigservice.IVehicleConfigServiceReaderImpl"
})
public class IVehicleConfigServiceReaderImplTest {
    private static final String KEY = "key";
    private static final int STATUS_SUCCESS = 0;
    private static final byte[] BYTE_ARRAY = new byte[2];
    private static final VCByte BYTE = new VCByte();
    private static final VCInt INT = new VCInt();
    private static final VCString STRING = new VCString();

    private IVehicleConfigServiceReaderImpl readerImpl;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        Whitebox.setInternalState(
                MLog.class, "VEHICLECONFIGREADER_SERVICE_FUNCTION_ID", 0); // Dummy value

        readerImpl = spy(new IVehicleConfigServiceReaderImpl());
    }

    @Test
    public void getByte() throws Exception {
        doReturn(STATUS_SUCCESS).when(readerImpl, "getByteNative", KEY, BYTE);
        assertEquals(STATUS_SUCCESS, readerImpl.getByte(KEY, BYTE));
    }

    @Test
    public void getByteArray() throws Exception {
        doReturn(STATUS_SUCCESS).when(readerImpl, "getByteArrayNative", KEY, BYTE_ARRAY);
        assertEquals(STATUS_SUCCESS, readerImpl.getByteArray(KEY, BYTE_ARRAY));
    }

    @Test
    public void getInt() throws Exception {
        doReturn(STATUS_SUCCESS).when(readerImpl, "getIntNative", KEY, INT);
        assertEquals(STATUS_SUCCESS, readerImpl.getInt(KEY, INT));
    }

    @Test
    public void getString() throws Exception {
        doReturn(STATUS_SUCCESS).when(readerImpl, "getStringNative", KEY, STRING);
        assertEquals(STATUS_SUCCESS, readerImpl.getString(KEY, STRING));
    }

    @Test
    public void getValueSizeInBytes() throws Exception {
        doReturn(STATUS_SUCCESS).when(readerImpl, "getValueSizeInBytesNative", KEY, INT);
        assertEquals(STATUS_SUCCESS, readerImpl.getValueSizeInBytes(KEY, INT));
    }
}
