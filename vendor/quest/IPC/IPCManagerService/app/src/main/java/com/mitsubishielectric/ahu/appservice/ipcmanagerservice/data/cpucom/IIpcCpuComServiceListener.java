/**
 * @file      IIpcCpuComServiceListener.java
 * @brief     IIpcCpuComServiceListener interface method for IpcCpuComServiceListener.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddra
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom;

/**
 * @brief Interface for the IpcCpuComServiceListener class.
 */
public interface IIpcCpuComServiceListener {

    /**
     * @brief Method to provide current status of VCPU response.
     * @param status Current status of VCPU response.
     */
    void notifyStatus(int status);

    /**
     * @brief Method to provide working status.
     * @param workingStatus Current working status.
     */
    void notifyWorkingStatus(boolean workingStatus);

    /**
     * @brief Interface to notify data.
     * @param kind : kind
     * @param data : CpuCom data.
     */
    void notifyAllData(int kind, byte[] data);

    /**
     * @brief Interface to notify display info.
     * @param data : CpuCom data.
     */
    void notifyDisplayInfo(byte[] data);

    /**
     * @brief Interface to start timer
     */
    void startTimer();

    /**
     * @brief Method to provide working status.
     * @param workingStatus Current working status.
     */
    void notifyNavigationStatus(boolean workingStatus);
}
