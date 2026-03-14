/**
 * @file      Setting4ResponseStructure.java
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
 * @brief This class represents the structure for setting4 response.
 */
public class Setting4ResponseStructure {

    /**
     * Variable to store the value of Traffic sign warning.
     */
    private byte mTrafficSignWarnReq;

    /**
     * Variable to store the value of sign capture mode.
     */
    private byte mSignCaptureModeReq;

    /**
     * Variable to store the value of New Speed zone.
     */
    private byte mNewSpdZoneIndReq;

    /**
     * Variable to store the value of GreetingLightLevel
     */
    private byte mGreetingLightLevel;

    /**
     * Variable to store the value of HeadlampOnWithWiperEnable
     */
    private byte mHeadlampOnWithWiperEnable;

    /**
     * Variable to store the value of EChargeSocRange.
     */
    private byte mEchargeSocRange;



    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public Setting4ResponseStructure() {
        entryLog();
        mTrafficSignWarnReq = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mSignCaptureModeReq = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mNewSpdZoneIndReq = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mEchargeSocRange = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mGreetingLightLevel = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHeadlampOnWithWiperEnable = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        exitLog();
    }

    /**
     * @brief Parametrized constructor to initialize the variables based on the response.
     * @param data : Data byte array.
     */
    public Setting4ResponseStructure(byte[] data) {
        entryLog();
        if (data.length == VsmServiceConstants.SETTING4_SIZE) {
            mTrafficSignWarnReq =
                    data[VsmServiceConstants.Settings4DataPosition.TRAFFIC_SIGN_WARN];
            mSignCaptureModeReq = data[VsmServiceConstants.Settings4DataPosition.SIGN_CAPTURE_MODE];
            mNewSpdZoneIndReq = data[VsmServiceConstants.Settings4DataPosition.NEW_SPEED_ZONE];
            mEchargeSocRange = data[VsmServiceConstants.Settings4DataPosition.E_CHARGE_SOC_RANGE];
            mGreetingLightLevel = data[VsmServiceConstants.Settings4DataPosition.GREETING_LIGHT_LEVEL];
            mHeadlampOnWithWiperEnable
                    = data[VsmServiceConstants.Settings4DataPosition.HEADLAMP_ON_WITH_WIPER_ENABLE];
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
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
                setTrafficSignWarn((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER:
                setSignCaptureModeReq((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
                setNewSpdZoneIndReq((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE:
                setEchargeSocRange((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL:
                setGreetingLightLevel((byte) data);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:
                setHeadlampOnWithWiperEnable((byte) data);
                break;
            default:
                break;
        }
    }

    /**
     * @brief Method to get Traffic Sign Warn value.
     * @return bye : sound horn lock value.
     */
    public byte getTrafficSignWarn() {
        return mTrafficSignWarnReq;
    }

    /**
     * @brief Method to set value to Traffic Sign Warn.
     * @param trafficSignWarnReq : soundHornLock value.
     */
    public void setTrafficSignWarn(byte trafficSignWarnReq) {
        this.mTrafficSignWarnReq = trafficSignWarnReq;
    }

    /**
     * @brief Method to get the Sign Capture Mode value.
     * @return byte : heated seat front left value.
     */
    public byte getSignCaptureModeReq() {
        return mSignCaptureModeReq;
    }

    /**
     * @brief Method to set the Sign Capture Mode value.
     * @param signCaptureModeReq : heated seat value.
     */
    public void setSignCaptureModeReq(byte signCaptureModeReq) {
        this.mSignCaptureModeReq = signCaptureModeReq;
    }

    /**
     * @brief Method to get New Speed Zone Ind Req.
     * @return byte : front left value.
     */
    public byte getNewSpdZoneIndReq() {
        return mNewSpdZoneIndReq;
    }

    /**
     * @brief Method to set New Speed Zone Ind Req value.
     * @param newSpdZoneIndReq : front left value.
     */
    public void setNewSpdZoneIndReq(byte newSpdZoneIndReq) {
        this.mNewSpdZoneIndReq = newSpdZoneIndReq;
    }

    /**
     * @brief Method to get EchargeSocRange.
     * @return byte : EchargeSocRange value.
     */
    public byte getEchargeSocRange() {
        return mEchargeSocRange;
    }

    /**
     * @brief Method to set EchargeSocRange value.
     * @param echargeSocRange : EchargeSocRange value.
     */
    public void setEchargeSocRange(byte echargeSocRange) {
        this.mEchargeSocRange = echargeSocRange;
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
     * @brief Getter method to get the value of Headlamp on with Wipers.
     * @return byte : Value of Headlamp on with Wipers.
     */
    public byte getHeadlampOnWithWiperEnable() {
        return mHeadlampOnWithWiperEnable;
    }

    /**
     * @brief Setter method to set the value of Headlamp on with Wipers.
     * @param headlampOnWithWiperEnable : Value of Headlamp on with Wipers.
     */
    public void setHeadlampOnWithWiperEnable(byte headlampOnWithWiperEnable) {
        this.mHeadlampOnWithWiperEnable = headlampOnWithWiperEnable;
    }
}
