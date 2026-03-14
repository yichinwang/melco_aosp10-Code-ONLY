/**
 * @file       BhBcm1RequestNotificationTest.java
 * @brief      Test class for BhBcm1RequestNotification.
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
 * @brief Junit test class BhBcm1RequestNotification, This class inherits the functionality of
 *        AbstractCommand class and is used to generate command related to BhBcm1 status
 *        change request.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({BhBcm1RequestNotification.class, Parcel.class})
public class BhBcm1RequestNotificationTest {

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
        BhBcm1RequestNotification mBhBcm1RequestNotification
                = new BhBcm1RequestNotification();
        byte[] result = mBhBcm1RequestNotification.getData();
        Assert.assertArrayEquals(null, result);
    }

    /**
     * @brief Method to check describeContents.
     */
    @Test
    public void test_describeContents() throws Exception {
        PowerMockito.suppress(PowerMockito.constructor(AbstractCommand.class, Parcel.class));
        BhBcm1RequestNotification mBhBcm1RequestNotification = new BhBcm1RequestNotification(parcel);
        int result = mBhBcm1RequestNotification.describeContents();
        Assert.assertEquals(0, result);
    }
}