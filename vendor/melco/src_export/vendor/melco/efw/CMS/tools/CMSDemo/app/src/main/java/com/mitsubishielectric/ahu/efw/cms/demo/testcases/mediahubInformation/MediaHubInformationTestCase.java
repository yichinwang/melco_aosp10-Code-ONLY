package com.mitsubishielectric.ahu.efw.cms.demo.testcases.mediahubInformation;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class MediaHubInformationTestCase extends TestCaseContent.TestCaseItem  {
    public MediaHubInformationTestCase() {
        super("getMediaHubInformation",
                "MRL-24326 - API to media hub diagnostic");
    }

    @Override
    public Fragment getFragment() {
        return new MediaHubInformation();
    }
}
