/**
 * @file        IConfigurationChangedListener.java
 * @brief       Interface class used to communicate about configuration changes
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Sree Sanker Babu
 */

package com.mitsubishielectric.ahu.app.phone;


/**
 * Interface class used to receive configuration change notification from
 * from PhoneService via PhoneBroadcastReceiver.
 */
public interface IConfigurationChangedListener {
    /**
     * @brief This function is triggered when a configuration change occurs
     */
    void onConfigChange();

}
