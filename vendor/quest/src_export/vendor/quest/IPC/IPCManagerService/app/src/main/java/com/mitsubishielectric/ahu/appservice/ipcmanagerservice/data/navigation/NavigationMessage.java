/**
 * @file      NavigationMessage.java
 * @brief     This class is for storing the Navigation message data.
 *            for telematic request data.
 * @see RequestQueueManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;

/**
 * @brief Class contains the current message details for navigation.
 */
public class NavigationMessage extends IpcRequestData {

    /**
     * Serialization id.
     */
    private static final long serialVersionUID = 1;

    /**
     * Variable to store the direction message for navigation request.
     */
    private String mDirection;

    /**
     * @brief Default constructor for the the Navigation message request
     */
    public NavigationMessage(String direction) {
        this.mDirection = direction;
    }

    /**
     * @brief Getter method to get the value of direction.
     * @return String : Value of direction.
     */
    public String getmDirection() {
        return mDirection;
    }
}
