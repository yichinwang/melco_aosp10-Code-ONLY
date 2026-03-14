package com.mitsubishielectric.ahu.efw.cms;

import android.os.Parcel;

import com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult;

import junit.framework.TestCase;


public class AddBtDeviceResultTest extends TestCase{

    public void testConstructors() {
        AddBtDeviceResult result = getDefaultResult();

        assertEquals("Expected 0 id", 0, result.getDeviceId());
        assertEquals("Expected  BT_DEVICE_RESULT_DEVICE_CREATED",
                AddBtDeviceResult.BT_DEVICE_RESULT_DEVICE_CREATED,
                result.getResult());
    }

    public void testDescribeContents() {
        AddBtDeviceResult result = getDefaultResult();
        assertEquals("Expected zero value", 0, result.describeContents());
    }


    public void testWriteToParcel() {
        AddBtDeviceResult result = getDefaultResult();

        Parcel parcel = new Parcel();
        result.writeToParcel(parcel, 0);

        AddBtDeviceResult restoredInfo = AddBtDeviceResult.CREATOR.createFromParcel(parcel);

        assertEquals("Expected 0 id", 0, restoredInfo.getDeviceId());
        assertEquals("Expected  BT_DEVICE_RESULT_DEVICE_CREATED",
                AddBtDeviceResult.BT_DEVICE_RESULT_DEVICE_CREATED,
                result.getResult());
    }


    public void testCreateParcelArray() {
        AddBtDeviceResult[] devices = AddBtDeviceResult.CREATOR.newArray(5);
        assertEquals(5, devices.length);
    }


    public void testToString() {

        assertResult("AddBtDeviceResult[ id: 0, result: DEVICE CREATED]",
                AddBtDeviceResult.BT_DEVICE_RESULT_DEVICE_CREATED);

        assertResult("AddBtDeviceResult[ id: 0, result: NAME UPDATED]",
                AddBtDeviceResult.BT_DEVICE_RESULT_NAME_UPDATED);

        assertResult("AddBtDeviceResult[ id: 0, result: NAME_EXISTS]",
                AddBtDeviceResult.BT_DEVICE_RESULT_NAME_EXISTS);

        assertResult("AddBtDeviceResult[ id: 0, result: ERROR]",
                AddBtDeviceResult.BT_DEVICE_RESULT_ERROR);

        final int unknown = -5;
        assertResult("AddBtDeviceResult[ id: 0, result: UNKNOWN]",
              unknown);

    }

    private  void assertResult(String expectation, int reason) {
        AddBtDeviceResult result = getResultWithCustomReason(reason);
        assertEquals("Expected another value",expectation, result.toString());
    }

    private static AddBtDeviceResult getResultWithCustomReason(int reason){
       return new AddBtDeviceResult(0, reason);
    }

    private static AddBtDeviceResult getDefaultResult() {
        return getResultWithCustomReason(AddBtDeviceResult.BT_DEVICE_RESULT_DEVICE_CREATED);
    }
}
