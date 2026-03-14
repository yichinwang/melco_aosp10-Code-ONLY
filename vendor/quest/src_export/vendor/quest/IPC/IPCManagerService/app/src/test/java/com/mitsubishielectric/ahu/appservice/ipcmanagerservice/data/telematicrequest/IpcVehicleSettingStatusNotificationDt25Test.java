/**
 * @file       IpcVehicleSettingStatusNotificationWlTest.java
 * @brief      Test class for IpcVehicleSettingStatusNotificationWl.java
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
 * @breif junit test class for the IpcVehicleSettingStatusNotificationDt25.java
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({IpcVehicleSettingStatusNotificationDt25.class, Parcel.class})
public class IpcVehicleSettingStatusNotificationDt25Test {

    IpcVehicleSettingStatusNotificationDt25 ipcVehicleSettingStatusNotificationDt25;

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
    public void test_IpcVehicleSettingStatusNotificationDt25(){
        ipcVehicleSettingStatusNotificationDt25 = new IpcVehicleSettingStatusNotificationDt25(parcel);
    }

    @Test
    public void test_IpcVehicleSettingStatusNotificationDt25_2(){
        ipcVehicleSettingStatusNotificationDt25 = new IpcVehicleSettingStatusNotificationDt25();
    }

}
