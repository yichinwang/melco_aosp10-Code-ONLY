/**
 * @file      TelematicSettingReqWl.java
 * @brief     This class is the structure for telematic vehicle setting request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;

/**
 * @brief This class is the structure for telematic vehicle setting request.
 */
public class TelematicSettingReqWl {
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
     * Variable to store the value of Remote Door Unlock
     */
    private byte mRemoteDoorUnlock;

    /**
     * Variable to store the value of Reset TripA
     */
    private byte mResetTripA;

    /**
     * Variable to store the value of Reset TripB
     */
    private byte mResetTripB;

    /**
     * Variable to store the value of Sdw
     */
    private byte mSdw;

    /**
     * Variable to store the value of Sdw Chime Volume
     */
    private byte mSdwChimeVolume;

    /**
     * Variable to store the value of Sound Horn Lock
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
     * Variable to store the value of Hour mode
     */
    private byte mHourMode;

    /**
     * Variable to store the value of Pam Alert Mode
     */
    private byte mPamAlertMode;

    /**
     * Variable to store the value of Pam Chime Volume Front
     */
    private byte mPamChimeVolumeFront;

    /**
     * Variable to store the value of Pam Chime Volume Rear
     */
    private byte mPamChimeVolumeRear;

    /**
     * Variable to store the value of Auto Unlock Door Exit
     */
    private byte mAutoUnlockDoorExit;
    /**
     * Variable to store the value of Flash Light WLock
     */
    private byte mFlashLightWLock;
    /**
     * Variable to store the value of Headlights Off Delay
     */
    private byte mHeadlightsOffDelay;
    /**
     * Variable to store the value of Ldw Intensity
     */
    private byte mLdwIntensity;
    /**
     * Variable to store the value of Sensibility
     */
    private byte mLdwSensibility;
    /**
     * Variable to store the value of Tyre Pressure Unit
     */
    private byte mTyrePressureUnit;

    /**
     * Variable to store the value of Camera Dynamic Grid.
     */
    private byte mDynamicGrid;

    /**
     * Variable to store the value of Camera Dynamic Grid.
     */
    private byte mEcMirrorStatus;

    /**
     * Variable to store the value of HWA Wheel Vib.
     */
    private byte mHwaWhlVib;

    /**
     * Variable to store the value of EPB maintenance mode.
     */
    private byte mEpbMaintenanceMode;

    /**
     * Variable to store the value of Tire fill alert.
     */
    private byte mTireFillAlert;

    /**
     * Variable to store the value of Tyre pressure unit.
     */
    private byte mTyrePressUnit;

    /**
     * Variable to store the value of Greeting Light Level.
     */
    private byte mGreetingLightLevel;

    /**
     * Variable to store the value of Auto Park Brake.
     */
    private byte mAutoParkBrake;

    /**
     * Instance for the traffic sign assist status.
     */
    private byte mTrafficSignAssist;

    /**
     * Variable to store the value of Act_Lane_Mgt
     */
    private byte mActLaneMgt;

    /**
     * Variable to store the value of Act_Lane_Mgt_Strength
     */
    private byte mActLaneMgtStrength;

    /**
     * Variable to store the value of Auto Fold Mirror
     */
    private byte mAutoFoldMirr;

    /**
     * Variable to store the value of Autoshow Off Road
     */
    private byte mAutoShowOffRoad;

    /**
     * Variable to store the value of Backup Camera Delay
     */
    private byte mBackupCamDelay;

    /**
     * Variable to store the value of CallAction
     */
    private byte mCallAction;

    /**
     * Variable to store the value of CallRequest
     */
    private byte mCallRequest;

    /**
     * Variable to store the value of ClearPersonalData
     */
    private byte mClearPersonalData;

    /**
     * Variable to store the value of Consume unit
     */
    private byte mConsumUnit;


    /**
     * Variable to store the value of Drowsy Driver Alert
     */
    private byte mDrowsyDriverAlert;

    /**
     * Variable to store the value of Easy Exit D
     */
    private byte mEasyExitD;

    /**
     * Variable to store the value of Eng Off Pwr Delay
     */
    private byte mEngOffPwrDelay;

    /**
     * Variable to store the value of FL HS Tlm
     */
    private byte mFlHsTlm;

    /**
     * Variable to store the value of FL VS Tlm
     */
    private byte mFlVsTlm;

    /**
     * Variable to store the value of FR HS Tlm
     */
    private byte mFrHsTlm;

    /**
     * Variable to store the value of FR VS Tlm
     */
    private byte mFrVsTlm;

    /**
     * Variable to store the value of FSFCWPlusActivationMode
     */
    private byte mFsfcwPlusActivationMode;

    /**
     * Variable to store the value of FSFCWPlusSetting
     */
    private byte mFsfcwPlusSetting;

    /**
     * Variable to store the value of Forward Camera Guidelines
     */
    private byte mFwrdCamGuidelines;

    /**
     * Variable to store the value of Hands free  Lift gate
     */
    private byte mHandsfreeLiftgate;

    /**
     * Variable to store the value of Headlight Dip
     */
    private byte mHeadlightDip;

    /**
     * Variable to store the value of HeadLight Wipers
     */
    private byte mHeadLightWipers;

    /**
     * Variable to store the value of Hill Start Assist
     */
    private byte mHillStartAssist;

    /**
     * Variable to store the value of HP Unit
     */
    private byte mHpUnit;

    /**
     * Variable to store the value of HSW Tlm
     */
    private byte mHswTlm;

    /**
     * Variable to store the value of Illuminated Approach
     */
    private byte mIlluminatedApproach;


    /**
     * Variable to store the value of IntAccent Light
     */
    private byte mIntAccentLight;


    /**
     * Variable to store the value of Motorized Belt
     */
    private byte mMotorizedBelt;

    /**
     * Variable to store the value of Navigation Repetition
     */
    private byte mNavigationRepetition;

    /**
     * Variable to store the value of New Spd Zone Ind
     */
    private byte mNewSpdZoneInd;

    /**
     * Variable to store the value of Night Vision
     */
    private byte mNightVision;

    /**
     * Variable to store the value of Paddle Shifter
     */
    private byte mPaddleShifter;

    /**
     * Variable to store the value of Ped EM Brk Warn Act
     */
    private byte mPedEmBrkWarnAct;

    /**
     * Variable to store the value of Phone Repetition
     */
    private byte mPhoneRepetition;

    /**
     * Variable to store the value of PLG Alert
     */
    private byte mPlgAlert;

    /**
     * Variable to store the value of Privacy Mode
     */
    private byte mPrivacyMode;

    /**
     * Variable to store the value of Proximity WU
     */
    private byte mProximityWu;

    /**
     * Variable to store the value of Ready To Drive
     */
    private byte mRdyToDrive;

    /**
     * Variable to store the value of Rear Brk Asst
     */
    private byte mRearBrkAsst;

    /**
     * Variable to store the value of RemStNrmlStEnbl
     */
    private byte mRemStNrmlStEnbl;

    /**
     * Variable to store the value of Restore App
     */
    private byte mRestoreApp;

    /**
     * Variable to store the value of Restore Default Setting
     */
    private byte mRestoreDefaultSetting;

    /**
     * Variable to store the value of RKE Memory Link Enable
     */
    private byte mRkeMemoryLinkEnable;

    /**
     * Variable to store the value of Speed Unit
     */
    private byte mSpeedUnit;

    /**
     * Variable to store the value of Steer Direct Lights
     */
    private byte mSteerDirectLghts;

    /**
     * Variable to store the value of Steer Feel
     */
    private byte mSteerFeel;

    /**
     * Variable to store the value of Susp Auto Ent Ext
     */
    private byte mSuspAutoEntExt;

    /**
     * Variable to store the value of Susp Aux Mode
     */
    private byte mSuspAuxMode;

    /**
     * Variable to store the value of Susp Display Message
     */
    private byte mSuspDispMessage;

    /**
     * Variable to store the value of Susp Tire Jack
     */
    private byte mSuspTireJack;

    /**
     * Variable to store the value of SVC Delay
     */
    private byte mSvcDelay;

    /**
     * Variable to store the value of SVC Guidelines
     */
    private byte mSvcGuidelines;



    /**
     * Variable to store the value of Theft Alarm Notification
     */
    private byte mTheftAlarmNotification;

    /**
     * Variable to store the value of ThirdRowPWRLKT
     */
    private byte mThirdRowPwRlkt;

    /**
     * Variable to store the value of Tilt Mirror Rev
     */
    private byte mTiltMirrRev;

    /**
     * Variable to store the value of Torque Unit
     */
    private byte mTorqueUnit;

    /**
     * Variable to store the value of Traffic Sign Info
     */
    private byte mTrafficSignInfo;

    /**
     * Variable to store the value of Traffic Sign Warn
     */
    private byte mTrafficSignWarn;

    /**
     * Variable to store the value of Trail Name
     */
    private byte mTrailName;

    /**
     * Variable to store the value of Virtual Wall
     */
    private byte mVirtualWall;

    /**
     * Variable to store the value of WiFi
     */
    private byte mWiFi;

    /**
     * Variable to store the value of Windows With Fob
     */
    private byte mWindowsWithFob;


    /**
     * Variable to store the value of TSREnable
     */
    private byte mTsrEnable;

    /**
     * Variable to store the value of EV Consumption Unit
     */
    private byte mEvConsumptionUnit;

    /**
     * Variable to store the value of Power Level
     */
    private byte mPowerLevel;

    /**
     * Variable to store the value of Profile Number
     */
    private byte mProfileNumber;

    /**
     * Variable to store the value of Profile Save Recall
     */
    private byte mProfileSaveRecall;

    /**
     * Default Constructor.
     */
    public TelematicSettingReqWl() {

        entryLog();
        mAmbientLightingLevel = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mAutoHighBeamEnable = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mBsdEnable = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mConsumptionUnit = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mCorneringEnable = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mDistanceUnit = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mDrlEnable = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mExternalLightSensorLevel = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mGreetingLightsEnable = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mPassiveEntry = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mRainSensorLevel = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mRemoteDoorUnlock = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mResetTripB = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mResetTripA = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mSdw = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mSdwChimeVolume = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mSoundHornLock = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mSoundHornRemoteStart = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mSpeedLockDoorEnable = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mTemperatureUnit = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mLanguage = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mHourMode = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mPamAlertMode = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mPamChimeVolumeFront = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mPamChimeVolumeRear = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mAutoUnlockDoorExit = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mFlashLightWLock = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mHeadlightsOffDelay = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mLdwIntensity = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mLdwSensibility = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mTyrePressureUnit = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mEcMirrorStatus = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mHwaWhlVib = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mEpbMaintenanceMode = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mTireFillAlert = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mTyrePressUnit = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mGreetingLightLevel = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mAutoParkBrake = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mEvConsumptionUnit = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mPowerLevel = VsmServiceConstants.DEFAULT_BYTE_VALUE;
        mAmbientLightingLevel = 0x00;
        mAutoHighBeamEnable = 0x00;
        mBsdEnable = 0x00;
        mConsumptionUnit = 0x00;
        mCorneringEnable = 0x00;
        mDistanceUnit = 0x00;
        mDrlEnable = 0x00;
        mExternalLightSensorLevel = 0x00;
        mGreetingLightsEnable = 0x00;
        mPassiveEntry = 0x0;
        mRainSensorLevel = 0x0;
        mRemoteDoorUnlock = 0x0;
        mResetTripB = 0x0;
        mResetTripA = 0x0;
        mSdw = 0x0;
        mSdwChimeVolume = 0x0;
        mSoundHornLock = 0x0;
        mSoundHornRemoteStart = 0x0;
        mSpeedLockDoorEnable = 0x0;
        mTemperatureUnit = 0x0;
        mLanguage = 0x0;
        mAutoUnlockDoorExit = 0x0;
        mFlashLightWLock = 0x0;
        mHeadlightsOffDelay = 0x0;
        mLdwIntensity = 0x0;
        mLdwSensibility = 0x0;
        mTyrePressureUnit = 0x0;
        mDynamicGrid = 0x1;
        mGreetingLightLevel = 0x0;
        mAutoParkBrake = 0x0;
        mEvConsumptionUnit = 0x0;
        mPowerLevel = 0x0;
        exitLog();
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
     * @param  ambientLightingLevel : Value of Ambient Light Level.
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
     * @param  autoHighBeamEnable : Value of Auto High Beam Enable.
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
     * @param  bsdEnable : Value of Bsd Enable.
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
     * @param  consumptionUnit : Value of Consumption Unit.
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
     * @param  corneringEnable : Value of Cornering Enable.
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
     * @param  distanceUnit : Value of Distance Unit.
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
     * @param  drlEnable : Value of Drl Enable.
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
     * @param  externalLightSensorLevel : Value of External Light Sensor Level.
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
     * @param  greetingLightsEnable : Value of Greeting Light Enable.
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
     * @param  passiveEntry : Value of Passive Entry.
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
     * @param  rainSensorLevel : Value of Rain Sensor Level.
     */
    public void setRainSensorLevel(byte rainSensorLevel) {
        this.mRainSensorLevel = rainSensorLevel;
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
     * @param  remoteDoorUnlock : Value of Remote Door Unlock.
     */
    public void setRemoteDoorUnlock(byte remoteDoorUnlock) {
        this.mRemoteDoorUnlock = remoteDoorUnlock;
    }

    /**
     * @brief Getter method to get the value of Reset Trip A.
     * @return byte : Value of Reset Trip A.
     */
    public byte getResetTripA() {
        return mResetTripA;
    }

    /**
     * @brief Setter method to set the value of Reset Trip A.
     * @param  resetTripA : Value of Reset Trip A.
     */
    public void setResetTripA(byte resetTripA) {
        this.mResetTripA = resetTripA;
    }

    /**
     * @brief Getter method to get the value of Reset Trip B.
     * @return byte : Value of Reset Trip B.
     */
    public byte getResetTripB() {
        return mResetTripB;
    }

    /**
     * @brief Setter method to set the value of Reset Trip B.
     * @param  resetTripB : Value of Reset Trip B.
     */
    public void setResetTripB(byte resetTripB) {
        this.mResetTripB = resetTripB;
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
     * @param  sdw : Value of Sdw.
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
     * @param  sdwChimeVolume : Value of Sdw Chime Volume.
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
     * @param  soundHornLock : Value of Sound Horn Lock.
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
     * @param  soundHornRemoteStart : Value of Sound Horn Remote Star.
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
     * @param  speedLockDoorEnable : Value of Speed Lock Door Enable.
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
     * @param  temperatureUnit : Value of Temperature Unit.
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
     * @param  language : Value of Language.
     */
    public void setLanguage(byte language) {
        this.mLanguage = language;
    }

    /**
     * @brief Getter method to get the value of Auto Unlock Door Exit.
     * @return byte : Auto Unlock Door Exit value.
     */
    public byte getAutoUnlockDoorExit() {
        return mAutoUnlockDoorExit;
    }

    /**
     * @brief Setter method to set the value of Auto Unlock Door Exit.
     * @param autoUnlockDoorExit : Auto Unlock Door Exit value.
     */
    public void setAutoUnlockDoorExit(byte autoUnlockDoorExit) {
        this.mAutoUnlockDoorExit = autoUnlockDoorExit;
    }

    /**
     * @brief Getter method to get the value of Flash Light WLock.
     * @return byte : Flash Light WLock value.
     */
    public byte getFlashLightWLock() {
        return mFlashLightWLock;
    }

    /**
     * @brief Setter method to set the value of Flash Light WLock.
     * @param flashLightWLock : flash Light WLock Exit value.
     */
    public void setFlashLightWLock(byte flashLightWLock) {
        this.mFlashLightWLock = flashLightWLock;
    }

    /**
     * @brief Getter method to get the value of Headlights Off Delay.
     * @return byte : Headlights Off Delay value.
     */
    public byte getHeadlightsOffDelay() {
        return mHeadlightsOffDelay;
    }

    /**
     * @brief Setter method to set the value of Headlights Off Delay.
     * @param headlightsOffDelay : Headlights Off Delay Exit value.
     */
    public void setHeadlightsOffDelay(byte headlightsOffDelay) {
        this.mHeadlightsOffDelay = headlightsOffDelay;
    }

    /**
     * @brief Getter method to get the value of Ldw Intensity.
     * @return byte :Ldw  Intensity value.
     */
    public byte getLdwIntensity() {
        return mLdwIntensity;
    }

    /**
     * @brief Setter method to set the value of Ldw Intensity.
     * @param ldwIntensity : Ldw Intensity value.
     */
    public void setLdwIntensity(byte ldwIntensity) {
        this.mLdwIntensity = ldwIntensity;
    }

    /**
     * @brief Getter method to get the value of Ldw Sensibility.
     * @return byte :Ldw  Sensibility value.
     */
    public byte getLdwSensibility() {
        return mLdwSensibility;
    }

    /**
     * @brief Setter method to set the value of Ldw Sensibility.
     * @param ldwSensibility : Ldw Sensibility value.
     */
    public void setLdwSensibility(byte ldwSensibility) {
        this.mLdwSensibility = ldwSensibility;
    }

    /**
     * @brief Getter method to get the value of Tyre Pressure Unit.
     * @return byte :Ldw  Tyre Pressure Unit value.
     */
    public byte getTyrePressureUnit() {
        return mTyrePressureUnit;
    }

    /**
     * @brief Setter method to set the value of Tyre Pressure Unit.
     * @param tyrePressureUnit : Tyre Pressure Unit value.
     */
    public void setTyrePressureUnit(byte tyrePressureUnit) {
        this.mTyrePressureUnit = tyrePressureUnit;
    }

    /**
     * @brief Getter method to get the value of Hour Mode.
     * @return byte : Hour Mode value.
     */
    public byte getHourMode() {
        return mHourMode;
    }

    /**
     * @brief Setter method to set the value of Hour Mode.
     * @param hourMode : Hour Mode value.
     */
    public void setHourMode(byte hourMode) {
        this.mHourMode = hourMode;
    }

    /**
     * @brief Getter method to get the value of Pam Alert Mode.
     * @return byte : Pam Alert Mode value.
     */
    public byte getPamAlertMode() {
        return mPamAlertMode;
    }

    /**
     * @brief Setter method to set the value of Pam Alert Mode.
     * @param pamAlertMode : Pam Alert Mode value.
     */
    public void setPamAlertMode(byte pamAlertMode) {
        this.mPamAlertMode = pamAlertMode;
    }

    /**
     * @brief Getter method to get the value of Pam Chime Volume Front.
     * @return byte : Pam Chime Volume Front value.
     */
    public byte getPamChimeVolumeFront() {
        return mPamChimeVolumeFront;
    }

    /**
     * @brief Setter method to set the value of Pam Chime Volume Front.
     * @param pamChimeVolumeFront : Pam Chime Volume Front value.
     */
    public void setPamChimeVolumeFront(byte pamChimeVolumeFront) {
        this.mPamChimeVolumeFront = pamChimeVolumeFront;
    }

    /**
     * @brief Getter method to get the value of Pam Chime Volume Rear.
     * @return byte : Pam Chime Volume Rear value.
     */
    public byte getPamChimeVolumeRear() {
        return mPamChimeVolumeRear;
    }

    /**
     * @brief Setter method to set the value of Pam Chime Volume Rear.
     * @param pamChimeVolumeRear : Pam Chime Volume Rear value.
     */
    public void setPamChimeVolumeRear(byte pamChimeVolumeRear) {
        this.mPamChimeVolumeRear = pamChimeVolumeRear;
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


    /**
     * @brief Getter method to get the value of ActLaneMgt.
     * @return byte : ActLaneMgt.
     */
    public byte getActLaneMgt() {
        return mActLaneMgt;
    }

    /**
     * @brief Setter method to set the value of ActLaneMgt.
     * @param actLaneMgt :  ActLaneMgt.
     */
    public void setActLaneMgt(byte actLaneMgt) {
        this.mActLaneMgt = actLaneMgt;
    }

    /**
     * @brief Getter method to get the value of ActLaneMgt Strength.
     * @return byte : ActLaneMgt Strength.
     */
    public byte getActLaneMgtStrength() {
        return mActLaneMgtStrength;
    }

    /**
     * @brief Setter method to set the value of Auto Fold Mirror Strength.
     * @param actLaneMgtStrength :  ActLaneMgt Strength.
     */
    public void setActLaneMgtStrength(byte actLaneMgtStrength) {
        this.mActLaneMgtStrength = actLaneMgtStrength;
    }

    /**
     * @brief Getter method to get the value of Auto Fold Mirror.
     * @return byte : Auto Fold Mirror.
     */
    public byte getAutoFoldMirr() {
        return mAutoFoldMirr;
    }

    /**
     * @brief SSetter method to set the value of Auto Fold Mirror.
     * @param autoFoldMirr :  Auto Fold Mirror.
     */
    public void setAutoFoldMirr(byte autoFoldMirr) {
        this.mAutoFoldMirr = autoFoldMirr;
    }

    /**
     * @brief  Getter method to get the value of  Auto Show OffRoad.
     * @return byte : Auto Show OffRoad.
     */
    public byte getAutoShowOffRoad() {
        return mAutoShowOffRoad;
    }

    /**
     * @brief Setter method to set the value of Auto Show OffRoad.
     * @param autoShowOffRoad :  Auto Show OffRoad.
     */
    public void setAutoShowOffRoad(byte autoShowOffRoad) {
        this.mAutoShowOffRoad = autoShowOffRoad;
    }

    /**
     * @brief  Getter method to get the value of Backup Camera Delay.
     * @return byte : Backup Camera Delay.
     */
    public byte getBackupCamDelay() {
        return mBackupCamDelay;
    }

    /**
     * @brief Setter method to set the value of Backup Camera Delay.
     * @param backupCamDelay :  Backup Camera Delay.
     */
    public void setBackupCamDelay(byte backupCamDelay) {
        this.mBackupCamDelay = backupCamDelay;
    }

    /**
     * @brief  Getter method to get the value of Call Action.
     * @return byte : Call Action.
     */
    public byte getCallAction() {
        return mCallAction;
    }

    /**
     * @brief Setter method to set the value of Call Action.
     * @param callAction :  Call Action.
     */
    public void setCallAction(byte callAction) {
        this.mCallAction = callAction;
    }

    /**
     * @brief  Getter method to get the value of Call Request.
     * @return byte : Call Request.
     */
    public byte getCallRequest() {
        return mCallRequest;
    }

    /**
     * @brief Setter method to set the value of Call Request.
     * @param callRequest :  Call Request.
     */
    public void setCallRequest(byte callRequest) {
        this.mCallRequest = callRequest;
    }

    /**
     * @brief  Getter method to get the value of Clear Personal Data.
     * @return byte :Clear Personal Data.
     */
    public byte getClearPersonalData() {
        return mClearPersonalData;
    }

    /**
     * @brief Setter method to set the value of Clear Personal Data.
     * @param clearPersonalData : Clear Personal Data.
     */
    public void setClearPersonalData(byte clearPersonalData) {
        this.mClearPersonalData = clearPersonalData;
    }

    /**
     * @brief  Getter method to get the value of Consume Unit.
     * @return byte : Consume Unit.
     */
    public byte getConsumUnit() {
        return mConsumUnit;
    }

    /**
     * @brief Setter method to set the value of Consume Unit.
     * @param consumUnit :  Consume Unit.
     */
    public void setConsumUnit(byte consumUnit) {
        this.mConsumUnit = consumUnit;
    }

    /**
     * @brief  Getter method to get the value of DrowsyDriver Alert.
     * @return byte : DrowsyDriver Alert.
     */
    public byte getDrowsyDriverAlert() {
        return mDrowsyDriverAlert;
    }

    /**
     * @brief Setter method to set the value of DrowsyDriver Alert.
     * @param drowsyDriverAlert :  DrowsyDriver Alert.
     */
    public void setDrowsyDriverAlert(byte drowsyDriverAlert) {
        this.mDrowsyDriverAlert = drowsyDriverAlert;
    }

    /**
     * @brief  Getter method to get the value of Easy ExitD.
     * @return byte : Easy ExitD.
     */
    public byte getEasyExitD() {
        return mEasyExitD;
    }

    /**
     * @brief Setter method to set the value of Easy ExitD.
     */
    public void setEasyExitD(byte easyExit) {
        this.mEasyExitD = easyExit;
    }


    /**
     * @brief  Getter method to get the value of Eng OffPwr Delay.
     * @return byte : Eng OffPwr Delay.
     */
    public byte getEngOffPwrDelay() {
        return mEngOffPwrDelay;
    }

    /**
     * @brief Setter method to set the value of Eng OffPwr Delay.
     * @param engOffPwrDelay :  Eng OffPwr Delay.
     */
    public void setEngOffPwrDelay(byte engOffPwrDelay) {
        this.mEngOffPwrDelay = engOffPwrDelay;
    }


    /**
     * @brief  Getter method to get the value of FL HS Tlm.
     * @return byte : FL HS Tlm.
     */
    public byte getFlHsTlm() {
        return mFlHsTlm;
    }

    /**
     * @brief Setter method to set the value FL HS Tlm.
     * @param flHsTlm :  FLHSTlm.
     */
    public void setFlHsTlm(byte flHsTlm) {
        this.mFlHsTlm = flHsTlm;
    }

    /**
     * @brief  Getter method to get the value of FL VS Tlm.
     * @return byte : FL VS Tlm.
     */
    public byte getFlVsTlm() {
        return mFlVsTlm;
    }

    /**
     * @brief Setter method to set the value FL VS Tlm.
     * @param flVsTlm :  FLVSTlm.
     */
    public void setFlVsTlm(byte flVsTlm) {
        this.mFlVsTlm = flVsTlm;
    }

    /**
     * @brief  Getter method to get the value of FL HS Tlm.
     * @return byte : FL HS Tlm.
     */
    public byte getFrHsTlm() {
        return mFrHsTlm;
    }

    /**
     * @brief Setter method to set the value FR HS Tlm.
     * @param frHsTlm :  FRHSTlm.
     */
    public void setFrHsTlm(byte frHsTlm) {
        this.mFrHsTlm = frHsTlm;
    }

    /**
     * @brief  Getter method to get the value of FR VS Tlm.
     * @return byte : FR VS Tlm.
     */
    public byte getFrVsTlm() {
        return mFrVsTlm;
    }

    /**
     * @brief Setter method to set the value FR VS Tlm.
     * @param frVsTlm :  FRVSTlm.
     */
    public void setFrVsTlm(byte frVsTlm) {
        this.mFrVsTlm = frVsTlm;
    }

    /**
     * @brief  Getter method to get the value of Fwrd Camera Guidelines.
     * @return byte : Fwrd Camera Guidelines.
     */
    public byte getFwrdCamGuidelines() {
        return mFwrdCamGuidelines;
    }

    /**
     * @brief Setter method to set the value of Fwrd Camera Guidelines.
     * @param fwrdCamGuidelines :  Fwrd Camera Guidelines.
     */
    public void setFwrdCamGuidelines(byte fwrdCamGuidelines) {
        this.mFwrdCamGuidelines = fwrdCamGuidelines;
    }

    /**
     * @brief  Getter method to get the value of Handsfree Lift gate.
     * @return byte : Hands free Lift gate.
     */
    public byte getHandsfreeLiftgate() {
        return mHandsfreeLiftgate;
    }

    /**
     * @brief Setter method to set the value of Hands free Lift gate.
     * @param handsfreeLiftgate :  Hands free Lift gate.
     */
    public void setHandsfreeLiftgate(byte handsfreeLiftgate) {
        this.mHandsfreeLiftgate = handsfreeLiftgate;
    }

    /**
     * @brief  Getter method to get the value of Head light Dip.
     * @return byte : Head light Dip.
     */
    public byte getHeadlightDip() {
        return mHeadlightDip;
    }

    /**
     * @brief Setter method to set the value of Head light Dip.
     * @param headlightDip :  Head light Dip.
     */
    public void setHeadlightDip(byte headlightDip) {
        this.mHeadlightDip = headlightDip;
    }

    /**
     * @brief  Getter method to get the value of HeadLight Wipers.
     * @return byte : HeadLight Wipers.
     */
    public byte getHeadLightWipers() {
        return mHeadLightWipers;
    }

    /**
     * @brief Setter method to set the value of HeadLight Wipers.
     * @param headLightWipers :  HeadLight Wipers.
     */
    public void setHeadLightWipers(byte headLightWipers) {
        this.mHeadLightWipers = headLightWipers;
    }

    /**
     * @brief  Getter method to get the value of Hill Start Assist.
     * @return byte : Hill Start Assist.
     */
    public byte getHillStartAssist() {
        return mHillStartAssist;
    }

    /**
     * @brief Setter method to set the value of Hill Start Assist.
     * @param hillStartAssist :  Hill Start Assist.
     */
    public void setHillStartAssist(byte hillStartAssist) {
        this.mHillStartAssist = hillStartAssist;
    }

    /**
     * @brief  Getter method to get the value of HP Unit.
     * @return byte : HP Unit.
     */
    public byte getHpUnit() {
        return mHpUnit;
    }

    /**
     * @brief Setter method to set the value of HP Unit.
     * @param hPUnit :  HP Unit.
     */
    public void setHpUnit(byte hPUnit) {
        this.mHpUnit = hPUnit;
    }

    /**
     * @brief  Getter method to get the value of HSWTlm.
     * @return byte : HSWTlm.
     */
    public byte getHswTlm() {
        return mHswTlm;
    }

    /**
     * @brief Setter method to set the value of HSWTlm.
     * @param hSwTlm :  HSWTlm.
     */
    public void setHwTlm(byte hSwTlm) {
        this.mHswTlm = hSwTlm;
    }

    /**
     * @brief  Getter method to get the value of Auto Fold Mirror.
     * @return byte : Greeting ActLaneMgt Strength.
     */
    public byte getIlluminatedApproach() {
        return mIlluminatedApproach;
    }

    /**
     * @brief Setter method to set the value of Illuminated Approach.
     * @param illuminatedApproach :  Illuminated Approach.
     */
    public void setIlluminatedApproach(byte illuminatedApproach) {
        this.mIlluminatedApproach = illuminatedApproach;
    }

    /**
     * @brief  Getter method to get the value of IntAccent Light.
     * @return byte : IntAccent Light.
     */
    public byte getIntAccentLight() {
        return mIntAccentLight;
    }

    /**
     * @brief Setter method to set the value of IntAccent Light.
     * @param intAccentLight :  IntAccent Light.
     */
    public void setIntAccentLight(byte intAccentLight) {
        this.mIntAccentLight = intAccentLight;
    }

    /**
     * @brief  Getter method to get the value of Motorized Belt
     * @return byte : Motorized Belt
     */
    public byte getMotorizedBelt() {
        return mMotorizedBelt;
    }

    /**
     * @brief Setter method to set the value of Motorized Belt.
     * @param motorizedBelt :  Motorized Belt.
     */
    public void setMotorizedBelt(byte motorizedBelt) {
        this.mMotorizedBelt = motorizedBelt;
    }

    /**
     * @brief  Getter method to get the value of Navigation Repetition.
     * @return byte : Navigation Repetition.
     */
    public byte getNavigationRepetition() {
        return mNavigationRepetition;
    }

    /**
     * @brief Setter method to set the value of Navigation Repetition.
     * @param navigationRepetition :  Navigation Repetition.
     */
    public void setNavigationRepetition(byte navigationRepetition) {
        this.mNavigationRepetition = navigationRepetition;
    }

    /**
     * @brief  Getter method to get the value of New Spd ZoneInd.
     * @return byte :  New Spd ZoneInd.
     */
    public byte getNewSpdZoneInd() {
        return mNewSpdZoneInd;
    }

    /**
     * @brief Setter method to set the value of  New Spd ZoneInd.
     * @param newSpdZoneInd :   New Spd ZoneInd.
     */
    public void setNewSpdZoneInd(byte newSpdZoneInd) {
        this.mNewSpdZoneInd = newSpdZoneInd;
    }

    /**
     * @brief  Getter method to get the value of Night Vision.
     * @return byte : Night Vision.
     */
    public byte getNightVision() {
        return mNightVision;
    }

    /**
     * @brief Setter method to set the value of Night Vision.
     * @param nightVision :  Night Vision.
     */
    public void setNightVision(byte nightVision) {
        this.mNightVision = nightVision;
    }

    /**
     * @brief  Getter method to get the value of Paddle Shifter.
     * @return byte : Paddle Shifter.
     */
    public byte getPaddleShifter() {
        return mPaddleShifter;
    }

    /**
     * @brief Setter method to set the value of Paddle Shifter.
     * @param paddleShifter :  Paddle Shifter.
     */
    public void setPaddleShifter(byte paddleShifter) {
        this.mPaddleShifter = paddleShifter;
    }

    /**
     * @brief  Getter method to get the value of PedEMBrkWarnAct.
     * @return byte : PedEMBrkWarnAct.
     */
    public byte getPedEmBrkWarnAct() {
        return mPedEmBrkWarnAct;
    }

    /**
     * @brief Setter method to set the value of PedEMBrkWarnAct.
     * @param pedEmBrkWarnAct :  PedEMBrkWarnAct.
     */
    public void setPedEmBrkWarnAct(byte pedEmBrkWarnAct) {
        this.mPedEmBrkWarnAct = pedEmBrkWarnAct;
    }

    /**
     * @brief  Getter method to get the value of Phone Repetition.
     * @return byte : Phone Repetition.
     */
    public byte getPhoneRepetition() {
        return mPhoneRepetition;
    }

    /**
     * @brief Setter method to set the value of Phone Repetition.
     * @param phoneRepetition :  Phone Repetition.
     */
    public void setPhoneRepetition(byte phoneRepetition) {
        this.mPhoneRepetition = phoneRepetition;
    }

    /**
     * @brief  Getter method to get the value of PLGAlert.
     * @return byte : PLG Alert.
     */
    public byte getPlgAlert() {
        return mPlgAlert;
    }

    /**
     * @brief Setter method to set the value of PLG Alert.
     * @param plgAlert :  PLG Alert.
     */
    public void setPlgAlert(byte plgAlert) {
        this.mPlgAlert = plgAlert;
    }

    /**
     * @brief  Getter method to get the value of Privacy Mode.
     * @return byte : Privacy Mode.
     */
    public byte getPrivacyMode() {
        return mPrivacyMode;
    }

    /**
     * @brief Setter method to set the value of Privacy Mode.
     * @param privacyMode :  Privacy Mode.
     */
    public void setPrivacyMode(byte privacyMode) {
        this.mPrivacyMode = privacyMode;
    }

    /**
     * @brief  Getter method to get the value of Proximity WU.
     * @return byte : Proximity WU.
     */
    public byte getProximityWu() {
        return mProximityWu;
    }

    /**
     * @brief Setter method to set the value of Proximity WU.
     * @param proximityWu :  Proximity WU.
     */
    public void setProximityWu(byte proximityWu) {
        this.mProximityWu = proximityWu;
    }

    /**
     * @brief  Getter method to get the value of Ready To Drive.
     * @return byte : Ready To Drive.
     */
    public byte getRdyToDrive() {
        return mRdyToDrive;
    }

    /**
     * @brief Setter method to set the value of Ready To Drive.
     * @param rdyToDrive :  Ready To Drive.
     */
    public void setRdyToDrive(byte rdyToDrive) {
        this.mRdyToDrive = rdyToDrive;
    }

    /**
     * @brief  Getter method to get the value of Rear Brk Asst.
     * @return byte : Rear Brk Asst.
     */
    public byte getRearBrkAsst() {
        return mRearBrkAsst;
    }

    /**
     * @brief Setter method to set the value of Rear Brk Asst.
     * @param rearBrkAsst :  Rear Brk Asst.
     */
    public void setRearBrkAsst(byte rearBrkAsst) {
        this.mRearBrkAsst = rearBrkAsst;
    }

    /**
     * @brief  Getter method to get the value of RemStNrmlStEnbl.
     * @return byte : RemStNrmlStEnbl.
     */
    public byte getRemStNrmlStEnbl() {
        return mRemStNrmlStEnbl;
    }

    /**
     * @brief Setter method to set the value of RemStNrmlStEnbl.
     * @param remStNrmlStEnbl :  RemStNrmlStEnbl.
     */
    public void setRemStNrmlStEnbl(byte remStNrmlStEnbl) {
        this.mRemStNrmlStEnbl = remStNrmlStEnbl;
    }

    /**
     * @brief  Getter method to get the value of Restore App.
     * @return byte : RestoreApp.
     */
    public byte getRestoreApp() {
        return mRestoreApp;
    }

    /**
     * @brief Setter method to set the value of Restore App.
     * @param restoreApp :  Restore App.
     */
    public void setRestoreApp(byte restoreApp) {
        this.mRestoreApp = restoreApp;
    }

    /**
     * @brief  Getter method to get the value of Restore Default Setting.
     * @return byte : Restore Default Setting..
     */
    public byte getRestoreDefaultSetting() {
        return mRestoreDefaultSetting;
    }

    /**
     * @brief Setter method to set the value of Restore Default Setting.
     * @param restoreDefaultSetting :  Restore Default Setting.
     */
    public void setRestoreDefaultSetting(byte restoreDefaultSetting) {
        this.mRestoreDefaultSetting = restoreDefaultSetting;
    }

    /**
     * @brief  Getter method to get the value of RKE Memory Link Enable.
     * @return byte : RKE Memory Link Enable.
     */
    public byte getRkeMemoryLinkEnable() {
        return mRkeMemoryLinkEnable;
    }

    /**
     * @brief Setter method to set the value of RKE Memory Link Enable.
     * @param rkeMemoryLinkEnable :  RKE Memory Link Enable.
     */
    public void setRkeMemoryLinkEnable(byte rkeMemoryLinkEnable) {
        this.mRkeMemoryLinkEnable = rkeMemoryLinkEnable;
    }

    /**
     * @brief  Getter method to get the value of Speed Unit.
     * @return byte : Speed Unit.
     */
    public byte getSpeedUnit() {
        return mSpeedUnit;
    }

    /**
     * @brief Setter method to set the value of Speed Unit.
     * @param speedUnit :  Speed Unit.
     */
    public void setSpeedUnit(byte speedUnit) {
        this.mSpeedUnit = speedUnit;
    }

    /**
     * @brief  Getter method to get the value of Steer Direct Lights.
     * @return byte : Steer Direct Lights..
     */
    public byte getSteerDirectLghts() {
        return mSteerDirectLghts;
    }

    /**
     * @brief Setter method to set the value of Steer Direct Lights.
     * @param steerDirectLghts :  Steer Direct Lights.
     */
    public void setSteerDirectLghts(byte steerDirectLghts) {
        this.mSteerDirectLghts = steerDirectLghts;
    }

    /**
     * @brief  Getter method to get the value of Steer Feel.
     * @return byte : Steer Feel.
     */
    public byte getSteerFeel() {
        return mSteerFeel;
    }

    /**
     * @brief Setter method to set the value of Steer Feel.
     * @param steerFeel : Steer Feel.
     */
    public void setSteerFeel(byte steerFeel) {
        this.mSteerFeel = steerFeel;
    }

    /**
     * @brief  Getter method to get the value of Susp Auto EntExt.
     * @return byte : Susp Auto EntExt.
     */
    public byte getSuspAutoEntExt() {
        return mSuspAutoEntExt;
    }

    /**
     * @brief Setter method to set the value of Susp Auto EntExt.
     * @param suspAutoEntExt :  Susp Auto EntExt.
     */
    public void setSuspAutoEntExt(byte suspAutoEntExt) {
        this.mSuspAutoEntExt = suspAutoEntExt;
    }

    /**
     * @brief  Getter method to get the value of Susp AuxMode.
     * @return byte : Susp AuxMode.
     */
    public byte getSuspAuxMode() {
        return mSuspAuxMode;
    }

    /**
     * @brief Setter method to set the value of Susp AuxMode.
     * @param suspAuxMode :  Susp AuxMode.
     */
    public void setSuspAuxMode(byte suspAuxMode) {
        this.mSuspAuxMode = suspAuxMode;
    }

    /**
     * @brief  Getter method to get the value of SuspDisp Message.
     * @return byte : SuspDisp Message.
     */
    public byte getSuspDispMessage() {
        return mSuspDispMessage;
    }

    /**
     * @brief Setter method to set the value of SuspDisp Message.
     * @param suspDispMessage :  SuspDisp Message.
     */
    public void setSuspDispMessage(byte suspDispMessage) {
        this.mSuspDispMessage = suspDispMessage;
    }

    /**
     * @brief  Getter method to get the value of Susp Tire Jack.
     * @return byte : Susp Tire Jack.
     */
    public byte getSuspTireJack() {
        return mSuspTireJack;
    }

    /**
     * @brief Setter method to set the value of Susp Tire Jack.
     * @param suspTireJack :  Susp Tire Jack.
     */
    public void setSuspTireJack(byte suspTireJack) {
        this.mSuspTireJack = suspTireJack;
    }

    /**
     * @brief  Getter method to get the value of SVC Delay.
     * @return byte : SVC Delay.
     */
    public byte getSvcDelay() {
        return mSvcDelay;
    }

    /**
     * @brief Setter method to set the value of SVC Delay.
     * @param svcDelay : SVC Delay.
     */
    public void setSvcDelay(byte svcDelay) {
        this.mSvcDelay = svcDelay;
    }

    /**
     * @brief  Getter method to get the value of SVC Guidelines.
     * @return byte : SVC Guidelines.
     */
    public byte getSvcGuidelines() {
        return mSvcGuidelines;
    }

    /**
     * @brief Setter method to set the value of SVC Guidelines.
     * @param svcGuidelines :  SVC Guidelines.
     */
    public void setSvcGuidelines(byte svcGuidelines) {
        this.mSvcGuidelines = svcGuidelines;
    }

    /**
     * @brief  Getter method to get the value of Theft Alarm Notification.
     * @return byte : Theft Alarm Notification.
     */
    public byte getTheftAlarmNotification() {
        return mTheftAlarmNotification;
    }

    /**
     * @brief Setter method to set the value of Theft Alarm Notification.
     * @param theftAlarmNotification : Theft Alarm Notification.
     */
    public void setTheftAlarmNotification(byte theftAlarmNotification) {
        this.mTheftAlarmNotification = theftAlarmNotification;
    }

    /**
     * @brief  Getter method to get the value of Third RowPWRLKT.
     * @return byte : Third RowPWRLKT.
     */
    public byte getThirdRowPwRlkt() {
        return mThirdRowPwRlkt;
    }

    /**
     * @brief Setter method to set the value of Third RowPWRLKT.
     * @param thirdRowPwRlkt :  Third RowPWRLKT.
     */
    public void setThirdRowPwRlkt(byte thirdRowPwRlkt) {
        this.mThirdRowPwRlkt = thirdRowPwRlkt;
    }

    /**
     * @brief  Getter method to get the value of Tilt MirrRev.
     * @return byte : Tilt MirrRev.
     */
    public byte getTiltMirrRev() {
        return mTiltMirrRev;
    }

    /**
     * @brief Setter method to set the value of Tilt MirrRev.
     * @param tiltMirrRev :  Tilt MirrRev.
     */
    public void setTiltMirrRev(byte tiltMirrRev) {
        this.mTiltMirrRev = tiltMirrRev;
    }

    /**
     * @brief  Getter method to get the value of Torque Unit.
     * @return byte : Torque Unit.
     */
    public byte getTorqueUnit() {
        return mTorqueUnit;
    }

    /**
     * @brief Setter method to set the value of Torque Unit.
     * @param torqueUnit :  Torque Unit.
     */
    public void setTorqueUnit(byte torqueUnit) {
        this.mTorqueUnit = torqueUnit;
    }

    /**
     * @brief  Getter method to get the value of Traffic Sign Info.
     * @return byte : Traffic Sign Info.
     */
    public byte getTrafficSignInfo() {
        return mTrafficSignInfo;
    }

    /**
     * @brief Setter method to set the value of Traffic Sign Info.
     * @param trafficSignInfo :  Traffic Sign Info.
     */
    public void setTrafficSignInfo(byte trafficSignInfo) {
        this.mTrafficSignInfo = trafficSignInfo;
    }

    /**
     * @brief  Getter method to get the value of Traffic Sign Warn.
     * @return byte : Traffic Sign Warn.
     */
    public byte getTrafficSignWarn() {
        return mTrafficSignWarn;
    }

    /**
     * @brief Setter method to set the value of Traffic Sign Warn.
     * @param trafficSignWarn :  Traffic Sign Warn.
     */
    public void setTrafficSignWarn(byte trafficSignWarn) {
        this.mTrafficSignWarn = trafficSignWarn;
    }

    /**
     * @brief  Getter method to get the value of Trail Name.
     * @return byte : Trail Name.
     */
    public byte getTrailName() {
        return mTrailName;
    }

    /**
     * @brief Setter method to set the value of Trail Name.
     * @param trailName :  Trail Name.
     */
    public void setTrailName(byte trailName) {
        this.mTrailName = trailName;
    }

    /**
     * @brief  Getter method to get the value of Virtual Wall.
     * @return byte : Virtual Wall.
     */
    public byte getVirtualWall() {
        return mVirtualWall;
    }

    /**
     * @brief Setter method to set the value of Virtual Wall.
     * @param virtualWall :  Virtual Wall.
     */
    public void setVirtualWall(byte virtualWall) {
        this.mVirtualWall = virtualWall;
    }

    /**
     * @brief  Getter method to get the value of WiFi.
     * @return byte : WiFi.
     */
    public byte getWiFi() {
        return mWiFi;
    }

    /**
     * @brief Setter method to set the value of WiFi.
     * @param wiFi :  WiFi.
     */
    public void setWiFi(byte wiFi) {
        mWiFi = wiFi;
    }

    /**
     * @brief  Getter method to get the value of Windows WithFob.
     * @return byte : Windows WithFob.
     */
    public byte getWindowsWithFob() {
        return mWindowsWithFob;
    }

    /**
     * @brief Setter method to set the value of Windows WithFob.
     * @param windowsWithFob :  Windows WithFob.
     */
    public void setWindowsWithFob(byte windowsWithFob) {
        mWindowsWithFob = windowsWithFob;
    }





    /**
     * @brief This overridden class is to compare the object of this class are equal.
     * @param obj : Object of AbstractCommand.
     * @return boolean : Returns true if the objects are equal.
     */
    @Override
    public boolean equals(Object obj) {
        boolean equalCheck = false;
        if (obj != null) {
            if (obj.getClass() == this.getClass()) {
                TelematicSettingReqWl telematicSettingReq = (TelematicSettingReqWl) obj;
                if (mAmbientLightingLevel == telematicSettingReq.mAmbientLightingLevel
                        && mAutoHighBeamEnable == telematicSettingReq.mAutoHighBeamEnable
                        && mBsdEnable == telematicSettingReq.mBsdEnable
                        && mConsumptionUnit == telematicSettingReq.mConsumptionUnit
                        && mCorneringEnable == telematicSettingReq.mCorneringEnable
                        && mDistanceUnit == telematicSettingReq.mDistanceUnit
                        && mDrlEnable == telematicSettingReq.mDrlEnable
                        && mExternalLightSensorLevel == telematicSettingReq.mExternalLightSensorLevel
                        && mGreetingLightsEnable == telematicSettingReq.mGreetingLightsEnable
                        && mPassiveEntry == telematicSettingReq.mPassiveEntry
                        && mRainSensorLevel == telematicSettingReq.mRainSensorLevel
                        && mRemoteDoorUnlock == telematicSettingReq.mRemoteDoorUnlock
                        && mResetTripB == telematicSettingReq.mResetTripB
                        && mResetTripA == telematicSettingReq.mResetTripA
                        && mSdw == telematicSettingReq.mSdw
                        && mSdwChimeVolume == telematicSettingReq.mSdwChimeVolume
                        && mSoundHornLock == telematicSettingReq.mSoundHornLock
                        && mSoundHornRemoteStart == telematicSettingReq.mSoundHornRemoteStart
                        && mSpeedLockDoorEnable == telematicSettingReq.mSpeedLockDoorEnable
                        && mTemperatureUnit == telematicSettingReq.mTemperatureUnit
                        && mLanguage == telematicSettingReq.mLanguage
                        && mAutoUnlockDoorExit == telematicSettingReq.mAutoUnlockDoorExit
                        && mFlashLightWLock == telematicSettingReq.mFlashLightWLock
                        && mHeadlightsOffDelay == telematicSettingReq.mHeadlightsOffDelay
                        && mLdwIntensity == telematicSettingReq.mLdwIntensity
                        && mLdwSensibility == telematicSettingReq.mLdwSensibility
                        && mTyrePressureUnit == telematicSettingReq.mTyrePressureUnit) {
                    equalCheck = true;
                }
            }
        }
        return equalCheck;
    }

    /**
     * @brief This method return the hash value of the class object.
     * @return int : Hash value.
     */
    @Override
    public int hashCode() {
        return getResult();
    }

    /**
     * @breif This method returns sum of all property values
     * @return : Sum of all property values
     */
    private int getResult() {
        int result = (int) mAmbientLightingLevel + (int) mAutoHighBeamEnable + (int) mBsdEnable
                + (int) mConsumptionUnit + (int) mCorneringEnable + (int) mDistanceUnit + (int) mDrlEnable
                + (int) mExternalLightSensorLevel + (int) mGreetingLightsEnable + (int) mPassiveEntry
                + (int) mRainSensorLevel + (int) mRemoteDoorUnlock + (int) mResetTripB + (int) mResetTripA
                + (int) mSdw + (int) mSdwChimeVolume + (int) mSoundHornLock + (int) mSoundHornRemoteStart
                + (int) mSpeedLockDoorEnable + (int) mTemperatureUnit + (int) mLanguage + (int) mAutoUnlockDoorExit
                + (int) mFlashLightWLock + (int) mHeadlightsOffDelay + (int) mLdwIntensity + (int) mLdwSensibility
                + (int) mTyrePressureUnit;
        return result;
    }

    /**
     * @brief Getter method to get the value of EC Mirror.
     * @return byte : Status value of EC Mirror.
     */
    public byte getEcMirrorStatus() {
        return mEcMirrorStatus;
    }

    /**
     * @brief Setter method to set the value  of  of EC  Mirror.
     * @param ecMirrorStatus :  Mirror Dimmer status.
     */
    public void setEcMirrorStatus(byte ecMirrorStatus) {
        this.mEcMirrorStatus = ecMirrorStatus;
    }

    /**
     * @brief Getter method to get the value of EC Mirror.
     * @return byte : Status value of EC Mirror.
     */
    public byte getHwaWhlVib() {
        return mHwaWhlVib;
    }

    /**
     * @brief Setter method to set the value  of  of HWA Wheel Vib.
     * @param hwaWhlVib :  HWA Wheel Vib status.
     */
    public void setHwaWhlVib(byte hwaWhlVib) {
        this.mHwaWhlVib = hwaWhlVib;
    }

    /**
     * @brief Getter method to get the value of EPB Maintenance mode.
     * @return byte : Status value of EPB Maintenance mode.
     */
    public byte getEpbMaintenanceMode() {
        return mEpbMaintenanceMode;
    }

    /**
     * @brief Setter method to set the value  of  of EPB Maintenance mode.
     * @param epbMaintenanceMode :  EPB Maintenance mode status.
     */
    public void setEpbMaintenanceMode(byte epbMaintenanceMode) {
        this.mEpbMaintenanceMode = epbMaintenanceMode;
    }

    /**
     * @brief Getter method to get the value of Tire fill alert.
     * @return byte : Status value of Tire fill alert.
     */
    public byte getTireFillAlert() {
        return mTireFillAlert;
    }

    /**
     * @brief Setter method to set the value  of Tire fill alert.
     * @param tireFillAlert :  Tire fill alert status.
     */
    public void setTireFillAlert(byte tireFillAlert) {
        this.mTireFillAlert = tireFillAlert;
    }

    /**
     * @brief Getter method to get the value of tyre Press unit.
     * @return byte : Unit value of tyre Press.
     */
    public byte getTyrePressUnit() {
        return mTyrePressUnit;
    }

    /**
     * @brief Setter method to set the value  of tyre Press unit.
     * @param tyrePressUnit :  tyre Press unit value.
     */
    public void setTyrePressUnit(byte tyrePressUnit) {
        this.mTyrePressUnit = tyrePressUnit;
    }

    /**
     * @brief Getter method to get the value of Greeting Light Level.
     * @return byte : Value of Greeting Light Level.
     */
    public byte getGreetingLightLevel() {
        return mGreetingLightLevel;
    }

    /**
     * @brief Setter method to set the value  of Greeting Light Level.
     * @param greetingLightLevel :  Greeting Light Level value.
     */
    public void setGreetingLightLevel(byte greetingLightLevel) {
        this.mGreetingLightLevel = greetingLightLevel;
    }

    /**
     * @brief Getter method to get the value of Auto Park Brake.
     * @return byte : Value of Auto Park Brake.
     */
    public byte getAutoParkBrake() {
        return mAutoParkBrake;
    }

    /**
     * @brief Setter method to set the value  of Auto Park Brake.
     * @param autoParkBrake :  Auto Park Brake value.
     */
    public void setAutoParkBrake(byte autoParkBrake) {
        this.mAutoParkBrake = autoParkBrake;
    }

    /**
     * @brief Method to get the traffic sign assist.
     * @return Byte value.
     */
    public byte getTrafficSignAssist() {
        return mTrafficSignAssist;
    }

    /**
     * @brief Method to set the traffic sign assist.
     * @param trafficSignAssist : status value.
     */
    public void setTrafficSignAssist(byte trafficSignAssist) {
        this.mTrafficSignAssist = trafficSignAssist;
    }


    /**
     * @brief Getter method to get the value of TSR Enable.
     * @return byte : Value of TSR Enable.
     */
    public byte getTsrEnable() {
        return mTsrEnable;
    }

    /**
     * @brief Setter method to set the value of TSR Enable.
     * @param  tsrEnable : Value of TSR Enable.
     */
    public void setTsrEnable(byte tsrEnable) {
        this.mTsrEnable = tsrEnable;
    }

    /**
     * @brief Getter method to get the value of EV Consumption Unit.
     * @return byte : Value of EV Consumption Unit.
     */
    public byte getEvConsumptionUnit() {
        return mEvConsumptionUnit;
    }

    /**
     * @brief Setter method to set the value of EV Consumption Unit.
     * @param  evConsumptionUnit : Value of EPB Maintenance Mode.
     */
    public void setEvConsumptionUnit(byte evConsumptionUnit) {
        this.mEvConsumptionUnit = evConsumptionUnit;
    }

    /**
     * @brief Getter method to get the value of Power Level.
     * @return byte : Value of Power Level.
     */
    public byte getPowerLevel() {
        return mPowerLevel;
    }

    /**
     * @brief Setter method to set the value of Power Level.
     * @param  powerLevel : Value of Power Level.
     */
    public void setPowerLevel(byte powerLevel) {
        this.mPowerLevel = powerLevel;
    }

    /**
     * @brief Getter method to get the value of Profile Number.
     * @return byte : Value of Profile Number.
     */
    public byte getProfileNumber() {
        return mProfileNumber;
    }

    /**
     * @brief Setter method to set the value of Profile Number.
     * @param  profileNumber : Value of Profile Number.
     */
    public void setProfileNumber(byte profileNumber) {
        this.mProfileNumber = profileNumber;
    }

    /**
     * @brief Getter method to get the value of Profile Save Recall.
     * @return byte : Value of Profile Save Recall.
     */
    public byte getProfileSaveRecall() {
        return mProfileSaveRecall;
    }

    /**
     * @brief Setter method to set the value of Profile Save Recall.
     * @param  profileSaveRecall : Value of Profile Save Recall.
     */
    public void setProfileSaveRecall(byte profileSaveRecall) {
        this.mProfileSaveRecall = profileSaveRecall;
    }

    /**
     * @brief Getter method to get the value of FSFCW Plus Setting.
     * @return byte : Value of FSFCW Plus Setting.
     */
    public byte getFsfcwPlusSetting() {
        return mFsfcwPlusSetting;
    }

    /**
     * @brief Setter method to set the value of FSFCW Plus Setting.
     * @param  fsfcwPlusSetting : Value of FSFCW Plus Setting.
     */
    public void setFsfcwPlusSetting(byte fsfcwPlusSetting) {
        this.mFsfcwPlusSetting = fsfcwPlusSetting;
    }

    /**
     * @brief Getter method to get the value of FSFCW Plus Activation Mode.
     * @return byte : Value of FSFCW Plus Activation Mode.
     */
    public byte getFsfcwPlusActivationMode() {
        return mFsfcwPlusActivationMode;
    }

    /**
     * @brief Setter method to set the value of FSFCW Plus Activation Mode.
     * @param  fsfcwPlusActivationMode : Value of FSFCW Plus Activation Mode.
     */
    public void setFsfcwPlusActivationMode(byte fsfcwPlusActivationMode) {
        this.mFsfcwPlusActivationMode = fsfcwPlusActivationMode;
    }
}
