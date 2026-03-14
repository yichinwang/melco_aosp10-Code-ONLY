package com.mitsubishielectric.ahu.efw.cms.demo.testcases.wifiapchannel;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class WifiApChannelTestCase extends TestCaseContent.TestCaseItem {

    public static final String TITLE = "Wi-Fi AP Channel List";

    public WifiApChannelTestCase() {
        super(TITLE, "Retrieve supported Wi-Fi AP channels. R19: MRL-16569");
    }

    @Override
    public Fragment getFragment() {
        return new WifiApChannelFragment();
    }
}
