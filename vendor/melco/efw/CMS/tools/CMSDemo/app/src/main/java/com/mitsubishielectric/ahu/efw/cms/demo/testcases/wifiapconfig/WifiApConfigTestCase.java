package com.mitsubishielectric.ahu.efw.cms.demo.testcases.wifiapconfig;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class WifiApConfigTestCase extends TestCaseContent.TestCaseItem {
    public WifiApConfigTestCase() {
        super("Wifi Ap config", "Start/Stop Wifi AP: MRL-16523, MRL-28935, MRL-28938");
    }

    @Override
    public Fragment getFragment() {
        return new WifiApConfigFragment();
    }
}
