/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.marketconfiguration;

public class RegionList {

    private String[] mItems;

    protected RegionList(String[] items) {
        mItems = items;
    }

    public int getCount() {
        return mItems.length;
    }

    public String getRegionByIndex(int index) {
        return mItems[index];
    }

}
