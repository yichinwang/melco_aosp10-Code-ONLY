/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.treexml;

import com.redbend.app.Event;
import com.redbend.app.EventVar;

public class TreeXmlEvent extends Event {
    public static final String NODE_URI_NAME    = "DMA_VAR_NODE_URI";
    public static final String NODE_VALUE_NAME  = "DMA_VAR_NODE_VALUE";
    public static final String NODE_FORMAT_NAME = "DMA_VAR_NODE_FORMAT";

    public TreeXmlEvent(String eventName) {
        super(eventName);
        addVar(new EventVar("VAR_ACL_SERVER_ID", "dil"));
    }

    public String getEventName() {
        return getName();
    }
}
