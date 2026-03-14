package com.mitsubishielectric.ahu.efw.cms.demo.testcases.wifiConnectionStateChanged;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class WifiConnectionStateChangedTestCase extends TestCaseContent.TestCaseItem {
    public WifiConnectionStateChangedTestCase() {
        super("wifi state changed", "MRL-11306: notify wifi device state changed");
    }

    @Override
    public Fragment getFragment() {
        return new WifiConnectionStateChangedFragment();
    }
}
