package com.mitsubishielectric.ahu.efw.cms.demo.testcases.switchbt;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class SwitchBtTestCase extends TestCaseContent.TestCaseItem {
    public SwitchBtTestCase() {
        super("Switch bt", "MRL-19474: ConnectionManager switches BT adapters by request");
    }

    @Override
    public Fragment getFragment() {
        return new SwitchBtFragment();
    }
}