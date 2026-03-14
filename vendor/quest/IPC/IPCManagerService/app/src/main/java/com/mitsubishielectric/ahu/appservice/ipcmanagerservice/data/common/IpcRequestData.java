/**
 * @file      IpcRequestData.java
 * @brief     This is Base class for the Request data type for the IPC queue manager
 *            for telematic request data.
 * @see RequestQueueManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;

import java.io.Serializable;

/**
 * @brief Class for the request object for the message queue.
 */
public class IpcRequestData implements Serializable {

    /**
     * Serialization id.
     */
    private static final long serialVersionUID = 1;

    /**
     * Data type for the request data.
     */
    private int mRequestType = IpcServiceManagerConstants.MessageDataType.DEFAULT;

    /**
     * @brief Method to set the request data type.
     * @param requestType : type of Request
     */
    public void setRequestType(int requestType) {
        this.mRequestType = requestType;
    }

    /**
     * @brief Method to get the data type request data.
     * @return requestType : type of Request
     */
    public int getRequestType() {
        return mRequestType;
    }


}
