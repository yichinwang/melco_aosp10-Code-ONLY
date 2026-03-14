/**
 * @file        Constants.java
 * @brief       This class contains constants requires for the cpu com service interface.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Sarita
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants;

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
     * Id for SpeedUnit.
     */
    @IntDef({
            SpeedUnitId.KPH,
            SpeedUnitId.MPH
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedUnitId {
        byte KPH = 0x00;
        byte MPH = 0x01;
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
        byte TRUE = 0x00;
        byte FALSE = 0x01;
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
        Language.SLOVAKIAN,
        Language.HUNGARIAN,
        Language.HINDI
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
        byte SLOVAKIAN = 19;
        byte HUNGARIAN = 20;
        byte HINDI = 21;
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
        byte ON = 0x01;
        byte OFF = 0x00;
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

    /*
     * Id for Auto on comfort.
     */
    @IntDef({
            AutoOnComfort.OFF,
            AutoOnComfort.REMOTE_START,
            AutoOnComfort.REMOTE_NORMAL_START
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoOnComfort {
        byte OFF = 0x00;
        byte REMOTE_START = 0x01;
        byte REMOTE_NORMAL_START = 0x02;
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
}

