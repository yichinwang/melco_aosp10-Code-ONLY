/*
 * COPYRIGHT (C) 2018,2019,2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EVCPUBus;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.doNothing;

@RunWith(PowerMockRunner.class)
@PrepareForTest(Parcel.class)
public class EVCPUBusTest {
    Parcel mockParcel;
    EVCPUBus mEVCPUBus;

    @Before
    public void setUp() throws Exception {
        mEVCPUBus = EVCPUBus.UART;
    }

    @Test
    public void getValue() {
        int expectedInt = 0;
        assertEquals(expectedInt, mEVCPUBus.getValue());
    }

    @Test
    public void fromInteger() {
        assertEquals(EVCPUBus.UART, EVCPUBus.fromInteger(0));
    }

    @Test
    public void describeContents() {
        int expectedInt = 0;
        assertEquals(expectedInt, mEVCPUBus.describeContents());
    }

    @Test
    public void writeToParcel() {
        mockParcel = PowerMockito.mock(Parcel.class);
        doNothing().when(mockParcel).writeInt(anyInt());
        mEVCPUBus.writeToParcel(mockParcel, EVCPUBus.UART.getValue());
        verify(mockParcel).writeInt(EVCPUBus.UART.getValue());
    }
}
