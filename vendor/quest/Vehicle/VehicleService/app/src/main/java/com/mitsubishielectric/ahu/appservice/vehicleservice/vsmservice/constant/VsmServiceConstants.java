/**
 * @file VsmServiceConstants.java
 * @brief VsmServiceConstants class contains all the command related to VsmService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Locale;

/**
 * @brief VsmServiceConstants class contains all the command related to VsmService.
 */
public final class VsmServiceConstants {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "VSM_SERVICE";

    /**
     * Constant for default value.
     */
    public static final byte DEFAULT_BYTE_VALUE = 0x0;

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_INT_VALUE = 0;

    /**
     * Constant for default Radio Off delay H
     */
    public static final byte DEFAULT_RADIO_OFF_DELAY_VALUE_H = 4;

    /**
     * Constant for default Radio Off delay H
     */
    public static final byte DEFAULT_RADIO_OFF_DELAY_VALUE_L = -80;

    /**
     * Constant to check default setting value.
     */
    public static final int DEFAULT_SETTING_VALUE = 0;

    /**
     * Constant to check default setting type.
     */
    public static final int DEFAULT_SETTING_TYPE = 0;

    /**
     * Constant to set true to radio button.
     */
    public static final int DEFAULT_SETTING_VALUE_TRUE = 1;

    /**
     * Constant to set value to third index.
     */
    public static final int DEFAULT_SETTING_VALUE_INDEX_THIRD = 2;

    /**
     * Constant to set value to fourth index.
     */
    public static final int DEFAULT_SETTING_VALUE_INDEX_FIFTH = 4;

    /**
     * Constant ti hold the value of Blank String.
     */
    public static final String BLANK_STRING = "";

    /**
     * Constant to hold the value of Empty Space.
     */
    public static final String EMPTY_SPACE = " ";

    /**
     * Constant ti hold the value of time out of Ign Popup.
     */
    public static final int IGN_OFF_POPUP_TIMEOUT = 0;

    /**
     * Constant ti hold the value of time out of Ign Popup.
     */
    public static final int IGN_OFF_POPUP_PRIORITY = 10;

    /**
     * Constant for default value.
     */
    public static final byte DEFAULT_VALUE = 0;

    /**
     * Constant for initial value.
     */
    public static final int INITIAL_VALUE = 0;

    /**
     * Constant for initial value one.
     */
    public static final int INITIAL_VALUE_ONE = 1;

    /**
     * Constant for default value two.
     */
    public static final int INITIAL_VALUE_TWO = 2;

    /**
     * Constant for telematic setting size.
     */
    public static final int SETTING_SIZE = 32;

    /**
     * Constant for telematic setting2 size.
     */
    public static final int SETTING2_SIZE = 24;

    /**
     * Constant for telematic setting3 size.
     */
    public static final int SETTING3_SIZE = 11;

    /**
     * Constant for telematic setting4 size.
     */
    public static final int SETTING4_SIZE = 6;

    /**
     * Constant for External temperature  size.
     */
    public static final int ETEMP_SIZE = 8;

    /**
     * Constant for default byte value FF.
     */
    public static final byte DEFAULT_BYTE_VALUE_FF = (byte) 0xFF;

    /**
     * Constant for converting Mph to Kph.
     */
    public static final double SPEED_FACTOR_MPH_TO_KPH = 1.609344;

    /**
     * Constant for LSB position of Total Odometer.
     */
    public static final byte RESET_TRIP_BYTE = 0x1;

    /**
     * Constant for the length of Manual Display brightness response data array.
     */
    public static final int MANUAL_DISPLAY_BRIGHTNESS_REQUEST_DATA_LENGTH = 2;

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
     * Constant for the length of Main Status Change Notification data array.
     */
    public static final int MAIN_STATUS_CHANGE_NOTIFICATION_DATA_LENGTH = 3;


    /**
     * Constant to hold the value of ack timeout
     */
    public static final int ACK_TIMEOUT = 3000;

    /**
     * Constant to hold the value of EPB ack timeout
     */
    public static final int EPB_ACK_TIMEOUT = 35000;


    /**
     * Constant for vehicle car moving speed in Kph.
     */
    public static final int VEHICLE_CAR_MOVING = 4;

    /**
     * Constant for recycler view index zero.
     */
    public static final int ZERO_INDEX = 0;

    /**
     * Constant for invalid value.
     */
    public static final int INVALID_VALUE = -1000;

    /**
     * Constant to hold the value of ack timeout
     */
    public static final int DELETE_TIMER = 1000;

    /**
     * Constant for recycler view index first.
     */
    public static final int FIRST_INDEX = 1;

    /**
     * Constant for recycler view index second.
     */
    public static final int SECOND_INDEX = 2;

    /**
     * Constant for recycler view index three.
     */
    public static final int THIRD_INDEX = 3;

    /**
     * Index
     */
    public static final int FOUR_INDEX = 4;

    /**
     * Index
     */
    public static final int FIVE_INDEX = 5;

    /**
     * Index
     */
    public static final int SIX_INDEX = 6;

    /**
     * Index
     */
    public static final int SEVEN_INDEX = 7;

    /**
     * Index
     */
    public static final int EIGHT_INDEX = 8;

    /**
     * Index
     */
    public static final int NINE_INDEX = 9;

    /**
     * Index
     */
    public static final int TEN_INDEX = 10;

    /**
     * Index
     */
    public static final int ELEVEN_INDEX = 11;

    /**
     * Index
     */
    public static final int TWELVEINDEX = 12;

    /**
     * Index
     */
    public static final int THIRTEEN_INDEX = 13;

    /**
     * Index
     */
    public static final int FOURTEEN_INDEX = 14;

    /**
     * Index
     */
    public static final int FIFTEEN_INDEX = 15;

    /**
     * Constant for holding trailer index
     */
    public static final int INVALID_INDEX = -1;

    /**
     * Constant to hold the value of ack timeout for Telematic Req2
     */
    public static final int ACK_TIMEOUT_TELEMATIC_2 = 12000;

    /**
     * Constant to hold the value of ack timeout for Telematic Req
     */
    public static final int ACK_TIMEOUT_TELEMATIC_FD_1 = 1500;

    /**
     * Constant to hold the value of ack timeout for Telematic Req3 & Req4
     */
    public static final int ACK_TIMEOUT_TELEMATIC_3 = 3500;


    /*
     * Id for Settings3 data position.
     */
    @IntDef({
        Settings2DataPosition.AUTO_UNLOCK_DOOR_EXIT_POSITION,
        Settings2DataPosition.FLASH_LIGHT_W_LOCK_POSITION,
        Settings2DataPosition.HEADLIGHTS_OFF_DELAY_POSITION,
        Settings2DataPosition.LDW_INTENSITY_POSITION,
        Settings2DataPosition.LDW_SENSIBILITY_POSITION,
        Settings2DataPosition.TYRE_PRESSURE_UNIT_POSITION,
        Settings2DataPosition.EPB_MODE_FEEDBACK_STATUS,
        Settings2DataPosition.FSFC_PLUS_SETTING_POSITION,
        Settings2DataPosition.FSFC_PLUS_ACTIVATION_POSITION,
        Settings2DataPosition.AUTO_ON_COMFORT_POSITION,
        Settings2DataPosition.TRAFFIC_SIGN_ASSIST_POSITION,
        Settings2DataPosition.EPB_MODE_STATUS,
        Settings2DataPosition.IPC_SETTING2_RECEPTION_SIGNAL_POSITION,
        Settings2DataPosition.EV_CONSUMPTION_UNIT,
        Settings2DataPosition.E_SAVE,
        Settings2DataPosition.PERSONAL_PROFILE_ACK,
        Settings2DataPosition.POWER_LEVEL_POSITION,
        Settings2DataPosition.RKE_MEMORY_LINK_ENABLE,
        Settings2DataPosition.TRAILER_LENGTH_BLIND_SPOT_ALERT,
        Settings2DataPosition.RAIN_SENSOR_SENSIBILITY,
        Settings2DataPosition.PASSIVE_ENTRY_SELECTION_POSITION
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Settings2DataPosition {
        int AUTO_UNLOCK_DOOR_EXIT_POSITION = 0;
        int FLASH_LIGHT_W_LOCK_POSITION = 1;
        int HEADLIGHTS_OFF_DELAY_POSITION = 2;
        int LDW_INTENSITY_POSITION = 3;
        int LDW_SENSIBILITY_POSITION = 4;
        int TYRE_PRESSURE_UNIT_POSITION = 5;
        int EPB_MODE_FEEDBACK_STATUS = 6;
        int FSFC_PLUS_SETTING_POSITION = 7;
        int FSFC_PLUS_ACTIVATION_POSITION = 8;
        int AUTO_ON_COMFORT_POSITION = 9;
        int TRAFFIC_SIGN_ASSIST_POSITION = 10;
        int EPB_MODE_STATUS = 11;
        int IPC_SETTING2_RECEPTION_SIGNAL_POSITION = 12;
        int EV_CONSUMPTION_UNIT = 13;
        int PERSONAL_PROFILE_ACK = 14;
        int POWER_LEVEL_POSITION = 15;
        int BACKUP_CAM_DELAY = 16;
        int E_SAVE = 17;
        int PED_EM_BRK_WARN_ACT = 18;
        int RKE_MEMORY_LINK_ENABLE = 19;
        int DOORS_HANDS_FREE_POWER_LIFT_GATE = 20;
        int TRAILER_LENGTH_BLIND_SPOT_ALERT = 21;
        int RAIN_SENSOR_SENSIBILITY = 22;
        int PASSIVE_ENTRY_SELECTION_POSITION = 23;
    }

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
     * Id for Unitset constants.
     */
    @IntDef({
        UnitSet.US,
        UnitSet.METRIC,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface UnitSet {
        int US = 1;
        int METRIC = 0;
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
     * Id for Pam Alert Front Volume.
     */
    @IntDef({
        PamAlertVolumeFrontId.LOW,
        PamAlertVolumeFrontId.MED,
        PamAlertVolumeFrontId.HIGH
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PamAlertVolumeFrontId {
        int LOW = 2;
        int MED = 1;
        int HIGH = 0;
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
        int LOW = 2;
        int MED = 1;
        int HIGH = 0;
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
     * Id for AudioAutoOnRadio.
     */
    @IntDef({
        AudioAutoOnRadioId.RECALL,
        AudioAutoOnRadioId.NOT_ACTIVE,
        AudioAutoOnRadioId.ACTIVE,

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioAutoOnRadioId {
        int RECALL = 0;
        int NOT_ACTIVE = 1;
        int ACTIVE = 2;
    }

    /**
     * Id for RadioOffWithDoor.
     */
    @IntDef({
        RadioOffWithDoorId.OFF,
        RadioOffWithDoorId.ON,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RadioOffWithDoorId {
        int OFF = 0;
        int ON = 1;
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
        ARABIC("ar", "EG"),
        CZECH("cs", "CZ"),
        SLOVAK("sk", "SK"),
        HUNGARIAN("hu", "HU");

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

    /**
     * Constant for the value of TouchScreen Beep.
     */
    @IntDef({
        TouchScreenBeep.OFF,
        TouchScreenBeep.ON,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TouchScreenBeep {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Constants for Operation mode status
     */
    @IntDef({
        OperationModeStatus.INVALID,
        OperationModeStatus.INITIALIZATION,
        OperationModeStatus.IGNITION_OFF_WITHOUT_KEY,
        OperationModeStatus.IGNITION_OFF,
        OperationModeStatus.IGNITION_ACC,
        OperationModeStatus.IGNITION_ON,
        OperationModeStatus.IGNITION_PRE_START,
        OperationModeStatus.IGNITION_START,
        OperationModeStatus.IGNITION_CRANKING,
        OperationModeStatus.IGNITION_ON_ENG_ON,
        OperationModeStatus.IGNITION_PRE_ACC,
        OperationModeStatus.IGNITION_PRE_OFF,
        OperationModeStatus.AUTOMATIC_CRANKING,
        OperationModeStatus.AUTOMATIC_STOP,
        OperationModeStatus.KEY_AUTHENTICATED,
        OperationModeStatus.NOT_USED,
        OperationModeStatus.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface OperationModeStatus {
        int INVALID = -1;
        int INITIALIZATION = 0;
        int IGNITION_OFF_WITHOUT_KEY = 1;
        int IGNITION_OFF = 2;
        int IGNITION_ACC = 3;
        int IGNITION_ON = 4;
        int IGNITION_PRE_START = 5;
        int IGNITION_START = 6;
        int IGNITION_CRANKING = 7;
        int IGNITION_ON_ENG_ON = 8;
        int IGNITION_PRE_ACC = 9;
        int IGNITION_PRE_OFF = 10;
        int AUTOMATIC_CRANKING = 11;
        int AUTOMATIC_STOP = 12;
        int KEY_AUTHENTICATED = 13;
        int NOT_USED = 14;
        int SNA = 15;
    }

    /**
     * Constants for Vsm CpuCom Kind
     */
    @IntDef({
        VsmCpuComKindConstants.WORKING_CONDITION,
        VsmCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
        VsmCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS,
        VsmCpuComKindConstants.IPC_VEHICLE_SETTING3_STATUS,
        VsmCpuComKindConstants.TELEMATIC_SETUP_RESPONSE,
        VsmCpuComKindConstants.INTERACTION_STATUS,
        VsmCpuComKindConstants.EPB_WORKING_CONDITION,
        VsmCpuComKindConstants.IPC_VEHICLE_SETTING4_STATUS,
        VsmCpuComKindConstants.VEHICLE_SPEED_INFO_STATUS,
        VsmCpuComKindConstants.EPB_MAINTENANCE_MODE,
        VsmCpuComKindConstants.POWER_LEVEL_WORKING_CONDITION,
        VsmCpuComKindConstants.TRAILER_LENGTH_CONNECTION_STATUS,
        VsmCpuComKindConstants.ADAS_FD_HMI_STATUS,
        VsmCpuComKindConstants.BSM_A1_STATUS,
        VsmCpuComKindConstants.CBC_CFG1_STATUS,
        VsmCpuComKindConstants.CBC_I1_STATUS,
        VsmCpuComKindConstants.CSWM_A1_STATUS,
        VsmCpuComKindConstants.DCM_D_MSG_STATUS,
        VsmCpuComKindConstants.TGW_A1_STATUS,
        VsmCpuComKindConstants.MSM_A1_STATUS,
        VsmCpuComKindConstants.PSSM_A1_STATUS,
        VsmCpuComKindConstants.RFHUB_A2_STATUS,
        VsmCpuComKindConstants.TPM_A6_STATUS,
        VsmCpuComKindConstants.GW_LIN_C_I2_STATUS,
        VsmCpuComKindConstants.GW_LIN_C_I3_STATUS,
        VsmCpuComKindConstants.GW_LIN_C_I5_STATUS,
        VsmCpuComKindConstants.GW_C_I_10_STATUS,
        VsmCpuComKindConstants.GW_C1_STATUS,
        VsmCpuComKindConstants.AMB_TEMP_DISP_STATUS,
        VsmCpuComKindConstants.GW_C_I2_STATUS,
        VsmCpuComKindConstants.GW_C_I3_STATUS,
        VsmCpuComKindConstants.GW_C_I7_STATUS,
        VsmCpuComKindConstants.GW_C_I9_STATUS,
        VsmCpuComKindConstants.PLG_A1_STATUS,
        VsmCpuComKindConstants.GW_LIN_C_I4_STATUS,
        VsmCpuComKindConstants.CBC_I4,
        VsmCpuComKindConstants.FSM_A1,
        VsmCpuComKindConstants.CBC_VEHICLE_STATUS,
        VsmCpuComKindConstants.CBC_VTA,
        VsmCpuComKindConstants.CBC_I6_STATUS,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VsmCpuComKindConstants {
        //Should be unique with TripCpuComKindConstants, VsmCpuComKindConstants,
        // HvacCpuComKindConstants ,EtCpuComKindConstants and ComfortSeatServiceConstants
        int WORKING_CONDITION = 0;
        int IPC_VEHICLE_SETTING_STATUS = 1;
        int IPC_VEHICLE_SETTING2_STATUS = 2;
        int IPC_VEHICLE_SETTING3_STATUS = 3;
        int TELEMATIC_SETUP_RESPONSE = 4;
        int INTERACTION_STATUS = 5;

        int EPB_WORKING_CONDITION = 31;
        int IPC_VEHICLE_SETTING4_STATUS = 32;
        int VEHICLE_SPEED_INFO_STATUS = 33;
        int EPB_MAINTENANCE_MODE = 34;
        int POWER_LEVEL_WORKING_CONDITION = 35;
        int TRAILER_WORKING_CONDITION = 36;


        int TRAILER_LENGTH_CONNECTION_STATUS = 40;

        int ADAS_FD_HMI_STATUS = 41;

        int BSM_A1_STATUS = 42;
        int CBC_CFG1_STATUS = 43;
        int CBC_I1_STATUS = 44;
        int CSWM_A1_STATUS = 45;
        int DCM_D_MSG_STATUS = 46;
        int TGW_A1_STATUS = 47;

        int MSM_A1_STATUS = 48;
        int PSSM_A1_STATUS = 49;
        int RFHUB_A2_STATUS = 50;
        int TPM_A6_STATUS = 51;
        int GW_LIN_C_I2_STATUS = 52;
        int GW_LIN_C_I3_STATUS = 53;
        int GW_LIN_C_I5_STATUS = 54;
        int GW_C_I_10_STATUS = 55;
        int GW_C1_STATUS = 56;
        int AMB_TEMP_DISP_STATUS = 57;
        int GW_C_I2_STATUS = 58;
        int GW_C_I3_STATUS = 59;
        int GW_C_I7_STATUS = 60;
        int PLG_A1_STATUS = 61;
        int GW_C_I9_STATUS = 62;
        int CBC_I4 = 63;
        int GW_LIN_C_I4_STATUS = 64;
        int FSM_A1 = 65;
        int CBC_VEHICLE_STATUS = 66;
        int CBC_VTA = 67;
        int CBC_I6_STATUS = 68;
        //Kind constant value used from 80 in ComfortSeatServicConstants

        //Kind constant value used from 95 in HvacServicConstants

    }

    /**
     * Id for Settings3 data position.
     */
    @IntDef({
        GwcI3DataPosition.SUSP_DISP_MESSAGE,
        GwcI3DataPosition.TRAILER_BRAKE_TYPE,
        GwcI3DataPosition.TRAILER_SELECTED,
        GwcI3DataPosition.TRAILER_STYLE,
        GwcI3DataPosition.TRANSPORT_MODE,
        GwcI3DataPosition.WHEEL_ALIGNMENT_MODE,
        GwcI3DataPosition.LANGUAGE_SELECTION,
        GwcI3DataPosition.PRNDL_DISP
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface GwcI3DataPosition {
        int SUSP_DISP_MESSAGE = 0;
        int TRAILER_BRAKE_TYPE = 1;
        int TRAILER_SELECTED = 2;
        int TRAILER_STYLE = 3;
        int TRANSPORT_MODE = 4;
        int WHEEL_ALIGNMENT_MODE = 5;
        int LANGUAGE_SELECTION = 6;
        int CONGIG_STS = 7;
        int PRNDL_DISP = 8;
    }

    /**
     * Id for GwcI9 data position.
     */
    @IntDef({
        GwcI9DataPosition.TORQUE_INTENSITY
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface GwcI9DataPosition {
        int TORQUE_INTENSITY = 0;

    }

    /**
     * Id for Settings data position.
     */
    @IntDef({
        PlgA1DataPosition.HANDS_FREE_PLG_ENB,
        PlgA1DataPosition.CSO_PLG_CHIME_ENB_DSB_STATE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PlgA1DataPosition {
        int HANDS_FREE_PLG_ENB = 0;
        int CSO_PLG_CHIME_ENB_DSB_STATE = 1;
    }


    /**
     * Id for Setting CBC_VTA data position.
     */
    @IntDef({
        CbcVtaPosition.FOA_ON_OFF_STS,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CbcVtaPosition {
        int FOA_ON_OFF_STS = 0;
    }

    /**
     * Id for Settings3 data position.
     */
    @IntDef({
        TpmA6DataPosition.NUMBER_OF_AXLES,
        TpmA6DataPosition.NUMBER_OF_TIRES,
        TpmA6DataPosition.TPM_SENSOR_PROGRAMMED,
        TpmA6DataPosition.TRAILER_NUMBER,
        TpmA6DataPosition.TPM_PROGRAM_NOT_COMPLETED,
        TpmA6DataPosition.TPM_PROGRAM_COMPLETED,
        TpmA6DataPosition.TRAILER_CONFIGURED,
        TpmA6DataPosition.TRAILER_NOT_CONFIGURED,
        TpmA6DataPosition.TRAILER_TYRE_SET_PRESS_BSM,
        TpmA6DataPosition.TRAILER_TYRE_SET_PRESS_LSM

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TpmA6DataPosition {
        int NUMBER_OF_AXLES = 0;
        int NUMBER_OF_TIRES = 1;
        int TPM_SENSOR_PROGRAMMED = 2;
        int TRAILER_NUMBER = 3;
        int TPM_PROGRAM_NOT_COMPLETED = 4;
        int TPM_PROGRAM_COMPLETED = 5;
        int TRAILER_CONFIGURED = 6;
        int TRAILER_NOT_CONFIGURED = 7;
        int TRAILER_TYRE_SET_PRESS_BSM = 8;
        int TRAILER_TYRE_SET_PRESS_LSM = 9;
    }

    /**
     * Constants for DisplayUnits Type
     */
    @IntDef({
        DisplayUnitsType.US,
        DisplayUnitsType.METRIC,
        DisplayUnitsType.IMPERIAL,
        DisplayUnitsType.STANDARD,
        DisplayUnitsType.CUSTOM,
        DisplayUnitsType.METRIC_A,
        DisplayUnitsType.METRIC_B,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DisplayUnitsType {
        int US = 113;
        int METRIC = 114;
        int IMPERIAL = 123;
        int STANDARD = 124;
        int CUSTOM = 125;
        int METRIC_A = 126;
        int METRIC_B = 129;
    }

    /**
     * Constants for MarketAreaProxy.
     */
    @IntDef({

        MarketAreaProxy.NAFTA,
        MarketAreaProxy.LATAM,
        MarketAreaProxy.EMEA,
        MarketAreaProxy.APAC,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface MarketAreaProxy {

        int NAFTA = 0;
        int EMEA = 1;
        int LATAM = 2;
        int APAC = 3;
    }

    /**
     * EPB data index value.
     */
    @IntDef({
        EpbDataIndex.STATUS_DATA_INDEX,
        EpbDataIndex.HMI_INDICATION_MODE_INDEX
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface EpbDataIndex {
        int STATUS_DATA_INDEX = 0;
        int HMI_INDICATION_MODE_INDEX = 1;
    }

    /**
     * Constants for IPC Receipt Value
     */
    @IntDef({
        IpcReceiptValue.RECEIPT,
        IpcReceiptValue.NOT_RECEIPT,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcReceiptValue {

        int RECEIPT = 0;
        int NOT_RECEIPT = 1;
    }

    /*
     * Id for Settings3 data position.
     */
    @IntDef({
        Settings3DataPosition.SOUND_HORN_LOCK_UNLOCK,
        Settings3DataPosition.SPEED_UNIT,
        Settings3DataPosition.DROWSY_DRIVER_ALERT,
        Settings3DataPosition.AUTO_HOLD,
        Settings3DataPosition.ACT_LANE_MGT,
        Settings3DataPosition.ACT_LANE_MGT_STRENGTH,
        Settings3DataPosition.RESERVED,
        Settings3DataPosition.HWA_WHL_VIB,
        Settings3DataPosition.SVC_DELAY,
        Settings3DataPosition.SVC_GUIDELINES,
        Settings3DataPosition.TRAFFIC_SIGN_INFO,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Settings3DataPosition {
        int SOUND_HORN_LOCK_UNLOCK = 0;
        int SPEED_UNIT = 1;
        int DROWSY_DRIVER_ALERT = 2;
        int AUTO_HOLD = 3;
        int ACT_LANE_MGT = 4;
        int ACT_LANE_MGT_STRENGTH = 5;
        int RESERVED = 6;
        int HWA_WHL_VIB = 7;
        int SVC_DELAY = 8;
        int SVC_GUIDELINES = 9;
        int TRAFFIC_SIGN_INFO = 10;
    }

    /*
     * Id for Settings4 data position.
     */
    @IntDef({
        Settings4DataPosition.TRAFFIC_SIGN_WARN,
        Settings4DataPosition.SIGN_CAPTURE_MODE,
        Settings4DataPosition.NEW_SPEED_ZONE,
        Settings4DataPosition.E_CHARGE_SOC_RANGE,
        Settings4DataPosition.GREETING_LIGHT_LEVEL,
        Settings4DataPosition.HEADLAMP_ON_WITH_WIPER_ENABLE,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Settings4DataPosition {
        int TRAFFIC_SIGN_WARN = 0;
        int SIGN_CAPTURE_MODE = 1;
        int NEW_SPEED_ZONE = 2;
        int E_CHARGE_SOC_RANGE = 3;
        int GREETING_LIGHT_LEVEL = 4;
        int HEADLAMP_ON_WITH_WIPER_ENABLE = 5;
    }

    /*
     * Id for vehicle speed info data position.
     */
    @IntDef({
        VehicleSpeedDataPosition.VEHICLE_SPEED_HI,
        VehicleSpeedDataPosition.VEHICLE_SPEED_LO,
        VehicleSpeedDataPosition.VEHICLE_SPEED_UNIT,
        VehicleSpeedDataPosition.VEHICLE_SPEED_VSO_SIG_FAIL,
        VehicleSpeedDataPosition.VEHICLE_SPEED_VSO_SIG_HI,
        VehicleSpeedDataPosition.VEHICLE_SPEED_VSO_SIG_LO,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleSpeedDataPosition {
        int VEHICLE_SPEED_HI = 0;
        int VEHICLE_SPEED_LO = 1;
        int VEHICLE_SPEED_UNIT = 2;
        int VEHICLE_SPEED_VSO_SIG_FAIL = 3;
        int VEHICLE_SPEED_VSO_SIG_HI = 4;
        int VEHICLE_SPEED_VSO_SIG_LO = 5;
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
        int FORWARD_FACING_CAM = 0;
        int OFF = 1;
        int NONE = 2;
    }

    /**
     * Id for Current trailer
     */
    @IntDef({
        TrailerSettingsCurrentTrailer.NONE,
        TrailerSettingsCurrentTrailer.T1,
        TrailerSettingsCurrentTrailer.T2,
        TrailerSettingsCurrentTrailer.T3,
        TrailerSettingsCurrentTrailer.T4

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerSettingsCurrentTrailer {
        int NONE = -1;
        int T1 = 0;
        int T2 = 1;
        int T3 = 2;
        int T4 = 3;
    }

    /**
     * Id for Trailer Braking
     */
    @IntDef({
        TrailerSettingsBraking.LT_ELECT,
        TrailerSettingsBraking.HV_ELECT,
        TrailerSettingsBraking.LT_EOH,
        TrailerSettingsBraking.HV_EOH,
        TrailerSettingsBraking.DEFAULT
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerSettingsBraking {
        int LT_ELECT = 0;
        int HV_ELECT = 1;
        int LT_EOH = 2;
        int HV_EOH = 3;
        int DEFAULT = 4;
    }

    /**
     * Id for Trailer Name
     */
    @IntDef({
        TrailerSettingsTrailerName.NONE,
        TrailerSettingsTrailerName.TRAILER,
        TrailerSettingsTrailerName.BOAT,
        TrailerSettingsTrailerName.CAR,
        TrailerSettingsTrailerName.CARGO,
        TrailerSettingsTrailerName.DUMP,
        TrailerSettingsTrailerName.EQUIPMENT,
        TrailerSettingsTrailerName.FLAT,
        TrailerSettingsTrailerName.GOOSE,
        TrailerSettingsTrailerName.LIVESTOCK,
        TrailerSettingsTrailerName.JETSKI,
        TrailerSettingsTrailerName.MOTORCYCLE,
        TrailerSettingsTrailerName.SNOWMOBILE,
        TrailerSettingsTrailerName.TRAVEL,
        TrailerSettingsTrailerName.UTILITY,
        TrailerSettingsTrailerName.FIFTH

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerSettingsTrailerName {
        int NONE = -1;
        int TRAILER = 0;
        int BOAT = 1;
        int CAR = 2;
        int CARGO = 3;
        int DUMP = 4;
        int EQUIPMENT = 5;
        int FLAT = 6;
        int GOOSE = 7;
        int JETSKI = 8;
        int LIVESTOCK = 9;
        int MOTORCYCLE = 10;
        int SNOWMOBILE = 11;
        int TRAVEL = 12;
        int UTILITY = 13;
        int FIFTH = 14;
    }

    /**
     * Id for Trailer Name
     */
    @IntDef({
            TrailerSettingsTrailerNameDT25.TRAILER,
            TrailerSettingsTrailerNameDT25.BOAT,
            TrailerSettingsTrailerNameDT25.CAR,
            TrailerSettingsTrailerNameDT25.CARGO,
            TrailerSettingsTrailerNameDT25.DUMP,
            TrailerSettingsTrailerNameDT25.EQUIPMENT,
            TrailerSettingsTrailerNameDT25.FLAT,
            TrailerSettingsTrailerNameDT25.GOOSE,
            TrailerSettingsTrailerNameDT25.LIVESTOCK,
            TrailerSettingsTrailerNameDT25.HORSE,
            TrailerSettingsTrailerNameDT25.MOTORCYCLE,
            TrailerSettingsTrailerNameDT25.SNOWMOBILE,
            TrailerSettingsTrailerNameDT25.TRAVEL,
            TrailerSettingsTrailerNameDT25.UTILITY,
            TrailerSettingsTrailerNameDT25.FIFTH

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerSettingsTrailerNameDT25 {
        int TRAILER = 0;
        int BOAT = 1;
        int CAR = 2;
        int CARGO = 3;
        int DUMP = 4;
        int EQUIPMENT = 5;
        int FLAT = 6;
        int GOOSE = 7;
        int HORSE = 8;
        int LIVESTOCK = 9;
        int MOTORCYCLE = 10;
        int SNOWMOBILE = 11;
        int TRAVEL = 12;
        int UTILITY = 13;
        int FIFTH = 14;
    }

    /**
     * Id for Number of Tires
     */
    @IntDef({
        NumberOfTires.TWO_TIRES,
        NumberOfTires.FOUR_TIRES,
        NumberOfTires.SIX_TIRES,
        NumberOfTires.EIGHT_TIRES,
        NumberOfTires.TWELVE_TIRES
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface NumberOfTires {
        int TWO_TIRES = 2;
        int FOUR_TIRES = 4;
        int SIX_TIRES = 6;
        int EIGHT_TIRES = 8;
        int TWELVE_TIRES = 12;
    }
}

