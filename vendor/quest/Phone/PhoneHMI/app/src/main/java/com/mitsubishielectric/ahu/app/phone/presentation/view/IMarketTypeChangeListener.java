/**
 * @file      IMarketTypeChangeListener.java
 * @brief     Interface class used to interact with Phonebook views 
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    SAJI S A
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * @brief Interface class used to communicate between PhoneBookPresenter and its views.
 */
public interface IMarketTypeChangeListener {

    /**
     * @brief This is an overridden function called to update changed market type.
     * @param marketType : market type.
     */
    void notifyMarketTypeStatusChanged(int marketType);
}
