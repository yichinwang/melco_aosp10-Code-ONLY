package com.mitsubishielectric.ahu.efw.cms.demo.testcases.BtStateStressTest;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class BtStateStressTestCase extends TestCaseContent.TestCaseItem {

    public BtStateStressTestCase() {
        super("Bt state stress test", "MRL-19474");
    }

    @Override
    public Fragment getFragment() {
        return new BtStateStressTestFragment();
    }
}
