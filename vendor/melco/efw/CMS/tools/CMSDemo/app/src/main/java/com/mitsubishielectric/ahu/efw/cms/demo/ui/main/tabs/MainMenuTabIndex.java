/*
 * COPYRIGHT (c) 2021. MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs;

public enum MainMenuTabIndex {
    DEVICE_INFORMATION(0),
    GENERAL_API(1),
    WIFI_API(2),
    BT_API(3),
    USB_API(4);

    private final int mIndex;

    MainMenuTabIndex(int index) {
        mIndex = index;
    }

    public int getIndex() {
        return mIndex;
    }
}
