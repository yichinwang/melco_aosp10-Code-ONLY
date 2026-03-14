package com.mitsubishielectric.ahu.efw.cms.demo.testcases.usbevents;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.TestCaseContent;

public class UsbEventsTestCase extends TestCaseContent.TestCaseItem {

    public UsbEventsTestCase() {
        super("List of UsbEvents", "R19: MRL-16540");
    }

    @Override
    public Fragment getFragment() {
        return new UsbEventsFragment();
    }
}
