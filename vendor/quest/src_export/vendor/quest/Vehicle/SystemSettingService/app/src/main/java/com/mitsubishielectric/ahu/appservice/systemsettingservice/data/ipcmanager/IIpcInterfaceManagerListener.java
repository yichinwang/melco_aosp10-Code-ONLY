/**
 * @file       IIpcInterfaceManagerListener.java
 * @brief      IIpcInterfaceManagerListener notifies the values received from IpcManagerService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ipcmanager;

/**
 * @brief Interface implementation for IpcInterfaceManager.
 */
public interface IIpcInterfaceManagerListener {

    /**
     * @brief Interface to notify data.
     * @param kind : Kind Constant
     * @param value : CpuCom data.
     */
    void notifyData(int kind, int value);

    /**
     * @brief Interface to notify data.
     * @param kind : Kind Constant
     * @param value : CpuCom data.
     */
    void notifyData(int kind, byte[] value);
}
