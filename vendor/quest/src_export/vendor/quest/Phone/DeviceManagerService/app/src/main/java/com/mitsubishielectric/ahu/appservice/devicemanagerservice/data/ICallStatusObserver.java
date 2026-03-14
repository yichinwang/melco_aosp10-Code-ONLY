/**
 * @file        ICallStatusObserver.java
 * @brief       Observer class for handling call detail change.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import java.util.List;

/**
 * @brief This class is a Interface class used to handle call detail changes.
 */
public interface ICallStatusObserver extends IPhoneBaseObserver {

    /**
     * @brief Function used to notify the call status changes.
     * @param callDataList : Contains the call detail list
     */
    void callStatusChanged(List<CallData> callDataList);
}
