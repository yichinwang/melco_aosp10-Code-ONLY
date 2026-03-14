package com.mitsubishielectric.ahu.efw.cms.demo.testcases.turnWireless;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class TurnWirelessTestCase extends TestCaseContent.TestCaseItem {
    public TurnWirelessTestCase() {
        super("Turn wireless", "MRL-19471: Turn off wireless adapters by request");
    }

    @Override
    public Fragment getFragment() {
        return new TurnWirelessFragment();
    }
}
