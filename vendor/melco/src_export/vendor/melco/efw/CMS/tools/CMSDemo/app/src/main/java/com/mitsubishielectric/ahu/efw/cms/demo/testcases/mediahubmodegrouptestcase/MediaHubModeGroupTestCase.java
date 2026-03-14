package com.mitsubishielectric.ahu.efw.cms.demo.testcases.mediahubmodegrouptestcase;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class MediaHubModeGroupTestCase extends TestCaseContent.TestCaseItem {
    public MediaHubModeGroupTestCase() {
        super("get/setUsbGroupModeTestCase",
                "MRL-22552, MRL-22664 - ConnectionManager sets/provides group mode for group of USB ports");
    }

    @Override
    public Fragment getFragment() {
        return new MediaHubModeGroup();
    }
}
