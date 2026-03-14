/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.treexml;

import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.redbend.app.EventVar;

public class TreeXmlReplaceEvent extends TreeXmlEvent {

    public TreeXmlReplaceEvent() {
        super("D2B_TREE_NODE_REPLACE");
    }

    public TreeXmlReplaceEvent setNodeUri(String nodeUri) {
        OtaLog.i(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "TreeXmlReplaceEvent.setNodeUri=" + nodeUri);
        addVar(new EventVar("DMA_VAR_NODE_URI", nodeUri));
        return this;
    }

    public TreeXmlReplaceEvent setNodeValue(String nodeValue) {
        OtaLog.i(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "TreeXmlReplaceEvent.setNodeValue=" + nodeValue);
        addVar(new EventVar("DMA_VAR_NODE_VALUE", nodeValue));
        return this;
    }

    public TreeXmlReplaceEvent setNodeFormat(String nodeFormat) {
        OtaLog.i(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "TreeXmlReplaceEvent.setNodeFormat=" + nodeFormat);
        addVar(new EventVar("DMA_VAR_NODE_FORMAT", nodeFormat));
        return this;
    }

    public EventVar getNodeUri() throws Exception {
        return getVar(NODE_URI_NAME);
    }

    public EventVar getNodeValue() throws Exception {
        return getVar(NODE_VALUE_NAME);
    }

    public EventVar getNodeFormat() throws Exception {
        return getVar(NODE_FORMAT_NAME);
    }
}
