/**
 * @file      IRegisterObserver.java
 * @brief     Register the Phone for pairing
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

/**
 * @brief Interface used for the pairing of devices by register
 *        the phone observer.
 */
public interface IRegisterObserver {

    /**
     * @brief Method used to register observer.
     * @param type : type as integer
     * @param statusObserver : IPhoneBaseObserver instance
     */
    void registerObserver(int type, IPhoneBaseObserver statusObserver);

    /**
     * @brief Method used to unregister observer.
     * @param type : type as integer
     * @param statusObserver : IPhoneBaseObserver instance
     */
    void unRegisterObserver(int type, IPhoneBaseObserver statusObserver);
}
