package com.mitsubishielectric.ahu.efw.cms;

import android.bluetooth.BluetoothDevice;
import android.os.Parcel;

import com.mitsubishielectric.ahu.efw.lib.cms.BtHfpDevice;

import junit.framework.TestCase;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

public class BtHfpDeviceTest extends TestCase {


    public void testBtHfpDeviceContsructor() {

        BtHfpDevice device = getBtHfpDevice(true, true, true);

        assertTrue("Expected hfp connection", device.isHfpConnected());
        assertTrue("Expected a2dp connection", device.isA2dpConnected());
        assertTrue("Expected rfcom connection", device.isRfcommConnected());

        device = getBtHfpDevice(false, false, false);

        assertFalse("Unexpected hfp connection", device.isHfpConnected());
        assertFalse("Unexpected a2dp connection", device.isA2dpConnected());
        assertFalse("Unexpected rfcom connection", device.isRfcommConnected());
    }

    public void testDescribeContents() {
        BtHfpDevice device = getBtHfpDevice(true, true, true);
        assertEquals("Expected zero value", 0,device.describeContents());
    }

    public void testGetBluetoothDevice() {
        final String btDeviceName = "TestBtDevice";
        BluetoothDevice btDevice = Mockito.mock(BluetoothDevice.class);
        Mockito.when(btDevice.getName()).thenReturn(btDeviceName);
        BtHfpDevice device = getBtHfpDevice(btDevice, true, true, false);

        BluetoothDevice checkedDevice = device.getBluetoothDevice();

        assertNotNull(checkedDevice);
        assertEquals("Expected device name TestBtDevice",btDeviceName, checkedDevice.getName());
    }

    public void testWriteParcel() {
        BluetoothDevice btDevice = new BluetoothDevice("AB:AB:AB:AB:AB:AB", "btDevice");
        BtHfpDevice device = new BtHfpDevice(btDevice, true, false, true);
        Parcel parcel = new Parcel();
        device.writeToParcel(parcel, 0);

        BtHfpDevice restoredDevice =  BtHfpDevice.CREATOR.createFromParcel(parcel);

        assertNotNull(restoredDevice);
        assertTrue("Expected hfp connection", restoredDevice.isHfpConnected());
        assertFalse("Unexpected a2dp connection", restoredDevice.isA2dpConnected());
        assertTrue("Expected rfcom connection", restoredDevice.isRfcommConnected());
    }

    public void testCreateParcelArray() {
        BtHfpDevice[] devices = BtHfpDevice.CREATOR.newArray(5);
        assertEquals(5, devices.length);
    }


    private BtHfpDevice getBtHfpDevice(boolean hfpConnected,
                                        boolean a2dpConnected,
                                        boolean rfcommConnected) {
        return getBtHfpDevice(
                Mockito.mock(BluetoothDevice.class),
                hfpConnected,
                a2dpConnected,
                rfcommConnected);
    }

    private BtHfpDevice getBtHfpDevice(
            BluetoothDevice btDevice,
            boolean hfpConnected,
            boolean a2dpConnected,
            boolean rfcommConnected)
    {
        return new BtHfpDevice(
                btDevice,
                hfpConnected,
                a2dpConnected,
                rfcommConnected);
    }
}
