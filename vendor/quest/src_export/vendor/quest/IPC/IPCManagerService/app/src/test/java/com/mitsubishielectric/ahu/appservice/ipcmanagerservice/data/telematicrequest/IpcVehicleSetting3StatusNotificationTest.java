/**
 * @file       IpcVehicleSetting3StatusNotificationTest.java
 * @brief      Test class for IpcVehicleSetting3StatusNotification.java
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */
package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @breif junit test class for the IpcVehicleSetting3StatusNotificationTest.java
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({IpcVehicleSetting3StatusNotification.class, Parcel.class})
public class IpcVehicleSetting3StatusNotificationTest {

    IpcVehicleSetting3StatusNotification ipcVehicleSetting3StatusNotification;

    @Mock
    Parcel parcel;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void test_IpcVehicleSetting3StatusNotification(){
        ipcVehicleSetting3StatusNotification = new IpcVehicleSetting3StatusNotification(parcel);
    }

    @Test
    public void test_IpcVehicleSetting3StatusNotification_2(){
        ipcVehicleSetting3StatusNotification = new IpcVehicleSetting3StatusNotification();
    }


}

