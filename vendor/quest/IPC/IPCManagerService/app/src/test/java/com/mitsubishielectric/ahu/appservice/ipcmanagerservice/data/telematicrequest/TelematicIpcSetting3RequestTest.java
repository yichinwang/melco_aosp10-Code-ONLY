/**
 * @file       TelematicsIpcSetting2RequestTest.java
 * @brief      Test class for TelematicsIpcSetting2Request.java
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author    Akash James
 */
package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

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
 * @breif junit test class for the TelematicsIpcSetting2RequestTest.java
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TelematicIpcSetting3Request.class,TelematicSettingReq.class})
public class TelematicIpcSetting3RequestTest {

    TelematicIpcSetting3Request  telematicsIpcSetting3Request;

    @Mock
    TelematicSettingReq telematicSettingReq;

    byte[]  data = new byte[]{1,2,3,4,5};

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        telematicsIpcSetting3Request =
                new TelematicIpcSetting3Request();
    }

    /**
     * @brief Method to test TelematicsIpcSetting2Request() method.
     */
    @Test
    public void test_TelematicsIpcSetting3Request(){
        telematicsIpcSetting3Request = new TelematicIpcSetting3Request(IpcManagerConstants.INVALID_VALUE, IpcManagerConstants.INVALID_VALUE
                , telematicSettingReq);
        Assert.assertNotNull(telematicsIpcSetting3Request);
    }
    /**
     * @brief Method to test TelematicsIpcSetting2Request() method.
     */
    @Test
    public void test_TelematicsIpcSetting3Request_2(){
        telematicsIpcSetting3Request = new TelematicIpcSetting3Request(data);
        Assert.assertNotNull(telematicsIpcSetting3Request);
    }
    /**
     * @brief Method to test TelematicsIpcSetting2Request() method.
     */
    @Test
    public void test_TelematicsIpcSetting3Requestl_3(){
        Assert.assertNotNull(telematicsIpcSetting3Request);
    }

    /**
     * @brief Method to test TelematicsIpcSetting2Request() method.
     */
    @Test
    public void test_TelematicsIpcSettingRequestWl_4(){
        int[] settingIds = new int[]{
                IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
                IpcManagerConstants.Kind.HEATED_SEAT_FL_STATUS,
                IpcManagerConstants.Kind.HEATED_SEAT_FR_STATUS,
                IpcManagerConstants.Kind.VENTED_SEAT_FL_STATUS,
                IpcManagerConstants.Kind.VENTED_SEAT_FR_STATUS,
                IpcManagerConstants.Kind.HEATED_STEERING_WHEEL_STATUS,
                IpcManagerConstants.Kind.UNITS_SPEED,
                IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                IpcManagerConstants.Kind.BRAKES_HOLD_N_GO,
                IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                IpcManagerConstants.Kind.HWA_WHL_VIB,
                IpcManagerConstants.Kind.SVC_DELAY,
                IpcManagerConstants.Kind.SVC_GUIDELINES,
                IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION
        };
        for (int settingId: settingIds) {

            telematicsIpcSetting3Request = new TelematicIpcSetting3Request(settingId, IpcManagerConstants.INVALID_VALUE
                    , telematicSettingReq);
        }


    }

}
