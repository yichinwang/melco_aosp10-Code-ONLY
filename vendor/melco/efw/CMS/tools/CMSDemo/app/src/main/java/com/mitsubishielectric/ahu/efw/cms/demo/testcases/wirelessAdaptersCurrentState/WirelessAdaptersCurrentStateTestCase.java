package com.mitsubishielectric.ahu.efw.cms.demo.testcases.wirelessAdaptersCurrentState;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class WirelessAdaptersCurrentStateTestCase extends TestCaseContent.TestCaseItem {
    public WirelessAdaptersCurrentStateTestCase() {
        super("Get current state of wireless adapters",
                "MRL-20375 - ConnectionManager provides information about " +
                        "states and permissions of wireless adapters");
    }

    @Override
    public Fragment getFragment() {
        return new WirelessAdaptersCurrentState();
    }
}
