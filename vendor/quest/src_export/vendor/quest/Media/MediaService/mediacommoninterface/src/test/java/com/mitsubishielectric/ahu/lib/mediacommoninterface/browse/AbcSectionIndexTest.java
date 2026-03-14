/**
 * @file AbcSectionIndexTest.java
 * @brief This file contains the Junit test cases for AbcSectionIndex class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anu V Nair
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface.browse;

import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;

@RunWith(MockitoJUnitRunner.class)
public class AbcSectionIndexTest {

    /**
     * Member variable for keeping the instance of AbcSectionIndex
     */
    private AbcSectionIndex mSectionIndex;

    /**
     * Variable for holding mock instance of MediaFileProvider.
     */
    @Mock
    Parcel mParcel;

    /**
     * @brief Method for set up testing
     */
    @Before
    public void setup() {
        mSectionIndex = new AbcSectionIndex("sectionindex", 1);
    }

    /**
     * @brief Method for testing describe content
     */
    @Test
    public void test_describeContents() {
        int result = mSectionIndex.describeContents();
        assertEquals(0, result);
    }

    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void test_writeToParcel() {
        mSectionIndex.writeToParcel(mParcel, 1);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeInt(anyInt());
    }

    /**
     * @brief Method for get index
     */
    @Test
    public void test_getIndex() {
        int index = mSectionIndex.getIndex();
        assertEquals(1, index);
    }

    /**
     * @brief Method for set index
     */
    @Test
    public void test_setIndex() {
        mSectionIndex.setIndex(4);
        assertEquals(4, mSectionIndex.getIndex());
    }

    /**
     * @brief Method for get character
     */
    @Test
    public void test_getCharacter() {
        String character = mSectionIndex.getCharacter();
        assertEquals("sectionindex", character);
    }

    /**
     * @brief Method for set character
     */
    @Test
    public void test_setCharacter() {
        mSectionIndex.setCharacter("aBC");
        assertEquals("aBC", mSectionIndex.getCharacter());
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mSectionIndex = null;
    }
}