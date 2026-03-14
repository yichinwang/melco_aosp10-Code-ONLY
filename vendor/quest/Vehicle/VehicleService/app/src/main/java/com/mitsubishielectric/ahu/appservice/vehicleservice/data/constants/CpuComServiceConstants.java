/**
 * @file Constants.java
 * @brief This class contains constants requires for the cpu com service interface.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Sarita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @breif This class contains constants requires for the cpu com service interface.
 */
public class CpuComServiceConstants {

    /**
     * Constants to define Cpu com errors.
     */
    @IntDef({
        ECpuComErrors.ERR_SEND_IN_UART,
        ECpuComErrors.ERR_SEND_CMD_NOT_EXIST,
        ECpuComErrors.ERR_SEND_PERMISSION_DENIED,
        ECpuComErrors.ERR_SUBS_PERMISSION_DENIED
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ECpuComErrors {
        int ERR_SEND_IN_UART = 0;
        int ERR_SEND_CMD_NOT_EXIST = 1;
        int ERR_SEND_PERMISSION_DENIED = 2;
        int ERR_SUBS_PERMISSION_DENIED = 3;
    }


    /**
     * Id for AmbientLightingLevel.
     */
    @IntDef({
        AmbientLightingLevel.LEVEL_1,
        AmbientLightingLevel.LEVEL_2,
        AmbientLightingLevel.LEVEL_3,
        AmbientLightingLevel.LEVEL_4,
        AmbientLightingLevel.LEVEL_5,
        AmbientLightingLevel.LEVEL_6,
        AmbientLightingLevel.LEVEL_7,
        AmbientLightingLevel.LEVEL_8,
        AmbientLightingLevel.LEVEL_9,
        AmbientLightingLevel.LEVEL_10,
        AmbientLightingLevel.LEVEL_11,
        AmbientLightingLevel.LEVEL_12,
        AmbientLightingLevel.LEVEL_13,
        AmbientLightingLevel.LEVEL_14,
        AmbientLightingLevel.LEVEL_15,
        AmbientLightingLevel.LEVEL_16})

    @Retention(RetentionPolicy.SOURCE)
    public @interface AmbientLightingLevel {
        byte LEVEL_1 = 0x00;
        byte LEVEL_2 = 0x01;
        byte LEVEL_3 = 0x02;
        byte LEVEL_4 = 0x03;
        byte LEVEL_5 = 0x04;
        byte LEVEL_6 = 0x05;
        byte LEVEL_7 = 0x06;
        byte LEVEL_8 = 0x07;
        byte LEVEL_9 = 0x08;
        byte LEVEL_10 = 0x09;
        byte LEVEL_11 = 0x10;
        byte LEVEL_12 = 0x11;
        byte LEVEL_13 = 0x12;
        byte LEVEL_14 = 0x13;
        byte LEVEL_15 = 0x14;
        byte LEVEL_16 = 0x15;
    }

    /**
     * Id for AutoHighBeamEnable.
     */
    @IntDef({
        AutoHighBeamEnable.NOT_ENABLE,
        AutoHighBeamEnable.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoHighBeamEnable {
        byte NOT_ENABLE = 0x00;
        byte ENABLE = 0x01;
    }

    /**
     * Id for AdaptiveFrontLight
     */
    @IntDef({
        AdaptiveFrontLight.NOT_ENABLE,
        AdaptiveFrontLight.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AdaptiveFrontLight {
        byte NOT_ENABLE = 0x00;
        byte ENABLE = 0x01;
    }

    /**
     * Id for Rear Guidance Cargo Lights
     */
    @IntDef({
        RearGuidanceCargoLight.NOT_ENABLE,
        RearGuidanceCargoLight.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RearGuidanceCargoLight {
        byte NOT_ENABLE = 0x00;
        byte ENABLE = 0x01;
    }


    /**
     * Id for Signature Lighting.
     */
    @IntDef({
            SignatureLighting.NOT_ENABLE,
            SignatureLighting.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SignatureLighting {
        byte NOT_ENABLE = 0x01;
        byte ENABLE = 0x02;
    }

    /**
     * Id for Signature Lighting status notification.
     */
    @IntDef({
            SignatureLightingResponse.NOT_ENABLE,
            SignatureLightingResponse.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SignatureLightingResponse {
        byte NOT_ENABLE = 0x00;
        byte ENABLE = 0x01;
    }

    /**
     * Id for BsdEnable.
     */
    @IntDef({BsdEnable.NOT_ENABLE,
        BsdEnable.ENABLE_LED,
        BsdEnable.ENABLE_LED_CHIME
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface BsdEnable {
        byte NOT_ENABLE = 0x00;
        byte ENABLE_LED = 0x01;
        byte ENABLE_LED_CHIME = 0x02;
    }

    /**
     * Id for ConsumptionUnit.
     */
    @IntDef({
        ConsumptionUnit.KM_PER_LITRE,
        ConsumptionUnit.LITRES_PER_100KM,
        ConsumptionUnit.MILES_PER_GALLON_UK,
        ConsumptionUnit.MILES_PER_GALLON_US
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ConsumptionUnit {
        byte KM_PER_LITRE = 0x00;
        byte LITRES_PER_100KM = 0x01;
        byte MILES_PER_GALLON_UK = 0x02;
        byte MILES_PER_GALLON_US = 0x03;
    }

    /**
     * Id for CorneringEnable.
     */
    @IntDef({
        CorneringEnable.TRUE,
        CorneringEnable.FALSE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface CorneringEnable {
        byte TRUE = 0x00;
        byte FALSE = 0x01;
    }

    /**
     * Id for CorneringEnable.
     */
    @IntDef({
        PamAlertMode.OFF,
        PamAlertMode.SOUND,
        PamAlertMode.SOUND_DISPLAY
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PamAlertMode {
        byte OFF = 0x00;
        byte SOUND = 0x01;
        byte SOUND_DISPLAY = 0x02;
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
        int OFF = 0x00;
        int ON = 0x01;
    }

    /**
     * Id for DistanceUnit.
     */
    @IntDef({
        DistanceUnit.KM,
        DistanceUnit.MILES
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DistanceUnit {
        byte KM = 0x00;
        byte MILES = 0x01;
    }

    /**
     * Id for UnitSet.
     */
    @IntDef({
        UnitSet.US,
        UnitSet.METRIC
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface UnitSet {
        byte US = 0x00;
        byte METRIC = 0x01;
    }

    /**
     * Id for 500BEV SpeedUnit.
     */
    @IntDef({
        SpeedUnit500BevId.KPH,
        SpeedUnit500BevId.MPH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedUnit500BevId {
        byte KPH = 0x01;
        byte MPH = 0x00;
    }

    /**
     * Id for WL SpeedUnit.
     */
    @IntDef({
        SpeedUnitWlId.KPH,
        SpeedUnitWlId.MPH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedUnitWlId {
        byte MPH = 0x00;
        byte KPH = 0x01;
    }

    /**
     * Id for PNet SpeedUnit.
     */
    @IntDef({
        SpeedUnitPNetId.KPH,
        SpeedUnitPNetId.MPH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedUnitPNetId {
        byte KPH = 0x00;
        byte MPH = 0x01;
    }

    /**
     * Id for Ev Consumption Units.
     */
    @IntDef({
        UnitsEvConsumption.FUEL_KM_PER_KWH,
        UnitsEvConsumption.FUEL_KWH_PER_HUNDRED_KM,
        UnitsEvConsumption.FUEL_MILES_PER_KWH,
        UnitsEvConsumption.FUEL_KWH_PER_MILES,
        UnitsEvConsumption.FUEL_MPGE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface UnitsEvConsumption {
        byte FUEL_KM_PER_KWH = 0x00;
        byte FUEL_KWH_PER_HUNDRED_KM = 0x01;
        byte FUEL_MILES_PER_KWH = 0x02;
        byte FUEL_KWH_PER_MILES = 0x03;
        byte FUEL_MPGE = 0x04;
    }

    /**
     * Id for Torque Unit.
     */
    @IntDef({
        TorqueUnit.NM,
        TorqueUnit.LB_FT
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TorqueUnit {
        byte NM = 0x00;
        byte LB_FT = 0x01;
    }

    /**
     * Id for Power Unit.
     */
    @IntDef({
        PowerCpuComUnit.HP,
        PowerCpuComUnit.KW,
        PowerCpuComUnit.PS
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerCpuComUnit {
        byte HP = 0x00;
        byte KW = 0x01;
        byte PS = 0x02;
    }

    /**
     * Id for Power Unit.
     */
    @IntDef({
        PowerUnit.KW,
        PowerUnit.HP_UK,
        PowerUnit.HP_US
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerUnit {
        byte KW = 0x00;
        byte HP_UK = 0x01;
        byte HP_US = 0x02;
    }

    /**
     * Id for DrlEnable.
     */
    @IntDef({
        DrlEnable.TRUE,
        DrlEnable.FALSE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DrlEnable {
        byte TRUE = 0x01;
        byte FALSE = 0x00;
    }

    /**
     * Id for DrlEnablePnet.
     */
    @IntDef({
        DrlEnableNotPnet.TRUE,
        DrlEnableNotPnet.FALSE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DrlEnableNotPnet {
        byte TRUE = 0x00;
        byte FALSE = 0x01;
    }

    /**
     * Id for ProximityWakeUpEnable.
     */
    @IntDef({
        ProximityWakeUpEnable.TRUE,
        ProximityWakeUpEnable.FALSE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ProximityWakeUpEnable {
        byte FALSE = 0x00;
        byte TRUE = 0x01;
    }

    /**
     * Id for ExternalLightSensorLevel.
     */
    @IntDef({
        ExternalLightSensorLevel.LEVEL_3,
        ExternalLightSensorLevel.LEVEL_2,
        ExternalLightSensorLevel.LEVEL_1,
        ExternalLightSensorLevel.LEVEL_0
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ExternalLightSensorLevel {
        byte LEVEL_3 = 0x00;
        byte LEVEL_2 = 0x01;
        byte LEVEL_1 = 0x02;
        byte LEVEL_0 = 0x03;
    }

    /**
     * Id for GreetingLightsEnable.
     */
    @IntDef({
        GreetingLightsEnable.TRUE,
        GreetingLightsEnable.FALSE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface GreetingLightsEnable {
        byte TRUE = 0x00;
        byte FALSE = 0x01;
    }

    /**
     * Id for GreetingLightsLevel.
     */
    @IntDef({
        GreetingLightsLevel.LEVEL_0,
        GreetingLightsLevel.LEVEL_30,
        GreetingLightsLevel.LEVEL_60,
        GreetingLightsLevel.LEVEL_90
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface GreetingLightsLevel {
        byte LEVEL_0 = 0x00;
        byte LEVEL_30 = 0x01;
        byte LEVEL_60 = 0x02;
        byte LEVEL_90 = 0x03;
    }

    /**
     * Id for PassiveEntry.
     */
    @IntDef({
        PassiveEntry.ON,
        PassiveEntry.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PassiveEntry {
        byte ON = 0x00;
        byte OFF = 0x01;
    }

    /**
     * Id for PNet PassiveEntry.
     */
    @IntDef({
        PassiveEntryPNet.OFF,
        PassiveEntryPNet.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PassiveEntryPNet {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for PassiveEntryUnlock.
     */
    @IntDef({
        PassiveEntryUnlock.DRIVER,
        PassiveEntryUnlock.ALL
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PassiveEntryUnlock {
        byte DRIVER = 0x00;
        byte ALL = 0x01;
    }

    /**
     * Id for PassiveEntrySelection.
     */
    @IntDef({
        PassiveEntrySelection.OFF,
        PassiveEntrySelection.APPROACH_DOOR,
        PassiveEntrySelection.ALL_DOORS
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PassiveEntrySelection {
        byte OFF = 0x00;
        byte APPROACH_DOOR = 0x01;
        byte ALL_DOORS = 0x02;
    }

    /**
     * Id for HeadlightWithWipers.
     */
    @IntDef({
        HeadlightWithWipers.OFF,
        HeadlightWithWipers.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HeadlightWithWipers {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for KeySenseFuelPopup.
     */
    @IntDef({
        KeySenseFuelPopup.OFF,
        KeySenseFuelPopup.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface KeySenseFuelPopup {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for KeySenseEarlyFuelWarning.
     */
    @IntDef({
        KeySenseEarlyFuelWarning.OFF,
        KeySenseEarlyFuelWarning.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface KeySenseEarlyFuelWarning {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for RainSensorLevel.
     */
    @IntDef({
        RainSensorLevel.NOT_ENABLE,
        RainSensorLevel.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RainSensorLevel {
        byte NOT_ENABLE = 0x00;
        byte ENABLE = 0x01;
    }

    /**
     * Id for Rain Sensor Sensibility.
     */
    @IntDef({
        RainSensorSensibility.MANUAL,
        RainSensorSensibility.AUTO_1,
        RainSensorSensibility.AUTO_2
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RainSensorSensibility {
        byte MANUAL = 0x00;
        byte AUTO_1 = 0x01;
        byte AUTO_2 = 0x02;
    }

    /**
     * Id for RemoteDoorUnlock.
     */
    @IntDef({
        RemoteDoorUnlock.DRIVER,
        RemoteDoorUnlock.ALL
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RemoteDoorUnlock {
        byte DRIVER = 0x00;
        byte ALL = 0x01;
    }

    /**
     * Id for RemoteDoorUnlock.
     */
    @IntDef({
        RemoteDoorUnlockPNet.DRIVER,
        RemoteDoorUnlockPNet.ALL
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RemoteDoorUnlockPNet {
        byte DRIVER = 0x01;
        byte ALL = 0x00;
    }

    /**
     * Id for ResetTripA.
     */
    @IntDef({
        ResetTripA.NOT_ACTIVE,
        ResetTripA.ACTIVE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ResetTripA {
        byte NOT_ACTIVE = 0x00;
        byte ACTIVE = 0x01;
    }

    /**
     * Id for ResetTripB.
     */
    @IntDef({
        ResetTripB.NOT_ACTIVE,
        ResetTripB.ACTIVE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ResetTripB {
        byte NOT_ACTIVE = 0x00;
        byte ACTIVE = 0x01;
    }

    /**
     * Id for Sdw.
     */
    @IntDef({
        Sdw.OFF,
        Sdw.SOUND,
        Sdw.SOUND_DSPLAY
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Sdw {
        byte OFF = 0x00;
        byte SOUND = 0x01;
        byte SOUND_DSPLAY = 0x02;
    }


    /**
     * Id for SdwChimeVolume.
     */
    @IntDef({
        SdwChimeVolume.LOW,
        SdwChimeVolume.MEDIUM,
        SdwChimeVolume.HIGH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SdwChimeVolume {
        byte LOW = 0x00;
        byte MEDIUM = 0x01;
        byte HIGH = 0x02;
    }

    /**
     * Id for SoundHornLock.
     */
    @IntDef({
        SoundHornLock.OFF,
        SoundHornLock.FIRST_PRESS,
        SoundHornLock.SECOND_PRESS
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SoundHornLock {
        byte OFF = 0x00;
        byte FIRST_PRESS = 0x01;
        byte SECOND_PRESS = 0x02;
    }

    /**
     * Id for TiltMirror in Reverse.
     */
    @IntDef({
        TiltMirrorReverse.OFF,
        TiltMirrorReverse.ON,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TiltMirrorReverse {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for Auto Folding Side Mirror in Reverse.
     */
    @IntDef({
        AutoFoldMirror.OFF,
        AutoFoldMirror.ON,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoFoldMirror {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for Auto Folding Side Mirror for JeepCompass.
     */
    @IntDef({
        AutoFoldMirrorJCompass.MANUAL,
        AutoFoldMirrorJCompass.SEMI_AUTOMATED,
        AutoFoldMirrorJCompass.FULL_AUTOMATED,
        AutoFoldMirrorJCompass.NOT_USED
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoFoldMirrorJCompass {
        byte MANUAL = 0x00;
        byte SEMI_AUTOMATED = 0x01;
        byte FULL_AUTOMATED = 0x02;
        byte NOT_USED = 0x03;
    }

    /**
     * Id for Power Level.
     */
    @IntDef({
        PowerLevel.LEVEL_ONE,
        PowerLevel.LEVEL_TWO,
        PowerLevel.LEVEL_THREE,
        PowerLevel.LEVEL_FOUR,
        PowerLevel.LEVEL_FIVE,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerLevel {
        byte LEVEL_ONE = 0x00;
        byte LEVEL_TWO = 0x01;
        byte LEVEL_THREE = 0x02;
        byte LEVEL_FOUR = 0x03;
        byte LEVEL_FIVE = 0x04;
    }

    /**
     * Id for Rear Seat Reminder.
     */
    @IntDef({
            RearSeatAlert.OFF,
            RearSeatAlert.ON,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RearSeatAlert {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for TireFillAssist in Reverse.
     */
    @IntDef({
        TireFillAssist.OFF,
        TireFillAssist.ON,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TireFillAssist {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for Windows with Key fob.
     */
    @IntDef({
        WindowsKeyFob.OFF,
        WindowsKeyFob.ON,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface WindowsKeyFob {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for Easy Driver Exit Seat.
     */
    @IntDef({
        EasyDriverExitSeat.OFF,
        EasyDriverExitSeat.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface EasyDriverExitSeat {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for Ready To Drive PopUp.
     */
    @IntDef({
        ReadyToDrivePopUp.OFF,
        ReadyToDrivePopUp.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ReadyToDrivePopUp {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for Key off power delay.
     */
    @IntDef({
        KeyOffPowerDelay.ZERO_SEC,
        KeyOffPowerDelay.FORTY_FIVE_SEC,
        KeyOffPowerDelay.FIVE_MIN,
        KeyOffPowerDelay.TEN_MIN,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface KeyOffPowerDelay {
        byte ZERO_SEC = 0x00;
        byte FORTY_FIVE_SEC = 0x01;
        byte FIVE_MIN = 0x02;
        byte TEN_MIN = 0x03;
    }

    /**
     * Id for Key off power delay in PNet.
     */
    @IntDef({
        KeyOffPowerDelayPNet.ZERO_SEC,
        KeyOffPowerDelayPNet.FORTY_FIVE_SEC,
        KeyOffPowerDelayPNet.FIVE_MIN,
        KeyOffPowerDelayPNet.TEN_MIN,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface KeyOffPowerDelayPNet {
        byte ZERO_SEC = 0x00;
        byte FORTY_FIVE_SEC = 0x03;
        byte FIVE_MIN = 0x14;
        byte TEN_MIN = 0x28;
    }

    /**
     * Id for SoundHornRemoteStart.
     */
    @IntDef({
        SoundHornRemoteStart.ON,
        SoundHornRemoteStart.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SoundHornRemoteStart {
        byte ON = 0x00;
        byte OFF = 0x01;
    }

    /**
     * Id for SoundHornRemoteStart.
     */
    @IntDef({
        SoundHornRemoteStartPNet.OFF,
        SoundHornRemoteStartPNet.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SoundHornRemoteStartPNet {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for SpeedLockDoorEnable.
     */
    @IntDef({
        SpeedLockDoorEnable.NOT_ENABLE,
        SpeedLockDoorEnable.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedLockDoorEnable {
        byte NOT_ENABLE = 0x00;
        byte ENABLE = 0x01;
    }

    /**
     * Id for TemperatureUnit.
     */
    @IntDef({
        TemperatureUnit.CELSIUS,
        TemperatureUnit.FAHRENHEIT
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TemperatureUnit {
        byte CELSIUS = 0x00;
        byte FAHRENHEIT = 0x01;
    }

    /**
     * Id for AutoUnlockDoorExit.
     */
    @IntDef({
        AutoUnlockDoorExit.NOT_ENABLE,
        AutoUnlockDoorExit.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoUnlockDoorExit {
        byte NOT_ENABLE = 0x00;
        byte ENABLE = 0x01;
    }

    /**
     * Id for FlashLightWLock.
     */
    @IntDef({
        FlashLightWLock.OFF,
        FlashLightWLock.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface FlashLightWLock {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for HeadlightsOffDelay.
     */
    @IntDef({
        HeadlightsOffDelay.ZERO_SEC,
        HeadlightsOffDelay.THIRTY_SEC,
        HeadlightsOffDelay.SIXTY_SEC,
        HeadlightsOffDelay.NINTY_SEC
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HeadlightsOffDelay {
        byte ZERO_SEC = 0x00;
        byte THIRTY_SEC = 0x01;
        byte SIXTY_SEC = 0x02;
        byte NINTY_SEC = 0x03;
    }

    /**
     * Id for Headlights Off Delay in PNet.
     */
    @IntDef({
        HeadlightsOffDelayPNet.ZERO_SEC,
        HeadlightsOffDelayPNet.THIRTY_SEC,
        HeadlightsOffDelayPNet.SIXTY_SEC,
        HeadlightsOffDelayPNet.NINTY_SEC
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HeadlightsOffDelayPNet {
        int ZERO_SEC = 0;
        int THIRTY_SEC = 30;
        int SIXTY_SEC = 60;
        int NINTY_SEC = 90;
    }

    /**
     * Id for Headlights Illumination.
     */
    @IntDef({
        HeadlightIllumination.ZERO_SEC,
        HeadlightIllumination.THIRTY_SEC,
        HeadlightIllumination.SIXTY_SEC,
        HeadlightIllumination.NINTY_SEC
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HeadlightIllumination {
        byte ZERO_SEC = 0x00;
        byte THIRTY_SEC = 0x01;
        byte SIXTY_SEC = 0x02;
        byte NINTY_SEC = 0x03;
    }

    /**
     * Id for HeadlightsOffDelay.
     */
    @IntDef({
        HeadlightIlluminationPNet.ZERO_SEC,
        HeadlightIlluminationPNet.THIRTY_SEC,
        HeadlightIlluminationPNet.SIXTY_SEC,
        HeadlightIlluminationPNet.NINTY_SEC
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HeadlightIlluminationPNet {
        int ZERO_SEC = 0;
        int THIRTY_SEC = 30;
        int SIXTY_SEC = 60;
        int NINTY_SEC = 90;
    }

    /**
     * Id for LdwIntensity.
     */
    @IntDef({
        LdwIntensity.LOW,
        LdwIntensity.MEDIUM,
        LdwIntensity.HIGH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LdwIntensity {
        byte LOW = 0x00;
        byte MEDIUM = 0x01;
        byte HIGH = 0x02;
    }

    /**
     * Id for LdwSensibility.
     */
    @IntDef({
        LdwSensibility.EARLY,
        LdwSensibility.MEDIUM,
        LdwSensibility.LATE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LdwSensibility {
        byte EARLY = 0x00;
        byte MEDIUM = 0x01;
        byte LATE = 0x02;
    }

    /**
     * Id for LdwSensibility in PNet.
     */
    @IntDef({
        LdwSensibilityPNet.LATE,
        LdwSensibilityPNet.MEDIUM,
        LdwSensibilityPNet.EARLY,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LdwSensibilityPNet {
        byte LATE = 0x00;
        byte MEDIUM = 0x02;
        byte EARLY = 0x04;
    }

    /**
     * Id for LdwSensibility in PNet for RU.
     */
    @IntDef({
        LdwSensibilityPnetForRu.LATE,
        LdwSensibilityPnetForRu.MEDIUM,
        LdwSensibilityPnetForRu.EARLY,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LdwSensibilityPnetForRu {
        byte EARLY = 0x04;
        byte MEDIUM = 0x02;
        byte LATE = 0x00;
    }

    /**
     * Id for TyrePressureUnit.
     */
    @IntDef({
        TyrePressureUnit.KPA,
        TyrePressureUnit.PSI,
        TyrePressureUnit.BAR
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TyrePressureUnit {
        byte KPA = 0x00;
        byte PSI = 0x01;
        byte BAR = 0x02;
    }

    /**
     * Id for TyrePressureUnit.
     */
    @IntDef({
        PressureUnit.KPA,
        PressureUnit.BAR,
        PressureUnit.PSI
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PressureUnit {
        byte KPA = 0x00;
        byte BAR = 0x01;
        byte PSI = 0x02;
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
        byte FULL_AUTO = 0x00;
        byte STEERING_ONLY = 0x01;
    }


    /**
     * Id for Language.
     */
    @IntDef({
        Language.ITALIAN,
        Language.DEUTSCH,
        Language.ENGLISH,
        Language.ESPANOL,
        Language.FRANCAIS,
        Language.PORTUGUES,
        Language.POLISH,
        Language.DUTCH,
        Language.BRAZILIAN,
        Language.TURKISH,
        Language.MEXICAN,
        Language.ENGLISH_US,
        Language.CANADIAN,
        Language.RUSSIAN,
        Language.CHINESE,
        Language.JAPANESE,
        Language.KOREAN,
        Language.ARABIC,
        Language.CZECH,
        Language.SLOVAK,
        Language.HUNGARIAN

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Language {
        byte ITALIAN = 0;
        byte DEUTSCH = 1;
        byte ENGLISH = 2;
        byte ESPANOL = 3;
        byte FRANCAIS = 4;
        byte PORTUGUES = 5;
        byte POLISH = 6;
        byte DUTCH = 7;
        byte BRAZILIAN = 8;
        byte TURKISH = 9;
        byte MEXICAN = 10;
        byte ENGLISH_US = 11;
        byte CANADIAN = 12;
        byte RUSSIAN = 13;
        byte CHINESE = 14;
        byte JAPANESE = 15;
        byte KOREAN = 16;
        byte ARABIC = 17;
        byte CZECH = 18;
        byte SLOVAK = 19;
        byte HUNGARIAN = 20;
    }

    /**
     * Id for Language.
     */
    @IntDef({
        Language.ITALIAN,
        Language.DEUTSCH,
        Language.ENGLISH,
        Language.ESPANOL,
        Language.FRANCAIS,
        Language.PORTUGUES,
        Language.POLISH,
        Language.DUTCH,
        Language.BRAZILIAN,
        Language.TURKISH,
        Language.MEXICAN,
        Language.ENGLISH_US,
        Language.CANADIAN,
        Language.RUSSIAN,
        Language.CHINESE,
        Language.JAPANESE,
        Language.KOREAN,
        Language.ARABIC,
        Language.CZECH,
        Language.SLOVAK,
        Language.HUNGARIAN

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LanguagePnet {
        byte DEUTSCH = 0;
        byte ENGLISH = 1;
        byte FRANCAIS = 2;
        byte ITALIAN = 3;
        byte ESPANOL = 4;
        byte JAPANESE = 5;
        byte PORTUGUES = 6;
        byte DUTCH = 7;
        byte CHINESE = 9;
        byte RUSSIAN = 10;
        byte KOREAN = 11;
        byte ARABIC = 12;
        byte CZECH = 13;
        byte BRAZILIAN = 13;
        byte TURKISH = 16;
        byte POLISH = 17;
        byte MEXICAN = -1;
        byte ENGLISH_US = 1;
        byte CANADIAN = 1;
        byte SLOVAK = 19;
        byte HUNGARIAN = 20;
    }

    /**
     * Id for TelematicSetupACK.
     */
    @IntDef({
        TelematicSetupAck.NO_ACK,
        TelematicSetupAck.ACK_KO,
        TelematicSetupAck.ACK_OK
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TelematicSetupAck {
        byte NO_ACK = 0x00;
        byte ACK_KO = 0x01;
        byte ACK_OK = 0x03;

    }

    /**
     * Id for ResetTripA Ack.
     */
    @IntDef({
        ResetTripAAck.ACK_KO1,
        ResetTripAAck.ACK_KO2,
        ResetTripAAck.ACK_OK
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ResetTripAAck {
        int ACK_KO1 = 0x01;
        int ACK_KO2 = 0x02;
        int ACK_OK = 0x03;
    }

    /**
     * Id for ResetTripB Ack.
     */
    @IntDef({
        ResetTripBAck.ACK_KO1,
        ResetTripBAck.ACK_KO2,
        ResetTripBAck.ACK_OK
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ResetTripBAck {
        int ACK_KO1 = 0x01;
        int ACK_KO2 = 0x02;
        int ACK_OK = 0x03;
    }

    /*
     * Id for AudioAutoOnRadio.
     */
    @IntDef({
        AudioAutoOnRadio.ACTIVE,
        AudioAutoOnRadio.NOT_ACTIVE,
        AudioAutoOnRadio.RECALL
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioAutoOnRadio {
        byte RECALL = 0x00;
        byte NOT_ACTIVE = 0x01;
        byte ACTIVE = 0x02;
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
        int OFF = 0x00;
        int ON = 0x01;
    }

    /*
     * Id for Hour Mode.
     */
    @IntDef({
        HourMode.HOUR_24,
        HourMode.HOUR_12
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HourMode {
        byte HOUR_24 = 0x00;
        byte HOUR_12 = 0x01;
    }

    /*
     * Id for Dynamic Grid.
     */
    @IntDef({
        DynamicGrid.ON,
        DynamicGrid.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DynamicGrid {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /*
     * Id for Auto Park Brake.
     */
    @IntDef({
        AutoParkBrake.ON,
        AutoParkBrake.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoParkBrake {
        byte ON = 0x00;
        byte OFF = 0x01;
    }

    /*
     * Id for Auto Park Brake PNet.
     */
    @IntDef({
        AutoParkBrakePNet.FALSE,
        AutoParkBrakePNet.TRUE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoParkBrakePNet {
        byte FALSE = 0x00;
        byte TRUE = 0x01;
    }

    /**
     * Id for Sound Horn.
     */
    @IntDef({
        SoundHorn.OFF,
        SoundHorn.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SoundHorn {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for Hands free lift gate.
     */
    @IntDef({
        HandsFreeLiftGate.OFF,
        HandsFreeLiftGate.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HandsFreeLiftGate {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for Hands free power sliding door.
     */
    @IntDef({
        HandsFreePowerSlidingDoor.OFF,
        HandsFreePowerSlidingDoor.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface HandsFreePowerSlidingDoor {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for Sliding door alert.
     */
    @IntDef({
        SlidingDoorAlert.OFF,
        SlidingDoorAlert.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SlidingDoorAlert {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for power lift gate alert.
     */
    @IntDef({
        PowerLiftGateAlert.OFF,
        PowerLiftGateAlert.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerLiftGateAlert {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for Target battery level.
     */
    @IntDef({
        TargetBatteryLevel.FORTY,
        TargetBatteryLevel.SIXTY,
        TargetBatteryLevel.EIGHTY
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TargetBatteryLevel {
        int FORTY = 40;
        int SIXTY = 60;
        int EIGHTY = 80;
    }

    /**
     * Id for Drowsy Alert.
     */
    @IntDef({
        DrowsyAlert.OFF,
        DrowsyAlert.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DrowsyAlert {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for Paddle  Shifter.
     */
    @IntDef({
        PaddleShifter.OFF,
        PaddleShifter.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PaddleShifter {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for PowerSide Step.
     */
    @IntDef({
        PowerSideStep.AUTO,
        PowerSideStep.STORE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerSideStep {
        byte AUTO = 0x00;
        byte STORE = 0x01;
    }

    /**
     * Id for Steering Wheel.
     */
    @IntDef({
        SteeringWheel.OFF,
        SteeringWheel.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SteeringWheel {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Steering Feel.
     */
    @IntDef({
        SteeringFeel.NORMAL,
        SteeringFeel.SPORT,
        SteeringFeel.COMFORT
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SteeringFeel {
        byte NORMAL = 0x00;
        byte SPORT = 0x01;
        byte COMFORT = 0x02;
    }

    /**
     * Id for Auto Hold.
     */
    @IntDef({
        AutoHold.OFF,
        AutoHold.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoHold {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /*
     * Id for Forward collision warning in PNet.
     */
    @IntDef({
        ForwardCollisionWarningPNet.OFF,
        ForwardCollisionWarningPNet.AUDIO,
        ForwardCollisionWarningPNet.AUDIO_BRAKE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionWarningPNet {
        byte OFF = 0x04;
        byte AUDIO = 0x03;
        byte AUDIO_BRAKE = 0x02;
    }

    /*
     * Id for Park Sense Volume Front.
     */
    @IntDef({
        PamAlertVolumeFront.LOW,
        PamAlertVolumeFront.MED,
        PamAlertVolumeFront.HIGH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PamAlertVolumeFront {
        byte LOW = 0x00;
        byte MED = 0x01;
        byte HIGH = 0x02;
    }

    /*
     * Id for Park Sense Volume Rear.
     */
    @IntDef({
        PamAlertVolumeRear.LOW,
        PamAlertVolumeRear.MED,
        PamAlertVolumeRear.HIGH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PamAlertVolumeRear {
        byte LOW = 0x00;
        byte MED = 0x01;
        byte HIGH = 0x02;
    }

    /*
     * Id for Forward collision sensitivity in PNET.
     */
    @IntDef({
        ForwardCollisionSensitivityPNet.NEAR,
        ForwardCollisionSensitivityPNet.MED,
        ForwardCollisionSensitivityPNet.FAR
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionSensitivityPNet {
        byte NEAR = 0x01;
        byte MED = 0x02;
        byte FAR = 0x03;
    }

    /*
     * Id for Auto on comfort.
     */
    @IntDef({
        AutoOnComfort.OFF,
        AutoOnComfort.REMOTE_START,
        AutoOnComfort.REMOTE_NORMAL_START,
        AutoOnComfort.NORMAL_START
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoOnComfort {
        byte OFF = 0x00;
        byte REMOTE_START = 0x01;
        byte REMOTE_NORMAL_START = 0x02;
        byte NORMAL_START = 0x03;
    }

    /*
     * Id for Third row  power lock.
     */
    @IntDef({
        ThirdRowPowerLockout.OFF,
        ThirdRowPowerLockout.LOCK_ON_IGN,
        ThirdRowPowerLockout.ALWAYS_LOCKED
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ThirdRowPowerLockout {
        byte OFF = 0x00;
        byte LOCK_ON_IGN = 0x01;
        byte ALWAYS_LOCKED = 0x02;
    }

    /*
     * Id for Easy exit driver.
     */
    @IntDef({
        EasyExitDriver.OFF,
        EasyExitDriver.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface EasyExitDriver {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /*
     * Id for Traffic sign assist.
     */
    @IntDef({
        TrafficSignAssist.OFF,
        TrafficSignAssist.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrafficSignAssist {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for Sound horn lock unlock.
     */
    @IntDef({
        SoundHornLockUnlock.ON,
        SoundHornLockUnlock.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SoundHornLockUnlock {
        byte ON = 0x01;
        byte OFF = 0x00;
    }

    /**
     * Id for Speed unit.
     */
    @IntDef({
        SpeedUnit.KPH,
        SpeedUnit.MPH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedUnit {
        byte KPH = 0x00;
        byte MPH = 0x01;
    }

    /**
     * Id for Traffic Sign assist warn.
     */
    @IntDef({
        TrafficSignWarn.OFF,
        TrafficSignWarn.VISUAL,
        TrafficSignWarn.VISUAL_CHIME
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrafficSignWarn {
        byte OFF = 0x00;
        byte VISUAL = 0x01;
        byte VISUAL_CHIME = 0x02;
    }

    /**
     * Id for Traffic Sign assist warn.
     */
    @IntDef({
        SignCaptureMode.CONFIRMATION,
        SignCaptureMode.AUTOMATIC
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SignCaptureMode {
        byte CONFIRMATION = 0x00;
        byte AUTOMATIC = 0x01;
    }

    /**
     * Id for Intelligent Speed.
     */
    @IntDef({
        IntelligentSpeed.OFF,
        IntelligentSpeed.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface IntelligentSpeed {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for New Speed Indication.
     */
    @IntDef({
        NewSpeedIndication.OFF,
        NewSpeedIndication.VISUAL,
        NewSpeedIndication.CHIME,
        NewSpeedIndication.VISUAL_CHIME
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface NewSpeedIndication {
        byte OFF = 0x00;
        byte VISUAL = 0x01;
        byte CHIME = 0x02;
        byte VISUAL_CHIME = 0x03;
    }

    /**
     * Id for EPB Service mode status.
     */
    @IntDef({
        EpbServiceMode.OFF,
        EpbServiceMode.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface EpbServiceMode {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for CFG_STAT_REQ enable/disable status.
     */
    @IntDef({
        CfgStatReqStatus.CFG_DSBL,
        CfgStatReqStatus.CFG_ENBL,
        CfgStatReqStatus.CFG_SPEC
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface CfgStatReqStatus {
        byte CFG_DSBL = 0x01;
        byte CFG_ENBL = 0x02;
        byte CFG_SPEC = 0x03;
    }

    /**
     * Id for EPB Service mode feedback status.
     */
    @IntDef({
        EpbServiceModeFdbk.SERVICE_MODE_ERR_VEHICLE_IN_MOTION,
        EpbServiceModeFdbk.EPB_SERVICE_MODE_ERR_VEHICLE_PARK_NEUTRAL,
        EpbServiceModeFdbk.SERVICE_MODE_ERR_RELEASE_PARK_BRAKE,
        EpbServiceModeFdbk.SERVICE_MODE_ERR_RELEASE_PARK_BRAKE2,
        EpbServiceModeFdbk.SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED,
        EpbServiceModeFdbk.SERVICE_MODE_ACTIVATE_PARK_BRAKE,
        EpbServiceModeFdbk.SERVICE_MODE_EXIT_ERR_SPEED_NOT_ZERO,
        EpbServiceModeFdbk.SERVICE_MODE_EXIT_ERR_VEHICLE_IN_MOTION,
        EpbServiceModeFdbk.EPB_EXIT_SERVICE_MODE_COMPLETE,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface EpbServiceModeFdbk {
        byte SERVICE_MODE_ERR_VEHICLE_IN_MOTION = 0x02;
        byte EPB_SERVICE_MODE_ERR_VEHICLE_PARK_NEUTRAL = 0x03;
        byte SERVICE_MODE_ERR_RELEASE_PARK_BRAKE = 0x04;
        byte SERVICE_MODE_ERR_RELEASE_PARK_BRAKE2 = 0x05;
        byte SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED = 0x06;
        byte SERVICE_MODE_ACTIVATE_PARK_BRAKE = 0x08;
        byte SERVICE_MODE_EXIT_ERR_SPEED_NOT_ZERO = 0x09;
        byte SERVICE_MODE_EXIT_ERR_VEHICLE_IN_MOTION = 0xA;
        byte EPB_EXIT_SERVICE_MODE_COMPLETE = 0xB;
        byte SERVICE_MODE_EXIT_ERR_ACTIVATE_PARK_BRAKE_2 = 0x1A;

    }

    /**
     * Id for active Lane Management Strength.
     */
    @IntDef({
        LaneManagementStrength.LOW,
        LaneManagementStrength.MEDIUM,
        LaneManagementStrength.HIGH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LaneManagementStrength {
        byte LOW = 0x00;
        byte MEDIUM = 0x01;
        byte HIGH = 0x02;
    }


    /**
     * Id for active Lane Management.
     */
    @IntDef({
        LaneManagement.VIB_ONLY,
        LaneManagement.STEER_ASST_ONLY,
        LaneManagement.VIB_STEER_ASST
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LaneManagement {
        byte VIB_ONLY = 0x00;
        byte STEER_ASST_ONLY = 0x01;
        byte VIB_STEER_ASST = 0x02;
    }

    /*
     * Id for  suspension Auxillary mode
     */
    @IntDef({
        SuspensionAuxillary.OFF,
        SuspensionAuxillary.TRANSPORT,
        SuspensionAuxillary.WHEEL_ALIGNMENT

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionAuxillary {
        byte OFF = 0x00;
        byte TRANSPORT = 0x01;
        byte WHEEL_ALIGNMENT = 0x02;
    }

    /*
     * Id for Suspension Auto entry/exit warning.
     */
    @IntDef({
        SuspensionAutoEntryExit.OFF,
        SuspensionAutoEntryExit.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionAutoEntryExit {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /*
     * Id for Flashlight with Slidingdoor.
     */
    @IntDef({
        FlashLightWithSlidingDoor.OFF,
        FlashLightWithSlidingDoor.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface FlashLightWithSlidingDoor {
        byte OFF = 0x00;
        byte ON = 0x01;
    }


    /*
     * Id for Suspension Sound Horn
     */
    @IntDef({
        SuspensionSoundHorn.DISABLE,
        SuspensionSoundHorn.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionSoundHorn {
        byte DISABLE = 0x00;
        byte ENABLE = 0x01;
    }

    /*
     * Id for Suspension Flash Lights with lower
     */
    @IntDef({
        SuspensionFlashLights.DISABLE,
        SuspensionFlashLights.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionFlashLights {
        byte DISABLE = 0x00;
        byte ENABLE = 0x01;
    }

    /*
     * Id for Suspension Tire Jack
     */
    @IntDef({
        SuspensionTireJack.OFF,
        SuspensionTireJack.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionTireJack {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /*
     * Id for Suspension Display msg
     */
    @IntDef({
        SuspensionDisplayMsg.ALL,
        SuspensionDisplayMsg.WARNINGS_ONLY
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionDisplayMsg {
        byte ALL = 0x00;
        byte WARNINGS_ONLY = 0x01;
    }

    /*
     * Id for Suspension Aero mode
     */
    @IntDef({
        SuspensionAeroMode.OFF,
        SuspensionAeroMode.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionAeroMode {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /*
     * Id for Suspension Transport mode
     */
    @IntDef({
        SuspensionTransportMode.OFF,
        SuspensionTransportMode.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionTransportMode {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /*
     * Id for Suspension Wheel Alignment mode
     */
    @IntDef({
        SuspensionWheelAlignmentMode.OFF,
        SuspensionWheelAlignmentMode.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionWheelAlignmentMode {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /*
     * Id for Suspension Default Ride Height.
     */
    @IntDef({
            SuspensionDefaultRideHeight.NORMAL,
            SuspensionDefaultRideHeight.AERO
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SuspensionDefaultRideHeight {
        byte NORMAL = 0x00;
        byte AERO = 0x01;
    }

    /*
     * Id for Rear Guidance light with cargo light .
     */
    @IntDef({
            RearGuidanceLightWithCargoLight.OFF,
            RearGuidanceLightWithCargoLight.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RearGuidanceLightWithCargoLight {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /*
     * Id for Aux switches type.
     */
    @IntDef({
            AuxSwitchesType.LATCHING,
            AuxSwitchesType.MOMENTARY
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AuxSwitchesType {
        byte LATCHING = 0x00;
        byte MOMENTARY = 0x01;
    }

    /*
     * Id for Aux switches power source.
     */
    @IntDef({
            AuxSwitchesPowerSource.IGNITION,
            AuxSwitchesPowerSource.BATTERY
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AuxSwitchesPowerSource {
        byte IGNITION = 0x00;
        byte BATTERY = 0x01;
    }

    /*
     * Id for Aux switches Recall Last State.
     */
    @IntDef({
            AuxSwitchesRecallLastState.OFF,
            AuxSwitchesRecallLastState.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AuxSwitchesRecallLastState {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /*
     * Id for Night Vision.
     */
    @IntDef({
        NightVision.OFF,
        NightVision.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface NightVision {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * All Pedestrian Emergency Braking constants will be added here.
     */
    @IntDef({
        PedestrianEmgBreaking.OFF,
        PedestrianEmgBreaking.ON,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PedestrianEmgBreaking {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * All RKE Linked Memory constants will be added here.
     */
    @IntDef({
        RkeLinkedMemory.OFF,
        RkeLinkedMemory.ON,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RkeLinkedMemory {
        byte OFF = 0x00;
        byte ON = 0x01;

    }

    /**
     * Id for PhoneRepetition.
     */
    @IntDef({
        PhoneRepetition.ON,
        PhoneRepetition.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneRepetition {
        int ON = 0x00;
        int OFF = 0x01;
    }

    /**
     * Id for NavRepetition.
     */
    @IntDef({
        NavRepetition.ON,
        NavRepetition.OFF
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface NavRepetition {
        int ON = 0x00;
        int OFF = 0x01;
    }

    /**
     * Id for Trailer Length for Blind spot Alert.
     */
    @IntDef({
        TrailerLengthforBlindSpotAlert.AUTO,
        TrailerLengthforBlindSpotAlert.MAX
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerLengthforBlindSpotAlert {
        int AUTO = 0x00;
        int MAX = 0x01;
    }

    /**
     * Id for AutoShow Off .
     */
    @IntDef({
        AutoShowOff.OFF,
        AutoShowOff.FORWARD_FACING_CAM,
        AutoShowOff.NONE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoShowOff {
        byte OFF = 0x00;
        byte FORWARD_FACING_CAM = 0x01;
        byte NONE = 0x02;

    }

    /*
     * Id for Forward collision warning state.
     */
    @IntDef({
        ForwardCollisionWarningState.OFF,
        ForwardCollisionWarningState.ON,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionWarningState {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /*
     * Id for Forward collision warning Brake On Status.
     */
    @IntDef({
        ForwardCollisionWarningBrkOn.FALSE,
        ForwardCollisionWarningBrkOn.TRUE,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionWarningBrkOn {
        byte FALSE = 0x00;
        byte TRUE = 0x01;
    }

    /*
     * Id for Forward collision warning.
     */
    @IntDef({
        ForwardCollisionWarning.OFF,
        ForwardCollisionWarning.AUDIO,
        ForwardCollisionWarning.BRAKE,
        ForwardCollisionWarning.AUDIO_BRAKE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionWarning {
        byte OFF = 0x00;
        byte AUDIO = 0x01;
        byte BRAKE = 0x02;
        byte AUDIO_BRAKE = 0x03;
    }

    /*
     * Id for Forward collision sensitivity.
     */
    @IntDef({
        ForwardCollisionSensitivity.NEAR,
        ForwardCollisionSensitivity.MED,
        ForwardCollisionSensitivity.FAR
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionSensitivity {
        byte NEAR = 0x00;
        byte MED = 0x01;
        byte FAR = 0x02;
    }


    /**
     * Id for Trailer Length for Blind spot Alert in PNet.
     */
    @IntDef({
        TrailerLengthforBlindSpotAlertPNet.AUTO,
        TrailerLengthforBlindSpotAlertPNet.MAX,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerLengthforBlindSpotAlertPNet {
        byte AUTO = 0x01;
        byte MAX = 0x02;
    }
    /**
     * Id for Trailer Length for Blind spot Alert in DT25.
     */
    @IntDef({
            TrailerLengthforBlindSpotAlertDT25.AUTO,
            TrailerLengthforBlindSpotAlertDT25.MAX,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerLengthforBlindSpotAlertDT25 {
        byte AUTO = 0x00;
        byte MAX = 0x01;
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
        byte NONE = 0x00;
        byte TRAILER = 0x01;
        byte BOAT = 0x02;
        byte CAR = 0x03;
        byte CARGO = 0x04;
        byte DUMP = 0x05;
        byte EQUIPMENT = 0x06;
        byte FLAT = 0x07;
        byte GOOSE = 0x08;
        byte LIVESTOCK = 0x09;
        byte JETSKI = 0x0A;
        byte MOTORCYCLE = 0x0B;
        byte SNOWMOBILE = 0x0C;
        byte TRAVEL = 0x0D;
        byte UTILITY = 0x0E;
        byte FIFTH = 0x0F;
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
            TrailerSettingsTrailerNameDT25.HORSE,
            TrailerSettingsTrailerNameDT25.LIVESTOCK,
            TrailerSettingsTrailerNameDT25.MOTORCYCLE,
            TrailerSettingsTrailerNameDT25.SNOWMOBILE,
            TrailerSettingsTrailerNameDT25.TRAVEL,
            TrailerSettingsTrailerNameDT25.UTILITY,
            TrailerSettingsTrailerNameDT25.FIFTH

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerSettingsTrailerNameDT25 {
        byte TRAILER = 0x00;
        byte BOAT = 0x01;
        byte CAR = 0x02;
        byte CARGO = 0x03;
        byte DUMP = 0x04;
        byte EQUIPMENT = 0x05;
        byte FLAT = 0x06;
        byte GOOSE = 0x07;
        byte HORSE = 0x08;
        byte LIVESTOCK = 0x09;
        byte MOTORCYCLE = 0x0A;
        byte SNOWMOBILE = 0x0B;
        byte TRAVEL = 0x0C;
        byte UTILITY = 0x0D;
        byte FIFTH = 0x0E;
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
        byte NONE = 0x00;
        byte T1 = 0x01;
        byte T2 = 0x02;
        byte T3 = 0x03;
        byte T4 = 0x04;
    }

    /**
     * Id for Current trailer
     */
    @IntDef({
            TrailerSettingsCurrentTrailerDT25.NONE,
            TrailerSettingsCurrentTrailerDT25.T1,
            TrailerSettingsCurrentTrailerDT25.T2,
            TrailerSettingsCurrentTrailerDT25.T3,
            TrailerSettingsCurrentTrailerDT25.T4

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrailerSettingsCurrentTrailerDT25 {
        byte NONE = -1;
        byte T1 = 0x00;
        byte T2 = 0x01;
        byte T3 = 0x02;
        byte T4 = 0x03;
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
        byte LT_ELECT = 0x00;
        byte HV_ELECT = 0x01;
        byte LT_EOH = 0x02;
        byte HV_EOH = 0x03;
        byte DEFAULT = 0x04;
    }

    /**
     * Id for Ec Mirror
     */
    @IntDef({
        EcMirrorDim.DEFAULT,
        EcMirrorDim.DISABLE,
        EcMirrorDim.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface EcMirrorDim {
        byte DEFAULT = 0x00;
        byte DISABLE = 0x01;
        byte ENABLE = 0x02;
    }

    /**
     * Id for Hill Start Assist.
     */
    @IntDef({
        HillStartAssist.OFF,
        HillStartAssist.ON
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface HillStartAssist {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /**
     * Id for Number Of Tires.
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
        byte TWO_TIRES = 0x01;
        byte FOUR_TIRES = 0x02;
        byte SIX_TIRES = 0x03;
        byte EIGHT_TIRES = 0x04;
        byte TWELVE_TIRES = 0x05;
    }

    /**
     * Id for Number Of Axle.
     */
    @IntDef({
        NumberOfAxles.ONE_AXLE,
        NumberOfAxles.TWO_AXLE,
        NumberOfAxles.THREE_AXLE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface NumberOfAxles {
        byte ONE_AXLE = 0x01;
        byte TWO_AXLE = 0x02;
        byte THREE_AXLE = 0x03;
    }

    /*
     * Id for Forward collision sensitivity in PNET RU.
     */
    @IntDef({
        ForwardCollisionSensitivityPNetRu.OFF,
        ForwardCollisionSensitivityPNetRu.NEAR,
        ForwardCollisionSensitivityPNetRu.MED,
        ForwardCollisionSensitivityPNetRu.FAR

    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionSensitivityPNetRu {
        byte OFF = 0x00;
        byte NEAR = 0x01;
        byte MED = 0x02;
        byte FAR = 0x03;
    }

    /*
     * Id for Forward collision warning in PNET RU.
     */
    @IntDef({
        ForwardCollisionWarningPNetRu.OFF,
        ForwardCollisionWarningPNetRu.ON
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ForwardCollisionWarningPNetRu {
        byte OFF = 0x00;
        byte ON = 0x01;
    }

    /*
     * Id for Blind spot warning in PNET RU.
     */
    @IntDef({
        BlindSpotAlertPNetRu.NT_ENB,
        BlindSpotAlertPNetRu.ENB_LED,
        BlindSpotAlertPNetRu.ENB_LED_CHM
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface BlindSpotAlertPNetRu {
        byte NT_ENB = 0x00;
        byte ENB_LED = 0x01;
        byte ENB_LED_CHM = 0x02;
    }

    /*
     * Id for Speed limit in PNET RU.
     */
    @IntDef({
        SpeedLimitterPNetRu.NT_OPT,
        SpeedLimitterPNetRu.OPT1,
        SpeedLimitterPNetRu.OPT2,
        SpeedLimitterPNetRu.OPT3,
        SpeedLimitterPNetRu.OPT4,
        SpeedLimitterPNetRu.OPT5
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedLimitterPNetRu {
        byte NT_OPT = 0x00;
        byte OPT1 = 0x01;
        byte OPT2 = 0x02;
        byte OPT3 = 0x03;
        byte OPT4 = 0x04;
        byte OPT5 = 0x05;
    }
}

