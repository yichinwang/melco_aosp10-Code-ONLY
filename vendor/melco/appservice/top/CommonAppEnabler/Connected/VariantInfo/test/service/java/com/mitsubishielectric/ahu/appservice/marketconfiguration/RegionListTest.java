/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.marketconfiguration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;

import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.marketconfiguration.RegionList;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class RegionListTest {

    private final int EMPTY_LIST_SIZE = 0;

    @Test
    public void REF_8406_UT_001_RegionList_getCount() {
        RegionList list = new RegionList_SR22();
        assertNotEquals(list.getCount(), EMPTY_LIST_SIZE);
    }

    @Test
    public void REF_8406_UT_002_RegionList_getRegionByIndex() {
        RegionList list = new RegionList_SR22();
        for (int i = 0; i < list.getCount(); i++) {
            assertFalse(list.getRegionByIndex(i).isEmpty());
        }
    }
}
