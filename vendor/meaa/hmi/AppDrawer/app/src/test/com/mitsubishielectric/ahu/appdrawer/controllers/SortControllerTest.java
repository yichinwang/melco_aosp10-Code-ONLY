/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.controllers;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.SORT_A_TO_Z;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.SORT_Z_TO_A;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */

@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
public class SortControllerTest {

    private R1LApplication mApp1;
    private R1LApplication mApp2;
    private R1LApplication mApp3;

    private SortController sortController;
    @Mock
    Context mMockContext ;
    @Before
    public void setUp() {
        sortController = new SortController(mMockContext);

        mApp1 = new R1LApplication("com1", "com1");
        mApp1.setLabel("abc");

        mApp2 = new R1LApplication("com2", "com2");
        mApp2.setLabel("bbc");

        mApp3 = new R1LApplication("com3", "com3");
        mApp3.setLabel("cbc");
    }

    @Test
    public void getSortTypePA_arg_sort_a_to_z() {
        assertEquals(sortController.getSortTypePA(SORT_A_TO_Z), SORT_A_TO_Z);
    }

    @Test
    public void getSortTypePA_arg_sort_z_to_a() {
        assertEquals(sortController.getSortTypePA(SORT_Z_TO_A), SORT_Z_TO_A);
    }

    @Test
    public void getSortTypePA_arg_none() {
        assertEquals(sortController.getSortTypePA(null), SORT_A_TO_Z);
    }

    @Test
    public void sort_az() {
        List<R1LApplication> dataList = new ArrayList<>();
        dataList.add(mApp1);
        dataList.add(mApp3);
        dataList.add(mApp2);

        sortController.setSortType(SORT_A_TO_Z);
        dataList.sort(sortController.sortAlphabetically());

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

        sortController.setSortType(SORT_Z_TO_A);
        dataList.sort(sortController.sortAlphabetically());

        assertEquals(dataList.get(0).getLabel(), "cbc");
        assertEquals(dataList.get(1).getLabel(), "bbc");
        assertEquals(dataList.get(2).getLabel(), "abc");
    }

    @Test
    public void getter_sort_type() {
        assertNotNull(sortController.getSortType());
    }
}
