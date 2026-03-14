package com.mitsubishielectric.ahu.efw.cms.demo.testcases.wifiApStressTest;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class WifiApStressTestCase extends TestCaseContent.TestCaseItem {
    public WifiApStressTestCase() {
        super("Stress test", "Stress test wifi ap: MRL-28935, MRL-28938, CACDF-56233");
    }

    @Override
    public Fragment getFragment() {
        return new WifiApStressTestFragment();
    }
}
