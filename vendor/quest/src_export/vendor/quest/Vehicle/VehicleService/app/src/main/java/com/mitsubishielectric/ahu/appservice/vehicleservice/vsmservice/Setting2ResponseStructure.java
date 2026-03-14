/**
 * @file      Setting2ResponseStructure.java
 * @brief     This class represents the structure for setting response
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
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
public class Setting2ResponseStructure {
    /**
     * Variable to store the value of Auto Unlock Door Exit
     */
    private byte mAutoUnlockDoorExit;
    /**
     * Variable to store the value of Flash Light WLock
     */
    private byte mFlashLightWLock;
    /**
     * Variable to store the value of Head lights Off Delay
     */
    private byte mHeadlightsOffDelay;
    /**
     * Variable to store the value of Ldw Intensity
     */
    private byte mLdwIntensity;

    /**
     * Variable to store the value of Hands free  Lift gate
     */
    private byte mHandsfreeLiftgate;

    /**
     * Variable to store the value of Ldw Sensibility
     */
    private byte mLdwSensibility;
    /**
     * Variable to store the value of Tyre Pressure Unit
     */
    private byte mTyrePressureUnit;
    /**
     * Variable to store the value of Forward collision warning
     */
    private byte mForwardCollisionWarning;
    /**
     * Variable to store the value of Forward collision sensitivity
     */
    private byte mForwardCollisionSensitivity;
    /**
     * Variable to store the value of Auto on comfort
     */
    private byte mAutoOnComfort;

    /**
     * Variable to store the value of Traffic sign assist
     */
    private byte mTrafficSignAssist;
    /**
     * Variable to store the value of Epb mode feedback status
     */
    private byte mEpbModeFdbkStatus;
    /**
     * Variable to store the value of Epb mode feedback status
     */
    private byte mEpbModeStatus;

    /**
     * Variable to store the value of RemStNrmEnable
     */
    private byte mRemStNrmEnable;

    /**
     * Variable to store the value of NonReceptionSignal
     */
    private byte mNonReceptionSignal;

    /**
     * Variable to store the value of EvConsumptionUnit
     */
    private byte mEvConsumptionUnit;

    /**
     * Variable to store the value of PersonalProfileAck
     */
    private byte mPersonalProfileAck;

    /**
     * Variable to store the value of PowerLevel
     */
    private byte mPowerLevel;

    /**
     * Variable to store the value of Backup Camera Delay
     */
    private byte mBackupCamDelay;

    /**
     * Variable to store the value of E Save
     */
    private byte mEsave;

    /**
     * Variable to store the value of Ped EM Brk Warn Act
     */
    private byte mPedEmBrkWarnAct;

    /**
     * Variable to store the value of RKE Memory Link Enable
     */
    private byte mRkeMemoryLinkEnable;

    /**
     * Variable to store the value of Trailer Length for Blind Spot Alert
     */
    private byte mTrailerLengthBsa;

    /**
     * Variable to store the value of rain sensor
     */
    private byte mRainSensorSensibility;

    /**
     * Variable to store the value of Passive Entry Selection
     */
    private byte mPassiveEntrySelection;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public Setting2ResponseStructure() {

        entryLog();
        mAutoUnlockDoorExit = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mFlashLightWLock = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHeadlightsOffDelay = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mLdwIntensity = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mLdwSensibility = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mTyrePressureUnit = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mEpbModeFdbkStatus = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mForwardCollisionWarning = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mForwardCollisionSensitivity = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAutoOnComfort = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mTrafficSignAssist = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRemStNrmEnable = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mNonReceptionSignal = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mEvConsumptionUnit = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mPersonalProfileAck = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mPowerLevel = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mEpbModeStatus = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mBackupCamDelay = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mEsave = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mPedEmBrkWarnAct = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRkeMemoryLinkEnable = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHandsfreeLiftgate = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mTrailerLengthBsa = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRainSensorSensibility = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mPassiveEntrySelection = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        exitLog();

    }

    /**
     * @brief Parametrized constructor to initialize the variables based on the response.
     * @param data : Data byte array.
     */
    public Setting2ResponseStructure(byte[] data) {

        entryLog();
        if (data.length == VsmServiceConstants.SETTING2_SIZE) {

            mAutoUnlockDoorExit = data[0];
            mFlashLightWLock = data[1];
            mHeadlightsOffDelay = data[2];
            mLdwIntensity = data[3];
            mLdwSensibility = data[4];
            mTyrePressureUnit = data[5];
            mEpbModeFdbkStatus = data[6];
            mForwardCollisionWarning = data[7];
            mForwardCollisionSensitivity = data[8];
            mAutoOnComfort = data[9];
            mTrafficSignAssist = data[10];
            mEpbModeStatus = data[11];
            mNonReceptionSignal = data[12];
            mEvConsumptionUnit = data[13];
            mPersonalProfileAck = data[14];
            mPowerLevel = data[15];
            mBackupCamDelay = data[16];
            mEsave = data[17];
            mPedEmBrkWarnAct = data[18];
            mRkeMemoryLinkEnable = data[19];
            mHandsfreeLiftgate = data[20];
            mTrailerLengthBsa = data[21];
            mRainSensorSensibility = data[22];
            mPassiveEntrySelection = data[23];
            exitLog();
        }
    }

    /**
     * @brief This method is used to set any one telematic data based on type.
     * @param kind : Kind constant.
     * @param data : Telematic data.
     */
    public void setData(int kind, int data) {
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT :
                setAutoUnlockDoorExit((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK :
                setFlashLightWLock((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
                setHandsfreeLiftgate((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY :
                setHeadlightsOffDelay((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING :
                setLdwSensibility((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH :
                setLdwIntensity((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE :
                setTyrePressureUnit((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_FDBK:
                setEpbModeFdbkStatus((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING :
                setForwardCollisionWarning((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY :
                setForwardCollisionSensitivity((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT :
                setRemStNrmEnable((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST :
                setTrafficSignAssist((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE :
                setEpbModeStatus((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION :
                setEvConsumptionUnit((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.MY_PROFILE_ACK :
                setPersonalProfileAck((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.POWER_LEVEL :
                setPowerLevel((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY :
                setBackupCamDelay((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.E_SAVE :
                seteSava((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT :
                setPedEmBrkWarnAct((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE :
                setRkeMemoryLinkEnable((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT :
                setTrailerLengthBsa((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR :
                setRainSensorSensibility((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION :
                setPassiveEntrySelection((byte) data);
                break;
            default :
                break;
        }
    }

    /**
     * @brief Getter method to get the value of Auto Unlock Door Exit.
     * @return byte[] : Auto Unlock Door Exit value.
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
     * @return byte[] : Flash Light WLock value.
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
     * @return byte[] : Headlights Off Delay value.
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
     * @brief Getter method to get the value of Ldw Intensity.
     * @return byte[] :Ldw  Intensity value.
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
     * @return byte[] :Ldw  Sensibility value.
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
     * @return byte[] :Ldw  Tyre Pressure Unit value.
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
     * @brief Getter method to get the value of Forward collision warning.
     * @return byte[] : forward collision warning value.
     */
    public byte getForwardCollisionWarning() {
        return mForwardCollisionWarning;
    }

    /**
     * @brief Setter method to set the value of Forward collision warning.
     * @param forwardCollisionWarning : forward collision warning value.
     */
    public void setForwardCollisionWarning(byte forwardCollisionWarning) {
        this.mForwardCollisionWarning = forwardCollisionWarning;
    }

    /**
     * @brief Getter method to get the value of Forward collision sensitivity.
     * @return byte[] : forward collision sensitivity value.
     */
    public byte getForwardCollisionSensitivity() {
        return mForwardCollisionSensitivity;
    }

    /**
     * @brief Setter method to set the value of Forward collision sensitivity.
     * @param forwardCollisionSensitivity : forward collision sensitivity value.
     */
    public void setForwardCollisionSensitivity(byte forwardCollisionSensitivity) {
        this.mForwardCollisionSensitivity = forwardCollisionSensitivity;
    }

    /**
     * @brief Method to get the auto on comfort.
     * @return Byte value.
     */
    public byte getAutoOnComfort() {
        return mAutoOnComfort;
    }

    /**
     * @brief Method to set the auto on comfort.
     * @param autoOnComfort : status value.
     */
    public void setAutoOnComfort(byte autoOnComfort) {
        this.mAutoOnComfort = autoOnComfort;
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
     * @brief Method to get the RemStNrmEnable.
     * @return Byte value.
     */
    public byte getRemStNrmEnable() {
        return mRemStNrmEnable;
    }

    /**
     * @brief Method to set the RemStNrmEnable.
     * @param remStNrmEnable : status value.
     */
    public void setRemStNrmEnable(byte remStNrmEnable) {
        this.mRemStNrmEnable = remStNrmEnable;
    }

    /**
     * @brief Method to get the Non Reception Signal.
     * @return Byte value.
     */
    public byte getNonReceptionSignal() {
        return mNonReceptionSignal;
    }

    /**
     * @brief Method to set the Non Reception Signal.
     * @param nonReceptionSignal : status value.
     */
    public void setNonReceptionSignal(byte nonReceptionSignal) {
        this.mNonReceptionSignal = nonReceptionSignal;
    }

    /**
     * @brief Method to get the Ev Consumption Unit.
     * @return Byte value.
     */
    public byte getEvConsumptionUnit() {
        return mEvConsumptionUnit;
    }

    /**
     * @brief Method to set the Ev Consumption Unit.
     * @param evConsumptionUnit : status value.
     */
    public void setEvConsumptionUnit(byte evConsumptionUnit) {
        this.mEvConsumptionUnit = evConsumptionUnit;
    }

    /**
     * @brief Method to get the Personal Profile Acknowledgement.
     * @return Byte value.
     */
    public byte getPersonalProfileAck() {
        return mPersonalProfileAck;
    }

    /**
     * @brief Method to set the Personal Profile Acknowledgement.
     * @param personalProfileAck : status value.
     */
    public void setPersonalProfileAck(byte personalProfileAck) {
        this.mPersonalProfileAck = personalProfileAck;
    }

    /**
     * @brief Method to get the Power Level.
     * @return Byte value.
     */
    public byte getPowerLevel() {
        return mPowerLevel;
    }

    /**
     * @brief Method to set the Power Level.
     * @param powerLevel : status value.
     */
    public void setPowerLevel(byte powerLevel) {
        this.mPowerLevel = powerLevel;
    }

    /**
     * @brief Method to get the EPB mode feedback status.
     * @return Byte value.
     */
    public byte getEpbModeFdbkStatus() {
        return mEpbModeFdbkStatus;
    }

    /**
     * @brief Method to set the EPB mode Feedback status.
     * @param epbModeFdbkStatus : status value.
     */
    public void setEpbModeFdbkStatus(byte epbModeFdbkStatus) {
        this.mEpbModeFdbkStatus = epbModeFdbkStatus;
    }

    /**
     * @brief Method to get the EPB mode status.
     * @return Byte value.
     */
    public byte getEpbModeStatus() {
        return mEpbModeStatus;
    }

    /**
     * @brief Method to set the EPB Mode status.
     * @param epbModeStatus : status value.
     */
    public void setEpbModeStatus(byte epbModeStatus) {
        this.mEpbModeStatus = epbModeStatus;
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
     * @brief Getter method to get the value of eSave.
     * @return byte : Value of eSave.
     */
    public byte geteSave() {
        return mEsave;
    }

    /**
     * @brief Setter method to set the value of AutoFolding.
     * @param  eSava : Value of AutoFolding.
     */
    public void seteSava(byte eSava) {
        this.mEsave = eSava;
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
     * @brief  Getter method to get the value of Trailer Length for Blind Spot Alert.
     * @return byte : Trailer Length for Blind Spot Alert.
     */
    public byte getTrailerLengthBsa() {
        return mTrailerLengthBsa;
    }

    /**
     * @brief Setter method to set the value of Trailer Length for Blind Spot Alert.
     * @param trailerLengthBsa :  Trailer Length for Blind Spot Alert.
     */
    public void setTrailerLengthBsa(byte trailerLengthBsa) {
        this.mTrailerLengthBsa = trailerLengthBsa;
    }

    /**
     * @brief  Getter method to get the value of rainSensorSensibility.
     * @return byte : Rain Sensor Sensibility.
     */
    public byte getRainSensorSensibility() {
        return mRainSensorSensibility;
    }

    /**
     * @brief Setter method to set the value of rainSensorSensibility.
     * @param rainSensorSensibility :  Rain Sensor Sensibility.
     */
    public void setRainSensorSensibility(byte rainSensorSensibility) {
        this.mRainSensorSensibility = rainSensorSensibility;
    }

    /**
     * @brief  Getter method to get the value of passiveEntrySelection.
     * @return byte : Passive Entry Selection.
     */
    public byte getPassiveEntrySelection() {
        return mPassiveEntrySelection;
    }

    /**
     * @brief Setter method to set the value of passiveEntrySelection.
     * @param passiveEntrySelection :  Passive Entry Selection.
     */
    public void setPassiveEntrySelection(byte passiveEntrySelection) {
        this.mPassiveEntrySelection = passiveEntrySelection;
    }
}
