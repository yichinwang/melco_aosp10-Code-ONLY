package com.mitsubishielectric.ahu.efw.cms.demo.testcases.requestSwitchWifiAdapters;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class RequestSwitchWifiAdaptersTestCase extends TestCaseContent.TestCaseItem {
    public RequestSwitchWifiAdaptersTestCase() {
        super("requestSwitchWifiAdapters", "Switch AP STA");
    }

    @Override
    public Fragment getFragment() {
        return new RequestSwitchWifiAdapters();
    }
}
