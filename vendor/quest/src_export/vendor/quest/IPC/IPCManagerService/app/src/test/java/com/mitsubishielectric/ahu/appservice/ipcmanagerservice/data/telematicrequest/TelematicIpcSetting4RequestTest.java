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
@PrepareForTest({TelematicIpcSetting4Request.class,TelematicSettingReq.class})
public class TelematicIpcSetting4RequestTest {

    TelematicIpcSetting4Request  telematicsIpcSetting4Request;

    @Mock
    TelematicSettingReq telematicSettingReq;

    byte[]  data = new byte[]{1,2,3,4,5};

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        telematicsIpcSetting4Request =
                new TelematicIpcSetting4Request();
    }

    /**
     * @brief Method to test TelematicsIpcSetting4Request() method.
     */
    @Test
    public void test_TelematicsIpcSetting4Request(){
        telematicsIpcSetting4Request = new TelematicIpcSetting4Request(IpcManagerConstants.INVALID_VALUE, IpcManagerConstants.INVALID_VALUE
                , telematicSettingReq);
        Assert.assertNotNull(telematicsIpcSetting4Request);
    }
    /**
     * @brief Method to test TelematicsIpcSetting4Request() method.
     */
    @Test
    public void test_TelematicsIpcSetting4Request_2(){
        telematicsIpcSetting4Request = new TelematicIpcSetting4Request(data);
        Assert.assertNotNull(telematicsIpcSetting4Request);
    }
    /**
     * @brief Method to test TelematicsIpcSetting4Request() method.
     */
    @Test
    public void test_TelematicsIpcSetting4Requestl_3(){
        Assert.assertNotNull(telematicsIpcSetting4Request);
    }

    /**
     * @brief Method to test TelematicsIpcSetting4Request() method.
     */
    @Test
    public void test_TelematicsIpcSetting4Request_4(){
        int[] settingIds = new int[]{
                IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                IpcManagerConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
                IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                IpcManagerConstants.Kind.E_CHARGE_SOC_RANGE,
                IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL
        };
        for (int settingId: settingIds) {

            telematicsIpcSetting4Request = new TelematicIpcSetting4Request(settingId, IpcManagerConstants.INVALID_VALUE
                    , telematicSettingReq);
        }


    }

}
