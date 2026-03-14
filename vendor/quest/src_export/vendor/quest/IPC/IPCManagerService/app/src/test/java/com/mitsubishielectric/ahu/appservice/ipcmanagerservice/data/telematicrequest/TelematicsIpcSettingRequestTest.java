/**
 * @file       TelematicsIpcSettingRequestTest.java
 * @brief      Test class for TelematicsIpcSettingRequest.java
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */
package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import android.os.Parcel;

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
import org.powermock.reflect.Whitebox;

import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @breif junit test class for the TelematicsIpcSettingRequest.java
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TelematicsIpcSettingRequest.class, Parcel.class})
public class TelematicsIpcSettingRequestTest {

    TelematicsIpcSettingRequest telematicsIpcSettingRequest;

    @Mock
    TelematicSettingReq telematicSettingReq;

     int settingId = 2604;

     int settingValue = 11;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        telematicsIpcSettingRequest = new TelematicsIpcSettingRequest();
    }

    @Test
    public void test_TelematicsIpcSettingRequest(){
        telematicsIpcSettingRequest = new TelematicsIpcSettingRequest();
    }

    @Test
    public void test_TelematicsIpcSettingRequest4() throws Exception{
        Parcel parcel =mock(Parcel.class);
        telematicsIpcSettingRequest = new TelematicsIpcSettingRequest(parcel);
    }
    @Test
    public void test_TelematicsIpcSettingRequest2(){
        telematicsIpcSettingRequest = new TelematicsIpcSettingRequest(settingId,settingValue,telematicSettingReq);
    }

    @Test
    public void test_TelematicsIpcSettingRequest3(){
        byte[] data ={0,1};
        telematicsIpcSettingRequest = new TelematicsIpcSettingRequest(data);
    }

    @Test
    public void test_fillData() throws Exception {
        int[] settingId = {IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                            IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                            IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                            IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                            IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS,
                            IpcManagerConstants.Kind.UNITS_DISTANCE,
                            IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                            IpcManagerConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY,
                            IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS,
                            IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY,
                            IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                            IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                            IpcManagerConstants.Kind.RESET_TRIP_A,
                            IpcManagerConstants.Kind.RESET_TRIP_B,
                            IpcManagerConstants.Kind.SDW_SETTING,
                            IpcManagerConstants.Kind.SDW_CHIME_VOLUME,
                            IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                            IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                            IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                            IpcManagerConstants.Kind.UNITS_TEMPERATURE,
                            IpcManagerConstants.Kind.LANGUAGE,
                            IpcManagerConstants.Kind.TIME_FORMAT_12_24,
                            IpcManagerConstants.Kind.PAM_ALERT_MODE,
                            IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                            IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME,
                            IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID,
                            IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL,
                            IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                            IpcManagerConstants.Kind.FL_HS_TLM,
                            IpcManagerConstants.Kind.FR_HS_TLM,
                            IpcManagerConstants.Kind.HSW_TLM,
                            IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                            IpcManagerConstants.Kind.NAVIGATION_REPETITION};
        for ( int i : settingId){

            Whitebox.invokeMethod(telematicsIpcSettingRequest,"fillData",i,settingValue,telematicSettingReq);
        }
    }


}
