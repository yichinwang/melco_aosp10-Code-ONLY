/**
 * @file      Setting3ResponseStructure.java
 * @brief     This class represents the structure for setting response
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief This class represents the structure for setting3 response.
 */
public class Setting3ResponseStructure {

    /**
     * Variable to store the value of Sound horn lock unlock
     */
    private byte mSoundHornLockUnlock;

    /**
     * Variable to store the value of Speed
     */
    private byte mSpeed;

    /**
     * Variable to store the value of Drowsy Alert
     */
    private byte mDrowsyDriverAlert;

    /**
     * Variable to store the value of Auto hold
     */
    private byte mAutoHold;

    /**
     * Variable to store the value of Reserved
     */
    private byte mReserved;

    /**
     * Variable to store the value of Act_Lane_Mgt
     */
    private byte mActLaneMgt;

    /**
     * Variable to store the value of Act_Lane_Mgt_Strength
     */
    private byte mActLaneMgtStrength;

    /**
     * Variable to store the value of HWA Wheel Vib.
     */
    private byte mHwaWhlVib;


    /**
     * Variable to store the value of SVC Delay
     */
    private byte mSvcDelay;

    /**
     * Variable to store the value of SVC Guidelines
     */
    private byte mSvcGuidelines;

    /**
     * Variable to store the value of Traffic Sign Info
     */
    private byte mTrafficSignInfo;



    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public Setting3ResponseStructure() {

        entryLog();
        mSoundHornLockUnlock = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mSpeed = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mDrowsyDriverAlert = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAutoHold = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mActLaneMgt = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mActLaneMgtStrength = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mReserved = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHwaWhlVib = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mSvcDelay = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mSvcGuidelines = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mTrafficSignInfo = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        exitLog();

    }

    /**
     * @brief Parametrized constructor to initialize the variables based on the response.
     * @param data : Data byte array.
     */
    public Setting3ResponseStructure(byte[] data) {

        entryLog();
        if (data.length == VsmServiceConstants.SETTING3_SIZE) {
            mSoundHornLockUnlock = data[VsmServiceConstants.Settings3DataPosition.SOUND_HORN_LOCK_UNLOCK];
            mSpeed = data[VsmServiceConstants.Settings3DataPosition.SPEED_UNIT];
            mDrowsyDriverAlert = data[VsmServiceConstants.Settings3DataPosition.DROWSY_DRIVER_ALERT];
            mAutoHold = data[VsmServiceConstants.Settings3DataPosition.AUTO_HOLD];
            mActLaneMgt = data[VsmServiceConstants.Settings3DataPosition.ACT_LANE_MGT];
            mActLaneMgtStrength = data[VsmServiceConstants.Settings3DataPosition.ACT_LANE_MGT_STRENGTH];
            mReserved = data[VsmServiceConstants.Settings3DataPosition.RESERVED];
            mHwaWhlVib = data[VsmServiceConstants.Settings3DataPosition.HWA_WHL_VIB];
            mSvcDelay = data[VsmServiceConstants.Settings3DataPosition.SVC_DELAY];
            mSvcGuidelines = data[VsmServiceConstants.Settings3DataPosition.SVC_GUIDELINES];
            mTrafficSignInfo = data[VsmServiceConstants.Settings3DataPosition.TRAFFIC_SIGN_INFO];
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
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:
                setSoundHornLockUnlock((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.UNITS_SPEED:
                setSpeed((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT:
                setDrowsyDriverAlert((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO:
                setAutoHold((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
                setActLaneMgt((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
                setActLaneMgtStrength((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION:
                setHwaWhlVib((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.SVC_DELAY:
                setSvcDelay((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES:
                setSvcGuidelines((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION:
                setTrafficSignInfo((byte) data);
                break;

            default:
                break;
        }
    }

    /**
     * @brief Getter method to get the value of Sound Horn Lock n Unlock.
     * @return byte[] : Sound Horn Lock n Unlock value.
     */
    public byte getSoundHornLockUnlock() {
        return mSoundHornLockUnlock;
    }

    /**
     * @brief Setter method to set the value of Sound Horn Lock n Unlock.
     * @param soundHornLockUnlock : Sound Horn Lock n Unlock value.
     */
    public void setSoundHornLockUnlock(byte soundHornLockUnlock) {
        this.mSoundHornLockUnlock = soundHornLockUnlock;
    }

    /**
     * @brief Getter method to get the value of Speed.
     * @return byte[] : Speed value.
     */
    public byte getSpeed() {
        return mSpeed;
    }

    /**
     * @brief Setter method to set the value of Speed.
     * @param speed : Speed value.
     */
    public void setSpeed(byte speed) {
        this.mSpeed = speed;
    }

    /**
     * @brief Getter method to get the value of Drowsy Driver Alert.
     * @return byte[] : Drowsy Driver Alert value.
     */
    public byte getDrowsyDriverAlert() {
        return mDrowsyDriverAlert;
    }

    /**
     * @brief Setter method to set the value of Drowsy Driver Alert.
     * @param drowsyDriverAlert : Drowsy Driver Alert value.
     */
    public void setDrowsyDriverAlert(byte drowsyDriverAlert) {
        this.mDrowsyDriverAlert = drowsyDriverAlert;
    }

    /**
     * @brief Getter method to get the value of Auto Hold.
     * @return byte[] : Auto Hold value.
     */
    public byte getAutoHold() {
        return mAutoHold;
    }

    /**
     * @brief Setter method to set the value of Auto Hold.
     * @param autoHold : Auto Hold value.
     */
    public void setAutoHold(byte autoHold) {
        this.mAutoHold = autoHold;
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
}
