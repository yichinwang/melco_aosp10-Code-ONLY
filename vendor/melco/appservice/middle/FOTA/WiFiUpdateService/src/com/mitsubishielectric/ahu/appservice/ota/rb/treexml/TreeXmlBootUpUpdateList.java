/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.treexml;

import java.util.ArrayList;
import java.util.List;

/**
 * Class includes list of tree.xml parameters which must be
 * changed on every HU boot up
 */
public class TreeXmlBootUpUpdateList {
    // List of parameters to change on HU boot up
    static final List<TreeXmlReplaceEvent> mList = new ArrayList();

    // List of parameters to change on HU boot up for user builds
    static final List<TreeXmlReplaceEvent> mUserBuildList = new ArrayList();

    private TreeXmlBootUpUpdateList() {}

    static {
        mList.add(new TreeXmlReplaceEvent()
                  .setNodeUri("./Ext/RedBend/NonIdleMonitorTimeout")
                  .setNodeFormat("chr")
                  .setNodeValue("720h"));
        mList.add(new TreeXmlReplaceEvent()
                .setNodeUri("./Ext/RedBend/DmBootupMinDelay")
                .setNodeFormat("chr")
                .setNodeValue("0s"));
        mList.add(new TreeXmlReplaceEvent()
                .setNodeUri("./Ext/RedBend/DlResumeMaxRetriesDelay")
                .setNodeFormat("int")
                .setNodeValue("5"));
        mList.add(new TreeXmlReplaceEvent()
                .setNodeUri("./Ext/RedBend/DlResumeMaxCounter")
                .setNodeFormat("int")
                .setNodeValue("100"));
    }

    static {
        mUserBuildList.add(new TreeXmlReplaceEvent()
                .setNodeUri("./Ext/RedBend/RecoveryPollingMaxCounter")
                .setNodeFormat("int")
                .setNodeValue("60"));
        mUserBuildList.add(new TreeXmlReplaceEvent()
                .setNodeUri("./Ext/RedBend/RecoveryPollingTimeout")
                .setNodeFormat("chr")
                .setNodeValue("5m"));
        mUserBuildList.add(new TreeXmlReplaceEvent()
                .setNodeUri("./Ext/RedBend/DmBootupMinDelay")
                .setNodeFormat("chr")
                .setNodeValue("0s"));
        mUserBuildList.add(new TreeXmlReplaceEvent()
                .setNodeUri("./Ext/RedBend/DlResumeMaxRetriesDelay")
                .setNodeFormat("int")
                .setNodeValue("5"));
        mUserBuildList.add(new TreeXmlReplaceEvent()
                .setNodeUri("./Ext/RedBend/DlResumeMaxCounter")
                .setNodeFormat("int")
                .setNodeValue("100"));
    }

    public static List<TreeXmlReplaceEvent> getList() {
        return mList;
    }

    public static List<TreeXmlReplaceEvent> getUserBuildList() {
        return mUserBuildList;
    }
}
