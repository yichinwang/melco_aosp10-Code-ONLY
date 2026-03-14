/**
 * @file       IIpcInterfaceManagerListener.java
 * @brief      IIpcInterfaceManagerListener notifies the values received from IpcManagerService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shanooj
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.ipc;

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
     * @param requestType : Request Type Constant
     * @param value : CpuCom data.
     */
    void notifyData(int requestType, byte[] value);

    /**
     * @brief Interface to notify data.
     * @param kind : Request Type Constant
     * @param value : CpuCom data.
     * @param requestResult : Request result.
     */
    void notifyData(int kind, int value, int requestResult);
}
