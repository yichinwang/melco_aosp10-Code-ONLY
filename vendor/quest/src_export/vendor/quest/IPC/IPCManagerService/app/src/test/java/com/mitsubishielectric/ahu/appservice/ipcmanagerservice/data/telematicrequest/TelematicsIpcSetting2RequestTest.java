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

import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @breif junit test class for the TelematicsIpcSetting2RequestTest.java
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TelematicsIpcSetting2Request.class,TelematicSettingReq.class})
public class TelematicsIpcSetting2RequestTest {

    TelematicsIpcSetting2Request  telematicsIpcSetting2Request;

    @Mock
    TelematicSettingReq telematicSettingReq;

    byte[]  data = new byte[]{1,2,3,4,5};

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        telematicsIpcSetting2Request =
                new TelematicsIpcSetting2Request();
    }

    /**
     * @brief Method to test TelematicsIpcSetting2Request() method.
     */
    @Test
    public void test_TelematicsIpcSetting2Request(){
        telematicsIpcSetting2Request = new TelematicsIpcSetting2Request(IpcManagerConstants.INVALID_VALUE, IpcManagerConstants.INVALID_VALUE
                , telematicSettingReq);
        Assert.assertNotNull(telematicsIpcSetting2Request);
    }

    @Test
    public void test_TelematicsIpcSettingRequest() throws Exception{
        Parcel parcel =mock(Parcel.class);
        telematicsIpcSetting2Request = new TelematicsIpcSetting2Request(parcel);
    }
    /**
     * @brief Method to test TelematicsIpcSetting2Request() method.
     */
    @Test
    public void test_TelematicsIpcSetting2Request_2(){
        telematicsIpcSetting2Request = new TelematicsIpcSetting2Request(data);
        Assert.assertNotNull(telematicsIpcSetting2Request);
    }
    /**
     * @brief Method to test TelematicsIpcSetting2Request() method.
     */
    @Test
    public void test_TelematicsIpcSetting2Requestl_3(){
        Assert.assertNotNull(telematicsIpcSetting2Request);
    }

    /**
     * @brief Method to test TelematicsIpcSetting2Request() method.
     */
    @Test
    public void test_TelematicsIpcSettingRequestWl_4(){
        int[] settingIds = new int[]{
                IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                IpcManagerConstants.Kind.UNITS_PRESSURE,
                IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING,
                IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                IpcManagerConstants.Kind.AUTO_ON_COMFORT,
                IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE,
                IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION,
                IpcManagerConstants.Kind.POWER_LEVEL,
                IpcManagerConstants.Kind.FL_VS_TLM,
                IpcManagerConstants.Kind.FR_VS_TLM,
                IpcManagerConstants.Kind.MIRROR_AUTO_FOLD,
                IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY,
                IpcManagerConstants.Kind.E_SAVE,
                IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT,
                IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                IpcManagerConstants.Kind.PASSIVE_ENTRY_SELECTION,
        };
        for (int settingId: settingIds) {

            telematicsIpcSetting2Request = new TelematicsIpcSetting2Request(settingId, IpcManagerConstants.INVALID_VALUE
                    , telematicSettingReq);
        }


    }

}
