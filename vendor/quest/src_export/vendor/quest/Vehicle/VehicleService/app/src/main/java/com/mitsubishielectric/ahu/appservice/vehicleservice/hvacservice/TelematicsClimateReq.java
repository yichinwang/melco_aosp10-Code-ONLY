/**
 * @file      TelematicsClimateReq.java
 * @brief     This class is the structure for telematic climate request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;


/**
 * @brief This class is the structure for telematic climate request.
 */
public class TelematicsClimateReq {

    /**
     * Variable to store the value of Air condition.
     */
    private byte mAirCondition;

    /**
     * Variable to store the value of Max Air condition.
     */
    private byte mMaxAirCondition;

    /**
     * Variable to store the value of Auto.
     */
    private byte mAuto;

    /**
     * Variable to store the value of Front defrost.
     */
    private byte mFrontDefrost;

    /**
     * Variable to store the value of Rear Defrost.
     */
    private byte mRearDefrost;

    /**
     * Variable to store the value of Max Defrost.
     */
    private byte mMaxDefrost;

    /**
     * Variable to store the value of Mode Defrost.
     */
    private byte mModeDefrost;

    /**
     * Variable to store the value of Mode Panel.
     */
    private byte mModePanel;

    /**
     * Variable to store the value of Mode Floor.
     */
    private byte mModeFloor;

    /**
     * Variable to store the value of Recric.
     */
    private byte mRecirc;

    /**
     * Variable to store the value of Front Power.
     */
    private byte mPower;

    /**
     * Variable to store the value of Func Req.
     */
    private byte mFuncReq;

    /**
     * Variable to store the value of Jump Val.
     */
    private byte mJumpVal;

    /**
     * Variable to store the value of Mode Req.
     */
    private byte mModeReq;

    /**
     * Variable to store the value of Sync.
     */
    private byte mSync;

    /**
     * Variable to store the value of Heated seat front left status.
     */
    private byte mHeatedSeatFl;

    /**
     * Variable to store the value of Heated seat front right status.
     */
    private byte mHeatedSeatFr;

    /**
     * Default Constructor.
     */
    public TelematicsClimateReq() {

        entryLog();
        mAirCondition = 0x00;
        mMaxAirCondition = 0x00;
        mAuto = 0x00;
        mFrontDefrost = 0x00;
        mRearDefrost = 0x00;
        mMaxDefrost = 0x00;
        mModeDefrost = 0x00;
        mModePanel = 0x00;
        mModeFloor = 0x00;
        mRecirc = 0x00;
        mPower = 0x00;
        mFuncReq = 0x00;
        mJumpVal = 0x00;
        mModeReq = 0x00;
        mSync = 0x00;
        mHeatedSeatFl = 0x00;
        mHeatedSeatFr = 0x00;

        exitLog();
    }

    /**
     * @brief Getter method to get the value of Air Condition.
     * @return byte : Value of Air Condition.
     */
    public byte getAirCondition() {
        return mAirCondition;
    }

    /**
     * @brief Setter method to set the value of Air Condition.
     * @param airCondition : Value of Air Condition.
     */
    public void setAirCondition(byte airCondition) {
        this.mAirCondition = airCondition;
    }

    /**
     * @brief Getter method to get the value of Max Air condition.
     * @return byte : Value of Max Air condition.
     */
    public byte getMaxAirCondition() {
        return mMaxAirCondition;
    }

    /**
     * @brief Setter method to set the value of Max Air condition.
     * @param maxAirCondition : Value of Max Air condition.
     */
    public void setMaxAirCondition(byte maxAirCondition) {
        this.mMaxAirCondition = maxAirCondition;
    }

    /**
     * @brief Getter method to get the value of Auto.
     * @return byte : Value of Air Condition.
     */
    public byte getAuto() {
        return mAuto;
    }

    /**
     * @brief Setter method to set the value of Auto.
     * @param auto : Value of Auto.
     */
    public void setAuto(byte auto) {
        this.mAuto = auto;
    }

    /**
     * @brief Getter method to get the value of Front Defrost.
     * @return byte : Value of Air Condition.
     */
    public byte getFrontDefrost() {
        return mFrontDefrost;
    }

    /**
     * @brief Setter method to set the value of Front Defrost.
     * @param frontDefrost : Value of Front Defrost.
     */
    public void setFrontDefrost(byte frontDefrost) {
        this.mFrontDefrost = frontDefrost;
    }

    /**
     * @brief Getter method to get the value of Rear Defrost.
     * @return byte : Value of Air Condition.
     */
    public byte getRearDefrost() {
        return mRearDefrost;
    }

    /**
     * @brief Setter method to set the value of Rear Defrost.
     * @param rearDefrost : Value of Rear Defrost.
     */
    public void setRearDefrost(byte rearDefrost) {
        this.mRearDefrost = rearDefrost;
    }

    /**
     * @brief Getter method to get the value of Max Defrost.
     * @return byte : Value of Air Condition.
     */
    public byte getMaxDefrost() {
        return mMaxDefrost;
    }

    /**
     * @brief Setter method to set the value of Max Defrost.
     * @param maxDefrost : Value of Max Defrost.
     */
    public void setMaxDefrost(byte maxDefrost) {
        this.mMaxDefrost = maxDefrost;
    }

    /**
     * @brief Getter method to get the value of Mode Defrost.
     * @return byte : Value of Air Condition.
     */
    public byte getModeDefrost() {
        return mModeDefrost;
    }

    /**
     * @brief Setter method to set the value of Mode Defrost.
     * @param modeDefrost : Value of Mode Defrost.
     */
    public void setModeDefrost(byte modeDefrost) {
        this.mModeDefrost = modeDefrost;
    }

    /**
     * @brief Getter method to get the value of Mode Panel.
     * @return byte : Value of Air Condition.
     */
    public byte getModePanel() {
        return mModePanel;
    }

    /**
     * @brief Setter method to set the value of Mode Panel.
     * @param modePanel : Value of Mode Panel.
     */
    public void setModePanel(byte modePanel) {
        this.mModePanel = modePanel;
    }

    /**
     * @brief Getter method to get the value of Mode Floor.
     * @return byte : Value of Air Condition.
     */
    public byte getModeFloor() {
        return mModeFloor;
    }

    /**
     * @brief Setter method to set the value of Mode Floor.
     * @param modeFloor : Value of Mode Floor.
     */
    public void setModeFloor(byte modeFloor) {
        this.mModeFloor = modeFloor;
    }

    /**
     * @brief Getter method to get the value of Recirculation.
     * @return byte : Value of Air Condition.
     */
    public byte getRecirc() {
        return mRecirc;
    }

    /**
     * @brief Setter method to set the value of Recirculation.
     * @param recirc : Value of Recirculation.
     */
    public void setRecirc(byte recirc) {
        this.mRecirc = recirc;
    }

    /**
     * @brief Getter method to get the value of Power.
     * @return byte : Value of Power.
     */
    public byte getHvacPower() {
        return mPower;
    }

    /**
     * @brief Setter method to set the value of Power.
     * @param power : Value of Power.
     */
    public void setHvacPower(byte power) {
        this.mPower = power;
    }

    /**
     * @brief Getter method to get the value of Function Req.
     * @return byte : Value of Air Condition.
     */
    public byte getFuncReq() {
        return mFuncReq;
    }

    /**
     * @brief Setter method to set the value of Func Req.
     * @param funcReq : Value of Func Req.
     */
    public void setFuncReq(byte funcReq) {
        this.mFuncReq = funcReq;
    }

    /**
     * @brief Getter method to get the value of Jump Value.
     * @return byte : Value of Air Condition.
     */
    public byte getJumpVal() {
        return mJumpVal;
    }

    /**
     * @brief Setter method to set the value of Jump Val.
     * @param jumpVal : Value of Jump val.
     */
    public void setJumpVal(byte jumpVal) {
        this.mJumpVal = jumpVal;
    }

    /**
     * @brief Getter method to get the value of Mode Req.
     * @return byte : Value of Air Condition.
     */
    public byte getModeReq() {
        return mModeReq;
    }

    /**
     * @brief Setter method to set the value of Mode Req.
     * @param modeReq : Value of Mode Req.
     */
    public void setModeReq(byte modeReq) {
        this.mModeReq = modeReq;
    }

    /**
     * @brief Getter method to get the value of Sync.
     * @return byte : Value of Air Condition.
     */
    public byte getSync() {
        return mSync;
    }

    /**
     * @brief Setter method to set the value of Sync.
     * @param sync : Value of Sync.
     */
    public void setSync(byte sync) {
        this.mSync = sync;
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
     * @param frontRight : Value of heated heat front right.
     */
    public void setHeatedSeatFr(byte frontRight) {
        this.mHeatedSeatFr = frontRight;
    }

}
