
/**
 * @file        ICanSignalListener.java
 * @brief       This interface will notify when PhoneServiceManager receives Call state / VR state.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jeena Paulson
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.cansignal;

/**
 * @brief This interface will notify when PhoneServiceManager receives Call state / VR state..
 */
public interface ICanSignalListener {

    /**
     * @brief Method used to notify when PhoneServiceManager receives Call state / VR state..
     */
    void onCanSignalStateReceived(int callState, int vrState);
}





