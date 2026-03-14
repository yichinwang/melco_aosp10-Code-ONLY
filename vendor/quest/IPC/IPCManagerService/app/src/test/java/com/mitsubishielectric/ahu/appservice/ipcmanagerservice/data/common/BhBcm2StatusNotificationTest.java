package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;


import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({BhBcm2StatusNotification.class, Parcel.class})
public class BhBcm2StatusNotificationTest {

    /**
     * Variable to store instance of Parcel.
     */
    @Mock
    Parcel parcel;

    /**
     * @brief Method to check getData.
     */
    @Test
    public void test_getData() {
        PowerMockito.suppress(PowerMockito.constructor(AbstractCommand.class, Parcel.class));
        BhBcm2StatusNotification mBhBcm2StatusNotification
                = new BhBcm2StatusNotification();
        byte[] result = mBhBcm2StatusNotification.getData();
        Assert.assertArrayEquals(null, result);
    }

    /**
     * @brief Method to check describeContents.
     */
    @Test
    public void test_describeContents() {
        PowerMockito.suppress(PowerMockito.constructor(AbstractCommand.class, Parcel.class));
        BhBcm2StatusNotification mBhBcm2StatusNotification
                = new BhBcm2StatusNotification(parcel);
        int result = mBhBcm2StatusNotification.describeContents();
        Assert.assertEquals(0, result);
    }
}