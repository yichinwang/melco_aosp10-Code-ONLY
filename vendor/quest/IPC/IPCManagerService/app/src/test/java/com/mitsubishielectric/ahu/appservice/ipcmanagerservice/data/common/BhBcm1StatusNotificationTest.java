/**
 * @file       MediaAudioManagerTest.java
 * @brief      Test class for MediaAudioManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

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

/**
 * @brief  Junit test class for BhBcm1StatusNotification, This class inherits the functionality of
 *         AbstractCommand class and is used to generate command related to BhBcm1 status change
 *         notification.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({BhBcm1StatusNotification.class, Parcel.class})
public class BhBcm1StatusNotificationTest {

    /**
     * Variable to store instance of Parcel.
     */
    @Mock
    Parcel parcel;

    /**
     * @brief Method to check getData.
     */
    @Test
    public void test_getData() throws Exception {
        PowerMockito.suppress(PowerMockito.constructor(AbstractCommand.class, Parcel.class));
        BhBcm1StatusNotification mBhBcm1StatusNotification
                = new BhBcm1StatusNotification();
        byte[] result = mBhBcm1StatusNotification.getData();
        Assert.assertArrayEquals(null, result);
    }

    /**
     * @brief Method to check describeContents.
     */
    @Test
    public void test_describeContents() throws Exception {
        PowerMockito.suppress(PowerMockito.constructor(AbstractCommand.class, Parcel.class));
        BhBcm1StatusNotification mBhBcm1StatusNotification
                = new BhBcm1StatusNotification(parcel);
        int result = mBhBcm1StatusNotification.describeContents();
        Assert.assertEquals(0, result);
    }
}