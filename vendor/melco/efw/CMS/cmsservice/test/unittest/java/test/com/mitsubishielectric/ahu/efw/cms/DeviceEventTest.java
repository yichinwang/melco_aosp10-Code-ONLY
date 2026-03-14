/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static junit.framework.TestCase.assertEquals;

import android.os.Parcel;

import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import org.junit.Test;

public class DeviceEventTest {

    @Test
    public void testDeviceEventConstruction() {
        DeviceInformation d1 = new DeviceInformation();
        DeviceInformation d2 = new DeviceInformation();
        DeviceInformation d3 = new DeviceInformation();
        DeviceInformation d4 = new DeviceInformation();

        d1.setId(0);
        d2.setId(1);
        d3.setId(2);

        DeviceEvent event1 = new DeviceEvent(d1, Constants.ChangedStatusReason.DEVICE_CREATED);
        DeviceEvent event2 = new DeviceEvent(d2.getId(),
                Constants.ChangedStatusReason.NOTIFY_CHANGED_NAME);
        DeviceEvent event3 = new DeviceEvent(d3.getId(),
                Constants.ChangedStatusReason.DEVICE_CREATED, d3);
        DeviceEvent event4 = new DeviceEvent(d4, Constants.ChangedStatusReason.DEVICE_CREATED);

        assertEquals(d1.getId(), event1.getDeviceId());
        assertEquals(d2.getId(), event2.getDeviceId());
        assertEquals(d3.getId(), event3.getDeviceId());
        assertEquals(d4.getId(), event4.getDeviceId());

        assertEquals(Constants.ChangedStatusReason.DEVICE_CREATED, event1.getReason());
        assertEquals(Constants.ChangedStatusReason.NOTIFY_CHANGED_NAME, event2.getReason());
        assertEquals(Constants.ChangedStatusReason.DEVICE_CREATED, event3.getReason());
        assertEquals(Constants.ChangedStatusReason.DEVICE_CREATED, event4.getReason());

        assertEquals(d1.getId(), event1.getDeviceInformation().getId());
    }

    @Test
    public void testGetReasonRepresentation() {
        DeviceEvent event1 = new DeviceEvent(0,
                Constants.ChangedStatusReason.DEVICE_CREATED);
        DeviceEvent event2 = new DeviceEvent(1,
                -1);
        DeviceEvent event3 = new DeviceEvent(-1, Constants.ChangedStatusReason.DEVICE_REMOVED);

        assertEquals("DeviceEvent[ id: " + event1.getDeviceId() + ", reason: [DEVICE_CREATED]]",
                event1.toString());
        assertEquals("DeviceEvent[ id: " + event2.getDeviceId()
                        + ", reason: [DEVICE_CREATED, DEVICE_MERGED, DEVICE_REMOVED]]",
                event2.toString());
        assertEquals("DeviceEvent[ id: " + event3.getDeviceId() + ", reason: [DEVICE_REMOVED]]",
                event3.toString());
    }

    @Test
    public void testDescribeContents() {
        DeviceEvent event = new DeviceEvent(-1, -1);
        assertEquals(0, event.describeContents());
    }

    @Test
    public void testWriteToParcel() {
        DeviceEvent event = new DeviceEvent(1, -1);

        Parcel parcel = new Parcel();
        event.writeToParcel(parcel, 1);

        DeviceEvent restoredInfo = DeviceEvent.CREATOR.createFromParcel(parcel);
        assertEquals(1, restoredInfo.getDeviceId());
    }

    @Test
    public void testWriteToParcelWithDeviceInformation() {
        DeviceInformation info = new DeviceInformation();
        info.setId(1);
        DeviceEvent event = new DeviceEvent(info, Constants.ChangedStatusReason.DEVICE_REMOVED);

        Parcel parcel = new Parcel();
        event.writeToParcel(parcel, 1);

        DeviceEvent restoredInfo = DeviceEvent.CREATOR.createFromParcel(parcel);
        assertEquals(1, restoredInfo.getDeviceId());
    }

    @Test
    public void testCreateArray() {
        DeviceEvent[] events = DeviceEvent.CREATOR.newArray(2);
        assertEquals(2, events.length);
    }
}