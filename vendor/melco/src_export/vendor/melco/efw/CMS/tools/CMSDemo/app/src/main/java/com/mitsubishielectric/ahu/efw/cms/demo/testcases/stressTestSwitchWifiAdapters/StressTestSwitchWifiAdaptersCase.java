package com.mitsubishielectric.ahu.efw.cms.demo.testcases.stressTestSwitchWifiAdapters;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class StressTestSwitchWifiAdaptersCase extends TestCaseContent.TestCaseItem {
    public StressTestSwitchWifiAdaptersCase() {
        super("Stress test", "Stress test switch wifi adapters");
    }

    @Override
    public Fragment getFragment() {
        return new StressTestSwitchWifiAdaptersFragment();
    }
}
