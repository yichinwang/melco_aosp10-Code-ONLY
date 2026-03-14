/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

/**
 * JudgmentNotificationReceiverInterface.
 *
 * <p>Whenever Judgment Manager gets notified about change of speed, parking state, or periodical
 * timer event it sends them to all JudgmentPairs which it has for processing. In case if Unit User
 * wants to get current Judgment State of some type- Judgment Manager gets it from the corresponding
 * pair Judgment.
 */
public interface JudgmentNotificationReceiverInterface {
    /**
     * Pass processing to all Judgment Pairs.
     *
     * @param - Parking state
     */
    void onParkingStateChanged(EParkingState parkingState);

    /**
     * Pass processing to all Judgment Pairs.
     *
     * @param - Speed
     */
    void onSpeedChanged(int speed);
}
