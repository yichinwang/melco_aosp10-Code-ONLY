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
 * @breif junit test class for the TelematicsIpcSettingRequestDt25.java
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TelematicsIpcSettingRequestDt25.class,TelematicSettingReq.class})
public class TelematicsIpcSettingRequestDt25Test {

    TelematicsIpcSettingRequestDt25  telematicsIpcSettingRequestDt25;

    @Mock
    TelematicSettingReq telematicSettingReq;

    byte[]  data = new byte[]{1,2,3,4,5};

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        telematicsIpcSettingRequestDt25 =
                new TelematicsIpcSettingRequestDt25();
    }

    /**
     * @brief Method to test TelematicsIpcSettingRequestDt25() method.
     */
    @Test
    public void test_TelematicsIpcSettingRequestDt25(){
        telematicsIpcSettingRequestDt25 = new TelematicsIpcSettingRequestDt25(IpcManagerConstants.INVALID_VALUE, IpcManagerConstants.INVALID_VALUE
                , telematicSettingReq);
        Assert.assertNotNull(telematicsIpcSettingRequestDt25);
    }
    /**
     * @brief Method to test TelematicsIpcSettingRequestDt25() method.
     */
    @Test
    public void test_test_TelematicsIpcSettingRequestDt25_2(){
        telematicsIpcSettingRequestDt25= new TelematicsIpcSettingRequestDt25(data);
        Assert.assertNotNull(telematicsIpcSettingRequestDt25);
    }
    /**
     * @brief Method to test TelematicsIpcSettingRequestDt25() method.
     */
    @Test
    public void test_TelematicsIpcSettingRequestDt25_3(){
        Assert.assertNotNull(telematicsIpcSettingRequestDt25);
    }

    /**
     * @brief Method to test TelematicsIpcSettingRequestDt25() method.
     */
    @Test
    public void test_TelematicsIpcSettingRequestDt25_4(){
        int[] settingIds = new int[]{
                IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW,
                IpcManagerConstants.Kind.TSI_OFFSET_KPH,
                IpcManagerConstants.Kind.TSI_OFFSET_MPH,
                IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE,
                IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE,
                IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE,
                IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE,
                IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE,
                IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE,
                IpcManagerConstants.Kind.AUX_ONE_TYPE,
                IpcManagerConstants.Kind.AUX_TWO_TYPE,
                IpcManagerConstants.Kind.AUX_THREE_TYPE,
                IpcManagerConstants.Kind.AUX_FOUR_TYPE,
                IpcManagerConstants.Kind.AUX_FIVE_TYPE,
                IpcManagerConstants.Kind.AUX_SIX_TYPE,
                IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE,
                IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE,
                IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE,
                IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE,
                IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE,
                IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE,
                IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT,
                IpcManagerConstants.Kind.EPB_SERVICE_MODE,
                IpcManagerConstants.Kind.TURN_SIGNAL_VIEW,
                IpcManagerConstants.Kind.FUEL_SAVER_DISP,
                IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT
        };
        for (int settingId: settingIds) {

            telematicsIpcSettingRequestDt25 = new TelematicsIpcSettingRequestDt25(settingId, IpcManagerConstants.INVALID_VALUE
                    , telematicSettingReq);
        }


    }

}
