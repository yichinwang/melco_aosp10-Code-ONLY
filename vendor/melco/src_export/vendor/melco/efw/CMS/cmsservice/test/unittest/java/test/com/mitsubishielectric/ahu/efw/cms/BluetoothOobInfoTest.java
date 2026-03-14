package com.mitsubishielectric.ahu.efw.cms;

import android.bluetooth.BluetoothClass;
import android.os.Parcel;

import com.mitsubishielectric.ahu.efw.lib.cms.BluetoothOobInfo;

import junit.framework.TestCase;

public class BluetoothOobInfoTest extends TestCase {

    public void testBluetoothOobInfoConstructor() {
        final String btDeviceName = "TestBtDevice";
        final String mac = "00:00:00:00:01";
        BluetoothOobInfo info = getBluetoothOobInfo();

        assertEquals("Expected  name:" + btDeviceName, btDeviceName, info.getName());
        assertEquals("Expected MAC: " + mac, mac, info.getMacAddress());
        assertEquals(
                "Expected PHONE SMART(" + BluetoothClass.Device.PHONE_SMART + ")",
                BluetoothClass.Device.PHONE_SMART ,
                info.getDeviceClass());
    }

    public void testDescribeContents() {
        BluetoothOobInfo info = getBluetoothOobInfo();
        assertEquals("Expected zero value", 0,info.describeContents());


    }

    public void testWriteToParcel() {
        final String btDeviceName = "TestBtDevice";
        final String mac = "00:00:00:00:01";
        BluetoothOobInfo info = getBluetoothOobInfo();
        Parcel parcel = new Parcel();
        info.writeToParcel(parcel, 0);

        BluetoothOobInfo restoredInfo =  BluetoothOobInfo.CREATOR.createFromParcel(parcel);

        assertNotNull(restoredInfo);

        assertEquals("Expected  name:" + btDeviceName, btDeviceName, info.getName());
        assertEquals("Expected MAC: " + mac, mac, info.getMacAddress());
        assertEquals(
                "Expected PHONE SMART(" + BluetoothClass.Device.PHONE_SMART + ")",
                BluetoothClass.Device.PHONE_SMART ,
                info.getDeviceClass());

    }

    public void testCreateParcelArray() {
        BluetoothOobInfo[] devices = BluetoothOobInfo.CREATOR.newArray(5);
        assertEquals(5, devices.length);
    }

    private BluetoothOobInfo getBluetoothOobInfo() {
        return new BluetoothOobInfo("TestBtDevice", "00:00:00:00:01", BluetoothClass.Device.PHONE_SMART);
    }
}
