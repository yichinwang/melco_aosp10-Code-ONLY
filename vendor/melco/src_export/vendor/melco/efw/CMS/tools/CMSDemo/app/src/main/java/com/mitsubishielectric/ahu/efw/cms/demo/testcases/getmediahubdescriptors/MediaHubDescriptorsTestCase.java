package com.mitsubishielectric.ahu.efw.cms.demo.testcases.getmediahubdescriptors;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class MediaHubDescriptorsTestCase extends TestCaseContent.TestCaseItem  {
    public MediaHubDescriptorsTestCase() {
        super("getMediaHubDescriptors",
                "MRL-21995, MRL-21995: Provide API to get list of MediaHubDescriptors");
    }

    @Override
    public Fragment getFragment() {
        return new MediaHubDescriptors();
    }
}
