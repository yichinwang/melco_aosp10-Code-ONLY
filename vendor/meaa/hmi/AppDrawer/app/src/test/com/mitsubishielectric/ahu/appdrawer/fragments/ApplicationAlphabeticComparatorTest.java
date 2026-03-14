/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.fragments;

import org.junit.Before;
import org.junit.Test;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.assertEquals;

/**
 * Created by andrii.tunkin@globallogic.com on 6/25/2020.
 */
public class ApplicationAlphabeticComparatorTest {
    private CategoryPageFragment.ApplicationAlphabeticComparator mComparatorTest;
    private R1LApplication mApp1;
    private R1LApplication mApp2;
    private R1LApplication mApp3;

    @Before
    public void setUp() {
        mComparatorTest = new CategoryPageFragment.ApplicationAlphabeticComparator();
        mApp1 = new R1LApplication("com1", "com1");
        mApp1.setLabel("abc");

        mApp2 = new R1LApplication("com2", "com2");
        mApp2.setLabel("bbc");

        mApp3 = new R1LApplication("com3", "com3");
        mApp3.setLabel("cbc");
    }

    @Test
    public void sort_az() {
        List<R1LApplication> dataList = new ArrayList<>();
        dataList.add(mApp1);
        dataList.add(mApp3);
        dataList.add(mApp2);

        dataList.sort(mComparatorTest);

        assertEquals(dataList.get(0).getLabel(), "abc");
        assertEquals(dataList.get(1).getLabel(), "bbc");
        assertEquals(dataList.get(2).getLabel(), "cbc");
    }

    @Test
    public void sort_za() {
        List<R1LApplication> dataList = new ArrayList<>();
        dataList.add(mApp1);
        dataList.add(mApp3);
        dataList.add(mApp2);

        dataList.sort(mComparatorTest.reversed());

        assertEquals(dataList.get(0).getLabel(), "cbc");
        assertEquals(dataList.get(1).getLabel(), "bbc");
        assertEquals(dataList.get(2).getLabel(), "abc");
    }
}
