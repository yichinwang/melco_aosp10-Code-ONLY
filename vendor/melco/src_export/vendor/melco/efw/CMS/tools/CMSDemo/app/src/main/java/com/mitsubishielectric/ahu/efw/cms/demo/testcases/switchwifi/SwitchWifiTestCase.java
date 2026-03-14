package com.mitsubishielectric.ahu.efw.cms.demo.testcases.switchwifi;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class SwitchWifiTestCase extends TestCaseContent.TestCaseItem {

    public SwitchWifiTestCase() {
        super("Switch Wi-Fi adapters", "MRL-19473, MRL-28935, MRL-28938");
    }

    @Override
    public Fragment getFragment() {
        return new SwitchWifiFragment();
    }
}
