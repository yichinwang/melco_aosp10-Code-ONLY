/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_FAILED;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class VehicleConfigReaderAdapterTest {

    private static final String KEY = "some_key";
    private static final byte READ_VALUE_BYTE = 0x3;
    private static final String READ_VALUE_STRING = "123";

    @Mock
    private VehicleConfigManager mVehicleConfigReaderMock;

    private VehicleConfigReaderAdapter mVehicleConfigReaderAdapter;

    @Before
    public void setUp() {
        mVehicleConfigReaderAdapter = new VehicleConfigReaderAdapter(mVehicleConfigReaderMock);
    }

    @Test(expected = NullPointerException.class)
    public void vehicleConfigReaderIsNull() {
        mVehicleConfigReaderAdapter = new VehicleConfigReaderAdapter(null);
    }

    @Test
    public void readByte() {
        doAnswer(invocation -> {
            Object[] args = invocation.getArguments();
            ((VCByte) args[1]).value = READ_VALUE_BYTE;
            return null;
        }).when(mVehicleConfigReaderMock).getByte(eq(KEY), any(VCByte.class));
        byte result = mVehicleConfigReaderAdapter.getByte(KEY);
        assertEquals(result, READ_VALUE_BYTE);
    }

    @Test(expected = VehicleConfigException.class)
    public void readByteFail() {
        when(mVehicleConfigReaderMock.getByte(eq(KEY), any(VCByte.class)))
                .thenReturn(ERR_FAILED);
        mVehicleConfigReaderAdapter.getByte(KEY);
    }

    @Test
    public void testReadString() {
        doAnswer(invocation -> {
            Object[] args = invocation.getArguments();
            ((VCString) args[1]).value = READ_VALUE_STRING;
            return null;
        }).when(mVehicleConfigReaderMock).getString(eq(KEY), any(VCString.class));
        String result = mVehicleConfigReaderAdapter.getString(KEY);
        assertEquals(result, READ_VALUE_STRING);
    }

    @Test(expected = VehicleConfigException.class)
    public void testReadByteFail() {
        when(mVehicleConfigReaderMock.getString(eq(KEY), any(VCString.class)))
                .thenReturn(ERR_FAILED);
        mVehicleConfigReaderAdapter.getString(KEY);
    }
}
