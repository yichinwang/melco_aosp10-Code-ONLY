/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import android.os.Parcel;

import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubPortInformation;

import junit.framework.TestCase;

public class MediaHubPortInformationTest extends TestCase {

    public void testWriteToParcel() {
        MediaHubPortInformation portInformation = new MediaHubPortInformation(1, true,
                false, MediaHubDescriptor.Location.FRONT);

        Parcel parcel = new Parcel();
        portInformation.writeToParcel(parcel, 0);
        MediaHubPortInformation restoredInfo = MediaHubPortInformation.CREATOR.createFromParcel(
                parcel);

        assertNotNull(restoredInfo);
        assertEquals(portInformation.describeContents(), 0);
        assertEquals(portInformation.getPortNumber(), restoredInfo.getPortNumber());
        assertEquals(portInformation.isExpected(), restoredInfo.isExpected());
        assertEquals(portInformation.isActual(), restoredInfo.isActual());
        assertEquals(portInformation.getLocation(), restoredInfo.getLocation());
    }
}