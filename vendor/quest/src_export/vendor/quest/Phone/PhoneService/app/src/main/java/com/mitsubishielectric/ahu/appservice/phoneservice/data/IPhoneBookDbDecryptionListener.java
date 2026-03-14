/**
 * @file        IPhoneBookDbInstanceRefreshListener.java
 * @brief       This interface will notify when ContactsDbHelper instance is resetted.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Nikhil Raj
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

/**
 * @brief This interface will notify when ContactsDbHelper instance is resetted.
 */
public interface IPhoneBookDbDecryptionListener {

    /**
     * @brief Method used to notify instance refresh
     */
    void onPhoneBookDbDecryptionCompleted();
}
