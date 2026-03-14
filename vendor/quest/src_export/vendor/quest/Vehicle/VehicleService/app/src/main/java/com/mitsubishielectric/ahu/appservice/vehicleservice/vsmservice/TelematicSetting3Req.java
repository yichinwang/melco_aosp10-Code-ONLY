/**
 * @file      TelematicSetting3Req.java
 * @brief     This class represents the structure for telematic setting3 request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.HashMap;

/**
 * @brief This class represents the structure for telematic setting3 request.
 */
public class TelematicSetting3Req {

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private HashMap<Integer, Integer> mPropertyValueMap = PropertyValueConstant.getInstance()
            .getProprtyValue();

    /**
     * Variable to store the value of Sound horn lock unlock.
     */
    private byte mSoundHornLockUnlock;

    /**
     * Variable to store the value of heated seat front left.
     */
    private byte mHeatedSeatFl;

    /**
     * Variable to store the value of Heated seat front right.
     */
    private byte mHeatedSeatFr;

    /**
     * Variable to store the value of vented seat front left.
     */
    private byte mVentedSeatFl;

    /**
     * Variable to store the value of vented seat front right.
     */
    private byte mVentedSeatFr;

    /**
     * Variable to store the value of heated steering.
     */
    private byte mHeatedSteering;

    /**
     * Variable to store the value of speed unit.
     */
    private byte mSpeedUnit;

    /**
     * Variable to store the value of Drowsy Driver Alert.
     */
    private byte mDrowsyDriverAlert;

    /**
     * Variable to store the value of AutoHold.
     */
    private byte mAutoHold;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public TelematicSetting3Req() {
        entryLog();
        if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK)
                == VehicleServiceConstants.SoundHornLockUnlockId.OFF) {
            mSoundHornLockUnlock = (byte) CpuComServiceConstants.SoundHornLockUnlock.OFF;
        } else if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK)
                == VehicleServiceConstants.SoundHornLockUnlockId.ON) {
            mSoundHornLockUnlock = (byte) CpuComServiceConstants.SoundHornLockUnlock.ON;
        } else {
            mSoundHornLockUnlock = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE;
        }
        mHeatedSeatFl = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE;
        mHeatedSeatFr = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE;
        mVentedSeatFl = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE;
        mVentedSeatFr = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE;
        mHeatedSteering = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE;
        mSpeedUnit = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE;
        mDrowsyDriverAlert = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE;
        mAutoHold = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE;
        exitLog();
    }

    /**
     * @brief Method to get sound horn lock unlock value.
     * @return bye : sound horn lock value.
     */
    public byte getSoundHornLockUnlock() {
        return mSoundHornLockUnlock;
    }

    /**
     * @brief Method to set value to sound horn lock unlock.
     * @param soundHornLockUnlock : soundHornLock value.
     */
    public void setSoundHornLockUnlock(byte soundHornLockUnlock) {
        this.mSoundHornLockUnlock = soundHornLockUnlock;
    }

    /**
     * @brief Method to get the heated seat Front left value.
     * @return byte : heated seat front left value.
     */
    public byte getHeatedSeatFl() {
        return mHeatedSeatFl;
    }

    /**
     * @brief Method to set the heated seat front left value.
     * @param heatedSeatFl : heated seat value.
     */
    public void setHeatedSeatFl(byte heatedSeatFl) {
        this.mHeatedSeatFl = heatedSeatFl;
    }

    /**
     * @brief Method to get heated seat front right value.
     * @return byte : heated seat value.
     */
    public byte getHeatedSeatFr() {
        return mHeatedSeatFr;
    }

    /**
     * @brief Method to set the Heated seat front right value.
     * @param heatedSeatFr : front right value.
     */
    public void setHeatedSeatFr(byte heatedSeatFr) {
        this.mHeatedSeatFr = heatedSeatFr;
    }

    /**
     * @brief Method to get vented seat front left.
     * @return byte : front left value.
     */
    public byte getVentedSeatFl() {
        return mVentedSeatFl;
    }

    /**
     * @brief Method to set vented seat front left value.
     * @param ventedSeatFl : front left value.
     */
    public void setVentedSeatFl(byte ventedSeatFl) {
        this.mVentedSeatFl = ventedSeatFl;
    }

    /**
     * @brief Method to get vented seat front right value.
     * @return byte : front right value.
     */
    public byte getVentedSeatFr() {
        return mVentedSeatFr;
    }

    /**
     * @brief Method to set vented seat front right value.
     * @param ventedSeatFr : front right value.
     */
    public void setVentedSeatFr(byte ventedSeatFr) {
        this.mVentedSeatFr = ventedSeatFr;
    }

    /**
     * @brief Method to get Heated steering value.
     * @return bye : heatd steering value.
     */
    public byte getHeatedSteering() {
        return mHeatedSteering;
    }

    /**
     * @brief Method to set heated steering value.
     * @param heatedSteering : heatedSteering value.
     */
    public void setHeatedSteering(byte heatedSteering) {
        this.mHeatedSteering = heatedSteering;
    }

    /**
     * @brief Method to get Speed unit value.
     * @return bye : speed unit value.
     */
    public byte getSpeedUnit() {
        return mSpeedUnit;
    }

    /**
     * @brief Method to set Speed unit value.
     * @param speedUnit : Speed unit value.
     */
    public void setSpeedUnit(byte speedUnit) {
        this.mSpeedUnit = speedUnit;
    }

    /**
     * @brief Method to get Drowsy Driver Alert value.
     * @return bye : Drowsy Driver Alert value.
     */
    public byte getDrowsyDriverAlert() {
        return mDrowsyDriverAlert;
    }

    /**
     * @brief Method to set Drowsy Driver Alert value.
     * @param drowsyDriverAlert : Drowsy Driver Alert value.
     */
    public void setDrowsyDriverAlert(byte drowsyDriverAlert) {
        this.mDrowsyDriverAlert = drowsyDriverAlert;
    }

    /**
     * @brief Method to get Auto Hold value.
     * @return bye : Auto Hold value.
     */
    public byte getAutoHold() {
        return mAutoHold;
    }

    /**
     * @brief Method to set Auto Hold value.
     * @param autoHold : Auto Hold value.
     */
    public void setAutoHold(byte autoHold) {
        this.mAutoHold = autoHold;
    }
}
