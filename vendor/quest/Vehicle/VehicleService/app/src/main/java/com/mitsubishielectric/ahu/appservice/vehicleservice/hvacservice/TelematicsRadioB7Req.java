/**
 * @file      TelematicsRadioB7Req.java
 * @brief     This class is the structure for telematics radio b7 request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;


/**
 * @brief This class is the structure for telematics radio b7 request.
 */
public class TelematicsRadioB7Req {

    /**
     * Variable to store the value of Rear auto.
     */
    private byte mRearAuto;

    /**
     * Variable to store the value of Rear hvac.
     */
    private byte mRearHvacSwRq;

    /**
     * Variable to store the value of Rear Mode Panel.
     */
    private byte mRearModePanel;

    /**
     * Variable to store the value of Rear Mode Floor.
     */
    private byte mRearModeFloor;

    /**
     * Variable to store the value of Rear Lock.
     */
    private byte mRearLock;

    /**
     * Variable to store the value of Rear Sync.
     */
    private byte mRearSync;

    /**
     * Default Constructor.
     */
    public TelematicsRadioB7Req() {

        entryLog();
        mRearAuto = 0x00;
        mRearHvacSwRq = 0x00;
        mRearModePanel = 0x00;
        mRearModeFloor = 0x00;
        mRearLock = 0x00;
        mRearSync = 0x00;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Rear Auto.
     * @return byte : Value of rear auto.
     */
    public byte getRearAuto() {
        return mRearAuto;
    }

    /**
     * @brief Setter method to set the value of Rear Auto.
     * @param rearAuto : Value of rear auto.
     */
    public void setRearAuto(byte rearAuto) {
        this.mRearAuto = rearAuto;
    }

    /**
     * @brief Getter method to get the value of Rear havc sw rq.
     * @return byte : Value of rear hvac sw rq.
     */
    public byte getRearHvacSwRq() {
        return mRearHvacSwRq;
    }

    /**
     * @brief Setter method to set the value of Rear hvac sw rq.
     * @param rearHvacSwRq : Value of rear hvac sw rq.
     */
    public void setRearHvacSwRq(byte rearHvacSwRq) {
        this.mRearHvacSwRq = rearHvacSwRq;
    }

    /**
     * @brief Getter method to get the value of Rear mode panel.
     * @return byte : Value of rear mode panel.
     */
    public byte getRearModePanel() {
        return mRearModePanel;
    }

    /**
     * @brief Setter method to set the value of Rear mode panel.
     * @param rearModePanel : Value of rear mode panel.
     */
    public void setRearModePanel(byte rearModePanel) {
        this.mRearModePanel = rearModePanel;
    }

    /**
     * @brief Getter method to get the value of Rear mode floor.
     * @return byte : Value of rear mode floor.
     */
    public byte getRearModeFloor() {
        return mRearModeFloor;
    }

    /**
     * @brief Setter method to set the value of Rear Mode Floor.
     * @param rearModeFloor : Value of rear mode floor.
     */
    public void setRearModeFloor(byte rearModeFloor) {
        this.mRearModeFloor = rearModeFloor;
    }

    /**
     * @brief Getter method to get the value of Rear lock.
     * @return byte : Value of rear lock.
     */
    public byte getRearLock() {
        return mRearLock;
    }

    /**
     * @brief Setter method to set the value of Rear Lock.
     * @param rearLock : Value of rear lock.
     */
    public void setRearLock(byte rearLock) {
        this.mRearLock = rearLock;
    }

    /**
     * @brief Getter method to get the value of Rear Sync.
     * @return byte : Value of rear sync.
     */
    public byte getRearSync() {
        return mRearSync;
    }

    /**
     * @brief Setter method to set the value of Rear Sync.
     * @param rearSync : Value of rear sync.
     */
    public void setRearSync(byte rearSync) {
        this.mRearSync = rearSync;
    }

}
