/**
 * @file      SettingWl23ResponseStructure.java
 * @brief     This class represents the structure for setting response for WL23
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shifna S
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;


public class SettingWl23ResponseStructure {
    /**
     * Variable to store the value of Rear Seat Alert
     */
    private byte mFoaAlertType;

    /**
     * Variable to store the value of Traffic Sign Assist offset KPH
     */
    private byte mTsiOffsetKph;

    /**
     * Variable to store the value of Traffic Sign Assist offset MPH
     */
    private byte mTsiOffsetMph;

    /**
     * Variable to store the value of Default Ride Height.
     */
    private byte mDefaulRideHeight;

    /**
     * Variable to store the value of Aux 1 Power Source.
     */
    private byte mAux1Pwrmd;

    /**
     * Variable to store the value of Aux 2 Power Source.
     */
    private byte mAux2Pwrmd;

    /**
     * Variable to store the value of Aux 3 Power Source.
     */
    private byte mAux3Pwrmd;

    /**
     * Variable to store the value of Aux 4 Power Source.
     */
    private byte mAux4Pwrmd;

    /**
     * Variable to store the value of Aux 5 Power Source.
     */
    private byte mAux5Pwrmd;

    /**
     * Variable to store the value of Aux 6 Power Source.
     */
    private byte mAux6Pwrmd;

    /**
     * Variable to store the value of Aux 1 Type.
     */
    private byte mAux1Type;

    /**
     * Variable to store the value of Aux 2 Type.
     */
    private byte mAux2Type;

    /**
     * Variable to store the value of Aux 3 Type.
     */
    private byte mAux3Type;

    /**
     * Variable to store the value of Aux 4 Type.
     */
    private byte mAux4Type;

    /**
     * Variable to store the value of Aux 5 Type.
     */
    private byte mAux5Type;

    /**
     * Variable to store the value of Aux 6 Type.
     */
    private byte mAux6Type;

    /**
     * Variable to store the value of Aux 1 Recall Last State.
     */
    private byte mAux1HlEnbl;

    /**
     * Variable to store the value of Aux 2 Recall Last State.
     */
    private byte mAux2HlEnbl;

    /**
     * Variable to store the value of Aux 3 Recall Last State.
     */
    private byte mAux3HlEnbl;

    /**
     * Variable to store the value of Aux 4 Recall Last State.
     */
    private byte mAux4HlEnbl;

    /**
     * Variable to store the value of Aux 5 Recall Last State.
     */
    private byte mAux5HlEnbl;


    /**
     * Variable to store the value of Aux 6 Recall Last State.
     */
    private byte mAux6HlEnbl;

    /**
     * Variable to store the value of Rear Guidance Lights with Cargo Lights.
     */
    private byte mRearGuiLgtWithCargoLights;

    /**
     * Variable to store the value of Fuel Saver Display.
     */
    private byte mFuelSaverDisplay;

    /**
     * Default Constructor.
     */
    public SettingWl23ResponseStructure() {
        mFoaAlertType = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mTsiOffsetKph = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mTsiOffsetMph = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux1Pwrmd = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux2Pwrmd = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux3Pwrmd = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux4Pwrmd = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux5Pwrmd = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux6Pwrmd = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux1Type = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux2Type = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux3Type = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux4Type = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux5Type = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux6Type = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux1HlEnbl = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux2HlEnbl = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux3HlEnbl = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux4HlEnbl = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux5HlEnbl = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mAux6HlEnbl = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mDefaulRideHeight = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearGuiLgtWithCargoLights = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mFuelSaverDisplay = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
    }

    /**
     * @brief This method is used to set any one telematic data based on type.
     * @param settingId : Kind constant.
     * @param settingValue : Telematic data.
     */
    public void setData(int settingId, int settingValue) {
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23:
                setFoaAlertType((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23:
                setTsiOffsetKph((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23:
                setTsiOffsetMph((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_POWER_SOURCE:
                setAux1Pwrmd((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_POWER_SOURCE:
                setAux2Pwrmd((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_POWER_SOURCE:
                setAux3Pwrmd((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_POWER_SOURCE:
                setAux4Pwrmd((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_POWER_SOURCE:
                setAux5Pwrmd((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_POWER_SOURCE:
                setAux6Pwrmd((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_TYPE:
                setAux1Type((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_TYPE:
                setAux2Type((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_TYPE:
                setAux3Type((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_TYPE:
                setAux4Type((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_TYPE:
                setAux5Type((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_TYPE:
                setAux6Type((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_RECALL_LAST_STATE:
                setAux1HlEnbl((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_RECALL_LAST_STATE:
                setAux2HlEnbl((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_RECALL_LAST_STATE:
                setAux3HlEnbl((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_RECALL_LAST_STATE:
                setAux4HlEnbl((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_RECALL_LAST_STATE:
                setAux5HlEnbl((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_RECALL_LAST_STATE:
                setAux6HlEnbl((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT:
                setDefaulRideHeight((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS:
                setRearGuiLgtWithCargoLights((byte) settingValue);
                break;
            case VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
                setFuelSaverDisplay((byte) settingValue);
                break;
            default:
                break;
        }
    }

    /**
     * @brief Getter method to get the value of Rear Seat Alert.
     * @return byte : Value of Rear Seat Alert.
     */
    public byte getFuelSaverDisplay() {
        return mFuelSaverDisplay;
    }

    /**
     * @brief Setter method to set the value of Rear Seat Alertl.
     * @param  mFuelSaverDisplay : Value of Rear Seat Alert.
     */
    public void setFuelSaverDisplay(byte mFuelSaverDisplay) {
        this.mFuelSaverDisplay = mFuelSaverDisplay;
    }

    /**
     * @brief Getter method to get the value of Rear Seat Alert.
     * @return byte : Value of Rear Seat Alert.
     */
    public byte getFoaAlertType() {
        return mFoaAlertType;
    }

    /**
     * @brief Setter method to set the value of Rear Seat Alertl.
     * @param  mFoaAlertType : Value of Rear Seat Alert.
     */
    public void setFoaAlertType(byte mFoaAlertType) {
        this.mFoaAlertType = mFoaAlertType;
    }

    /**
     * @brief Getter method to get the value of TSI Offset KPH.
     * @return byte : Value of Rear Seat Alert.
     */
    public byte getTsiOffsetKph() {
        return mTsiOffsetKph;
    }

    /**
     * @brief Setter method to set the value of TSI Offset KPH..
     * @param  mTsiOffsetKph : Value of Rear Seat Alert.
     */

    public void setTsiOffsetKph(byte mTsiOffsetKph) {
        this.mTsiOffsetKph = mTsiOffsetKph;
    }

    /**
     * @brief Getter method to get the value of TSI Offset MPH.
     * @return byte : Value of Rear Seat Alert.
     */
    public byte getTsiOffsetMph() {
        return mTsiOffsetMph;
    }

    /**
     * @brief Setter method to set the value of TSI Offset MPH..
     * @param  mTsiOffsetMph : Value of Rear Seat Alert.
     */
    public void setTsiOffsetMph(byte mTsiOffsetMph) {
        this.mTsiOffsetMph = mTsiOffsetMph;
    }

    /**
     * @brief Getter method to get the value of  Default Ride Height.
     * @return byte : Value of  Default Ride Height.
     */
    public byte getDefaulRideHeight() {
        return mDefaulRideHeight;
    }

    /**
     * @brief Setter method to set the value of Default Ride Height.
     * @param  mDefaulRideHeight : Value of Rear Seat Alert.
     */
    public void setDefaulRideHeight(byte mDefaulRideHeight) {
        this.mDefaulRideHeight = mDefaulRideHeight;
    }

    /**
     * @brief Getter method to get the value of Aux 1 Power Source.
     * @return byte : Value of Aux 1 Power Source.
     */
    public byte getAux1Pwrmd() {
        return mAux1Pwrmd;
    }

    /**
     * @brief Setter method to set the value of Aux 1 Power Source.
     * @param  mAux1Pwrmd : Value of Aux 1 Power Source.
     */
    public void setAux1Pwrmd(byte mAux1Pwrmd) {
        this.mAux1Pwrmd = mAux1Pwrmd;
    }

    /**
     * @brief Getter method to get the value of Aux 2 Power Source.
     * @return byte : Value of Aux 2 Power Source.
     */
    public byte getAux2Pwrmd() {
        return mAux2Pwrmd;
    }

    /**
     * @brief Setter method to set the value of Aux 2 Power Source.
     * @param  mAux2Pwrmd : Value of Aux 2 Power Source.
     */
    public void setAux2Pwrmd(byte mAux2Pwrmd) {
        this.mAux2Pwrmd = mAux2Pwrmd;
    }

    /**
     * @brief Getter method to get the value of Aux 3 Power Source.
     * @return byte : Value of Aux 3 Power Source.
     */
    public byte getAux3Pwrmd() {
        return mAux3Pwrmd;
    }

    /**
     * @brief Setter method to set the value of Aux 3 Power Source.
     * @param  mAux3Pwrmd : Value of Aux 3 Power Source.
     */
    public void setAux3Pwrmd(byte mAux3Pwrmd) {
        this.mAux3Pwrmd = mAux3Pwrmd;
    }

    /**
     * @brief Getter method to get the value of Aux 4 Power Source.
     * @return byte : Value of Aux 4 Power Source.
     */
    public byte getAux4Pwrmd() {
        return mAux4Pwrmd;
    }

    /**
     * @brief Setter method to set the value of Aux 4 Power Source.
     * @param  mAux4Pwrmd : Value of Aux 4 Power Source.
     */
    public void setAux4Pwrmd(byte mAux4Pwrmd) {
        this.mAux4Pwrmd = mAux4Pwrmd;
    }

    /**
     * @brief Getter method to get the value of Aux 5 Power Source.
     * @return byte : Value of Aux 5 Power Source.
     */
    public byte getAux5Pwrmd() {
        return mAux5Pwrmd;
    }

    /**
     * @brief Setter method to set the value of Aux 5 Power Source.
     * @param  mAux5Pwrmd : Value of Aux 5 Power Source.
     */
    public void setAux5Pwrmd(byte mAux5Pwrmd) {
        this.mAux5Pwrmd = mAux5Pwrmd;
    }

    /**
     * @brief Getter method to get the value of Aux 6 Power Source.
     * @return byte : Value of Aux 1 Power Source.
     */
    public byte getAux6Pwrmd() {
        return mAux6Pwrmd;
    }

    /**
     * @brief Setter method to set the value of Aux 6 Power Source.
     * @param  mAux6Pwrmd : Value of Aux 1 Power Source.
     */
    public void setAux6Pwrmd(byte mAux6Pwrmd) {
        this.mAux6Pwrmd = mAux6Pwrmd;
    }

    /**
     * @brief Getter method to get the value of Aux 1 Recall Last State.
     * @return byte : Value of Aux 1 Recall Last State.
     */
    public byte getAux1HlEnbl() {
        return mAux1HlEnbl;
    }

    /**
     * @brief Setter method to set the value of Aux 1 Recall Last State.
     * @param  mAux1HlEnbl : Value of Aux 1 Recall Last State.
     */
    public void setAux1HlEnbl(byte mAux1HlEnbl) {
        this.mAux1HlEnbl = mAux1HlEnbl;
    }

    /**
     * @brief Getter method to get the value of Aux 2 Recall Last State.
     * @return byte : Value of Aux 2 Power Source.
     */
    public byte getAux2HlEnbl() {
        return mAux2HlEnbl;
    }

    /**
     * @brief Setter method to set the value of Aux 2 Recall Last State.
     * @param  mAux2HlEnbl : Value of Aux 2 Recall Last State.
     */
    public void setAux2HlEnbl(byte mAux2HlEnbl) {
        this.mAux2HlEnbl = mAux2HlEnbl;
    }

    /**
     * @brief Getter method to get the value of Aux 3 Recall Last State.
     * @return byte : Value of Aux 3 Recall Last State.
     */
    public byte getAux3HlEnbl() {
        return mAux3HlEnbl;
    }

    /**
     * @brief Setter method to set the value of Aux 3 Recall Last State.
     * @param  mAux3HlEnbl : Value of Aux 3 Recall Last State.
     */
    public void setAux3HlEnbl(byte mAux3HlEnbl) {
        this.mAux3HlEnbl = mAux3HlEnbl;
    }

    /**
     * @brief Getter method to get the value of Aux 4 Recall Last State.
     * @return byte : Value of Aux 4 Recall Last State.
     */
    public byte getAux4HlEnbl() {
        return mAux4HlEnbl;
    }

    /**
     * @brief Setter method to set the value of Aux 4 Recall Last State.
     * @param  mAux4HlEnbl : Value of Aux 4 Recall Last State.
     */
    public void setAux4HlEnbl(byte mAux4HlEnbl) {
        this.mAux4HlEnbl = mAux4HlEnbl;
    }

    /**
     * @brief Getter method to get the value of Aux 5 Recall Last State.
     * @return byte : Value of Aux 5 Recall Last State.
     */
    public byte getAux5HlEnbl() {
        return mAux5HlEnbl;
    }

    /**
     * @brief Setter method to set the value of Aux 5 Recall Last State.
     * @param  mAux5HlEnbl : Value of Aux 5 Recall Last State.
     */
    public void setAux5HlEnbl(byte mAux5HlEnbl) {
        this.mAux5HlEnbl = mAux5HlEnbl;
    }

    /**
     * @brief Getter method to get the value of Aux 6 Recall Last State.
     * @return byte : Value of Aux 6 Recall Last State.
     */
    public byte getAux6HlEnbl() {
        return mAux6HlEnbl;
    }

    /**
     * @brief Setter method to set the value of Aux 6 Recall Last State.
     * @param  mAux6HlEnbl : Value of Aux 6 Recall Last State.
     */
    public void setAux6HlEnbl(byte mAux6HlEnbl) {
        this.mAux6HlEnbl = mAux6HlEnbl;
    }

    /**
     * @brief Getter method to get the value of Aux 1 Type.
     * @return byte : Value of Aux 1 Type.
     */
    public byte getAux1Type() {
        return mAux1Type;
    }

    /**
     * @brief Setter method to set the value of Aux 2 Type.
     * @param  mAux1Type : Value of Aux 2 Type.
     */
    public void setAux1Type(byte mAux1Type) {
        this.mAux1Type = mAux1Type;
    }

    /**
     * @brief Getter method to get the value of Aux 2 Type.
     * @return byte : Value of Aux 2 Type.
     */
    public byte getAux2Type() {
        return mAux2Type;
    }


    /**
     * @brief Setter method to set the value of Aux 2 Type.
     * @param  mAux2Type : Value of Aux 2 Type.
     */
    public void setAux2Type(byte mAux2Type) {
        this.mAux2Type = mAux2Type;
    }

    /**
     * @brief Getter method to get the value of Aux 3 Type.
     * @return byte : Value of Aux 3 Type.
     */
    public byte getAux3Type() {
        return mAux3Type;
    }

    /**
     * @brief Setter method to set the value of Aux 3 Type.
     * @param  mAux3Type : Value of Aux 3 Type.
     */
    public void setAux3Type(byte mAux3Type) {
        this.mAux3Type = mAux3Type;
    }

    /**
     * @brief Getter method to get the value of Aux 4 Type.
     * @return byte : Value of Aux 4 Type.
     */
    public byte getAux4Type() {
        return mAux4Type;
    }

    /**
     * @brief Setter method to set the value of Aux 4 Type.
     * @param  mAux4Type : Value of Aux 4 Type.
     */
    public void setAux4Type(byte mAux4Type) {
        this.mAux4Type = mAux4Type;
    }

    /**
     * @brief Getter method to get the value of Aux 5 Type.
     * @return byte : Value of Aux 5 Type.
     */
    public byte getAux5Type() {
        return mAux5Type;
    }

    /**
     * @brief Setter method to set the value of Aux 5 Type.
     * @param  mAux5Type : Value of Aux 5 Type.
     */
    public void setAux5Type(byte mAux5Type) {
        this.mAux5Type = mAux5Type;
    }

    /**
     * @brief Getter method to get the value of Aux 6 Type.
     * @return byte : Value of Aux 6 Type.
     */
    public byte getAux6Type() {
        return mAux6Type;
    }

    /**
     * @brief Setter method to set the value of Aux 1 Type.
     * @param  mAux6Type : Value of Aux 6 Type.
     */
    public void setAux6Type(byte mAux6Type) {
        this.mAux6Type = mAux6Type;
    }


    /**
     * @brief Getter method to get the value of Rear Guidance Lights with Cargo Lights.
     * @return byte : Value of Rear Guidance Lights with Cargo Lights.
     */
    public byte getRearGuiLgtWithCargoLights() {
        return mRearGuiLgtWithCargoLights;
    }

    /**
     * @brief Setter method to set the value of Rear Guidance Lights with Cargo Lights.
     * @param  mRearGuiLgtWithCargoLights : Value of Rear Guidance Lights with Cargo Lights.
     */
    public void setRearGuiLgtWithCargoLights(byte mRearGuiLgtWithCargoLights) {
        this.mRearGuiLgtWithCargoLights = mRearGuiLgtWithCargoLights;
    }
}
