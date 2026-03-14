/**
 * @file Tgwa1StatusReq.java
 * @brief This class is the structure for Tgwa1 Status Request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Dhanya T
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

public class Tgwa1StatusReq {

    /**
     * Variable to store the value of Heated seat front left status.
     */
    private byte mHeatedSeatFl;

    /**
     * Variable to store the value of Heated seat front right status.
     */
    private byte mHeatedSeatFr;

    /**
     * Variable to store the value of Vented seat front left status.
     */
    private byte mVentedSeatFl;

    /**
     * Variable to store the value of Vented seat front right status.
     */
    private byte mVentedSeatFr;

    /**
     * Variable to store the value of Heated steering wheel status.
     */
    private byte mHeatedSteeringWheel;

    /**
     * Variable to store the value of ThirdHeadRest Req.
     */
    private byte mThirdHeadRestReq;

    /**
     * Default Constructor.
     */
    public Tgwa1StatusReq() {
        entryLog();
        mHeatedSeatFl = 0x00;
        mHeatedSeatFr = 0x00;
        mVentedSeatFl = 0x00;
        mVentedSeatFr = 0x00;
        mHeatedSteeringWheel = 0x00;
        mThirdHeadRestReq = 0x00;

        exitLog();
    }

    /**
     * @brief Getter method to get the value of heated seat front left.
     * @return byte : Value of heated seat front left.
     */
    public byte getHeatedSeatFl() {
        return mHeatedSeatFl;
    }

    /**
     * @brief Setter method to set the value of heated seat front left.
     * @param frontLeft : Value of heated heat front left.
     */
    public void setHeatedSeatFl(byte frontLeft) {
        this.mHeatedSeatFl = frontLeft;
    }

    /**
     * @brief Getter method to get the value of heated seat front right.
     * @return byte : Value of heated seat front right.
     */
    public byte getHeatedSeatFr() {
        return mHeatedSeatFr;
    }

    /**
     * @brief Setter method to set the value of heated seat front right.
     * @param frontRight : Value of heated seat front right.
     */
    public void setHeatedSeatFr(byte frontRight) {
        this.mHeatedSeatFr = frontRight;
    }

    /**
     * @brief Getter method to get the value of vented seat front left.
     * @return byte : Value of vented seat front left.
     */
    public byte getVentedSeatFl() {
        return mVentedSeatFl;
    }

    /**
     * @brief Setter method to set the value of vented seat front left.
     * @param frontLeft : Value of vented seat front left.
     */
    public void setVentedSeatFl(byte frontLeft) {
        this.mVentedSeatFl = frontLeft;
    }

    /**
     * @brief Getter method to get the value of vented seat front right.
     * @return byte : Value of vented seat front right.
     */
    public byte getVentedSeatFr() {
        return mVentedSeatFr;
    }

    /**
     * @brief Setter method to set the value of vented seat front right.
     * @param frontRight : Value of vented seat front right.
     */
    public void setVentedSeatFr(byte frontRight) {
        this.mVentedSeatFr = frontRight;
    }

    /**
     * @brief Getter method to get the value of heated steering wheel.
     * @return byte : Value of heated steering wheel.
     */
    public byte getHeatedSteeringWheel() {
        return mHeatedSteeringWheel;
    }

    /**
     * @brief Setter method to set the value of heated steering wheel.
     * @param heatedSteeringWheel : Value of heated steering wheel.
     */
    public void setHeatedSteeringWheel(byte heatedSteeringWheel) {
        this.mHeatedSteeringWheel = heatedSteeringWheel;
    }

    /**
     * @brief Getter method to get the value of  ThirdHeadRest Req.
     * @return byte : Value of ThirdHeadRest Req.
     */

    public byte getThirdHeadRestReq() {
        return mThirdHeadRestReq;
    }

    /**
     * @brief Setter method to set the value of ThirdHeadRest Req.
     * @param thirdHeadRestReq : Value of ThirdHeadRest Req.
     */
    public void setThirdHeadRestReq(byte thirdHeadRestReq) {
        this.mThirdHeadRestReq = thirdHeadRestReq;

    }

}
