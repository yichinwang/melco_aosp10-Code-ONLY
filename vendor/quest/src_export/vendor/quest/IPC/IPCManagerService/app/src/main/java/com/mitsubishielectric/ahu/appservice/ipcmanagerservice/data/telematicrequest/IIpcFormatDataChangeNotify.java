/**
 * @file       IIpcFormatDataChangeNotify.java
 * @brief      IIpcFormatDataChangeNotify is the interface to notify change in data.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

/**
 * @brief IIpcFormatDataChangeNotify is the interface to notify change in data.
 */
public interface IIpcFormatDataChangeNotify {


    /**
     * @brief This interface notifies the change in value.
     * @param kind : Kind constant of EtService.
     * @param value : Value of the kind.
     * @param requestResult : Request result.
     */
    void notifyStatus(int kind, int value, int requestResult);


    /**
     * @brief  This interface notifies all values.
     * @param  type : Telematic Request Type.
     * @param  data : Telematic data.
     * @param requestResult : Request result .
     */
    void notifyAllStatus(int type,  byte[] data, int requestResult);

    /**
     * @brief This interface notifies last reqResult.
     * @param requestResult :Request result .
     */
    void setLastReqResult(int requestResult);

}
