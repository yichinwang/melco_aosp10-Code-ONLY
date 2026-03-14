/**
 * @file      BrowsingTelematicInfoMessage.java
 * @brief     This class is for storing the BrowsingTelematic Info Message message data.
 *            for telematic request data.
 * @see       RequestQueueManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Class to store the Browsing Telematic request.
 */
public class BrowsingTelematicInfoMessage extends IpcRequestData {

    /**
     * Serialization id.
     */
    private static final long serialVersionUID = 1;

    /**
     * Variable to store the info code of message;
     */
    private int mInfoCode;

    /**
     *Variable to store the List of contact.
     */
    private transient List<CallListItem> mCallList;

    /**
     * @brief Default constructor.
     */
    public BrowsingTelematicInfoMessage(int infoCode, List<CallListItem> callListItems) {
        this.mInfoCode = infoCode;
        this.mCallList = new ArrayList<>(callListItems);
    }

    /**
     * @brief Method to get the Info code.
     */
    public int getInfoCode() {
        return mInfoCode;
    }

    /**
     * @brief Method to get the call list.
     */
    public List<CallListItem> getCallList() {
        return new ArrayList<>(mCallList);
    }
}
