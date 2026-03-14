/**
 * @file      IRegisterObserver.java
 * @brief     Register the Phone for pairing
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

/**
 * @brief Interface used for the pairing of devices by register
 *        the phone observer.
 */
public interface IRegisterObserver {

    /**
     * @brief Method used to register observer.
     */
    void registerObserver(int type, IPhoneBaseObserver statusObserver);

    /**
     * @brief Method used to unregister observer.
     */
    void unRegisterObserver(int type, IPhoneBaseObserver statusObserver);
}
