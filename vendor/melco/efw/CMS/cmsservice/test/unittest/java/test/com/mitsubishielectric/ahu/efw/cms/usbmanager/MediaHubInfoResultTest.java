/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import android.os.Parcel;

import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubPortGroupInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubPortInformation;

import junit.framework.TestCase;

import java.util.ArrayList;
import java.util.List;

public class MediaHubInfoResultTest extends TestCase {

    public void testWriteToParcel() {
        MediaHubPortGroupInformation groupInfo1 = new MediaHubPortGroupInformation(1);
        groupInfo1.addPort(new MediaHubPortInformation(
                1, true, false, MediaHubDescriptor.Location.FRONT));
        groupInfo1.addPort(new MediaHubPortInformation(
                2, false, true, MediaHubDescriptor.Location.REAR));

        MediaHubPortGroupInformation groupInfo2 = new MediaHubPortGroupInformation(2);
        groupInfo2.addPort(new MediaHubPortInformation(
                1, true, false, MediaHubDescriptor.Location.FRONT));
        groupInfo2.addPort(new MediaHubPortInformation(
                2, false, true, MediaHubDescriptor.Location.REAR));

        List<MediaHubPortGroupInformation> groupList = new ArrayList<>();
        groupList.add(groupInfo1);
        groupList.add(groupInfo2);

        MediaHubInfoResult hubInfo = new MediaHubInfoResult(1, 2, 3,
                4, groupList, MediaHubInfoResult.ErrorCode.BUSY);

        Parcel parcel = new Parcel();
        hubInfo.writeToParcel(parcel, 0);

        MediaHubInfoResult restoredInfo = MediaHubInfoResult.CREATOR.createFromParcel(parcel);

        assertNotNull(restoredInfo);
        assertEquals(hubInfo.describeContents(), 0);
        assertEquals(hubInfo.isExpectedHub(), restoredInfo.isExpectedHub());
        assertEquals(hubInfo.getExpectedProductId(), restoredInfo.getExpectedProductId());
        assertEquals(hubInfo.getExpectedVendorId(), restoredInfo.getExpectedVendorId());
        assertEquals(hubInfo.getActualProductId(), restoredInfo.getActualProductId());
        assertEquals(hubInfo.getActualVendorId(), restoredInfo.getActualVendorId());
        assertEquals(hubInfo.getErrorCode(), restoredInfo.getErrorCode());

        assertEquals(hubInfo.getGroups().size(), restoredInfo.getGroups().size());

        for (int i = 0; i < hubInfo.getGroups().size(); i++) {
            MediaHubPortGroupInformation expected = hubInfo.getGroups().get(i);
            MediaHubPortGroupInformation restored = hubInfo.getGroups().get(i);

            assertEquals(expected.getGroupNumber(), restored.getGroupNumber());
            assertEquals(expected.getPorts().size(), restored.getPorts().size());

            for (int j = 0; j < expected.getPorts().size(); j++) {
                MediaHubPortInformation expectedPort = expected.getPorts().get(j);
                MediaHubPortInformation restoredPort = restored.getPorts().get(j);
                assertEquals(expectedPort.getPortNumber(), restoredPort.getPortNumber());
                assertEquals(expectedPort.getLocation(), restoredPort.getLocation());
                assertEquals(expectedPort.isExpected(), restoredPort.isExpected());
                assertEquals(expectedPort.isActual(), restoredPort.isActual());
            }
        }

        assertNotNull(MediaHubInfoResult.CREATOR.newArray(5));
    }

    public void testExpectedMhb() {
        List<MediaHubPortGroupInformation> groupList = new ArrayList<>();
        MediaHubInfoResult hubInfo = new MediaHubInfoResult(1, 2, 1,
                2, groupList, MediaHubInfoResult.ErrorCode.BUSY);
        assertEquals(hubInfo.isExpectedHub(), true);

        hubInfo = new MediaHubInfoResult(1, 2, 1,
                3, groupList, MediaHubInfoResult.ErrorCode.BUSY);
        assertEquals(hubInfo.isExpectedHub(), false);

        hubInfo = new MediaHubInfoResult(1, 2, 2,
                2, groupList, MediaHubInfoResult.ErrorCode.BUSY);
        assertEquals(hubInfo.isExpectedHub(), false);

        hubInfo = new MediaHubInfoResult(1, 2, 3,
                4, groupList, MediaHubInfoResult.ErrorCode.BUSY);
        assertEquals(hubInfo.isExpectedHub(), false);
    }
}
