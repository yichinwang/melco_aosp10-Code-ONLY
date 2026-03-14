
/**
 * @file       VsmServiceConstants.java
 * @brief      VsmServiceConstants class contains all the command related to VsmService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Locale;

/**
 * @brief VsmServiceConstants class contains all the command related to VsmService.
 */
public final class VsmServiceConstants {

    /**
     * Constant defining difference between constant and it ack constant.
     */
    public static final int CONSTANT_ACK_DIFFERENCE = 300;

    /**
     * Constant for default value.
     */
    public static final byte DEFAULT_BYTE_VALUE = 0x0;

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_INT_VALUE = 0;

    /**
     * Constant to check default return value.
     */
    public static final int DEFAULT_RETURN_VALUE = 0;

    /**
     * Constant to check default setting value.
     */
    public static final int DEFAULT_SETTING_VALUE = 0;

    /**
     * Constant to check default setting type.
     */
    public static final int DEFAULT_SETTING_TYPE = 0;

    /**
     * Constant to set false to radio button.
     */
    public static final int DEFAULT_SETTING_VALUE_FALSE = 0;

    /**
     * Constant to set true to radio button.
     */
    public static final int DEFAULT_SETTING_VALUE_TRUE = 1;

    /**
     * Constant to set value to initial index.
     */
    public static final int DEFAULT_SETTING_VALUE_INDEX_FIRST = 0;

    /**
     * Constant to set value to second index.
     */
    public static final int DEFAULT_SETTING_VALUE_INDEX_SECOND = 1;

    /**
     * Constant to set value to third index.
     */
    public static final int DEFAULT_SETTING_VALUE_INDEX_THIRD = 2;

    /**
     * Constant to set value to fourth index.
     */
    public static final int DEFAULT_SETTING_VALUE_INDEX_FOURTH = 3;

    /**
     * Constant to set value to initial index for loop.
     */
    public static final int INITIAL_INDEX = 0;

    /**
     * Constant to 12 Hours format.
     */
    public static final int FORMAT_12 = 12;

    /**
     * Constant to 0 Hours format.
     */
    public static final int FORMAT_ZERO = 0;


    /**
     * Constant for default value.
     */
    public static final byte DEFAULT_VALUE = 0;

    /**
     * Constant for initial value.
     */
    public static final int INITIAL_VALUE = 0;

    /**
     * Constant for telematic setting size.
     */
    public static final int SETTING_SIZE = 19;

    /**
     * Constant for telematic setting2 size.
     */
    public static final int SETTING2_SIZE = 6;

    /**
     * Constant for telematic setting2 size.
     */
    public static final int INTERACTION_SIZE = 21;

    /**
     * Constant for External temperature  size.
     */
    public static final int ETEMP_SIZE = 8;

    /**
     * Constant for initial value one.
     */
    public static final int INITIAL_VALUE_ONE = 1;


    /**
     * Constant for default byte value FF.
     */
    public static final byte DEFAULT_BYTE_VALUE_FF = (byte) 0xFF;

    /**
     * Constant for maximum value of average fuel consumption.
     */
    public static final int MAXIMUM_AVERAGE_FUEL_CONSUMPTION_VALUE = 1023;

    /**
     * Constant for maximum value of average speed.
     */
    public static final int MAXIMUM_AVERAGE_SPEED_VALUE = 255;

    /**
     * Constant for maximum value of average fuel consumption.
     */
    public static final int MAXIMUM_PARTIAL_ODOMETER_VALUE = 1048575;

    /**
     * Constant for default byte value F.
     */
    public static final byte DEFAULT_BYTE_VALUE_F = (byte) 0xF;

    /**
     * Constant for default byte value three.
     */
    public static final byte DEFAULT_BYTE_VALUE_THREE = (byte) 0x03;

    /**
     * Constant for default byte value seven.
     */
    public static final byte DEFAULT_BYTE_VALUE_SEVEN = (byte) 0x07;

    /**
     * Constant for maximum value of autonomy distance.
     */
    public static final int MAXIMUM_AUTONOMY_DISTANCE_VALUE = 2047;

    /**
     * Constant for maximum value of fuel consumption.
     */
    public static final int MAXIMUM_FUEL_CONSUMPTION_VALUE = 15;

    /**
     * Constant for no information available state.
     */
    public static final String NO_INFORMATION_AVAILABLE_VALUE = "--";



    /**
     * Constant for Trip A or Trip B Data byte array length.
     */
    public static final int TRIP_DATA_LENGTH = 10;

    /**
     * Constant for Current Trip Data byte array length.
     */
    public static final int CURRENT_TRIP_DATA_LENGTH = 8;

    /**
     * Constant for MSB position of Average Fuel Consumption.
     */
    public static final int AVERAGE_FUEL_CONSUMPTION_MSB = 0;

    /**
     * Constant for LSB position of Average Fuel Consumption.
     */
    public static final int AVERAGE_FUEL_CONSUMPTION_LSB = 1;

    /**
     * Constant for position of Average Speed.
     */
    public static final int AVERAGE_SPEED = 2;

    /**
     * Constant for MSB position of Partial Odometer.
     */
    public static final int PARTIAL_ODOMETER_MSB = 3;

    /**
     * Constant for Byte 2 position of Partial Odometer.
     */
    public static final int PARTIAL_ODOMETER_BYTE_2 = 4;

    /**
     * Constant for LSB position of Partial Odometer.
     */
    public static final int PARTIAL_ODOMETER_LSB = 5;

    /**
     * Constant for MSB position of Travel Time Hour.
     */
    public static final int TRAVEL_TIME_HOUR_MSB = 6;

    /**
     * Constant for LSB position of Travel Time Hour.
     */
    public static final int TRAVEL_TIME_HOUR_LSB = 7;

    /**
     * Constant for position of Travel Time Minute.
     */
    public static final int TRAVEL_TIME_MINUTE = 8;

    /**
     * Constant for position of Travel Time Second.
     */
    public static final int TRAVEL_TIME_SECOND = 9;

    /**
     * Constant for MSB position of Autonomy Distance.
     */
    public static final int AUTONOMY_DISTANCE_MSB = 0;

    /**
     * Constant for LSB position of Autonomy Distance.
     */
    public static final int AUTONOMY_DISTANCE_LSB = 1;

    /**
     * Constant for position of Fuel Consumption 1.
     */
    public static final int FUEL_CONSUMPTION_1 = 2;

    /**
     * Constant for position of Fuel Consumption 2.
     */
    public static final int FUEL_CONSUMPTION_2 = 3;

    /**
     * Constant for position of Fuel Consumption 3.
     */
    public static final int FUEL_CONSUMPTION_3 = 4;

    /**
     * Constant for MSB position of Total Odometer.
     */
    public static final int TOTAL_ODOMETER_MSB = 5;

    /**
     * Constant for Byte 2 position of Total Odometer.
     */
    public static final int TOTAL_ODOMETER_BYTE_2 = 6;

    /**
     * Constant for LSB position of Total Odometer.
     */
    public static final int TOTAL_ODOMETER_LSB = 7;

    /**
     * Constant for LSB position of Total Odometer.
     */
    public static final byte RESET_TRIP_BYTE = 0x1;

    /**
     * Constant for position of Display mode.
     */
    public static final int DISPLAY_MODE_DATA_POSITION = 0;

    /**
     * Constant for position of Display Brightness Headlights Off.
     */
    public static final int DISPLAY_BRIGHTNESS_HEADLIGHT_OFF_POSITION = 1;

    /**
     * Constant for position of Display Brightness Headlights On.
     */
    public static final int DISPLAY_BRIGHTNESS_HEADLIGHT_ON_POSITION = 2;

    /**
     * Constant for the length of Display mode response data array.
     */
    public static final int DISPLAY_MODE_RESPONSE_DATA_LENGTH = 3;

    /**
     * Constant for the length of Manual Display brightness response data array.
     */
    public static final int MANUAL_DISPLAY_BRIGHTNESS_REQUEST_DATA_LENGTH = 2;

    /**
     * Constant for the length of Main Status Request data array.
     */
    public static final int INTERACTION_STATUS_REQUEST_DATA_LENGTH = 3;

    /**
     * Constant for the index of data type inside Main Status Request.
     */
    public static final int INTERACTION_STATUS_DATA_TYPE_INDEX = 0;
    /**
     * Constant for the index of higher byte inside Main Status Request.
     */
    public static final int INTERACTION_STATUS_DATA_HIGH_INDEX = 1;

    /**
     * Constant for the index of lower byte inside Main Status Request.
     */
    public static final int INTERACTION_STATUS_DATA_LOW_INDEX = 2;

    /**
     * Constant for the data type value of AutoOnRadio.
     */
    public static final int MAIN_STATUS_DATA_TYPE_AUTO_ON_RADIO = 0x03;

    /**
     * Constant for the data type value of RadioOffDelay.
     */
    public static final int MAIN_STATUS_DATA_TYPE_RADIO_OFF_DELAY = 0x02;

    /**
     * Constant for the data type value of Radio Off Delay.
     */
    public static final int MAIN_STATUS_DATA_TYPE_KEY_OFF_RADIO_OFF_DELAY = 0x04;

    /**
     * Constant for the zero byte value.
     */
    public static final int BYTE_VALUE_ZERO = 0x00;

    /**
     * Constant for position of Display mode Brightness.
     */
    public static final int DISPLAY_MODE_BRIGHTNESS_SET_POSITION = 0;

    /**
     * Constant for position of Display Brightness Headlights .
     */
    public static final int DISPLAY_BRIGHTNESS_HEADLIGHT_SET_POSITION = 1;

    /**
     * Constant for position of Display Mode headlight on.
     */
    public static final byte DISPLAY_MODE_HEADLIGHT_ON = 0x01;

    /**
     * Constant for position of Display Mode headlight off.
     */
    public static final byte DISPLAY_MODE_HEADLIGHT_OFF = 0x00;

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_BUNDLE_INT_VALUE = 0;


    /**
     * Constant for popup display popup status dispose.
     */
    public static final int DISPLAY_STATUS_DISPOSE = 2;

    /**
     * Id for AutoHighBeamEnable.
     */
    @IntDef({
            AutoHighBeamEnableId.NOT_ENABLE,
            AutoHighBeamEnableId.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoHighBeamEnableId {
        int NOT_ENABLE = 0;
        int ENABLE = 1;
    }

    /**
     * Id for AmbientLightingLevel.
     */
    @IntDef({
            AmbientLightingLevelId.LEVEL_1,
            AmbientLightingLevelId.LEVEL_2,
            AmbientLightingLevelId.LEVEL_3,
            AmbientLightingLevelId.LEVEL_4,
            AmbientLightingLevelId.LEVEL_5,
            AmbientLightingLevelId.LEVEL_6,
            AmbientLightingLevelId.LEVEL_7,
            AmbientLightingLevelId.LEVEL_8,
            AmbientLightingLevelId.LEVEL_9,
            AmbientLightingLevelId.LEVEL_10,
            AmbientLightingLevelId.LEVEL_11,
            AmbientLightingLevelId.LEVEL_12,
            AmbientLightingLevelId.LEVEL_13,
            AmbientLightingLevelId.LEVEL_14,
            AmbientLightingLevelId.LEVEL_15,
            AmbientLightingLevelId.LEVEL_16
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AmbientLightingLevelId {
        int LEVEL_1 = 0;
        int LEVEL_2 = 1;
        int LEVEL_3 = 2;
        int LEVEL_4 = 3;
        int LEVEL_5 = 4;
        int LEVEL_6 = 5;
        int LEVEL_7 = 6;
        int LEVEL_8 = 7;
        int LEVEL_9 = 8;
        int LEVEL_10 = 9;
        int LEVEL_11 = 10;
        int LEVEL_12 = 11;
        int LEVEL_13 = 12;
        int LEVEL_14 = 13;
        int LEVEL_15 = 14;
        int LEVEL_16 = 15;
    }


    /**
     * Id for BsdEnable.
     */
    @IntDef({
            BsdEnableId.NOT_ENABLE,
            BsdEnableId.ENABLE_LED,
            BsdEnableId.ENABLE_LED_CHIME
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface BsdEnableId {
        int NOT_ENABLE = 0;
        int ENABLE_LED = 1;
        int ENABLE_LED_CHIME = 2;
    }

    /**
     * Id for ConsumptionUnit.
     */
    @IntDef({
            ConsumptionUnitId.KM_PER_LITRE,
            ConsumptionUnitId.LITRES_PER_100KM,
            ConsumptionUnitId.MILES_PER_GALLON_UK,
            ConsumptionUnitId.MILES_PER_GALLON_US
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ConsumptionUnitId {
        int KM_PER_LITRE = 0;
        int LITRES_PER_100KM = 1;
        int MILES_PER_GALLON_UK = 2;
        int MILES_PER_GALLON_US = 3;
    }

    /**
     * Id for CorneringEnable.
     */
    @IntDef({
            CorneringEnableId.TRUE,
            CorneringEnableId.FALSE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface CorneringEnableId {
        int TRUE = 0;
        int FALSE = 1;
    }

    /**
     * Id for DistanceUnit.
     */
    @IntDef({
            DistanceUnitId.KM,
            DistanceUnitId.MILES
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DistanceUnitId {
        int KM = 0;
        int MILES = 1;
    }

    /**
     * Id for DrlEnable.
     */
    @IntDef({
            DrlEnableId.TRUE,
            DrlEnableId.FALSE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DrlEnableId {
        int TRUE = 0;
        int FALSE = 1;
    }

    /**
     * Id for DrlEnable.
     */
    @IntDef({
            FuelSaver.ENABLE,
            FuelSaver.DISABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface FuelSaver {
        int ENABLE = 1;
        int DISABLE = 0;
    }
    /**
     * Id for ExternalLightSensorLevel.
     */
    @IntDef({
            ExternalLightSensorLevelId.LEVEL_3,
            ExternalLightSensorLevelId.LEVEL_2,
            ExternalLightSensorLevelId.LEVEL_1,
            ExternalLightSensorLevelId.LEVEL_0
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ExternalLightSensorLevelId {
        int LEVEL_3 = 0;
        int LEVEL_2 = 1;
        int LEVEL_1 = 2;
        int LEVEL_0 = 3;
    }

    /**
     * Id for GreetingLightsEnable.
     */
    @IntDef({
            GreetingLightsEnableId.TRUE,
            GreetingLightsEnableId.FALSE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface GreetingLightsEnableId {
        int TRUE = 0;
        int FALSE = 1;
    }

    /**
     * Id for PassiveEntry.
     */
    @IntDef({
            PassiveEntryId.ON,
            PassiveEntryId.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PassiveEntryId {
        int ON = 0;
        int OFF = 1;
    }

    /**
     * Id for RainSensorLevel.
     */
    @IntDef({
            RainSensorLevelId.NOT_ENABLE,
            RainSensorLevelId.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RainSensorLevelId {
        int NOT_ENABLE = 0;
        int ENABLE = 1;
    }

    /**
     * Id for RemoteDoorUnlock.
     */
    @IntDef({
            RemoteDoorUnlockId.DRIVER,
            RemoteDoorUnlockId.ALL
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RemoteDoorUnlockId {
        int DRIVER = 0;
        int ALL = 1;
    }

    /**
     * Id for ResetTripA.
     */
    @IntDef({
            ResetTripAId.NOT_ACTIVE,
            ResetTripAId.ACTIVE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ResetTripAId {
        int NOT_ACTIVE = 0;
        int ACTIVE = 1;
    }

    /**
     * Id for ResetTripB.
     */
    @IntDef({
            ResetTripBId.NOT_ACTIVE,
            ResetTripBId.ACTIVE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ResetTripBId {
        int NOT_ACTIVE = 0;
        int ACTIVE = 1;
    }

    /**
     * Id for Sdw.
     */
    @IntDef({
            SdwId.OFF,
            SdwId.SOUND,
            SdwId.SOUND_DSPLAY
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SdwId {
        int OFF = 0;
        int SOUND = 1;
        int SOUND_DSPLAY = 2;
    }

    /*
     * Id for Ready To Drive Popup.
     */
    @IntDef({
            ReadyToDrivePopUp.OFF,
            ReadyToDrivePopUp.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ReadyToDrivePopUp {
        int OFF = 0;
        int ON = 1;
    }

    /*
     * Id for Active Park Mode Chime.
     */
    @IntDef({
            ActiveParkModeChimeId.OFF,
            ActiveParkModeChimeId.ON
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ActiveParkModeChimeId {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for SdwChimeVolume.
     */
    @IntDef({
            SdwChimeVolumeId.LOW,
            SdwChimeVolumeId.MEDIUM,
            SdwChimeVolumeId.HIGH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SdwChimeVolumeId {
        int LOW = 0;
        int MEDIUM = 1;
        int HIGH = 2;
    }

    /**
     * Id for SoundHornLock.
     */
    @IntDef({
            SoundHornLockId.OFF,
            SoundHornLockId.FIRST_PRESS,
            SoundHornLockId.SECOND_PRESS
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SoundHornLockId {
        int OFF = 0;
        int FIRST_PRESS = 1;
        int SECOND_PRESS = 2;
    }

    /**
     * Id for SoundHornRemoteStart.
     */
    @IntDef({
            SoundHornRemoteStartId.ON,
            SoundHornRemoteStartId.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SoundHornRemoteStartId {
        int ON = 0;
        int OFF = 1;
    }

    /**
     * Id for SpeedLockDoorEnable.
     */
    @IntDef({
            SpeedLockDoorEnableId.NOT_ENABLE,
            SpeedLockDoorEnableId.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedLockDoorEnableId {
        int NOT_ENABLE = 0;
        int ENABLE = 1;
    }

    /**
     * Id for TemperatureUnit.
     */
    @IntDef({
            TemperatureUnitId.CELSIUS,
            TemperatureUnitId.FAHRENHEIT
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TemperatureUnitId {
        int CELSIUS = 0;
        int FAHRENHEIT = 1;
    }

    /**
     * Id for AutoUnlockDoorExit.
     */
    @IntDef({
            AutoUnlockDoorExitId.NOT_ENABLE,
            AutoUnlockDoorExitId.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoUnlockDoorExitId {
        int NOT_ENABLE = 0;
        int ENABLE = 1;
    }

    /**
     * Id for FlashLightWLock.
     */
    @IntDef({
            FlashLightWLockId.OFF,
            FlashLightWLockId.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface FlashLightWLockId {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for HeadlightsOffDelay.
     */
    @IntDef({
            HeadlightsOffDelayId.ZERO_SEC,
            HeadlightsOffDelayId.THIRTY_SEC,
            HeadlightsOffDelayId.SIXTY_SEC,
            HeadlightsOffDelayId.NINTY_SEC
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HeadlightsOffDelayId {
        int ZERO_SEC = 0;
        int THIRTY_SEC = 30;
        int SIXTY_SEC = 60;
        int NINTY_SEC = 90;
    }

    /**
     * Id for LdwIntensity.
     */
    @IntDef({
            LdwIntensityId.LOW,
            LdwIntensityId.MEDIUM,
            LdwIntensityId.HIGH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LdwIntensityId {
        int LOW = 0;
        int MEDIUM = 1;
        int HIGH = 2;
    }

    /**
     * Id for LdwSensibility.
     */
    @IntDef({
            LdwSensibilityId.EARLY,
            LdwSensibilityId.MEDIUM,
            LdwSensibilityId.LATE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LdwSensibilityId {
        int EARLY = 0;
        int MEDIUM = 1;
        int LATE = 2;
    }

    /**
     * Id for TyrePressureUnit.
     */
    @IntDef({
            TyrePressureUnitId.KPA,
            TyrePressureUnitId.PSI,
            TyrePressureUnitId.BAR
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TyrePressureUnitId {
        int KPA = 0;
        int PSI = 1;
        int BAR = 2;
    }

    /**
     * Id for DisplayAutoShowOFF.
     */
    @IntDef({
            DisplayAutoShowOff.OFF,
            DisplayAutoShowOff.FORWARD_FACING_CAM,
            DisplayAutoShowOff.NONE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DisplayAutoShowOff {
        int OFF = 0;
        int FORWARD_FACING_CAM = 1;
        int NONE = 2;
    }

    /**
     * Id for Geolocation.
     */
    @IntDef({
            GeoLocation.ACTIVE,
            GeoLocation.NOT_ACTIVE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface GeoLocation {
        int ACTIVE = 0;
        int NOT_ACTIVE = 1;

    }

    /**
     * Id for Geolocation Fail status.
     */
    @IntDef({
            GeoLocationFailStatus.FAIL,
            GeoLocationFailStatus.NOT_FAIL
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface GeoLocationFailStatus {
        int NOT_FAIL = 0;
        int FAIL = 1;

    }

    /*
     * Id for Hour Mode.
     */
    @IntDef({
            HourModeId.HOUR_24,
            HourModeId.HOUR_12
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HourModeId {
        int HOUR_24 = 1;
        int HOUR_12 = 0;
    }

    /**
     * Id for ParkView Camera Delay.
     */
    @IntDef({
            ParkViewCameraDelay.OFF,
            ParkViewCameraDelay.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ParkViewCameraDelay {
        int OFF = 0;
        int ON = 1;

    }

    /**
     * Id for ParkView Camera GuideLine.
     */
    @IntDef({
            ParkViewCameraGuideLine.OFF,
            ParkViewCameraGuideLine.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ParkViewCameraGuideLine {
        int OFF = 0;
        int ON = 1;

    }

    /**
     * Id for Fwd Facing Camera GuideLine.
     */
    @IntDef({
            FwdFacingCameraGuideLine.OFF,
            FwdFacingCameraGuideLine.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface FwdFacingCameraGuideLine {
        int OFF = 0;
        int ON = 1;

    }

    /**
     * Id for Pam Alert Front Volume.
     */
    @IntDef({
            PamAlertVolumeFrontId.LOW,
            PamAlertVolumeFrontId.MED,
            PamAlertVolumeFrontId.HIGH
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PamAlertVolumeFrontId {
        int LOW = 0;
        int MED = 1;
        int HIGH = 2;
    }
    /**
     * Id for Pam Alert Rear Volume.
     */
    @IntDef({
            PamAlertVolumeRearId.LOW,
            PamAlertVolumeRearId.MED,
            PamAlertVolumeRearId.HIGH
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PamAlertVolumeRearId {
        int LOW = 0;
        int MED = 1;
        int HIGH = 2;
    }

    /**
     * Id for SvcDelay.
     */
    @IntDef({
            SvcDelay.OFF,
            SvcDelay.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SvcDelay {
        int OFF = 0;
        int ON = 1;

    }

    /**
     * Id for SvcGuideline.
     */
    @IntDef({
            SvcGuideline.OFF,
            SvcGuideline.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SvcGuideline {
        int OFF = 0;
        int ON = 1;

    }

    /**
     * Id for VirtualWall.
     */
    @IntDef({
            VirtualWall.OFF,
            VirtualWall.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface VirtualWall {
        int OFF = 0;
        int ON = 1;

    }

    /**
     * Id for PVC Swipe door.
     */
    @IntDef({
            Pvcswipedoor.OFF,
            Pvcswipedoor.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Pvcswipedoor {
        int OFF = 0;
        int ON = 1;

    }

    /**
     * Id for Active ParkSense Mode.
     */
    @IntDef({
            ActiveParkSenseMode.FULL_AUTO,
            ActiveParkSenseMode.STEERING_ONLY
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ActiveParkSenseMode {
        int FULL_AUTO = 0;
        int STEERING_ONLY = 1;

    }


    /**
     * Id for Language.
     */
    @IntDef({
            LanguageId.ITALIAN,
            LanguageId.DEUTSCH,
            LanguageId.ENGLISH,
            LanguageId.ESPANOL,
            LanguageId.FRANCAIS,
            LanguageId.PORTUGUES,
            LanguageId.POLISH,
            LanguageId.DUTCH,
            LanguageId.BRAZILIAN,
            LanguageId.TURKISH,
            LanguageId.MEXICAN,
            LanguageId.ENGLISH_US,
            LanguageId.CANADIAN,
            LanguageId.RUSSIAN,
            LanguageId.CHINESE,
            LanguageId.JAPANESE,
            LanguageId.KOREAN,
            LanguageId.ARABIC,
            LanguageId.CZECH,
            LanguageId.SLOVAK,
            LanguageId.HUNGARIAN

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LanguageId {
        int ITALIAN = 0;
        int DEUTSCH = 1;
        int ENGLISH = 2;
        int ESPANOL = 3;
        int FRANCAIS = 4;
        int PORTUGUES = 5;
        int POLISH = 6;
        int DUTCH = 7;
        int BRAZILIAN = 8;
        int TURKISH = 9;
        int MEXICAN = 10;
        int ENGLISH_US = 11;
        int CANADIAN = 12;
        int RUSSIAN = 13;
        int CHINESE = 14;
        int JAPANESE = 15;
        int KOREAN = 16;
        int ARABIC = 17;
        int CZECH = 18;
        int SLOVAK = 19;
        int HUNGARIAN = 20;
    }

    /**
     * Constant defined for language locale.
     */
    public enum LanguageLocale {
        ITALIAN("it", "IT"),
        DEUTSCH("de", "DE"),
        ENGLISH("en", "GB"),
        ESPANOL("es", "ES"),
        FRANCAIS("fr", "FR"),
        PORTUGUES("pt", "PT"),
        POLISH("pl", "PL"),
        DUTCH("nl", "NL"),
        BRAZILIAN("pt", "BR"),
        TURKISH("tr", "TR"),
        MEXICAN("es", "MX"),
        ENGLISH_US("en", "US"),
        CANADIAN("en", "CA"),
        RUSSIAN("ru", "RU"),
        CHINESE("zh", "CN"),
        JAPANESE("ja", "JP"),
        KOREAN("ko", "KR"),
        ARABIC("ar", "SA"),
        CZECH("cs", "CZ"),
        SLOVAK("sk", "SK"),
        HUNGARIAN("hu", "HU"),
        SPANISH("es", "MX"),
        FRENCH("fr", "CA");
        private String mLanguageCode;
        private String mCountryCode;
        LanguageLocale(String languageCode, String countryCode) {
            this.mLanguageCode = languageCode;
            this.mCountryCode = countryCode;
        }

        public Locale getLocale() {
            return new Locale(mLanguageCode, mCountryCode);
        }
    }
}
