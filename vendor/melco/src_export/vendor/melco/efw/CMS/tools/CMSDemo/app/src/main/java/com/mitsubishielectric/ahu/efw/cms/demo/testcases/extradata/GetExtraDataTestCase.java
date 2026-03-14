package com.mitsubishielectric.ahu.efw.cms.demo.testcases.extradata;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class GetExtraDataTestCase extends TestCaseContent.TestCaseItem {
    public GetExtraDataTestCase() {
        super("GetExtraData",
                "MRL-22296 - CMS stores the last errorCode and linkStatus");

    }

    @Override
    public Fragment getFragment() {
        return new GetExtraData();
    }
}
