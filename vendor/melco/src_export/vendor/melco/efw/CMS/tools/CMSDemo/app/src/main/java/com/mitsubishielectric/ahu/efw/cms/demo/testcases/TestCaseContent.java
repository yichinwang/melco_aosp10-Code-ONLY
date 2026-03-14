package com.mitsubishielectric.ahu.efw.cms.demo.testcases;

import android.support.v4.app.Fragment;

import com.mitsubishielectric.ahu.efw.cms.demo.testcases.BtStateStressTest.BtStateStressTestCase;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.extradata.GetExtraDataTestCase;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.getmediahubdescriptors.MediaHubDescriptorsTestCase;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.mediahubInformation.MediaHubInformationTestCase;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.mediahubmodegrouptestcase.MediaHubModeGroupTestCase;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.requestSwitchWifiAdapters.RequestSwitchWifiAdaptersTestCase;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.switchbt.SwitchBtTestCase;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.switchwifi.SwitchWifiTestCase;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.turnWireless.TurnWirelessTestCase;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.usbevents.UsbEventsTestCase;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.wifiApStressTest.WifiApStressTestCase;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.wifiConnectionStateChanged.WifiConnectionStateChangedTestCase;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.wifiapchannel.WifiApChannelTestCase;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.wifiapconfig.WifiApConfigTestCase;
import com.mitsubishielectric.ahu.efw.cms.demo.testcases.wirelessAdaptersCurrentState.WirelessAdaptersCurrentStateTestCase;

import java.util.ArrayList;
import java.util.List;

public class TestCaseContent {

    public static final List<TestCaseItem> ITEMS = new ArrayList<>();

    static {
        ITEMS.add(new RequestSwitchWifiAdaptersTestCase());
        ITEMS.add(new SwitchWifiTestCase());
        ITEMS.add(new WifiApChannelTestCase());
        ITEMS.add(new WifiApConfigTestCase());
        ITEMS.add(new UsbEventsTestCase());
        ITEMS.add(new TurnWirelessTestCase());
        ITEMS.add(new SwitchBtTestCase());
        ITEMS.add(new MediaHubDescriptorsTestCase());
        ITEMS.add(new MediaHubModeGroupTestCase());
        ITEMS.add(new WirelessAdaptersCurrentStateTestCase());
        ITEMS.add(new GetExtraDataTestCase());
        ITEMS.add(new WifiApStressTestCase());
        ITEMS.add(new MediaHubInformationTestCase());
        ITEMS.add(new WifiConnectionStateChangedTestCase());
        ITEMS.add(new BtStateStressTestCase());
    }

    public static abstract class TestCaseItem {
        public final String title;
        public final String content;

        public TestCaseItem(String title, String content) {
            this.title = title;
            this.content = content;
        }

        public abstract Fragment getFragment();

        @Override
        public String toString() {
            return content;
        }
    }
}
