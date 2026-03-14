/**
 * @file      TelematicsClimateReq.java
 * @brief     This class is the structure for tgwhvacctrl request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Dhanya T
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

/**
 * @brief This class is the structure for tgwHvacCtrl request.
 */
public class TgwHvacCtrlReq {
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
     * Variable to store the value of Rear Defrost.
     */
    private byte mRearDefrost;

    /**
     * Variable to store the value of Recric.
     */
    private byte mRecirc;

    /**
     * Variable to store the value of Front Power.
     */
    private byte mPower;

    /**
     * Variable to store the value of Sync.
     */
    private byte mSync;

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
     * Variable to store the value of Rear auto.
     */
    private byte mRearAuto;

    /**
     * Variable to store the value of rear hvac power
     */
    private byte mRearPower;

    /**
     * variable to store value of rear hvac mode
     */
    private byte mRearModeReq;

    /**
     * Variable to store value of rear blower
     */
    private byte mRearFuncReq;

    /**
     * Variable to store value of rear sync
     */
    private byte mRearSyncReq;

    /**
     * Variable to store value of rear lock
     */
    private byte mRearLock;

    /**
     * Default Constructor.
     */
    public TgwHvacCtrlReq() {
        entryLog();
        mAirCondition = 0x00;
        mMaxAirCondition = 0x00;
        mAuto = 0x00;
        mRearDefrost = 0x00;
        mRecirc = 0x00;
        mPower = 0x00;
        mSync = 0x00;
        mFuncReq = 0x00;
        mJumpVal = 0x00;
        mModeReq = 0x00;
        mRearAuto = 0x00;
        mRearPower = 0x00;
        mRearModeReq = 0x00;
        mRearFuncReq = 0x00;
        mRearSyncReq = 0x00;
        mRearLock = 0x00;
        exitLog();
    }

    /**
     * @return byte : Value of Air Condition.
     * @brief Getter method to get the value of Air Condition.
     */
    public byte getAirCondition() {
        return mAirCondition;
    }

    /**
     * @param airCondition : Value of Air Condition.
     * @brief Setter method to set the value of Air Condition.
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
     * @return byte : Value of Auto.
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
     * @brief Getter method to get the value of Rear Defrost.
     * @return byte : Value of Rear Defrost.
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
     * @brief Getter method to get the value of Recirculation.
     * @return byte : Value of Recirculation.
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
     * @brief Getter method to get the value of Function Req.
     * @return byte : Value of Func Req.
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
     * @return byte : Value of Jump value.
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
     * @return byte : Value of Mode Req.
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
     * @brief Method to get the rear auto
     * @return byte : value of rear auto req
     */
    public byte getRearAuto() {
        return mRearAuto;
    }

    /**
     * @brief Setter method to set rear auto
     * @param rearAuto : Value rear auto
     */
    public void setRearAuto(byte rearAuto) {
        mRearAuto = rearAuto;
    }

    /**
     * @brief Method to get rear power
     * @return byte : value rear power
     */
    public byte getRearPower() {
        return mRearPower;
    }

    /**
     * @brief Method to set rear power
     * @param rearPower : value of rear power
     */
    public void setRearPower(byte rearPower) {
        mRearPower = rearPower;
    }

    /**
     * @brief  Method to get rear mode request.
     * @return byte : Value rear mode request.
     */
    public byte getRearModeReq() {
        return mRearModeReq;
    }

    /**
     * @brief Method to set rear mode request.
     * @param rearModeReq : Value of rear mode request.
     */
    public void setRearModeReq(byte rearModeReq) {
        mRearModeReq = rearModeReq;
    }

    /**
     * @brief  Method to get rear function request.
     * @return byte : Value of rear function request.
     */
    public byte getRearFuncReq() {
        return mRearFuncReq;
    }

    /**
     * @brief Method to set rear function request.
     * @param rearFuncReq : Value of rear function request.
     */
    public void setRearFuncReq(byte rearFuncReq) {
        mRearFuncReq = rearFuncReq;
    }

    /**
     * @brief  Method to get rear sync request.
     * @return byte : Value of rear sync request.
     */
    public byte getRearSyncReq() {
        return mRearSyncReq;
    }

    /**
     * @brief Method to set rear sync request.
     * @param rearSyncReq : Value of rear sync.
     */
    public void setRearSyncReq(byte rearSyncReq) {
        mRearSyncReq = rearSyncReq;
    }

    /**
     * @brief  Method to get rear lock.
     * @return byte : Value of rear lock
     */
    public byte getRearLock() {
        return mRearLock;
    }

    /**
     * @brief Method to set rear lock.
     * @param rearLock : Value of rear lock.
     */
    public void setRearLock(byte rearLock) {
        mRearLock = rearLock;
    }

}
