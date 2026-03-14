/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.treexml;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;

import java.util.List;

/**
 * Helper class to
 *
 * 1. Write data to tree.xml on demand
 * 2. Write data to tree.xml on each boot up
 *
 * TODO 3. Read tree.xml data
 */
public class TreeXmlHelper {

    private SmmAdapter mSmmAdapter;

    public TreeXmlHelper(SmmAdapter smmAdapter) {
        mSmmAdapter = smmAdapter;
        // Update default parameters on each class instance creation
        List<TreeXmlReplaceEvent> parametersToUpdate = TreeXmlBootUpUpdateList.getList();
        replaceTreeXmlNodes(parametersToUpdate);

        // Update default parameters on each class instance creation for user build
        if (MelcoPL.isUserBuild()) {
            replaceTreeXmlNodes(TreeXmlBootUpUpdateList.getUserBuildList());
        }
    }

    public void replaceTreeXmlNodes(List<TreeXmlReplaceEvent> parametersToReplace) {
        for (TreeXmlReplaceEvent replaceEvent : parametersToReplace) {
            replaceTreeXmlNode(replaceEvent);
        }
    }

    public void replaceTreeXmlNode(TreeXmlReplaceEvent parameterToReplace) {
        mSmmAdapter.sendEventToSmm(parameterToReplace);
    }
}
