/**
 * @file       TelematicsIpcSettingRequestWlTest.java
 * @brief      Test class for TelematicsIpcSettingRequest.java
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
 * @breif junit test class for the TelematicsIpcSettingRequestWl.java
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TelematicsIpcSettingRequestWl.class,TelematicSettingReq.class})
public class TelematicsIpcSettingRequestWlTest {

    TelematicsIpcSettingRequestWl  telematicsIpcSettingRequestWl;

    @Mock
    TelematicSettingReq telematicSettingReq;

    byte[]  data = new byte[]{1,2,3,4,5};

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        telematicsIpcSettingRequestWl =
                new TelematicsIpcSettingRequestWl(data);
    }

    /**
     * @brief Method to test GetData() method.
     */
    @Test
    public void test_TelematicsIpcSettingRequestWl(){
        Assert.assertNotNull(telematicsIpcSettingRequestWl);
    }
    /**
     * @brief Method to test GetData() method.
     */
    @Test
    public void test_TelematicsIpcSettingRequestWl_2(){
        telematicsIpcSettingRequestWl = new TelematicsIpcSettingRequestWl(IpcManagerConstants.INVALID_VALUE, IpcManagerConstants.INVALID_VALUE
                , telematicSettingReq, IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25);
        Assert.assertNotNull(telematicsIpcSettingRequestWl);
    }
/**
     * @brief Method to test GetData() method.
     */
    @Test
    public void test_TelematicsIpcSettingRequestWl_3(){
        int[] settingIds = new int[]{
                IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                IpcManagerConstants.Kind.MIRROR_AUTO_FOLD,
                IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                IpcManagerConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
                IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY,
                IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                IpcManagerConstants.Kind.CALL_ACTION,
                IpcManagerConstants.Kind.CALL_REQUEST,
                IpcManagerConstants.Kind.CLEAR_PERSONAL_DATA,
                IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS,
                IpcManagerConstants.Kind.UNITS_DISTANCE,
                IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID,
                IpcManagerConstants.Kind.EASY_EXIT_D,
                IpcManagerConstants.Kind.EC_MIRROR_STATUS,
                IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE,
                IpcManagerConstants.Kind.FL_HS_TLM,
                IpcManagerConstants.Kind.FL_VS_TLM,
                IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                IpcManagerConstants.Kind.FR_HS_TLM,
                IpcManagerConstants.Kind.FR_VS_TLM,
                IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING,
                IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS,
                IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                IpcManagerConstants.Kind.LIGHT_HEADLIGHT_DIP,
                IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST,
                IpcManagerConstants.Kind.TIME_FORMAT_12_24,
                IpcManagerConstants.Kind.HP_UNITS,
                IpcManagerConstants.Kind.HSW_TLM,
                IpcManagerConstants.Kind.HWA_WHL_VIB,
                IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                IpcManagerConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING,
                IpcManagerConstants.Kind.LANGUAGE,
                IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                IpcManagerConstants.Kind.MOTORIZED_BELT,
                IpcManagerConstants.Kind.NAVIGATION_REPETITION,
                IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                IpcManagerConstants.Kind.NIGHT_VISION,
                IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME,
                IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY,
                IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT,
                IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                IpcManagerConstants.Kind.PRIVACY_MODE,
                IpcManagerConstants.Kind.PROXIMITY_WU,
                IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                IpcManagerConstants.Kind.READY_TO_DRIVE_POP_UP,
                IpcManagerConstants.Kind.PAM_ALERT_MODE,
                IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                IpcManagerConstants.Kind.AUTO_ON_COMFORT,
                IpcManagerConstants.Kind.RESET_RESTORE_APPS,
                IpcManagerConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT,
                IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                IpcManagerConstants.Kind.SDW_SETTING,
                IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                IpcManagerConstants.Kind.UNITS_SPEED,
                IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                IpcManagerConstants.Kind.STEER_DIRECT_LIGHTS,
                IpcManagerConstants.Kind.STEER_FEEL,
                IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                IpcManagerConstants.Kind.SVC_DELAY,
                IpcManagerConstants.Kind.SVC_GUIDELINES,
                IpcManagerConstants.Kind.UNITS_TEMPERATURE,
                IpcManagerConstants.Kind.THEFT_ALARM_NOTIFICATION,
                IpcManagerConstants.Kind.THIRD_ROW_POWER_LKT,
                IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                IpcManagerConstants.Kind.TIRE_FILL_ALERT,
                IpcManagerConstants.Kind.TORQUE_UNIT,
                IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                IpcManagerConstants.Kind.TRAIL_NAME,
                IpcManagerConstants.Kind.UNITS_PRESSURE,
                IpcManagerConstants.Kind.VIRTUAL_WALL,
                IpcManagerConstants.Kind.WIFI,
                IpcManagerConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB,
                IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                IpcManagerConstants.Kind.FOA_ALERT_TYPE,
                IpcManagerConstants.Kind.PWRLEV,
                IpcManagerConstants.Kind.SPAAK,
                IpcManagerConstants.Kind.ACTIVE_PARK_MODE,
                IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME,
                IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK,
                IpcManagerConstants.Kind.POWER_SIDE_STEP,
                IpcManagerConstants.Kind.STATIC_GRID,
                IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW,
                IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW,
                IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE,
                IpcManagerConstants.Kind.TRAILER_NAME,
                IpcManagerConstants.Kind.TRAILER_NUMBER,
                IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START
        };
        for (int settingId: settingIds) {

            telematicsIpcSettingRequestWl = new TelematicsIpcSettingRequestWl(settingId, IpcManagerConstants.INVALID_VALUE
                    , telematicSettingReq, IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25);
        }


    }
    /**
     * @brief Method to test GetData() method.
     */
    @Test
    public void test_TelematicsIpcSettingRequestWl_4(){
        telematicsIpcSettingRequestWl = new TelematicsIpcSettingRequestWl(IpcManagerConstants.INVALID_VALUE, IpcManagerConstants.INVALID_VALUE
                , telematicSettingReq, IpcServiceManagerConstants.VehicleModel.CHEROKEE);
        Assert.assertNotNull(telematicsIpcSettingRequestWl);
    }

}
