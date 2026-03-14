/**
 * @file      SettingResponseStructure.java
 * @brief     This class represents the structure for setting response
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Sarita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief This class represents the structure for setting response.
 */
public class SettingResponseStructure {

    /**
     * Variable to store the value of Ambient light level
     */
    private byte mAmbientLightingLevel;
    /**
     * Variable to store the value of Auto High Beam Enable
     */
    private byte mAutoHighBeamEnable;
    /**
     * Variable to store the value of Bsd Enable
     */
    private byte mBsdEnable;
    /**
     * Variable to store the value of Consumption Unit
     */
    private byte mConsumptionUnit;
    /**
     * Variable to store the value of Cornering Enable
     */
    private byte mCorneringEnable;
    /**
     * Variable to store the value of Distance Unit
     */
    private byte mDistanceUnit;
    /**
     * Variable to store the value of Drl Enable
     */
    private byte mDrlEnable;
    /**
     * Variable to store the value of External Light Sensor Level
     */
    private byte mExternalLightSensorLevel;
    /**
     * Variable to store the value of Greeting Lights Enable
     */
    private byte mGreetingLightsEnable;
    /**
     * Variable to store the value of Passive Entry
     */
    private byte mPassiveEntry;
    /**
     * Variable to store the value of Rain Sensor Level
     */
    private byte mRainSensorLevel;
    /**
     * Variable to store the value of Auto Fold Mirror
     */
    private byte mAutoFoldMirror;
    /**
     * Variable to store the value of Remote Door Unlock
     */
    private byte mRemoteDoorUnlock;
    /**
     * Variable to store the value of Sdw
     */
    private byte mSdw;
    /**
     * Variable to store the value of Sdw Chime Volume
     */
    private byte mSdwChimeVolume;

    /**
     * Variable to store the value of Sound Horn Remote Start
     */
    private byte mSoundHornLock;

    /**
     * Variable to store the value of Sound Horn Remote Start
     */
    private byte mSoundHornRemoteStart;

    /**
     * Variable to store the value of Speed Lock Door Enable
     */
    private byte mSpeedLockDoorEnable;

    /**
     * Variable to store the value of Temperature Unit
     */
    private byte mTemperatureUnit;

    /**
     * Variable to store the value of Language
     */
    private byte mLanguage;

    /**
     * Variable to store the value of Sound Horn Remote Start
     */
    private byte mHourMode;

    /**
     * Variable to store the value of Speed Lock Door Enable
     */
    private byte mPamAlertMode;

    /**
     * Variable to store the value of Temperature Unit
     */
    private byte mPamAlertFrontVolume;

    /**
     * Variable to store the value of Language
     */
    private byte mPamAlertRearVolume;

    /**
     * Variable to store the value of Phone Repetition
     */
    private byte mPhoneRepetition;

    /**
     * Variable to store the value of Audio Repetition
     */
    private byte mAudioRepetition;

    /**
     * Variable to store the value of Highway Assist Steering Wheel Vibration
     */
    private byte mHighwayAssistSteeringWheelVibration;

    /**
     * Variable to store the value of Tire fill Alert
     */
    private byte mTireFillAlert;

    /**
     * Variable to store the value of Tire Pressure unit
     */
    private byte mTirePressureUnit;

    /**
     * Variable to store the value of GreetingLightLevel
     */
    private byte mGreetingLightLevel;

    /**
     * Variable to store the value of EPB Maintenance mode
     */
    private byte mEpbMaintenanceMode;

    /**
     * Variable to store the value of AutoParkBrake
     */
    private byte mAutoParkBrake;

    /**
     * Variable to store the value of Navigation repetition
     */
    private byte mNavigationRepetition;


    /**
     * Variable to store the value of Telematic setup acknowledgement
     */
    private byte mTelematicSetupAck;


    /**
     * Variable to store the value of Camera Dynamic Grid.
     */
    private byte mDynamicGrid;


    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public SettingResponseStructure() {

        entryLog();
        mAmbientLightingLevel = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAutoHighBeamEnable = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mBsdEnable = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mConsumptionUnit = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mCorneringEnable = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mDistanceUnit = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mDrlEnable = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mExternalLightSensorLevel = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mGreetingLightsEnable = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mPassiveEntry = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRainSensorLevel = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRemoteDoorUnlock = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mSdw = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mSdwChimeVolume = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mSoundHornLock = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mSoundHornRemoteStart = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mSpeedLockDoorEnable = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mTemperatureUnit = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mLanguage = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHourMode = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mPamAlertMode = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mPamAlertFrontVolume = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mPamAlertRearVolume = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mPhoneRepetition = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAudioRepetition = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHighwayAssistSteeringWheelVibration = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mTireFillAlert = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mTirePressureUnit = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mGreetingLightLevel = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mEpbMaintenanceMode = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAutoParkBrake = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mNavigationRepetition = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAutoFoldMirror = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mDynamicGrid = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;

    }

    /**
     * @brief Parametrized constructor to initialize the variables based on the response.
     * @param data : Data byte array.
     */
    public SettingResponseStructure(byte[] data) {

        entryLog();
        if (data.length == VsmServiceConstants.SETTING_SIZE) {

            mAmbientLightingLevel = data[0];
            mAutoHighBeamEnable = data[1];
            mBsdEnable = data[2];
            mConsumptionUnit = data[3];
            mCorneringEnable = data[4];
            mDistanceUnit = data[5];
            mDrlEnable = data[6];
            mExternalLightSensorLevel = data[7];
            mGreetingLightsEnable = data[8];
            mPassiveEntry = data[9];
            mRainSensorLevel = data[10];
            mRemoteDoorUnlock = data[11];
            mSdw = data[12];
            mSdwChimeVolume = data[13];
            mSoundHornLock = data[14];
            mSoundHornRemoteStart = data[15];
            mSpeedLockDoorEnable = data[16];
            mTemperatureUnit = data[17];
            mLanguage = data[18];
            mHourMode = data[19];
            mPamAlertMode = data[20];
            mPamAlertFrontVolume = data[21];
            mPamAlertRearVolume = data[22];
            mPhoneRepetition = data[23];
            mAudioRepetition = data[24];
            mHighwayAssistSteeringWheelVibration = data[25];
            mTireFillAlert = data[26];
            mTirePressureUnit = data[27];
            mGreetingLightLevel = data[28];
            mEpbMaintenanceMode = data[29];
            mAutoParkBrake = data[30];
        }
        exitLog();

    }

    /**
     * @brief This method is used to set any one telematic data based on type.
     * @param kind : Kind constant.
     * @param data : Telematic data.
     */
    public void setData(int kind, int data) {
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING :
                setAmbientLightingLevel((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS :
                setAutoHighBeamEnable((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT :
                setBsdEnable((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION :
                setConsumptionUnit((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS :
                setCorneringEnable((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE :
                setDistanceUnit((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS :
                setDrlEnable((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY :
                setExternalLightSensorLevel((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS :
                setGreetingLightsEnable((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY :
                setPassiveEntry((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR :
                setRainSensorLevel((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK :
                setRemoteDoorUnlock((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.SDW_SETTING :
                setSdw((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME :
                setSdwChimeVolume((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK :
                setSoundHornLock((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START :
                setSoundHornRemoteStart((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS :
                setSpeedLockDoorEnable((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE :
                setTemperatureUnit((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.LANGUAGE :
                setLanguage((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24 :
                setHourMode((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE :
                setPamAlertMode((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME :
                setPamAlertFrontVolume((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME :
                setPamAlertRearVolume((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION :
                setPhoneRepetition((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.AUDIO_REPETITION :
                setAudioRepetition((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE :
                setAutoParkBrake((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION :
                setNavigationRepetition((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD :
                setAutoFoldMirror((byte) data);
                break;

            case VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID :
                setDynamicGrid((byte) data);
                break;
            default :
                break;
        }
    }

    /**
     * @brief Getter method to get the value of Ambient Light level.
     * @return byte : Value of Ambient Light Level.
     */
    public byte getAmbientLightingLevel() {
        return mAmbientLightingLevel;
    }

    /**
     * @brief Setter method to set the value of Ambient Light level.
     * @param ambientLightingLevel : Value of Ambient Light Level.
     */
    public void setAmbientLightingLevel(byte ambientLightingLevel) {
        this.mAmbientLightingLevel = ambientLightingLevel;
    }

    /**
     * @brief Getter method to get the value of Auto High Beam Enable.
     * @return byte : Value of Auto High Beam Enable.
     */
    public byte getAutoHighBeamEnable() {
        return mAutoHighBeamEnable;
    }

    /**
     * @brief Setter method to set the value of Auto High Beam Enable.
     * @param autoHighBeamEnable : Value of Auto High Beam Enable.
     */
    public void setAutoHighBeamEnable(byte autoHighBeamEnable) {
        this.mAutoHighBeamEnable = autoHighBeamEnable;
    }

    /**
     * @brief Getter method to get the value of Bsd Enable.
     * @return byte : Value of Bsd Enable.
     */
    public byte getBsdEnable() {
        return mBsdEnable;
    }

    /**
     * @brief Setter method to set the value of Bsd Enable.
     * @param bsdEnable : Value of Bsd Enable.
     */
    public void setBsdEnable(byte bsdEnable) {
        this.mBsdEnable = bsdEnable;
    }

    /**
     * @brief Getter method to get the value of Consumption Unit.
     * @return byte : Value of Consumption Unit.
     */
    public byte getConsumptionUnit() {
        return mConsumptionUnit;
    }

    /**
     * @brief Setter method to set the value of Consumption Unit.
     * @param consumptionUnit : Value of Consumption Unit.
     */
    public void setConsumptionUnit(byte consumptionUnit) {
        this.mConsumptionUnit = consumptionUnit;
    }

    /**
     * @brief Getter method to get the value of Cornering Enable.
     * @return byte : Value of Cornering Enable.
     */
    public byte getCorneringEnable() {
        return mCorneringEnable;
    }

    /**
     * @brief Setter method to set the value of Cornering Enable.
     * @param corneringEnable : Value of Cornering Enable.
     */
    public void setCorneringEnable(byte corneringEnable) {
        this.mCorneringEnable = corneringEnable;
    }

    /**
     * @brief Getter method to get the value of Distance Unit.
     * @return byte : Value of Distance Unit.
     */
    public byte getDistanceUnit() {
        return mDistanceUnit;
    }

    /**
     * @brief Setter method to set the value of Distance Unit.
     * @param distanceUnit : Value of Distance Unit.
     */
    public void setDistanceUnit(byte distanceUnit) {
        this.mDistanceUnit = distanceUnit;
    }

    /**
     * @brief Getter method to get the value of Drl Enable.
     * @return byte : Value of Drl Enable.
     */
    public byte getDrlEnable() {
        return mDrlEnable;
    }

    /**
     * @brief Setter method to set the value of Drl Enable.
     * @param drlEnable : Value of Drl Enable.
     */
    public void setDrlEnable(byte drlEnable) {
        this.mDrlEnable = drlEnable;
    }

    /**
     * @brief Getter method to get the value of External Light Sensor Level.
     * @return byte : Value of External Light Sensor Level.
     */
    public byte getExternalLightSensorLevel() {
        return mExternalLightSensorLevel;
    }

    /**
     * @brief Setter method to set the value of External Light Sensor Level.
     * @param externalLightSensorLevel : Value of External Light Sensor Level.
     */
    public void setExternalLightSensorLevel(byte externalLightSensorLevel) {
        this.mExternalLightSensorLevel = externalLightSensorLevel;
    }

    /**
     * @brief Getter method to get the value of Greeting Light Enable.
     * @return byte : Value of Greeting Light Enable.
     */
    public byte getGreetingLightsEnable() {
        return mGreetingLightsEnable;
    }

    /**
     * @brief Setter method to set the value of Greeting Light Enable.
     * @param greetingLightsEnable : Value of Greeting Light Enable.
     */
    public void setGreetingLightsEnable(byte greetingLightsEnable) {
        this.mGreetingLightsEnable = greetingLightsEnable;
    }

    /**
     * @brief Getter method to get the value of Passive Entry.
     * @return byte : Value of Passive Entry.
     */
    public byte getPassiveEntry() {
        return mPassiveEntry;
    }

    /**
     * @brief Setter method to set the value of Passive Entry.
     * @param passiveEntry : Value of Passive Entry.
     */
    public void setPassiveEntry(byte passiveEntry) {
        this.mPassiveEntry = passiveEntry;
    }

    /**
     * @brief Getter method to get the value of Rain Sensor Level.
     * @return byte : Value of Rain Sensor Level.
     */
    public byte getRainSensorLevel() {
        return mRainSensorLevel;
    }

    /**
     * @brief Setter method to set the value of Rain Sensor Level.
     * @param rainSensorLevel : Value of Rain Sensor Level.
     */
    public void setRainSensorLevel(byte rainSensorLevel) {
        this.mRainSensorLevel = rainSensorLevel;
    }


    /**
     * @brief Getter method to get the value of Auto Fold Mirror.
     * @return byte : Value of Auto Fold Mirror.
     */
    public byte getAutoFoldMirror() {
        return mAutoFoldMirror;
    }

    /**
     * @brief Setter method to set the value of Auto Fold Mirror.
     * @param autoFoldMirror : Value of Auto Fold Mirror.
     */
    public void setAutoFoldMirror(byte autoFoldMirror) {
        this.mAutoFoldMirror = autoFoldMirror;
    }



    /**
     * @brief Getter method to get the value of Remote Door Unlock.
     * @return byte : Value of Remote Door Unlock.
     */
    public byte getRemoteDoorUnlock() {
        return mRemoteDoorUnlock;
    }

    /**
     * @brief Setter method to set the value of Remote Door Unlock.
     * @param remoteDoorUnlock : Value of Remote Door Unlock.
     */
    public void setRemoteDoorUnlock(byte remoteDoorUnlock) {
        this.mRemoteDoorUnlock = remoteDoorUnlock;
    }

    /**
     * @brief Getter method to get the value of Sdw.
     * @return byte : Value of Sdw.
     */
    public byte getSdw() {
        return mSdw;
    }

    /**
     * @brief Setter method to set the value of Sdw.
     * @param sdw : Value of Sdw.
     */
    public void setSdw(byte sdw) {
        this.mSdw = sdw;
    }

    /**
     * @brief Getter method to get the value of Sdw Chime Volume.
     * @return byte : Value of Sdw Chime Volume.
     */
    public byte getSdwChimeVolume() {
        return mSdwChimeVolume;
    }

    /**
     * @brief Setter method to set the value of Sdw Chime Volume.
     * @param sdwChimeVolume : Value of Sdw Chime Volume.
     */
    public void setSdwChimeVolume(byte sdwChimeVolume) {
        this.mSdwChimeVolume = sdwChimeVolume;
    }

    /**
     * @brief Getter method to get the value of Sound Horn Lock.
     * @return byte : Value of Sound Horn Lock.
     */
    public byte getSoundHornLock() {
        return mSoundHornLock;
    }

    /**
     * @brief Setter method to set the value of Sound Horn Lock.
     * @param soundHornLock : Value of Sound Horn Lock.
     */
    public void setSoundHornLock(byte soundHornLock) {
        this.mSoundHornLock = soundHornLock;
    }

    /**
     * @brief Getter method to get the value of Sound Horn Remote Star.
     * @return byte : Value of Sound Horn Remote Star.
     */
    public byte getSoundHornRemoteStart() {
        return mSoundHornRemoteStart;
    }

    /**
     * @brief Setter method to set the value of Sound Horn Remote Star.
     * @param soundHornRemoteStart : Value of Sound Horn Remote Star.
     */
    public void setSoundHornRemoteStart(byte soundHornRemoteStart) {
        this.mSoundHornRemoteStart = soundHornRemoteStart;
    }

    /**
     * @brief Getter method to get the value of Speed Lock Door Enable.
     * @return byte : Value of Speed Lock Door Enable.
     */
    public byte getSpeedLockDoorEnable() {
        return mSpeedLockDoorEnable;
    }

    /**
     * @brief Setter method to set the value of Speed Lock Door Enable.
     * @param speedLockDoorEnable : Value of Speed Lock Door Enable.
     */
    public void setSpeedLockDoorEnable(byte speedLockDoorEnable) {
        this.mSpeedLockDoorEnable = speedLockDoorEnable;
    }

    /**
     * @brief Getter method to get the value of Temperature Unit.
     * @return byte : Value of Temperature Unit.
     */
    public byte getTemperatureUnit() {
        return mTemperatureUnit;
    }

    /**
     * @brief Setter method to set the value of Temperature Unit.
     * @param temperatureUnit : Value of Temperature Unit.
     */
    public void setTemperatureUnit(byte temperatureUnit) {
        this.mTemperatureUnit = temperatureUnit;
    }

    /**
     * @brief Getter method to get the value of Language.
     * @return byte : Value of Language.
     */
    public byte getLanguage() {
        return mLanguage;
    }

    /**
     * @brief Setter method to set the value of Language.
     * @param language : Value of Language.
     */
    public void setLanguage(byte language) {
        this.mLanguage = language;
    }

    /**
     * @brief Getter method to get the value of Pam Alert Mode.
     * @return byte : Value of Pam Alert Mode.
     */
    public byte getPamAlertMode() {
        return mPamAlertMode;
    }

    /**
     * @brief Setter method to set the Pam Alert Mode.
     * @param pamAlertMode : Value of Pam Alert Mode.
     */
    public void setPamAlertMode(byte pamAlertMode) {
        this.mPamAlertMode = pamAlertMode;
    }

    /**
     * @brief Getter method to get the value of Hour Mode.
     * @return byte : Value of Hour Mode.
     */
    public byte getHourMode() {
        return mHourMode;
    }

    /**
     * @brief Setter method to set the value of Hour Mode.
     * @param hourMode : Value of Hour Mode.
     */
    public void setHourMode(byte hourMode) {
        this.mHourMode = hourMode;
    }

    /**
     * @brief Getter method to get the value of Pam Alert Front Volume.
     * @return byte : Value of Pam Alert Front Volume.
     */
    public byte getPamAlertFrontVolume() {
        return mPamAlertFrontVolume;
    }

    /**
     * @brief Setter method to set the value of Pam Alert Front Volume.
     * @param pamAlertFrontVolume : Value of Pam Alert Front Volume.
     */
    public void setPamAlertFrontVolume(byte pamAlertFrontVolume) {
        this.mPamAlertFrontVolume = pamAlertFrontVolume;
    }

    /**
     * @brief Getter method to get the value of Pam Alert Rear Volume.
     * @return byte : Value of Pam Alert Rear Volume.
     */
    public byte getPamAlertRearVolume() {
        return mPamAlertRearVolume;
    }

    /**
     * @brief Setter method to set the value of Pam Alert Rear Volume.
     * @param pamAlertRearVolume : Value of Pam Alert Rear Volume.
     */
    public void setPamAlertRearVolume(byte pamAlertRearVolume) {
        this.mPamAlertRearVolume = pamAlertRearVolume;
    }

    /**
     * @brief Getter method to get the value of Greeting Light Level.
     * @return byte : Value of Greeting Light Level.
     */
    public byte getGreetingLightLevel() {
        return mGreetingLightLevel;
    }

    /**
     * @brief Setter method to set the value of Greeting Light Level.
     * @param greetingLightLevel : Value of Greeting Light Level.
     */
    public void setGreetingLightLevel(byte greetingLightLevel) {
        this.mGreetingLightLevel = greetingLightLevel;
    }

    /**
     * @brief Getter method to get the value of Phone Repetition.
     * @return byte : Value of Phone Repetition.
     */
    public byte getPhoneRepetition() {
        return mPhoneRepetition;
    }

    /**
     * @brief Setter method to set the value of Phone Repetition.
     * @param phoneRepetition : Value of Phone Repetition.
     */
    public void setPhoneRepetition(byte phoneRepetition) {
        this.mPhoneRepetition = phoneRepetition;
    }

    /**
     * @brief Getter method to get the value of Audio Repetition.
     * @return byte : Value of Audio Repetition.
     */
    public byte getAudioRepetition() {
        return mAudioRepetition;
    }

    /**
     * @brief Setter method to set the value of Audio Repetition.
     * @param audioRepetition : Value of Audio Repetition.
     */
    public void setAudioRepetition(byte audioRepetition) {
        this.mAudioRepetition = audioRepetition;
    }

    /**
     * @brief Getter method to get the value of  Highway Assist Steering Wheel Vibration.
     * @return byte : Value of  Highway Assist Steering Wheel Vibration.
     */
    public byte getHighwayAssistSteeringWheelVibration() {
        return mHighwayAssistSteeringWheelVibration;
    }


    /**
     * @brief Setter method to set the value of Highway Assist Steering Wheel Vibration.
     * @param highwayAssistSteeringWheelVibration : Value of Highway Assist Steering Wheel Vibration.
     */
    public void setHighwayAssistSteeringWheelVibration(byte highwayAssistSteeringWheelVibration) {
        this.mHighwayAssistSteeringWheelVibration = highwayAssistSteeringWheelVibration;
    }

    /**
     * @brief Getter method to get the value of Tire Fill Alert.
     * @return byte : Value of Tire Fill Alert.
     */
    public byte getTireFillAlert() {
        return mTireFillAlert;
    }


    /**
     * @brief Setter method to set the value of Tire Fill Alert.
     * @param tireFillAlert : Value of Tire Fill Alert.
     */
    public void setTireFillAlert(byte tireFillAlert) {
        this.mTireFillAlert = tireFillAlert;
    }

    /**
     * @brief Getter method to get the value of Tire Pressure Unit.
     * @return byte : Value of Tire Pressure Unit.
     */
    public byte getTirePressureUnit() {
        return mTirePressureUnit;
    }


    /**
     * @brief Setter method to set the value of Tire Pressure Unit.
     * @param tirePressureUnit : Value of Tire Pressure Unit.
     */
    public void setTirePressureUnit(byte tirePressureUnit) {
        this.mTirePressureUnit = tirePressureUnit;
    }

    /**
     * @brief Getter method to get the value of Auto Park Brake.
     * @return byte : Value of Auto Park Brake.
     */
    public byte getAutoParkBrake() {
        return mAutoParkBrake;
    }

    /**
     * @brief Setter method to set the value of Auto Park Brake.
     * @param autoParkBrake : Value of Auto Park Brake.
     */
    public void setAutoParkBrake(byte autoParkBrake) {
        this.mAutoParkBrake = autoParkBrake;
    }

    /**
     * @brief Getter method to get the value of EPB Maintenance mode.
     * @return byte : Value of EPB Maintenance mode.
     */
    public byte getEpbMaintenanceMode() {
        return mEpbMaintenanceMode;
    }

    /**
     * @brief Setter method to set the value of EPB Maintenance mode.
     * @param epbMaintenanceMode : Value of EPB Maintenance mode.
     */
    public void setEpbMaintenanceMode(byte epbMaintenanceMode) {
        this.mEpbMaintenanceMode = epbMaintenanceMode;
    }

    /**
     * @brief Getter method to get the value of navigation repetition.
     * @return byte : Value of navigation repetition.
     */
    public byte getNavigationRepetition() {
        return mNavigationRepetition;
    }

    /**
     * @brief Setter method to set the value of Navigation Repetition.
     * @param navigationRepetition : Value of Navigation Repetition.
     */
    public void setNavigationRepetition(byte navigationRepetition) {
        this.mNavigationRepetition = navigationRepetition;
    }

    /**
     * @brief Getter method to get the value of telematic setup acknowledgement.
     * @return byte : Value of telematic setup acknowledgement.
     */
    public byte getTelematicSetupAck() {
        return mTelematicSetupAck;
    }

    /**
     * @brief Setter method to set the value of telematic setup acknowledgement.
     * @param telematicSetupAck : Value of telematic setup acknowledgement.
     */
    public void setTelematicSetupAck(byte telematicSetupAck) {
        this.mTelematicSetupAck = telematicSetupAck;
    }

    /**
     * @brief Getter method to get the value of Camera Dynamic Grid.
     * @return byte : Camera Dynamic Grid value.
     */
    public byte getCameraDynamicGrid() {
        return mDynamicGrid;
    }

    /**
     * @brief Setter method to set the value  of  of Camera Dynamic Grid.
     * @param dynamicGrid :  Camera Dynamic Grid value.
     */
    public void setDynamicGrid(byte dynamicGrid) {
        this.mDynamicGrid = dynamicGrid;
    }


}
