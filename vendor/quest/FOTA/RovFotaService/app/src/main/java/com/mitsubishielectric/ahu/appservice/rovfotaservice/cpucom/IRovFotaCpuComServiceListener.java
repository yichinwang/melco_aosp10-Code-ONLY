/**
 * @file IRovFotaCpuComServiceListener.java
 * @brief IRovFotaCpuComServiceListener notifies the values received from CpuComService.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom;

/**
 * @brief Interface implementation for FotaCpuComManager listener.
 */
public interface IRovFotaCpuComServiceListener {
    /**
     * @param delayProhibited   - Delay prohibited value for ROV update.
     * @param updateStatusOfRov - ROV notification status.
     * @brief Interface to notify data.* @param updateStatusOfTbm : Kind TBM update status data.
     */
    void notifyRovUpdateStatusData(byte delayProhibited, byte updateStatusOfRov);

    /**
     * @param driverDoorStatus    - value for driver door status.
     * @param passengerDoorStatus - value for passenger door status.
     * @brief Interface to notify door status.
     */
    void notifyDoorStatusData(byte driverDoorStatus, byte passengerDoorStatus);

    /**
     * @param connectionStatus - value for TBM connection status.
     * @brief Interface to notify connection status.
     */
    void notifyConnectionStatusData(boolean connectionStatus);

    /**
     * @param per     - value of Percentage
     * @param remTime - value of Remaining Time
     * @param estTime - value of estimation time
     * @brief Interface to notify Udp message received.
     */
    void notifyUdpSocketDataReceived(int per, int remTime, int estTime);

    /**
     * @brief Interface to notify Tcp message received.
     * @param message - value of message
     * @param shouldCombineMessage : should add whats new message with the previous received message.
     */
    void notifyTcpSocketDataReceived(String message, boolean shouldCombineMessage);
}
