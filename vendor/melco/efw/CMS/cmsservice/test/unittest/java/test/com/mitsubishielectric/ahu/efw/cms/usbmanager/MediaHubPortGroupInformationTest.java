/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import android.os.Parcel;

import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubPortGroupInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubPortInformation;

import junit.framework.TestCase;

public class MediaHubPortGroupInformationTest extends TestCase {
    private final int PORT_GROUP_NUMBER = 1;

    public void testWriteToParcel() {
        MediaHubPortGroupInformation portGroupInformation = new MediaHubPortGroupInformation(
                PORT_GROUP_NUMBER);
        Parcel parcel = new Parcel();
        portGroupInformation.writeToParcel(parcel, 0);
        MediaHubPortGroupInformation restoredInfo =
                MediaHubPortGroupInformation.CREATOR.createFromParcel(parcel);
        assertNotNull(restoredInfo);
        assertEquals(portGroupInformation.describeContents(), 0);
        assertEquals(portGroupInformation.getGroupNumber(), restoredInfo.getGroupNumber());
        assertEquals(portGroupInformation.getPorts().size(), restoredInfo.getPorts().size());
    }

    public void testWriteToParcelWithPortList() {
        MediaHubPortGroupInformation portGroupInformation = new MediaHubPortGroupInformation(
                PORT_GROUP_NUMBER);
        portGroupInformation.addPort(new MediaHubPortInformation(
                1, true, false, MediaHubDescriptor.Location.FRONT));
        portGroupInformation.addPort(new MediaHubPortInformation(
                2, false, true, MediaHubDescriptor.Location.REAR));

        Parcel parcel = new Parcel();
        portGroupInformation.writeToParcel(parcel, 0);
        MediaHubPortGroupInformation restoredInfo =
                MediaHubPortGroupInformation.CREATOR.createFromParcel(parcel);
        assertNotNull(restoredInfo);
        assertEquals(portGroupInformation.describeContents(), 0);
        assertEquals(portGroupInformation.getGroupNumber(), restoredInfo.getGroupNumber());
        assertEquals(portGroupInformation.getPorts().size(), restoredInfo.getPorts().size());

        for (int i = 0; i < portGroupInformation.getPorts().size(); i++) {
            assertEquals(portGroupInformation.getPorts().get(i).getPortNumber(),
                    restoredInfo.getPorts().get(i).getPortNumber());
            assertEquals(portGroupInformation.getPorts().get(i).getLocation(),
                    restoredInfo.getPorts().get(i).getLocation());
            assertEquals(portGroupInformation.getPorts().get(i).isExpected(),
                    restoredInfo.getPorts().get(i).isExpected());
            assertEquals(portGroupInformation.getPorts().get(i).isActual(),
                    restoredInfo.getPorts().get(i).isActual());

        }
    }
}